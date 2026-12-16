package com.earringboutique.service;

import com.earringboutique.dto.CheckoutItemRequest;
import com.earringboutique.dto.CheckoutRequest;
import com.earringboutique.dto.CheckoutResponse;
import com.earringboutique.dto.PaymentVerificationRequest;
import com.earringboutique.model.CustomerOrder;
import com.earringboutique.model.OrderItem;
import com.earringboutique.model.OrderStatus;
import com.earringboutique.model.PaymentMethod;
import com.earringboutique.model.Product;
import com.earringboutique.model.CustomerUser;
import com.earringboutique.dto.AddressRequest;
import com.earringboutique.repository.CustomerOrderRepository;
import com.earringboutique.repository.ProductRepository;
import com.razorpay.Order;
import com.razorpay.Payment;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
public class OrderService {
    private final CustomerOrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final PaymentSignatureService signatureService;
    private final String keyId;
    private final String keySecret;
    private final String mode;
    private final CustomerAddressService addressService;

    public OrderService(
            CustomerOrderRepository orderRepository,
            ProductRepository productRepository,
            PaymentSignatureService signatureService,
            @Value("${razorpay.key-id:}") String keyId,
            @Value("${razorpay.key-secret:}") String keySecret,
            @Value("${razorpay.mode:test}") String mode,
            CustomerAddressService addressService) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
        this.signatureService = signatureService;
        this.keyId = keyId;
        this.keySecret = keySecret;
        this.mode = mode;
        this.addressService = addressService;
    }

    @Transactional
    public CheckoutResponse createOrder(CheckoutRequest request) {
        return createOrder(request, null);
    }

    @Transactional
    public CheckoutResponse createOrder(CheckoutRequest request, CustomerUser customer) {
        validateCheckout(request);
        CustomerOrder order = buildOrder(request);
        order.setCustomer(customer);
        if (customer != null) {
            com.earringboutique.model.CustomerAddress shippingAddress =
                    addressService.findDefault(customer);
            if (shippingAddress == null) {
                AddressRequest addressRequest = new AddressRequest();
                addressRequest.setFullName(request.getFullName());
                addressRequest.setPhone(request.getPhone());
                addressRequest.setAddressLineOne(request.getAddress());
                addressRequest.setCity(request.getCity());
                addressRequest.setState(request.getState());
                addressRequest.setPincode(request.getPincode());
                addressRequest.setIsDefault(true);
                com.earringboutique.dto.AddressResponse response =
                        addressService.createAddress(customer, addressRequest);
                shippingAddress = addressService.findAddressById(customer, response.getId());
            }
            order.setShippingAddress(shippingAddress);
        }
        orderRepository.save(order);

        if (request.getPaymentMethod() == PaymentMethod.COD) {
            order.setStatus(OrderStatus.CONFIRMED);
            decrementStock(order);
            return toResponse(order);
        }

        try {
            RazorpayClient client = razorpayClient();
            JSONObject options = new JSONObject();
            options.put("amount", order.getAmountPaise());
            options.put("currency", "INR");
            options.put("receipt", order.getOrderNumber());
            options.put("notes", new JSONObject().put("orderNumber", order.getOrderNumber()));
            Order razorpayOrder = client.orders.create(options);
            order.setRazorpayOrderId(razorpayOrder.get("id").toString());
            order.setStatus(OrderStatus.PAYMENT_PENDING);
            return toResponse(order);
        } catch (RazorpayException exception) {
            order.setStatus(OrderStatus.CANCELLED);
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                    "Razorpay could not create the payment order. Please try again.", exception);
        }
    }

    @Transactional
    public CheckoutResponse verifyPayment(PaymentVerificationRequest request) {
        return verifyPayment(request, null);
    }

    @Transactional
    public CheckoutResponse verifyPayment(PaymentVerificationRequest request, CustomerUser customer) {
        if (request.getOrderNumber() == null || request.getRazorpayOrderId() == null ||
                request.getRazorpayPaymentId() == null || request.getRazorpaySignature() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Payment verification details are required.");
        }

        CustomerOrder order = orderRepository.findByOrderNumber(request.getOrderNumber())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found."));
        if (customer != null && (order.getCustomer() == null ||
                !order.getCustomer().getId().equals(customer.getId())) &&
                customer.getRole().name().equals("CUSTOMER")) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You cannot verify this order.");
        }
        if (order.getStatus() == OrderStatus.PAID) {
            return toResponse(order);
        }
        if (order.getPaymentMethod() != PaymentMethod.RAZORPAY ||
                !request.getRazorpayOrderId().equals(order.getRazorpayOrderId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Payment does not match this order.");
        }
        if (!signatureService.verifyPaymentSignature(
                request.getRazorpayOrderId(), request.getRazorpayPaymentId(), request.getRazorpaySignature())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Payment signature verification failed.");
        }

        try {
            Payment payment = razorpayClient().payments.fetch(request.getRazorpayPaymentId());
            String paymentOrderId = payment.get("order_id").toString();
            long amount = ((Number) payment.get("amount")).longValue();
            String paymentStatus = payment.get("status").toString();
            if (!request.getRazorpayOrderId().equals(paymentOrderId) || amount != order.getAmountPaise()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Payment details do not match this order.");
            }
            if (!"captured".equals(paymentStatus)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "Payment is not captured yet. Confirmation will be updated by Razorpay.");
            }
            order.setRazorpayPaymentId(request.getRazorpayPaymentId());
            order.setRazorpaySignature(request.getRazorpaySignature());
            order.setStatus(OrderStatus.PAID);
            decrementStock(order);
            return toResponse(order);
        } catch (RazorpayException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                    "Razorpay payment status could not be verified.", exception);
        }
    }

    @Transactional
    public void handleWebhook(String event, String paymentId, String razorpayOrderId, String paymentStatus) {
        CustomerOrder order = orderRepository.findByRazorpayOrderId(razorpayOrderId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Razorpay order not found."));
        if (order.getStatus() == OrderStatus.PAID) {
            return;
        }
        if ("payment.captured".equals(event) || "order.paid".equals(event)) {
            order.setRazorpayPaymentId(paymentId);
            order.setStatus(OrderStatus.PAID);
            decrementStock(order);
        } else if ("payment.failed".equals(event) || "failed".equals(paymentStatus)) {
            order.setRazorpayPaymentId(paymentId);
            order.setStatus(OrderStatus.PAYMENT_FAILED);
        }
    }

    public CheckoutResponse getOrder(String orderNumber) {
        return getOrder(orderNumber, null);
    }

    public CheckoutResponse getOrder(String orderNumber, CustomerUser customer) {
        CustomerOrder order = orderRepository.findByOrderNumber(orderNumber)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found."));
        if (customer != null && customer.getRole() != com.earringboutique.model.Role.ADMIN &&
                (order.getCustomer() == null ||
                        !order.getCustomer().getId().equals(customer.getId()))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You cannot access this order.");
        }
        return toResponse(order);
    }

    public java.util.List<CheckoutResponse> getAllOrders() {
        return orderRepository.findAll().stream()
                .map(this::toResponse)
                .collect(java.util.stream.Collectors.toList());
    }

    public java.util.List<com.earringboutique.dto.OrderHistoryResponse> getCustomerOrders(
            CustomerUser customer) {
        return orderRepository.findByCustomerIdOrderByCreatedAtDesc(customer.getId()).stream()
                .map(com.earringboutique.dto.OrderHistoryResponse::new)
                .collect(java.util.stream.Collectors.toList());
    }

    private void decrementStock(CustomerOrder order) {
        for (OrderItem item : order.getItems()) {
            Product product = productRepository.findById(item.getProductId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.CONFLICT,
                            "An ordered product no longer exists."));
            int remaining = product.getQuantity() - item.getQuantity();
            if (remaining < 0) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "Insufficient stock for " + item.getProductName());
            }
            product.setQuantity(remaining);
            productRepository.save(product);
        }
    }

    public String getPublicKeyId() {
        validateRazorpayConfiguration();
        return keyId;
    }

    private CustomerOrder buildOrder(CheckoutRequest request) {
        CustomerOrder order = new CustomerOrder();
        order.setOrderNumber("LS" + UUID.randomUUID().toString().replace("-", "").substring(0, 10).toUpperCase());
        order.setPaymentMethod(request.getPaymentMethod());
        order.setStatus(request.getPaymentMethod() == PaymentMethod.COD
                ? OrderStatus.CONFIRMED : OrderStatus.CREATED);
        order.setCustomerName(request.getFullName().trim());
        order.setCustomerEmail(request.getEmail().trim().toLowerCase());
        order.setCustomerPhone(request.getPhone().trim());
        order.setAddress(request.getAddress().trim());
        order.setCity(request.getCity().trim());
        order.setState(request.getState().trim());
        order.setPincode(request.getPincode().trim());

        long subtotalPaise = 0;
        for (CheckoutItemRequest itemRequest : request.getItems()) {
            Product product = productRepository.findById(itemRequest.getProductId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST,
                            "Product " + itemRequest.getProductId() + " does not exist."));
            if (itemRequest.getQuantity() > product.getQuantity()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        product.getName() + " has insufficient stock.");
            }
            long unitPricePaise = Math.round(product.getDiscountPrice() * 100);
            subtotalPaise += unitPricePaise * itemRequest.getQuantity();
            OrderItem item = new OrderItem();
            item.setProductId(product.getId());
            item.setProductName(product.getName());
            item.setQuantity(itemRequest.getQuantity());
            item.setUnitPricePaise(unitPricePaise);
            order.addItem(item);
        }
        long deliveryPaise = subtotalPaise >= 49900 || subtotalPaise == 0 ? 0 : 9900;
        order.setSubtotalPaise(subtotalPaise);
        order.setDeliveryPaise(deliveryPaise);
        order.setAmountPaise(subtotalPaise + deliveryPaise);
        return order;
    }

    private void validateCheckout(CheckoutRequest request) {
        if (request.getPaymentMethod() == null ||
                request.getFullName() == null || request.getFullName().trim().isEmpty() ||
                request.getEmail() == null || !request.getEmail().matches("^.+@.+\\..+$") ||
                request.getPhone() == null || !request.getPhone().matches("[0-9]{10}") ||
                request.getAddress() == null || request.getAddress().trim().isEmpty() ||
                request.getCity() == null || request.getCity().trim().isEmpty() ||
                request.getState() == null || request.getState().trim().isEmpty() ||
                request.getPincode() == null || !request.getPincode().matches("[0-9]{6}") ||
                request.getItems() == null || request.getItems().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Please provide valid checkout details.");
        }
        if (request.getPaymentMethod() == PaymentMethod.RAZORPAY) {
            validateRazorpayConfiguration();
        }
        for (CheckoutItemRequest item : request.getItems()) {
            if (item.getProductId() == null || item.getQuantity() == null || item.getQuantity() < 1) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Each item requires a valid product and quantity.");
            }
        }
    }

    private void validateRazorpayConfiguration() {
        if (keyId == null || keyId.isBlank() || keySecret == null || keySecret.isBlank()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Razorpay Test Mode is not configured on the server.");
        }
        if ("test".equalsIgnoreCase(mode) && !keyId.startsWith("rzp_test_")) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Live Razorpay keys are disabled. Configure Test Mode keys only.");
        }
    }

    private RazorpayClient razorpayClient() throws RazorpayException {
        validateRazorpayConfiguration();
        return new RazorpayClient(keyId, keySecret);
    }

    private CheckoutResponse toResponse(CustomerOrder order) {
        return new CheckoutResponse(order.getOrderNumber(), order.getRazorpayOrderId(),
                order.getPaymentMethod() == PaymentMethod.RAZORPAY ? keyId : null,
                order.getAmountPaise(), order.getCurrency(), order.getPaymentMethod(), order.getStatus());
    }
}
