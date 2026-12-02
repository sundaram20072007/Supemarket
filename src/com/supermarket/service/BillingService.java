package com.supermarket.service;

import com.supermarket.exception.InsufficientStockException;
import com.supermarket.exception.InvalidInputException;
import com.supermarket.exception.InvalidProductException;
import com.supermarket.model.Bill;
import com.supermarket.model.BillItem;
import com.supermarket.model.CartItem;
import com.supermarket.model.Product;
import com.supermarket.util.FileManager;

import javax.swing.SwingWorker;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Handles billing calculations, method overloading examples, checkout processing,
 * bill ID generation, sales history lookup, and background persistence.
 */
public class BillingService {
    public static final double DEFAULT_GST_RATE = 5.0;
    private static final DateTimeFormatter DATE_TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final InventoryService inventoryService;
    private final ProductService productService;
    private final FileManager fileManager;
    private final HashMap<String, Bill> billMap;
    private double gstRate;

    public BillingService(InventoryService inventoryService, ProductService productService, FileManager fileManager) {
        this.inventoryService = inventoryService;
        this.productService = productService;
        this.fileManager = fileManager;
        this.billMap = new LinkedHashMap<>();
        this.gstRate = DEFAULT_GST_RATE;
        reloadSales();
    }

    public synchronized void reloadSales() {
        billMap.clear();
        try {
            Map<String, Bill> loaded = fileManager.loadSales();
            billMap.putAll(loaded);
        } catch (IOException e) {
            System.err.println("Failed to load sales history: " + e.getMessage());
        }
    }

    public double getGstRate() {
        return gstRate;
    }

    public void setGstRate(double gstRate) throws InvalidInputException {
        if (gstRate < 0 || gstRate > 100) {
            throw new InvalidInputException("GST rate must be between 0% and 100%.");
        }
        this.gstRate = Math.round(gstRate * 100.0) / 100.0;
    }

    /**
     * Overloaded calculation method without discount.
     */
    public double calculateTotal(int quantity, double price) {
        return Math.round(quantity * price * 100.0) / 100.0;
    }

    /**
     * Overloaded calculation method with discount.
     */
    public double calculateTotal(int quantity, double price, double discount) {
        double gross = calculateTotal(quantity, price);
        return Math.round(Math.max(0.0, gross - discount) * 100.0) / 100.0;
    }

    public double calculateSubtotal(List<CartItem> cartItems) {
        double subtotal = 0.0;
        for (CartItem item : cartItems) {
            subtotal += calculateTotal(item.getQuantity(), item.getUnitPrice());
        }
        return Math.round(subtotal * 100.0) / 100.0;
    }

    public double calculateTaxableAmount(double subtotal, double discount) {
        return Math.round(Math.max(0.0, subtotal - discount) * 100.0) / 100.0;
    }

    public double calculateGstAmount(double taxableAmount, double rate) {
        return Math.round(taxableAmount * rate) / 100.0;
    }

    public double calculateFinalTotal(double taxableAmount, double gstAmount) {
        return Math.round((taxableAmount + gstAmount) * 100.0) / 100.0;
    }

    public synchronized String generateNextBillId() {
        int maxNum = 1000;
        for (String id : billMap.keySet()) {
            if (id != null && id.toUpperCase().startsWith("BILL")) {
                try {
                    int num = Integer.parseInt(id.substring(4).trim());
                    if (num > maxNum) {
                        maxNum = num;
                    }
                } catch (NumberFormatException ignored) {
                    // Ignore custom format IDs
                }
            }
        }
        return "BILL" + (maxNum + 1);
    }

