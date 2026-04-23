package com.andrei.coffee.andreicoffeeapp.exception;

/**
 * exception used when a database record is not found
 */
public class ResourceNotFoundException extends CoffeeAppException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}