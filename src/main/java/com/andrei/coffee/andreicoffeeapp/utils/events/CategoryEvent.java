package com.andrei.coffee.andreicoffeeapp.utils.events;

import com.andrei.coffee.andreicoffeeapp.domain.Category;

/**
 * an event that contains the action type and the updated category data
 */
public class CategoryEvent implements Event {
    private final ChangeEventType type;
    private final Category data;

    public CategoryEvent(ChangeEventType type, Category data) {
        this.type = type;
        this.data = data;
    }

    public ChangeEventType getType() { return type; }
    public Category getData() { return data; }

    @Override
    public String toString() {

        return "[" + type.name() + "] " + data.getName();
    }
}