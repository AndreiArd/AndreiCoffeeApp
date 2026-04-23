package com.andrei.coffee.andreicoffeeapp.utils.observer;

import com.andrei.coffee.andreicoffeeapp.utils.events.Event;

import java.util.HashSet;
import java.util.Set;

/**
 * a class that manages the list of listeners using a set to avoid duplicates
 * services will extend this class to easily send notifications
 */
public abstract class ConcreteObservable<E extends Event> implements Observable<E> {

    private final Set<Observer<E>> observers = new HashSet<>();

    @Override
    public void addObserver(Observer<E> observer) {
        observers.add(observer);
    }

    @Override
    public void removeObserver(Observer<E> observer) {
        observers.remove(observer);
    }

    @Override
    public void notifyObservers(E event) {
        observers.forEach(observer -> observer.update(event));
    }
}