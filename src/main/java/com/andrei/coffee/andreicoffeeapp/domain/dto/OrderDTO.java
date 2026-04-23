package com.andrei.coffee.andreicoffeeapp.domain.dto;

import com.andrei.coffee.andreicoffeeapp.domain.OrderStatus;
import java.time.LocalDateTime;

public class OrderDTO {
    private int id;
    private String username;
    private LocalDateTime orderDate;
    private OrderStatus status;
    private int pointsUsed;
    private String additionalDetails;

    public OrderDTO(int id, String username, LocalDateTime orderDate, OrderStatus status, int pointsUsed, String additionalDetails) {
        this.id = id;
        this.username = username;
        this.orderDate = orderDate;
        this.status = status;
        this.pointsUsed = pointsUsed;
        this.additionalDetails = additionalDetails;
    }

    public int getId() { return id; }
    public String getUsername() { return username; }
    public LocalDateTime getOrderDate() { return orderDate; }
    public OrderStatus getStatus() { return status; }
    public int getPointsUsed() { return pointsUsed; }
    public String getAdditionalDetails() { return additionalDetails; }
}