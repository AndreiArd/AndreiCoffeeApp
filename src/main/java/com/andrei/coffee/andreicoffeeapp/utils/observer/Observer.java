package com.andrei.coffee.andreicoffeeapp.utils.observer;

import com.andrei.coffee.andreicoffeeapp.utils.events.Event;

/**
 * an interface implemented by any screen or class that wants to listen for updates
 */
public interface Observer<E extends Event> {

    /**
     * method that gets called automatically when a new event is received
     *
     * @param event the event data sent by the service
     */
    void update(E event);
}