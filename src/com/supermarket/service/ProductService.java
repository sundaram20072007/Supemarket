package com.supermarket.service;

import com.supermarket.exception.InvalidInputException;
import com.supermarket.exception.InvalidProductException;
import com.supermarket.model.Product;
import com.supermarket.util.FileManager;

import javax.swing.SwingWorker;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

/**
 * Manages product CRUD operations, validation, searching, and category filtering.
 * Uses ArrayList, HashMap, and Set collections along with SwingWorker persistence.
 */
public class ProductService {
    public static final List<String> DEFAULT_CATEGORIES = Arrays.asList(
            "Fruits and Vegetables",
            "Dairy Products",
            "Beverages",
            "Snacks",
            "Groceries",
            "Personal Care",
            "Household Items"
    );

    private final FileManager fileManager;
    private final ArrayList<Product> productList;
    private final HashMap<String, Product> productMap;
    private final Set<String> categories;

    public ProductService(FileManager fileManager) {
        this.fileManager = fileManager;
        this.productList = new ArrayList<>();
        this.productMap = new HashMap<>();
        this.categories = new LinkedHashSet<>(DEFAULT_CATEGORIES);
        reloadProducts();
    }

    public synchronized void reloadProducts() {
        productList.clear();
        productMap.clear();
        try {
            List<Product> loaded = fileManager.loadProducts();
            for (Product product : loaded) {
                productList.add(product);
                productMap.put(product.getProductId().toUpperCase(), product);
                if (product.getCategory() != null && !product.getCategory().trim().isEmpty()) {
                    categories.add(product.getCategory().trim());
                }
            }
        } catch (IOException e) {
            System.err.println("Failed to load products: " + e.getMessage());
        }
    }

    public synchronized List<Product> getAllProducts() {
        return new ArrayList<>(productList);
    }

    public synchronized HashMap<String, Product> getProductMap() {
        return productMap;
    }

    public synchronized Set<String> getCategories() {
        return new LinkedHashSet<>(categories);
    }

    public synchronized Product getProductById(String productId) {
        if (productId == null) {
            return null;
        }
        return productMap.get(productId.trim().toUpperCase());
    }

    public synchronized void addProduct(String productId, String name, String category, String brand,
                                        double price, int quantity, String unit, String expiryDate)
            throws InvalidProductException, InvalidInputException {
        validateInputs(productId, name, category, brand, price, quantity, unit, expiryDate);
        String key = productId.trim().toUpperCase();
        if (productMap.containsKey(key)) {
            throw new InvalidProductException("A product with ID '" + productId.trim() + "' already exists.");
        }
        Product product = FileManager.instantiateProduct(
                productId.trim().toUpperCase(),
                name.trim(),
                category.trim(),
                brand.trim(),
                price,
                quantity,
                unit.trim(),
                expiryDate.trim()
        );
        productList.add(product);
        productMap.put(key, product);
        categories.add(category.trim());
    }

    public synchronized void updateProduct(String productId, String name, String category, String brand,
                                           double price, int quantity, String unit, String expiryDate)
            throws InvalidProductException, InvalidInputException {
        validateInputs(productId, name, category, brand, price, quantity, unit, expiryDate);
        String key = productId.trim().toUpperCase();
        Product existing = productMap.get(key);
        if (existing == null) {
            throw new InvalidProductException("Product with ID '" + productId + "' was not found.");
        }
        Product updated = FileManager.instantiateProduct(
                existing.getProductId(),
                name.trim(),
                category.trim(),
                brand.trim(),
                price,
                quantity,
                unit.trim(),
                expiryDate.trim()
        );
        int idx = productList.indexOf(existing);
        if (idx >= 0) {
            productList.set(idx, updated);
        }
        productMap.put(key, updated);
        categories.add(category.trim());
    }

    public synchronized void removeProduct(String productId) throws InvalidProductException {
        if (productId == null || productId.trim().isEmpty()) {
            throw new InvalidProductException("Product ID is required to remove a product.");
        }
        String key = productId.trim().toUpperCase();
        Product existing = productMap.remove(key);
        if (existing == null) {
            throw new InvalidProductException("Product with ID '" + productId + "' does not exist.");
        }
        productList.remove(existing);
    }

    /**
     * Searches products by name or ID. Demonstrates Method Overloading.
     */
    public synchronized List<Product> searchProducts(String query) {
        return searchProducts(query, "All");
    }

    /**
     * Searches products by name or ID and filters by category. Demonstrates Method Overloading.
     */
    public synchronized List<Product> searchProducts(String query, String category) {
        String q = query == null ? "" : query.trim().toLowerCase();
        String cat = category == null ? "All" : category.trim();
        List<Product> results = new ArrayList<>();
        for (Product product : productList) {
            boolean matchesCategory = "All".equalsIgnoreCase(cat)
                    || product.getCategory().equalsIgnoreCase(cat);
            boolean matchesQuery = q.isEmpty()
                    || product.getName().toLowerCase().contains(q)
                    || product.getProductId().toLowerCase().contains(q)
                    || product.getBrand().toLowerCase().contains(q);
            if (matchesCategory && matchesQuery) {
                results.add(product);
            }
        }
        return results;
    }

    public synchronized void saveProductsNow() throws IOException {
        fileManager.saveProducts(new ArrayList<>(productList));
    }

    public void saveProductsInBackground(Runnable onSuccess, Consumer<Exception> onError) {
        final List<Product> snapshot = getAllProducts();
        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            private Exception error;

            @Override
            protected Void doInBackground() {
                try {
                    fileManager.saveProducts(snapshot);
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

    private void validateInputs(String productId, String name, String category, String brand,
                                double price, int quantity, String unit, String expiryDate)
            throws InvalidInputException {
        if (productId == null || productId.trim().isEmpty()) {
            throw new InvalidInputException("Product ID cannot be empty.");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new InvalidInputException("Product Name cannot be empty.");
        }
        if (category == null || category.trim().isEmpty()) {
            throw new InvalidInputException("Category cannot be empty.");
        }
        if (brand == null || brand.trim().isEmpty()) {
            throw new InvalidInputException("Brand cannot be empty.");
        }
        if (price <= 0) {
            throw new InvalidInputException("Price must be greater than zero.");
        }
        if (quantity < 0) {
            throw new InvalidInputException("Available Quantity cannot be negative.");
        }
        if (unit == null || unit.trim().isEmpty()) {
            throw new InvalidInputException("Unit cannot be empty.");
        }
        if (expiryDate == null || expiryDate.trim().isEmpty()) {
            throw new InvalidInputException("Expiry Date cannot be empty (use N/A if not applicable).");
        }
    }
}
