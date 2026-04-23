package com.andrei.coffee.andreicoffeeapp.domain.dto;

import java.math.BigDecimal;

public class OrderProductDTO {
    private String productName;
    private int quantity;
    private BigDecimal purchasePrice;

    public OrderProductDTO(String productName, int quantity, BigDecimal purchasePrice) {
        this.productName = productName;
        this.quantity = quantity;
        this.purchasePrice = purchasePrice;
    }

    public String getProductName() { return productName; }
    public int getQuantity() { return quantity; }
    public BigDecimal getPurchasePrice() { return purchasePrice; }
}