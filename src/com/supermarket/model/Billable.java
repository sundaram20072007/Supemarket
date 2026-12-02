package com.supermarket.model;

/**
 * Contract for any entity that participates in billing total calculations.
 * Demonstrates Abstraction via Java interface.
 */
public interface Billable {

    /**
     * Calculates the total monetary amount for this billable entity.
     *
     * @return calculated total amount
     */
    double calculateTotal();
}
