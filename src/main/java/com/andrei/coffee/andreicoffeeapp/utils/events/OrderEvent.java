package com.andrei.coffee.andreicoffeeapp.utils.events;

import com.andrei.coffee.andreicoffeeapp.domain.Order;

/**
 * an event that contains the action type and the updated order data
 */
public class OrderEvent implements Event {
    private final ChangeEventType type;
    private final Order data;

    public OrderEvent(ChangeEventType type, Order data) {
        this.type = type;
        this.data = data;
    }

    public ChangeEventType getType() { return type; }
    public Order getData() { return data; }

    /**
     * formats the event for display in the ui
     *
     * @return the formatted string
     */
    @Override
    public String toString() {
        return "[" + type.name() + "] Order #" + data.getId();
    }
}