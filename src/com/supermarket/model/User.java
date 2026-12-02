package com.supermarket.model;

/**
 * Abstract base class representing a system user (Admin or Cashier).
 * Demonstrates Abstraction and Encapsulation.
 */
public abstract class User {
    private String username;
    private String fullName;

    public User(String username, String fullName) {
        this.username = username;
        this.fullName = fullName;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    /**
     * Returns the role name of this user.
     *
     * @return role identifier string
     */
    public abstract String getRole();

    /**
     * Returns a formatted display label for UI headers and logs.
     *
     * @return formatted user label
     */
    public abstract String getDisplayLabel();
}
