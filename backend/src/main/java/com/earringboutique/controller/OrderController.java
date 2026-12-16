package com.earringboutique.controller;

import com.earringboutique.dto.CheckoutRequest;
import com.earringboutique.dto.CheckoutResponse;
import com.earringboutique.dto.PaymentVerificationRequest;
import com.earringboutique.service.OrderService;
import com.earringboutique.service.AuthService;
import com.earringboutique.model.CustomerUser;
import com.earringboutique.dto.OrderHistoryResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.core.Authentication;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin(origins = "http://localhost:4200")
public class OrderController {
    private final OrderService orderService;
    private final AuthService authService;

    public OrderController(OrderService orderService, AuthService authService) {
        this.orderService = orderService;
        this.authService = authService;
    }

    @PostMapping
    public ResponseEntity<CheckoutResponse> create(
            @RequestBody CheckoutRequest request, Authentication authentication) {
        CustomerUser customer = authService.getUserByEmail(authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(orderService.createOrder(request, customer));
    }

    @GetMapping("/my")
    public java.util.List<OrderHistoryResponse> getMyOrders(Authentication authentication) {
        CustomerUser customer = authService.getUserByEmail(authentication.getName());
        return orderService.getCustomerOrders(customer);
    }

    @PostMapping("/verify-payment")
    public CheckoutResponse verifyPayment(
            @RequestBody PaymentVerificationRequest request, Authentication authentication) {
        CustomerUser customer = authService.getUserByEmail(authentication.getName());
        return orderService.verifyPayment(request, customer);
    }

    @GetMapping("/{orderNumber}")
    public CheckoutResponse getOrder(
            @PathVariable String orderNumber, Authentication authentication) {
        CustomerUser customer = authService.getUserByEmail(authentication.getName());
        return orderService.getOrder(orderNumber, customer);
    }
}
