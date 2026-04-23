package com.andrei.coffee.andreicoffeeapp.exception;

/**
 * the base exception for the entire coffee application
 */


public class CoffeeAppException extends RuntimeException {
    public CoffeeAppException(String message) {
        super(message);
    }

    public CoffeeAppException(String message, Throwable cause) {
        super(message, cause);
    }
}