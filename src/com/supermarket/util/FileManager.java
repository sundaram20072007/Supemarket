package com.supermarket.util;

import com.supermarket.model.Bill;
import com.supermarket.model.BillItem;
import com.supermarket.model.GroceryProduct;
import com.supermarket.model.PackagedProduct;
import com.supermarket.model.Product;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Handles all CSV/text file persistence for products, completed bills, and itemized bill details.
 * Demonstrates Java I/O, try/catch/finally resource handling, and thread-safe file writes.
 */
public class FileManager {
    private static final String DATA_DIR_NAME = "data";
    private static final String PRODUCTS_FILE = "products.txt";
    private static final String SALES_FILE = "sales.txt";
    private static final String SALES_DETAILS_FILE = "sales_details.txt";

    private final File dataDir;
    private final File productsFile;
    private final File salesFile;
    private final File salesDetailsFile;

    public FileManager() {
        this.dataDir = resolveDataDirectory();
        this.productsFile = new File(dataDir, PRODUCTS_FILE);
        this.salesFile = new File(dataDir, SALES_FILE);
        this.salesDetailsFile = new File(dataDir, SALES_DETAILS_FILE);
        ensureDataFilesExist();
    }

    private File resolveDataDirectory() {
        File localData = new File(DATA_DIR_NAME);
        if (localData.exists() && localData.isDirectory()) {
            return localData;
        }
        try {
            File codeSource = new File(FileManager.class.getProtectionDomain()
                    .getCodeSource().getLocation().toURI());
            File baseDir = codeSource.isFile() ? codeSource.getParentFile() : codeSource;
            if (baseDir != null) {
                File siblingData = new File(baseDir, DATA_DIR_NAME);
                if (siblingData.exists() && siblingData.isDirectory()) {
                    return siblingData;
                }
            }
        } catch (URISyntaxException | SecurityException ignored) {
            // Fall back to working directory
        }
        return localData;
    }

    public final void ensureDataFilesExist() {
        if (!dataDir.exists()) {
            dataDir.mkdirs();
        }
        try {
            if (!productsFile.exists()) {
                productsFile.createNewFile();
            }
            if (!salesFile.exists()) {
                salesFile.createNewFile();
            }
            if (!salesDetailsFile.exists()) {
                salesDetailsFile.createNewFile();
            }
            if (productsFile.length() == 0) {
                saveProducts(createDefaultSeedProducts());
            }
        } catch (IOException e) {
            System.err.println("Error initializing data files: " + e.getMessage());
        }
    }

    public File getDataDir() {
        return dataDir;
    }

    public static Product instantiateProduct(String id, String name, String category, String brand,
                                             double price, int quantity, String unit, String expiryDate) {
        if ("Fruits and Vegetables".equalsIgnoreCase(category)
                || "Groceries".equalsIgnoreCase(category)) {
            return new GroceryProduct(id, name, category, brand, price, quantity, unit, expiryDate);
        }
        return new PackagedProduct(id, name, category, brand, price, quantity, unit, expiryDate);
    }

