package com.supermarket.model;

/**
 * Abstract base class representing a supermarket product.
 * Demonstrates Abstraction and Encapsulation.
 */
public abstract class Product {
    public static final int LOW_STOCK_THRESHOLD = 5;

    private String productId;
    private String name;
    private String category;
    private String brand;
    private double price;
    private int quantity;
    private String unit;
    private String expiryDate;

    public Product(String productId, String name, String category, String brand,
                   double price, int quantity, String unit, String expiryDate) {
        this.productId = productId;
        this.name = name;
        this.category = category;
        this.brand = brand;
        this.price = price;
        this.quantity = quantity;
        this.unit = unit;
        this.expiryDate = expiryDate;
    }

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public String getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(String expiryDate) {
        this.expiryDate = expiryDate;
    }

    public boolean isLowStock() {
        return quantity > 0 && quantity <= LOW_STOCK_THRESHOLD;
    }

    public boolean isOutOfStock() {
        return quantity <= 0;
    }

    public String getStockStatus() {
        if (isOutOfStock()) {
            return "Out of Stock";
        }
        if (isLowStock()) {
            return "Low Stock";
        }
        return "In Stock";
    }

    /**
     * Returns the effective selling price per unit for billing.
     *
     * @return effective unit price
     */
    public abstract double getUnitPrice();

    /**
     * Returns the classification type of the product (e.g., Grocery or Packaged).
     *
     * @return product type label
     */
    public abstract String getProductType();

    @Override
    public String toString() {
        return productId + " - " + name + " (" + brand + ")";
    }
}
