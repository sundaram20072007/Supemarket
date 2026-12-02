package com.supermarket.model;

/**
 * Represents a Supermarket Administrator with full management privileges.
 * Demonstrates Inheritance and Polymorphism (overrides getRole and getDisplayLabel).
 */
public class Admin extends User {
    private String accessLevel;

    public Admin(String username, String fullName) {
        super(username, fullName);
        this.accessLevel = "FULL_ACCESS";
    }

    public String getAccessLevel() {
        return accessLevel;
    }

    public void setAccessLevel(String accessLevel) {
        this.accessLevel = accessLevel;
    }

    @Override
    public String getRole() {
        return "ADMIN";
    }

    @Override
    public String getDisplayLabel() {
        return getFullName() + " (Admin)";
    }
}
