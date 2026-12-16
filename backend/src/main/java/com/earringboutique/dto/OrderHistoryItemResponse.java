package com.earringboutique.dto;

import com.earringboutique.model.OrderItem;

public class OrderHistoryItemResponse {
    private Long productId;
    private String productName;
    private int quantity;
    private long unitPricePaise;

    public OrderHistoryItemResponse(OrderItem item) {
        this.productId = item.getProductId();
        this.productName = item.getProductName();
        this.quantity = item.getQuantity();
        this.unitPricePaise = item.getUnitPricePaise();
    }

    public Long getProductId() {
        return productId;
    }

    public String getProductName() {
        return productName;
    }

    public int getQuantity() {
        return quantity;
    }

    public long getUnitPricePaise() {
        return unitPricePaise;
    }
}
