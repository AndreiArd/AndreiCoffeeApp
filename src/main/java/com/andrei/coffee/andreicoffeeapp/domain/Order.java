package com.andrei.coffee.andreicoffeeapp.domain;

import com.andrei.coffee.andreicoffeeapp.exception.ValidationException;

import java.time.LocalDateTime;

/**
 * represents a client order
 */
public class Order implements Entity<Integer> {
    private Integer idOrder;
    private Integer idUser;
    private String additionalDetails;
    private int pointsUsed;
    private LocalDateTime orderDate;
    private OrderStatus status;

    /**
     * creates an order and checks if points and status are valid
     */
    public Order(Integer idUser, String additionalDetails, int pointsUsed, OrderStatus status) {
        if (pointsUsed < 0 || status == null) {
            throw new ValidationException("points cannot be negative and status cannot be null");
        }
        this.idUser = idUser;
        this.additionalDetails = additionalDetails;
        this.pointsUsed = pointsUsed;
        this.status = status;
    }

    /**
     * loads an existing order from database
     */
    public Order(Integer idOrder, Integer idUser, String additionalDetails, int pointsUsed, LocalDateTime orderDate, OrderStatus status) {
        if (pointsUsed < 0 || status == null) {
            throw new ValidationException("points cannot be negative and status cannot be null");
        }
        this.idOrder = idOrder;
        this.idUser = idUser;
        this.additionalDetails = additionalDetails;
        this.pointsUsed = pointsUsed;
        this.orderDate = orderDate;
        this.status = status;
    }

    @Override
    public Integer getId() { return idOrder; }
    public Integer getIdUser() { return idUser; }
    public String getAdditionalDetails() { return additionalDetails; }
    public int getPointsUsed() { return pointsUsed; }
    public LocalDateTime getOrderDate() { return orderDate; }
    public OrderStatus getStatus() { return status; }

    @Override
    public void setId(Integer idOrder) { this.idOrder = idOrder; }
    public void setStatus(OrderStatus status) { this.status = status; }
}