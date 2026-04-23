package com.andrei.coffee.andreicoffeeapp.utils.events;

import com.andrei.coffee.andreicoffeeapp.domain.Gameplay;

/**
 * an event that triggers when a new highscore is achieved
 */
public class GameplayEvent implements Event {
    private final ChangeEventType type;
    private final Gameplay data;

    public GameplayEvent(ChangeEventType type, Gameplay data) {
        this.type = type;
        this.data = data;
    }

    public ChangeEventType getType() { return type; }
    public Gameplay getData() { return data; }

    /**
     * formats the event for display in the ui
     *
     * @return the formatted string
     */
    @Override
    public String toString() {
        return "[" + type.name() + "] Gameplay #" + data.getId();
    }
}