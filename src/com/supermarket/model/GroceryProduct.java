package com.supermarket.model;

/**
 * Represents loose or fresh grocery items such as fruits, vegetables, and staples.
 * Demonstrates Inheritance and Polymorphism.
 */
public class GroceryProduct extends Product {
    private boolean perishable;

    public GroceryProduct(String productId, String name, String category, String brand,
                          double price, int quantity, String unit, String expiryDate) {
        this(productId, name, category, brand, price, quantity, unit, expiryDate,
                "Fruits and Vegetables".equalsIgnoreCase(category));
    }

    public GroceryProduct(String productId, String name, String category, String brand,
                          double price, int quantity, String unit, String expiryDate,
                          boolean perishable) {
        super(productId, name, category, brand, price, quantity, unit, expiryDate);
        this.perishable = perishable;
    }

    public boolean isPerishable() {
        return perishable;
    }

    public void setPerishable(boolean perishable) {
        this.perishable = perishable;
    }

    @Override
    public double getUnitPrice() {
        return Math.round(getPrice() * 100.0) / 100.0;
    }

    @Override
    public String getProductType() {
        return perishable ? "Grocery (Fresh)" : "Grocery (Staple)";
    }
}
