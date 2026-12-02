package com.supermarket.ui;

import com.supermarket.model.CartItem;
import com.supermarket.model.User;
import com.supermarket.service.BillingService;
import com.supermarket.service.InventoryService;
import com.supermarket.service.ProductService;
import com.supermarket.util.FileManager;

import java.io.IOException;
import java.util.ArrayList;

/**
 * Shared application context holding service instances, active user session,
 * and active shopping cart across Swing frames.
 */
public class AppContext {
    private final FileManager fileManager;
    private final ProductService productService;
    private final InventoryService inventoryService;
    private final BillingService billingService;
    private final ArrayList<CartItem> shoppingCart;
    private User currentUser;

    public AppContext() {
        this.fileManager = new FileManager();
        this.productService = new ProductService(fileManager);
        this.inventoryService = new InventoryService(productService, fileManager);
        this.billingService = new BillingService(inventoryService, productService, fileManager);
        this.shoppingCart = new ArrayList<>();
    }

    public FileManager getFileManager() {
        return fileManager;
    }

    public ProductService getProductService() {
        return productService;
    }

    public InventoryService getInventoryService() {
        return inventoryService;
    }

    public BillingService getBillingService() {
        return billingService;
    }

    public ArrayList<CartItem> getShoppingCart() {
        return shoppingCart;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public void setCurrentUser(User currentUser) {
        this.currentUser = currentUser;
    }

    public void clearCart() {
        shoppingCart.clear();
    }

    public void saveAllOnExit() {
        try {
            billingService.saveAllNow();
        } catch (IOException e) {
            System.err.println("Error saving data on exit: " + e.getMessage());
        }
    }
}
