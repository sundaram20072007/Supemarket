package com.supermarket.service;

import com.supermarket.exception.InsufficientStockException;
import com.supermarket.exception.InvalidInputException;
import com.supermarket.exception.InvalidProductException;
import com.supermarket.model.Product;
import com.supermarket.util.FileManager;

import javax.swing.SwingWorker;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Manages stock queries, restocking, stock verification, and thread-safe stock reduction.
 * Uses synchronized methods and SwingWorker for background persistence.
 */
public class InventoryService {
    private final ProductService productService;
    private final FileManager fileManager;

    public InventoryService(ProductService productService, FileManager fileManager) {
        this.productService = productService;
        this.fileManager = fileManager;
    }

    public synchronized void verifyStockAvailability(String productId, int requestedQty)
            throws InvalidProductException, InsufficientStockException {
        Product product = productService.getProductById(productId);
        if (product == null) {
            throw new InvalidProductException("Product '" + productId + "' was not found in inventory.");
        }
        if (product.isOutOfStock()) {
            throw new InsufficientStockException(
                    product.getName() + " (" + product.getProductId() + ") is currently out of stock.");
        }
        if (requestedQty <= 0) {
            throw new InsufficientStockException("Requested quantity must be at least 1.");
        }
        if (requestedQty > product.getQuantity()) {
            throw new InsufficientStockException(
                    "Insufficient stock for " + product.getName() + ". Available: "
                            + product.getQuantity() + ", Requested: " + requestedQty);
        }
    }

    public synchronized void reduceStock(String productId, int soldQuantity)
            throws InvalidProductException, InsufficientStockException {
        verifyStockAvailability(productId, soldQuantity);
        Product product = productService.getProductById(productId);
        product.setQuantity(product.getQuantity() - soldQuantity);
    }

    public synchronized void restockProduct(String productId, int additionalQuantity)
            throws InvalidInputException, InvalidProductException {
        if (additionalQuantity <= 0) {
            throw new InvalidInputException("Restock quantity must be a positive number.");
        }
        Product product = productService.getProductById(productId);
        if (product == null) {
            throw new InvalidProductException("Product '" + productId + "' not found.");
        }
        product.setQuantity(product.getQuantity() + additionalQuantity);
    }

    public synchronized void updateStockQuantity(String productId, int newQuantity)
            throws InvalidInputException, InvalidProductException {
        if (newQuantity < 0) {
            throw new InvalidInputException("Stock quantity cannot be negative.");
        }
        Product product = productService.getProductById(productId);
        if (product == null) {
            throw new InvalidProductException("Product '" + productId + "' not found.");
        }
        product.setQuantity(newQuantity);
    }

    public List<Product> getLowStockProducts() {
        List<Product> lowStock = new ArrayList<>();
        for (Product product : productService.getAllProducts()) {
            if (product.isLowStock()) {
                lowStock.add(product);
            }
        }
        return lowStock;
    }

    public List<Product> getOutOfStockProducts() {
        List<Product> outOfStock = new ArrayList<>();
        for (Product product : productService.getAllProducts()) {
            if (product.isOutOfStock()) {
                outOfStock.add(product);
            }
        }
        return outOfStock;
    }

    public int getTotalStockUnits() {
        int total = 0;
        for (Product product : productService.getAllProducts()) {
            total += product.getQuantity();
        }
        return total;
    }

    public void saveInventoryInBackground(Runnable onSuccess, Consumer<Exception> onError) {
        final List<Product> snapshot = productService.getAllProducts();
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
}
