package com.supermarket.exception;

/**
 * Checked exception thrown when requested product quantity exceeds available stock
 * or when a product is out of stock.
 */
public class InsufficientStockException extends Exception {

    public InsufficientStockException(String message) {
        super(message);
    }

    public InsufficientStockException(String message, Throwable cause) {
        super(message, cause);
    }
}
