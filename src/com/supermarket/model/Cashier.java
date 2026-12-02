package com.supermarket.model;

/**
 * Represents a Supermarket Cashier with access to browsing, cart, billing, and sales history.
 * Demonstrates Inheritance and Polymorphism (overrides getRole and getDisplayLabel).
 */
public class Cashier extends User {
    private String employeeId;

    public Cashier(String employeeId, String fullName) {
        super(employeeId, fullName);
        this.employeeId = employeeId;
    }

    public String getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(String employeeId) {
        this.employeeId = employeeId;
        setUsername(employeeId);
    }

    @Override
    public String getRole() {
        return "CASHIER";
    }

    @Override
    public String getDisplayLabel() {
        return getFullName() + " [" + employeeId + "]";
    }
}
