package com.andrei.coffee.andreicoffeeapp.utils.events;

import com.andrei.coffee.andreicoffeeapp.domain.Review;

/**
 * an event that contains the action type and the new review data
 */
public class ReviewEvent implements Event {
    private final ChangeEventType type;
    private final Review data;

    public ReviewEvent(ChangeEventType type, Review data) {
        this.type = type;
        this.data = data;
    }

    public ChangeEventType getType() { return type; }
    public Review getData() { return data; }

    /**
     * formats the event for display in the ui
     *
     * @return the formatted string
     */
    @Override
    public String toString() {
        return "[" + type.name() + "] Review #" + data.getId();
    }
}