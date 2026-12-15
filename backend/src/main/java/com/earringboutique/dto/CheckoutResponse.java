package com.earringboutique.dto;

import com.earringboutique.model.OrderStatus;
import com.earringboutique.model.PaymentMethod;

public class CheckoutResponse {
    private String orderNumber;
    private String razorpayOrderId;
    private String keyId;
    private long amountPaise;
    private String currency;
    private PaymentMethod paymentMethod;
    private OrderStatus status;

    public CheckoutResponse(String orderNumber, String razorpayOrderId, String keyId, long amountPaise,
                            String currency, PaymentMethod paymentMethod, OrderStatus status) {
        this.orderNumber = orderNumber;
        this.razorpayOrderId = razorpayOrderId;
        this.keyId = keyId;
        this.amountPaise = amountPaise;
        this.currency = currency;
        this.paymentMethod = paymentMethod;
        this.status = status;
    }

    public String getOrderNumber() {
        return orderNumber;
    }

    public String getRazorpayOrderId() {
        return razorpayOrderId;
    }

    public String getKeyId() {
        return keyId;
    }

    public long getAmountPaise() {
        return amountPaise;
    }

    public String getCurrency() {
        return currency;
    }

    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public OrderStatus getStatus() {
        return status;
    }
}
