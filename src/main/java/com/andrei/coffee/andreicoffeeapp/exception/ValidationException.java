package com.andrei.coffee.andreicoffeeapp.exception;

/**
 * exception used when validation fails
 */

public class ValidationException extends CoffeeAppException {
    public ValidationException(String message) {
        super(message);
    }
}