    public synchronized List<Product> loadProducts() throws IOException {
        ensureDataFilesExist();
        List<Product> products = new ArrayList<>();
        BufferedReader reader = null;
        try {
            reader = new BufferedReader(new InputStreamReader(
                    new FileInputStream(productsFile), StandardCharsets.UTF_8));
            String line;
            while ((line = reader.readLine()) != null) {
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                    continue;
                }
                List<String> fields = parseCsvLine(trimmed);
                if (fields.size() >= 8) {
                    try {
                        String id = fields.get(0).trim();
                        String name = fields.get(1).trim();
                        String category = fields.get(2).trim();
                        String brand = fields.get(3).trim();
                        double price = Double.parseDouble(fields.get(4).trim());
                        int quantity = Integer.parseInt(fields.get(5).trim());
                        String unit = fields.get(6).trim();
                        String expiryDate = fields.get(7).trim();
                        products.add(instantiateProduct(id, name, category, brand, price, quantity, unit, expiryDate));
                    } catch (NumberFormatException ignored) {
                        // Skip malformed numeric line cleanly
                    }
                }
            }
        } finally {
            if (reader != null) {
                try {
                    reader.close();
                } catch (IOException ignored) {
                    // Ignored on close
                }
            }
        }
        return products;
    }

    public synchronized void saveProducts(List<Product> products) throws IOException {
        if (!dataDir.exists()) {
            dataDir.mkdirs();
        }
        BufferedWriter writer = null;
        try {
            writer = new BufferedWriter(new OutputStreamWriter(
                    new FileOutputStream(productsFile, false), StandardCharsets.UTF_8));
            for (Product product : products) {
                String line = String.join(",",
                        escapeCsv(product.getProductId()),
                        escapeCsv(product.getName()),
                        escapeCsv(product.getCategory()),
                        escapeCsv(product.getBrand()),
                        String.format(java.util.Locale.US, "%.2f", product.getPrice()),
                        String.valueOf(product.getQuantity()),
                        escapeCsv(product.getUnit()),
                        escapeCsv(product.getExpiryDate()));
                writer.write(line);
                writer.newLine();
            }
            writer.flush();
        } finally {
            if (writer != null) {
                try {
                    writer.close();
                } catch (IOException ignored) {
                    // Ignored on close
                }
            }
        }
    }

    public synchronized Map<String, Bill> loadSales() throws IOException {
        ensureDataFilesExist();
        Map<String, Bill> billMap = new LinkedHashMap<>();
        BufferedReader salesReader = null;
        BufferedReader detailsReader = null;
        try {
            salesReader = new BufferedReader(new InputStreamReader(
                    new FileInputStream(salesFile), StandardCharsets.UTF_8));
            String line;
            while ((line = salesReader.readLine()) != null) {
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                    continue;
                }
                List<String> fields = parseCsvLine(trimmed);
                if (fields.size() >= 8) {
                    try {
                        String billId = fields.get(0).trim();
                        String cashierName = fields.get(1).trim();
                        String dateTime = fields.get(2).trim();
                        double subtotal = Double.parseDouble(fields.get(3).trim());
                        double discount = Double.parseDouble(fields.get(4).trim());
                        double gstAmount = Double.parseDouble(fields.get(5).trim());
                        double finalTotal = Double.parseDouble(fields.get(6).trim());
                        String paymentMethod = fields.get(7).trim();
                        double gstRate = 5.0;
                        if (fields.size() >= 9) {
                            gstRate = Double.parseDouble(fields.get(8).trim());
                        } else {
                            double taxable = subtotal - discount;
                            if (taxable > 0 && gstAmount >= 0) {
                                gstRate = Math.round((gstAmount * 100.0 / taxable) * 100.0) / 100.0;
                            }
                        }
                        Bill bill = new Bill(billId, cashierName, dateTime,
                                subtotal, discount, gstRate, gstAmount, finalTotal, paymentMethod);
                        billMap.put(billId, bill);
                    } catch (NumberFormatException ignored) {
                        // Skip malformed sales record
                    }
                }
            }

            detailsReader = new BufferedReader(new InputStreamReader(
                    new FileInputStream(salesDetailsFile), StandardCharsets.UTF_8));
            while ((line = detailsReader.readLine()) != null) {
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                    continue;
                }
                List<String> fields = parseCsvLine(trimmed);
                if (fields.size() >= 6) {
                    try {
                        String billId = fields.get(0).trim();
                        String productId = fields.get(1).trim();
                        String productName = fields.get(2).trim();
                        int qty = Integer.parseInt(fields.get(3).trim());
                        double unitPrice = Double.parseDouble(fields.get(4).trim());
                        double itemTotal = Double.parseDouble(fields.get(5).trim());
                        Bill parentBill = billMap.get(billId);
                        if (parentBill != null) {
                            parentBill.addItem(new BillItem(billId, productId, productName, qty, unitPrice, itemTotal));
                        }
                    } catch (NumberFormatException ignored) {
                        // Skip malformed bill item record
                    }
                }
            }
        } finally {
            if (salesReader != null) {
                try {
                    salesReader.close();
                } catch (IOException ignored) {
                    // Ignored
                }
            }
            if (detailsReader != null) {
                try {
                    detailsReader.close();
                } catch (IOException ignored) {
                    // Ignored
                }
            }
        }
        return billMap;
    }

    public synchronized void saveSales(Map<String, Bill> billMap) throws IOException {
        if (!dataDir.exists()) {
            dataDir.mkdirs();
        }
        BufferedWriter salesWriter = null;
        BufferedWriter detailsWriter = null;
        try {
            salesWriter = new BufferedWriter(new OutputStreamWriter(
                    new FileOutputStream(salesFile, false), StandardCharsets.UTF_8));
            detailsWriter = new BufferedWriter(new OutputStreamWriter(
                    new FileOutputStream(salesDetailsFile, false), StandardCharsets.UTF_8));

            for (Bill bill : billMap.values()) {
                String saleLine = String.join(",",
                        escapeCsv(bill.getBillId()),
                        escapeCsv(bill.getCashierName()),
                        escapeCsv(bill.getDateTime()),
                        String.format(java.util.Locale.US, "%.2f", bill.getSubtotal()),
                        String.format(java.util.Locale.US, "%.2f", bill.getDiscount()),
                        String.format(java.util.Locale.US, "%.2f", bill.getGstAmount()),
                        String.format(java.util.Locale.US, "%.2f", bill.getFinalTotal()),
                        escapeCsv(bill.getPaymentMethod()),
                        String.format(java.util.Locale.US, "%.2f", bill.getGstRate()));
                salesWriter.write(saleLine);
                salesWriter.newLine();

                for (BillItem item : bill.getItems()) {
                    String detailLine = String.join(",",
                            escapeCsv(item.getBillId()),
                            escapeCsv(item.getProductId()),
                            escapeCsv(item.getProductName()),
                            String.valueOf(item.getQuantity()),
                            String.format(java.util.Locale.US, "%.2f", item.getUnitPrice()),
                            String.format(java.util.Locale.US, "%.2f", item.getItemTotal()));
                    detailsWriter.write(detailLine);
                    detailsWriter.newLine();
                }
            }
            salesWriter.flush();
            detailsWriter.flush();
        } finally {
            if (salesWriter != null) {
                try {
                    salesWriter.close();
                } catch (IOException ignored) {
                    // Ignored
                }
            }
            if (detailsWriter != null) {
                try {
                    detailsWriter.close();
                } catch (IOException ignored) {
                    // Ignored
                }
            }
        }
    }

    public static String escapeCsv(String value) {
        if (value == null) {
            return "";
        }
        String sanitized = value.replace("\r", " ").replace("\n", " ");
        if (sanitized.contains(",") || sanitized.contains("\"")) {
            return "\"" + sanitized.replace("\"", "\"\"") + "\"";
        }
        return sanitized;
    }

    public static List<String> parseCsvLine(String line) {
        List<String> result = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (ch == '"') {
                if (inQuotes && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    current.append('"');
                    i++;
                } else {
                    inQuotes = !inQuotes;
                }
            } else if (ch == ',' && !inQuotes) {
                result.add(current.toString());
                current.setLength(0);
            } else {
                current.append(ch);
            }
        }
        result.add(current.toString());
        return result;
    }

    private List<Product> createDefaultSeedProducts() {
        List<Product> list = new ArrayList<>();
        list.add(instantiateProduct("P101", "Amul Taaza Milk", "Dairy Products", "Amul", 30.00, 50, "Litre", "2027-01-15"));
        list.add(instantiateProduct("P102", "Amul Pasteurised Butter", "Dairy Products", "Amul", 58.00, 28, "Packet", "2027-04-20"));
        list.add(instantiateProduct("P103", "Nestle A+ Curd", "Dairy Products", "Nestle", 42.00, 4, "Cup", "2026-12-20"));
        list.add(instantiateProduct("P104", "Shimla Red Apples", "Fruits and Vegetables", "FreshFarm", 160.00, 35, "Kg", "2026-12-18"));
        list.add(instantiateProduct("P105", "Fresh Tomatoes", "Fruits and Vegetables", "LocalFarm", 40.00, 45, "Kg", "2026-12-10"));
        list.add(instantiateProduct("P106", "Robusta Bananas", "Fruits and Vegetables", "FreshFarm", 55.00, 30, "Dozen", "2026-12-12"));
        list.add(instantiateProduct("P107", "Tropicana Orange Juice", "Beverages", "Tropicana", 110.00, 24, "Litre", "2027-06-30"));
        list.add(instantiateProduct("P108", "Tata Tea Gold", "Beverages", "Tata", 145.00, 18, "Packet", "2027-09-15"));
        list.add(instantiateProduct("P109", "Bru Instant Coffee", "Beverages", "Bru", 180.00, 3, "Jar", "2027-11-01"));
        list.add(instantiateProduct("P110", "Lays Classic Salted", "Snacks", "Lays", 20.00, 60, "Packet", "2027-05-10"));
        list.add(instantiateProduct("P111", "Britannia Good Day", "Snacks", "Britannia", 35.00, 40, "Packet", "2027-07-12"));
        list.add(instantiateProduct("P112", "Cadbury Dairy Milk", "Snacks", "Cadbury", 45.00, 50, "Bar", "2027-08-25"));
        list.add(instantiateProduct("P113", "India Gate Basmati Rice", "Groceries", "India Gate", 125.00, 40, "Kg", "2028-02-01"));
        list.add(instantiateProduct("P114", "Tata Sampann Toor Dal", "Groceries", "Tata Sampann", 155.00, 25, "Kg", "2027-10-15"));
        list.add(instantiateProduct("P115", "Fortune Sunflower Oil", "Groceries", "Fortune", 148.00, 22, "Litre", "2027-12-20"));
        list.add(instantiateProduct("P116", "Aashirvaad Whole Wheat Atta", "Groceries", "Aashirvaad", 265.00, 0, "Packet", "2027-05-30"));
        list.add(instantiateProduct("P117", "Dove Cream Beauty Bar", "Personal Care", "Dove", 65.00, 32, "Piece", "2028-03-15"));
        list.add(instantiateProduct("P118", "Colgate Strong Teeth", "Personal Care", "Colgate", 95.00, 28, "Tube", "2028-01-10"));
        list.add(instantiateProduct("P119", "Surf Excel Quick Wash", "Household Items", "Surf Excel", 135.00, 20, "Packet", "2028-06-30"));
        list.add(instantiateProduct("P120", "Vim Dishwash Gel", "Household Items", "Vim", 105.00, 26, "Bottle", "2028-04-18"));
        return list;
    }
}
