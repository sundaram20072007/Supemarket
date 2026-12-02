package com.supermarket.model;

/**
 * Represents a persisted item within a completed Bill.
 * Demonstrates Encapsulation and Polymorphism via Billable interface.
 */
public class BillItem implements Billable {
    private String billId;
    private String productId;
    private String productName;
    private int quantity;
    private double unitPrice;
    private double itemTotal;

    public BillItem(String billId, String productId, String productName,
                    int quantity, double unitPrice) {
        this.billId = billId;
        this.productId = productId;
        this.productName = productName;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.itemTotal = calculateTotal();
    }

    public BillItem(String billId, String productId, String productName,
                    int quantity, double unitPrice, double itemTotal) {
        this.billId = billId;
        this.productId = productId;
        this.productName = productName;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.itemTotal = itemTotal;
    }

    public String getBillId() {
        return billId;
    }

    public void setBillId(String billId) {
        this.billId = billId;
    }

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
        this.itemTotal = calculateTotal();
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(double unitPrice) {
        this.unitPrice = unitPrice;
        this.itemTotal = calculateTotal();
    }

    public double getItemTotal() {
        return itemTotal;
    }

    public void setItemTotal(double itemTotal) {
        this.itemTotal = itemTotal;
    }

    @Override
    public double calculateTotal() {
        return Math.round(quantity * unitPrice * 100.0) / 100.0;
    }
}
