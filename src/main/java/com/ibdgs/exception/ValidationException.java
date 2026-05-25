package com.ibdgs.exception;
/**
 * Thrown whenever a Driver or Bus value violates a format rule, business rule,
 * or persistence constraint */
public class ValidationException extends RuntimeException {
    public ValidationException(String message) {
        super(message);
    }
}