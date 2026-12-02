package com.supermarket.model;

/**
 * Represents a line item in the cashier's shopping cart.
 * Demonstrates Encapsulation and Polymorphism via Billable interface.
 */
public class CartItem implements Billable {
    private Product product;
    private int quantity;

    public CartItem(Product product, int quantity) {
        this.product = product;
        this.quantity = quantity;
    }

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public double getUnitPrice() {
        return product.getUnitPrice();
    }

    @Override
    public double calculateTotal() {
        return Math.round(quantity * product.getUnitPrice() * 100.0) / 100.0;
    }
}
