package com.andrei.coffee.andreicoffeeapp.utils.observer;

import com.andrei.coffee.andreicoffeeapp.utils.events.Event;

/**
 * an interface for services that can send out notifications to listeners
 */
public interface Observable<E extends Event> {

    /**
     * adds a new listener to the notification list
     */
    void addObserver(Observer<E> observer);

    /**
     * removes a listener from the notification list
     */
    void removeObserver(Observer<E> observer);

    /**
     * sends an event to all the listeners currently in the list
     */
    void notifyObservers(E event);
}