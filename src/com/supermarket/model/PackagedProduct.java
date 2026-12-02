package com.supermarket.model;

/**
 * Represents branded packaged products such as dairy, beverages, snacks, personal care,
 * and household items. Demonstrates Inheritance and Polymorphism.
 */
public class PackagedProduct extends Product {
    private String packagingType;

    public PackagedProduct(String productId, String name, String category, String brand,
                           double price, int quantity, String unit, String expiryDate) {
        this(productId, name, category, brand, price, quantity, unit, expiryDate, "Sealed Pack");
    }

    public PackagedProduct(String productId, String name, String category, String brand,
                           double price, int quantity, String unit, String expiryDate,
                           String packagingType) {
        super(productId, name, category, brand, price, quantity, unit, expiryDate);
        this.packagingType = packagingType;
    }

    public String getPackagingType() {
        return packagingType;
    }

    public void setPackagingType(String packagingType) {
        this.packagingType = packagingType;
    }

    @Override
    public double getUnitPrice() {
        return Math.round(getPrice() * 100.0) / 100.0;
    }

    @Override
    public String getProductType() {
        return "Packaged (" + packagingType + ")";
    }
}
