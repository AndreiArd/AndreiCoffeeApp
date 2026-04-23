package com.andrei.coffee.andreicoffeeapp.domain;

import java.time.LocalDateTime;

// represents a log entry in the database
public class ActivityLog implements Entity<Integer> {
    private Integer id;
    private String eventType;
    private String message;
    private Integer entityId;
    private LocalDateTime createdAt;

    // constructor for creating a new log before saving
    public ActivityLog(String eventType, String message, Integer entityId) {
        this.eventType = eventType;
        this.message = message;
        this.entityId = entityId;
    }

    // constructor for loading an existing log from the database
    public ActivityLog(Integer id, String eventType, String message, Integer entityId, LocalDateTime createdAt) {
        this.id = id;
        this.eventType = eventType;
        this.message = message;
        this.entityId = entityId;
        this.createdAt = createdAt;
    }

    @Override
    public Integer getId() { return id; }
    public String getEventType() { return eventType; }
    public String getMessage() { return message; }
    public Integer getEntityId() { return entityId; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    @Override
    public void setId(Integer id) { this.id = id; }
}