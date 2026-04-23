package com.andrei.coffee.andreicoffeeapp.domain;

import com.andrei.coffee.andreicoffeeapp.exception.ValidationException;

import java.math.BigDecimal;

/**
 * links an order with a product and saves the price and quantity
 */
public class OrderProduct implements Entity<Integer> {
    private Integer id;
    private Integer idOrder;
    private Integer idProduct;
    private int quantity;
    private BigDecimal purchasePrice;

    /**
     * creates a link without id and checks if quantity and price are valid
     */
    public OrderProduct(Integer idOrder, Integer idProduct, int quantity, BigDecimal purchasePrice) {
        if (quantity <= 0 || purchasePrice.compareTo(BigDecimal.ZERO) < 0) {
            throw new ValidationException("quantity must be positive and price cannot be negative");
        }
        this.idOrder = idOrder;
        this.idProduct = idProduct;
        this.quantity = quantity;
        this.purchasePrice = purchasePrice;
    }

    /**
     * loads the order-product link from database
     */
    public OrderProduct(Integer id, Integer idOrder, Integer idProduct, int quantity, BigDecimal purchasePrice) {
        if (quantity <= 0 || purchasePrice.compareTo(BigDecimal.ZERO) < 0) {
            throw new ValidationException("quantity must be positive and price cannot be negative");
        }
        this.id = id;
        this.idOrder = idOrder;
        this.idProduct = idProduct;
        this.quantity = quantity;
        this.purchasePrice = purchasePrice;
    }

    @Override
    public Integer getId() { return id; }
    public Integer getIdOrder() { return idOrder; }
    public Integer getIdProduct() { return idProduct; }
    public int getQuantity() { return quantity; }
    public BigDecimal getPurchasePrice() { return purchasePrice; }

    @Override
    public void setId(Integer id) { this.id = id; }
}