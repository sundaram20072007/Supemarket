package com.supermarket.exception;

/**
 * Checked exception thrown when product data is invalid or a duplicate/missing
 * product operation is attempted.
 */
public class InvalidProductException extends Exception {

    public InvalidProductException(String message) {
        super(message);
    }

    public InvalidProductException(String message, Throwable cause) {
        super(message, cause);
    }
}