    /**
     * Synchronized checkout method ensures inventory cannot be oversold by concurrent operations.
     */
    public synchronized Bill processCheckout(List<CartItem> cartItems, String cashierName,
                                             double discount, double appliedGstRate, String paymentMethod)
            throws InvalidInputException, InvalidProductException, InsufficientStockException {
        if (cartItems == null || cartItems.isEmpty()) {
            throw new InvalidInputException("Shopping cart is empty. Add products before checkout.");
        }
        if (cashierName == null || cashierName.trim().isEmpty()) {
            throw new InvalidInputException("Cashier name is required for billing.");
        }
        if (appliedGstRate < 0 || appliedGstRate > 100) {
            throw new InvalidInputException("GST rate must be between 0% and 100%.");
        }
        if (paymentMethod == null || paymentMethod.trim().isEmpty()) {
            throw new InvalidInputException("Please select a payment method.");
        }

        // Step 1: Verify stock for all items before mutating inventory
        for (CartItem item : cartItems) {
            inventoryService.verifyStockAvailability(item.getProduct().getProductId(), item.getQuantity());
        }

        // Step 2: Calculate amounts
        double subtotal = calculateSubtotal(cartItems);
        if (discount < 0) {
            throw new InvalidInputException("Discount cannot be negative.");
        }
        if (discount > subtotal) {
            throw new InvalidInputException("Discount cannot exceed the subtotal (Rs. "
                    + String.format("%.2f", subtotal) + ").");
        }

        double taxableAmount = calculateTaxableAmount(subtotal, discount);
        double gstAmount = calculateGstAmount(taxableAmount, appliedGstRate);
        double finalTotal = calculateFinalTotal(taxableAmount, gstAmount);

        // Step 3: Reduce inventory atomically
        for (CartItem item : cartItems) {
            inventoryService.reduceStock(item.getProduct().getProductId(), item.getQuantity());
        }

        // Step 4: Create and store Bill
        String billId = generateNextBillId();
        String now = LocalDateTime.now().format(DATE_TIME_FORMAT);
        Bill bill = new Bill(billId, cashierName.trim(), now, subtotal, discount,
                appliedGstRate, gstAmount, finalTotal, paymentMethod.trim());

        for (CartItem item : cartItems) {
            Product p = item.getProduct();
            double lineTotal = calculateTotal(item.getQuantity(), p.getUnitPrice());
            bill.addItem(new BillItem(billId, p.getProductId(), p.getName(),
                    item.getQuantity(), p.getUnitPrice(), lineTotal));
        }

        billMap.put(billId, bill);
        return bill;
    }

    /**
     * Executes checkout and persists updated inventory and sales in a SwingWorker background thread.
     */
    public void checkoutAsync(List<CartItem> cartItems, String cashierName,
                              double discount, double appliedGstRate, String paymentMethod,
                              Consumer<Bill> onSuccess, Consumer<Exception> onError) {
        final List<CartItem> cartSnapshot = new ArrayList<>(cartItems);
        SwingWorker<Bill, Void> worker = new SwingWorker<>() {
            private Exception error;

            @Override
            protected Bill doInBackground() {
                try {
                    Bill bill = processCheckout(cartSnapshot, cashierName, discount, appliedGstRate, paymentMethod);
                    saveAllNow();
                    return bill;
                } catch (Exception e) {
                    error = e;
                    return null;
                }
            }

            @Override
            protected void done() {
                if (error != null) {
                    if (onError != null) {
                        onError.accept(error);
                    }
                    return;
                }
                try {
                    Bill completedBill = get();
                    if (onSuccess != null) {
                        onSuccess.accept(completedBill);
                    }
                } catch (Exception e) {
                    if (onError != null) {
                        onError.accept(e);
                    }
                }
            }
        };
        worker.execute();
    }

    public synchronized void saveAllNow() throws IOException {
        fileManager.saveProducts(productService.getAllProducts());
        fileManager.saveSales(new LinkedHashMap<>(billMap));
    }

    public void saveSalesInBackground(Runnable onSuccess, Consumer<Exception> onError) {
        final Map<String, Bill> snapshot = new LinkedHashMap<>(billMap);
        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            private Exception error;

            @Override
            protected Void doInBackground() {
                try {
                    fileManager.saveSales(snapshot);
                } catch (Exception e) {
                    error = e;
                }
                return null;
            }

            @Override
            protected void done() {
                if (error != null) {
                    if (onError != null) {
                        onError.accept(error);
                    }
                } else if (onSuccess != null) {
                    onSuccess.run();
                }
            }
        };
        worker.execute();
    }

    public synchronized List<Bill> getAllBills() {
        return new ArrayList<>(billMap.values());
    }

    public synchronized List<Bill> getBillsByCashier(String cashierName) {
        List<Bill> result = new ArrayList<>();
        if (cashierName == null) {
            return result;
        }
        String target = cashierName.trim().toLowerCase();
        for (Bill bill : billMap.values()) {
            if (bill.getCashierName().toLowerCase().contains(target)) {
                result.add(bill);
            }
        }
        return result;
    }

    public synchronized Bill searchByBillId(String billId) {
        if (billId == null) {
            return null;
        }
        for (Map.Entry<String, Bill> entry : billMap.entrySet()) {
            if (entry.getKey().equalsIgnoreCase(billId.trim())) {
                return entry.getValue();
            }
        }
        return null;
    }

    public synchronized List<Bill> getBillsByDate(String dateQuery) {
        List<Bill> result = new ArrayList<>();
        String q = dateQuery == null ? "" : dateQuery.trim();
        for (Bill bill : billMap.values()) {
            if (q.isEmpty() || bill.getDateOnly().equals(q) || bill.getDateTime().startsWith(q)) {
                result.add(bill);
            }
        }
        return result;
    }

    public synchronized double getTotalSalesAmount() {
        double total = 0.0;
        for (Bill bill : billMap.values()) {
            total += bill.getFinalTotal();
        }
        return Math.round(total * 100.0) / 100.0;
    }

    public synchronized int getTotalBillCount() {
        return billMap.size();
    }
}
