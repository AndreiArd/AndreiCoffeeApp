package com.andrei.coffee.andreicoffeeapp.utils.events;

import com.andrei.coffee.andreicoffeeapp.domain.Product;

/**
 * an event that contains the action type and the updated product data
 */
public class ProductEvent implements Event {
    private final ChangeEventType type;
    private final Product data;

    public ProductEvent(ChangeEventType type, Product data) {
        this.type = type;
        this.data = data;
    }

    public ChangeEventType getType() { return type; }
    public Product getData() { return data; }

    /**
     * formats the event for display in the ui
     *
     * @return the formatted string
     */
    @Override
    public String toString() {
        return "[" + type.name() + "] " + data.getName();
    }
}