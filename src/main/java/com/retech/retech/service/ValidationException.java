package com.retech.retech.service;

/**
 * Thrown when user input or a business rule is violated. The message is shown to the user.
 */
public class ValidationException extends Exception {

    public ValidationException(String message) {
        super(message);
    }
}
