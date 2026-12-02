package com.supermarket.ui;

import com.supermarket.exception.InsufficientStockException;
import com.supermarket.exception.InvalidInputException;
import com.supermarket.exception.InvalidProductException;
import com.supermarket.model.CartItem;
import com.supermarket.model.Product;
import com.supermarket.service.ProductService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ItemEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.List;

/**
 * Cashier product browsing and shopping cart window.
 * Prevents duplicate cart entries and enforces stock availability limits.
 */
public class ShoppingCartFrame extends JFrame {
    private final AppContext context;
    private final Runnable onDataChanged;

    private final JTextField searchField;
    private final JComboBox<String> categoryCombo;
    private final DefaultTableModel productTableModel;
    private final JTable productTable;
    private final JTextField addQtyField;

    private final DefaultTableModel cartTableModel;
    private final JTable cartTable;
    private final JTextField updateCartQtyField;
    private final JLabel cartSubtotalLabel;

    public ShoppingCartFrame(AppContext context, Runnable onDataChanged) {
        this.context = context;
        this.onDataChanged = onDataChanged;

        setTitle("Product Browsing & Shopping Cart - Supermarket Management System");
        setSize(1120, 680);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout(0, 10));
        root.setBackground(UITheme.BG_LIGHT_GREY);

        String userLabel = context.getCurrentUser() != null
                ? context.getCurrentUser().getDisplayLabel()
                : "Cashier";
        JPanel header = UITheme.createHeaderPanel(
                "Product Browsing & Shopping Cart",
                "Active Session: " + userLabel + " | Select products and manage cart items");
        JButton backBtn = UITheme.createSecondaryButton("Back to Dashboard");
        JPanel headerRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 6));
        headerRight.setOpaque(false);
        headerRight.add(backBtn);
        header.add(headerRight, BorderLayout.EAST);
        root.add(header, BorderLayout.NORTH);

        // Left: Browse Products
        JPanel browsePanel = new JPanel(new BorderLayout(0, 8));
        browsePanel.setBackground(UITheme.CARD_WHITE);
        browsePanel.setBorder(UITheme.createCardBorder("Available Products"));

        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        filterBar.setOpaque(false);
        filterBar.add(new JLabel("Search:"));
        searchField = new JTextField(12);
        filterBar.add(searchField);
        JButton searchBtn = UITheme.createPrimaryButton("Find");
        filterBar.add(searchBtn);

        filterBar.add(new JLabel("Category:"));
        categoryCombo = new JComboBox<>();
        categoryCombo.addItem("All");
        for (String cat : ProductService.DEFAULT_CATEGORIES) {
            categoryCombo.addItem(cat);
        }
        filterBar.add(categoryCombo);
        browsePanel.add(filterBar, BorderLayout.NORTH);

        productTableModel = new DefaultTableModel(new String[]{
                "ID", "Product Name", "Category", "Price (Rs.)", "Stock", "Unit", "Status"
        }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        productTable = new JTable(productTableModel);
        productTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        UITheme.styleTable(productTable);
        browsePanel.add(new JScrollPane(productTable), BorderLayout.CENTER);

        JPanel addControls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 6));
        addControls.setOpaque(false);
        addControls.add(new JLabel("Quantity:"));
        addQtyField = new JTextField("1", 5);
        addControls.add(addQtyField);
        JButton addToCartBtn = UITheme.createPrimaryButton("Add to Cart");
        addControls.add(addToCartBtn);
        browsePanel.add(addControls, BorderLayout.SOUTH);

        // Right: Shopping Cart
        JPanel cartPanel = new JPanel(new BorderLayout(0, 8));
        cartPanel.setBackground(UITheme.CARD_WHITE);
        cartPanel.setBorder(UITheme.createCardBorder("Current Shopping Cart"));

        cartTableModel = new DefaultTableModel(new String[]{
                "ID", "Product Name", "Unit Price", "Qty", "Item Total (Rs.)"
        }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        cartTable = new JTable(cartTableModel);
        cartTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        UITheme.styleTable(cartTable);
        cartPanel.add(new JScrollPane(cartTable), BorderLayout.CENTER);

        JPanel cartBottom = new JPanel(new BorderLayout(6, 8));
        cartBottom.setOpaque(false);

        JPanel cartActionRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        cartActionRow.setOpaque(false);
        cartActionRow.add(new JLabel("New Qty:"));
        updateCartQtyField = new JTextField(4);
        cartActionRow.add(updateCartQtyField);
        JButton updateQtyBtn = UITheme.createDarkButton("Update Qty");
        JButton removeItemBtn = UITheme.createDangerButton("Remove Item");
        JButton clearCartBtn = UITheme.createSecondaryButton("Clear Cart");
        cartActionRow.add(updateQtyBtn);
        cartActionRow.add(removeItemBtn);
        cartActionRow.add(clearCartBtn);
        cartBottom.add(cartActionRow, BorderLayout.NORTH);

        JPanel checkoutRow = new JPanel(new BorderLayout(8, 0));
        checkoutRow.setOpaque(false);
        checkoutRow.setBorder(BorderFactory.createEmptyBorder(4, 4, 2, 4));
        cartSubtotalLabel = new JLabel("Cart Subtotal: Rs. 0.00");
        cartSubtotalLabel.setFont(UITheme.FONT_SUBTITLE);
        cartSubtotalLabel.setForeground(UITheme.PRIMARY_DARK_GREEN);
        JButton checkoutBtn = UITheme.createPrimaryButton("Proceed to Checkout");
        checkoutRow.add(cartSubtotalLabel, BorderLayout.WEST);
        checkoutRow.add(checkoutBtn, BorderLayout.EAST);
        cartBottom.add(checkoutRow, BorderLayout.SOUTH);

        cartPanel.add(cartBottom, BorderLayout.SOUTH);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, browsePanel, cartPanel);
        splitPane.setDividerLocation(590);
        splitPane.setResizeWeight(0.54);
        splitPane.setBorder(BorderFactory.createEmptyBorder(4, 14, 14, 14));
        root.add(splitPane, BorderLayout.CENTER);

        setContentPane(root);

        refreshProductTable();
        refreshCartTable();

        searchBtn.addActionListener(e -> refreshProductTable());
        searchField.addActionListener(e -> refreshProductTable());
        categoryCombo.addItemListener(e -> {
            if (e.getStateChange() == ItemEvent.SELECTED) {
                refreshProductTable();
            }
        });

        cartTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = cartTable.getSelectedRow();
                if (row >= 0) {
                    updateCartQtyField.setText(String.valueOf(cartTableModel.getValueAt(row, 3)));
                }
            }
        });

        addToCartBtn.addActionListener(e -> handleAddToCart());
        updateQtyBtn.addActionListener(e -> handleUpdateCartQuantity());
        removeItemBtn.addActionListener(e -> handleRemoveFromCart());
        clearCartBtn.addActionListener(e -> {
            context.clearCart();
            refreshCartTable();
            if (onDataChanged != null) {
                onDataChanged.run();
            }
        });

        checkoutBtn.addActionListener(e -> openBillingFrame());

        backBtn.addActionListener(e -> {
            if (onDataChanged != null) {
                onDataChanged.run();
            }
            dispose();
        });

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                if (onDataChanged != null) {
                    onDataChanged.run();
                }
            }
        });
    }

    public final void refreshProductTable() {
        String query = searchField.getText().trim();
        String category = String.valueOf(categoryCombo.getSelectedItem());
        List<Product> products = context.getProductService().searchProducts(query, category);
        productTableModel.setRowCount(0);
        for (Product p : products) {
            productTableModel.addRow(new Object[]{
                    p.getProductId(),
                    p.getName(),
                    p.getCategory(),
                    String.format("%.2f", p.getUnitPrice()),
                    p.getQuantity(),
                    p.getUnit(),
                    p.getStockStatus()
            });
        }
    }

    public final void refreshCartTable() {
        cartTableModel.setRowCount(0);
        ArrayList<CartItem> cart = context.getShoppingCart();
        for (CartItem item : cart) {
            double lineTotal = context.getBillingService().calculateTotal(item.getQuantity(), item.getUnitPrice());
            cartTableModel.addRow(new Object[]{
                    item.getProduct().getProductId(),
                    item.getProduct().getName(),
                    String.format("%.2f", item.getUnitPrice()),
                    item.getQuantity(),
                    String.format("%.2f", lineTotal)
            });
        }
        double subtotal = context.getBillingService().calculateSubtotal(cart);
        cartSubtotalLabel.setText("Cart Subtotal: " + UITheme.formatCurrency(subtotal));
    }

    private void handleAddToCart() {
        int row = productTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a product from the catalog.",
                    "No Product Selected", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String productId = String.valueOf(productTableModel.getValueAt(row, 0));
        try {
            int qtyToAdd = Integer.parseInt(addQtyField.getText().trim());
            if (qtyToAdd <= 0) {
                throw new InvalidInputException("Quantity must be at least 1.");
            }
            Product product = context.getProductService().getProductById(productId);
            if (product == null) {
                throw new InvalidProductException("Selected product was not found.");
            }

            CartItem existingItem = findCartItem(productId);
            int totalRequested = qtyToAdd + (existingItem != null ? existingItem.getQuantity() : 0);
            context.getInventoryService().verifyStockAvailability(productId, totalRequested);

            if (existingItem != null) {
                existingItem.setQuantity(totalRequested);
            } else {
                context.getShoppingCart().add(new CartItem(product, qtyToAdd));
            }
            refreshCartTable();
            if (onDataChanged != null) {
                onDataChanged.run();
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter a valid whole number for quantity.",
                    "Invalid Quantity", JOptionPane.ERROR_MESSAGE);
        } catch (InvalidInputException | InvalidProductException | InsufficientStockException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Cart Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleUpdateCartQuantity() {
        int row = cartTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select an item in the cart to update.",
                    "No Cart Item Selected", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String productId = String.valueOf(cartTableModel.getValueAt(row, 0));
        try {
            int newQty = Integer.parseInt(updateCartQtyField.getText().trim());
            if (newQty <= 0) {
                throw new InvalidInputException("Quantity must be greater than 0. Use Remove Item to delete.");
            }
            context.getInventoryService().verifyStockAvailability(productId, newQty);
            CartItem item = findCartItem(productId);
            if (item != null) {
                item.setQuantity(newQty);
            }
            refreshCartTable();
            if (onDataChanged != null) {
                onDataChanged.run();
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter a valid whole number for quantity.",
                    "Invalid Quantity", JOptionPane.ERROR_MESSAGE);
        } catch (InvalidInputException | InvalidProductException | InsufficientStockException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Stock Validation Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleRemoveFromCart() {
        int row = cartTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a cart item to remove.",
                    "Remove Item", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String productId = String.valueOf(cartTableModel.getValueAt(row, 0));
        CartItem target = findCartItem(productId);
        if (target != null) {
            context.getShoppingCart().remove(target);
        }
        updateCartQtyField.setText("");
        refreshCartTable();
        if (onDataChanged != null) {
            onDataChanged.run();
        }
    }

    private CartItem findCartItem(String productId) {
        for (CartItem item : context.getShoppingCart()) {
            if (item.getProduct().getProductId().equalsIgnoreCase(productId)) {
                return item;
            }
        }
        return null;
    }

    private void openBillingFrame() {
        if (context.getShoppingCart().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Your shopping cart is empty. Add products before checkout.",
                    "Empty Cart", JOptionPane.WARNING_MESSAGE);
            return;
        }
        BillingFrame billingFrame = new BillingFrame(context, () -> {
            refreshProductTable();
            refreshCartTable();
            if (onDataChanged != null) {
                onDataChanged.run();
            }
        });
        billingFrame.setVisible(true);
    }
}
