package com.supermarket.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a completed customer bill with itemized details, discount, GST, and payment method.
 * Demonstrates Encapsulation, Collections, and Polymorphism via Billable.
 */
public class Bill implements Billable {
    private String billId;
    private String cashierName;
    private String dateTime;
    private double subtotal;
    private double discount;
    private double gstRate;
    private double gstAmount;
    private double finalTotal;
    private String paymentMethod;
    private List<BillItem> items;

    public Bill(String billId, String cashierName, String dateTime,
                double subtotal, double discount, double gstRate,
                double gstAmount, double finalTotal, String paymentMethod) {
        this.billId = billId;
        this.cashierName = cashierName;
        this.dateTime = dateTime;
        this.subtotal = subtotal;
        this.discount = discount;
        this.gstRate = gstRate;
        this.gstAmount = gstAmount;
        this.finalTotal = finalTotal;
        this.paymentMethod = paymentMethod;
        this.items = new ArrayList<>();
    }

    public String getBillId() {
        return billId;
    }

    public void setBillId(String billId) {
        this.billId = billId;
    }

    public String getCashierName() {
        return cashierName;
    }

    public void setCashierName(String cashierName) {
        this.cashierName = cashierName;
    }

    public String getDateTime() {
        return dateTime;
    }

    public void setDateTime(String dateTime) {
        this.dateTime = dateTime;
    }

    public String getDateOnly() {
        if (dateTime != null && dateTime.length() >= 10) {
            return dateTime.substring(0, 10);
        }
        return dateTime == null ? "" : dateTime;
    }

    public double getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(double subtotal) {
        this.subtotal = subtotal;
    }

    public double getDiscount() {
        return discount;
    }

    public void setDiscount(double discount) {
        this.discount = discount;
    }

    public double getGstRate() {
        return gstRate;
    }

    public void setGstRate(double gstRate) {
        this.gstRate = gstRate;
    }

    public double getGstAmount() {
        return gstAmount;
    }

    public void setGstAmount(double gstAmount) {
        this.gstAmount = gstAmount;
    }

    public double getFinalTotal() {
        return finalTotal;
    }

    public void setFinalTotal(double finalTotal) {
        this.finalTotal = finalTotal;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public List<BillItem> getItems() {
        return items;
    }

    public void setItems(List<BillItem> items) {
        this.items = items == null ? new ArrayList<>() : items;
    }

    public void addItem(BillItem item) {
        this.items.add(item);
    }

    @Override
    public double calculateTotal() {
        double sum = 0.0;
        for (BillItem item : items) {
            sum += item.calculateTotal();
        }
        double taxable = Math.max(0.0, sum - discount);
        double gst = Math.round(taxable * gstRate) / 100.0;
        return Math.round((taxable + gst) * 100.0) / 100.0;
    }
}
