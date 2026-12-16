package com.earringboutique.dto;

import com.earringboutique.model.CustomerOrder;
import com.earringboutique.model.OrderStatus;
import com.earringboutique.model.PaymentMethod;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

public class OrderHistoryResponse {
    private String orderNumber;
    private PaymentMethod paymentMethod;
    private OrderStatus status;
    private long amountPaise;
    private String currency;
    private Instant createdAt;
    private String deliveryAddress;
    private List<OrderHistoryItemResponse> items;

    public OrderHistoryResponse(CustomerOrder order) {
        this.orderNumber = order.getOrderNumber();
        this.paymentMethod = order.getPaymentMethod();
        this.status = order.getStatus();
        this.amountPaise = order.getAmountPaise();
        this.currency = order.getCurrency();
        this.createdAt = order.getCreatedAt();
        if (order.getShippingAddress() != null) {
            this.deliveryAddress = order.getShippingAddress().getAddressLineOne()
                    + ", " + order.getShippingAddress().getCity()
                    + ", " + order.getShippingAddress().getState()
                    + " " + order.getShippingAddress().getPincode();
        } else {
            this.deliveryAddress = order.getAddress() == null ? null
                    : order.getAddress() + ", " + order.getCity() + ", "
                    + order.getState() + " " + order.getPincode();
        }
        this.items = order.getItems().stream()
                .map(OrderHistoryItemResponse::new)
                .collect(Collectors.toList());
    }

    public String getOrderNumber() {
        return orderNumber;
    }

    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public long getAmountPaise() {
        return amountPaise;
    }

    public String getCurrency() {
        return currency;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public String getDeliveryAddress() {
        return deliveryAddress;
    }

    public List<OrderHistoryItemResponse> getItems() {
        return items;
    }
}
