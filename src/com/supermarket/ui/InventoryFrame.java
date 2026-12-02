package com.supermarket.ui;

import com.supermarket.exception.InvalidInputException;
import com.supermarket.exception.InvalidProductException;
import com.supermarket.model.Product;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.event.ItemEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.List;

/**
 * Admin inventory screen for viewing current stock, filtering low/out-of-stock items,
 * and restocking or adjusting inventory quantities.
 */
public class InventoryFrame extends JFrame {
    private final AppContext context;
    private final Runnable onDataChanged;

    private final JComboBox<String> stockFilterCombo;
    private final JTextField searchField;
    private final DefaultTableModel tableModel;
    private final JTable inventoryTable;

    private final JTextField selectedIdField;
    private final JTextField selectedNameField;
    private final JTextField currentQtyField;
    private final JTextField restockQtyField;
    private final JTextField exactQtyField;
    private final JLabel statusLabel;

    public InventoryFrame(AppContext context, String initialFilter, Runnable onDataChanged) {
        this.context = context;
        this.onDataChanged = onDataChanged;

        setTitle("Inventory Management - Supermarket Management System");
        setSize(980, 620);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout(0, 10));
        root.setBackground(UITheme.BG_LIGHT_GREY);

        JPanel header = UITheme.createHeaderPanel(
                "Inventory & Stock Management",
                "Monitor stock levels, low-stock alerts (<= " + Product.LOW_STOCK_THRESHOLD
                        + " units), and restock items");
        JButton backBtn = UITheme.createSecondaryButton("Back to Dashboard");
        JPanel headerRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 6));
        headerRight.setOpaque(false);
        headerRight.add(backBtn);
        header.add(headerRight, BorderLayout.EAST);
        root.add(header, BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout(12, 12));
        content.setBackground(UITheme.BG_LIGHT_GREY);
        content.setBorder(BorderFactory.createEmptyBorder(4, 16, 12, 16));

        // Top Filter Bar
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        filterPanel.setBackground(UITheme.CARD_WHITE);
        filterPanel.setBorder(UITheme.createCardBorder("Filter Stock"));

        filterPanel.add(new JLabel("Stock View:"));
        stockFilterCombo = new JComboBox<>(new String[]{
                "All Products",
                "Low Stock (<= 5)",
                "Out of Stock (0)",
                "In Stock (> 5)"
        });
        if (initialFilter != null) {
            stockFilterCombo.setSelectedItem(initialFilter);
        }
        filterPanel.add(stockFilterCombo);

        filterPanel.add(new JLabel("Search (Name / ID):"));
        searchField = new JTextField(16);
        filterPanel.add(searchField);
        JButton searchBtn = UITheme.createPrimaryButton("Apply");
        JButton refreshBtn = UITheme.createSecondaryButton("Refresh");
        filterPanel.add(searchBtn);
        filterPanel.add(refreshBtn);

        content.add(filterPanel, BorderLayout.NORTH);

        // Center Table
        tableModel = new DefaultTableModel(new String[]{
                "Product ID", "Product Name", "Category", "Price (Rs.)", "Stock Qty", "Unit", "Stock Status"
        }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        inventoryTable = new JTable(tableModel);
        inventoryTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        UITheme.styleTable(inventoryTable);
        inventoryTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    String status = String.valueOf(table.getValueAt(row, 6));
                    if ("Out of Stock".equals(status)) {
                        c.setBackground(UITheme.DANGER_BG);
                        c.setForeground(UITheme.DANGER_RED);
                    } else if ("Low Stock".equals(status)) {
                        c.setBackground(UITheme.WARNING_BG);
                        c.setForeground(UITheme.WARNING_AMBER);
                    } else {
                        c.setBackground(Color.WHITE);
                        c.setForeground(UITheme.TEXT_DARK);
                    }
                }
                return c;
            }
        });

        JScrollPane tableScroll = new JScrollPane(inventoryTable);
        tableScroll.setBorder(UITheme.createCardBorder("Current Inventory"));
        content.add(tableScroll, BorderLayout.CENTER);

        // Bottom Stock Adjustment Panel
        JPanel bottomPanel = new JPanel(new BorderLayout(8, 8));
        bottomPanel.setBackground(UITheme.CARD_WHITE);
        bottomPanel.setBorder(UITheme.createCardBorder("Restock / Update Stock Quantity"));

        JPanel controlsRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        controlsRow.setOpaque(false);

        selectedIdField = new JTextField(7);
        selectedIdField.setEditable(false);
        selectedNameField = new JTextField(16);
        selectedNameField.setEditable(false);
        currentQtyField = new JTextField(5);
        currentQtyField.setEditable(false);
        restockQtyField = new JTextField("10", 5);
        exactQtyField = new JTextField(5);

        JButton restockBtn = UITheme.createPrimaryButton("Restock (+Qty)");
        JButton setExactBtn = UITheme.createDarkButton("Set Exact Qty");

        controlsRow.add(new JLabel("ID:"));
        controlsRow.add(selectedIdField);
        controlsRow.add(new JLabel("Name:"));
        controlsRow.add(selectedNameField);
        controlsRow.add(new JLabel("Current:"));
        controlsRow.add(currentQtyField);
        controlsRow.add(new JLabel("Add Units:"));
        controlsRow.add(restockQtyField);
        controlsRow.add(restockBtn);
        controlsRow.add(new JLabel("Set Qty:"));
        controlsRow.add(exactQtyField);
        controlsRow.add(setExactBtn);

        bottomPanel.add(controlsRow, BorderLayout.CENTER);

        statusLabel = new JLabel("Select a product row to restock or adjust quantity.");
        statusLabel.setFont(UITheme.FONT_SMALL);
        statusLabel.setForeground(UITheme.TEXT_MUTED);
        bottomPanel.add(statusLabel, BorderLayout.SOUTH);

        content.add(bottomPanel, BorderLayout.SOUTH);
        root.add(content, BorderLayout.CENTER);
        setContentPane(root);

        refreshTable();

        stockFilterCombo.addItemListener(e -> {
            if (e.getStateChange() == ItemEvent.SELECTED) {
                refreshTable();
            }
        });
        searchBtn.addActionListener(e -> refreshTable());
        searchField.addActionListener(e -> refreshTable());
        refreshBtn.addActionListener(e -> refreshTable());

        inventoryTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = inventoryTable.getSelectedRow();
                if (row >= 0) {
                    selectedIdField.setText(String.valueOf(tableModel.getValueAt(row, 0)));
                    selectedNameField.setText(String.valueOf(tableModel.getValueAt(row, 1)));
                    currentQtyField.setText(String.valueOf(tableModel.getValueAt(row, 4)));
                    exactQtyField.setText(String.valueOf(tableModel.getValueAt(row, 4)));
                }
            }
        });

        restockBtn.addActionListener(e -> handleRestock());
        setExactBtn.addActionListener(e -> handleSetExactQuantity());
        backBtn.addActionListener(e -> {
            if (onDataChanged != null) {
                onDataChanged.run();
            }
            dispose();
        });

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                context.saveAllOnExit();
                if (onDataChanged != null) {
                    onDataChanged.run();
                }
            }
        });
    }

    private void refreshTable() {
        String filter = String.valueOf(stockFilterCombo.getSelectedItem());
        String query = searchField.getText().trim().toLowerCase();
        List<Product> all = context.getProductService().getAllProducts();
        List<Product> filtered = new ArrayList<>();

        for (Product p : all) {
            boolean matchesQuery = query.isEmpty()
                    || p.getName().toLowerCase().contains(query)
                    || p.getProductId().toLowerCase().contains(query);
            if (!matchesQuery) {
                continue;
            }
            if ("Low Stock (<= 5)".equals(filter) && !p.isLowStock()) {
                continue;
            } else if ("Out of Stock (0)".equals(filter) && !p.isOutOfStock()) {
                continue;
            } else if ("In Stock (> 5)".equals(filter) && (p.isLowStock() || p.isOutOfStock())) {
                continue;
            }
            filtered.add(p);
        }

        tableModel.setRowCount(0);
        for (Product p : filtered) {
            tableModel.addRow(new Object[]{
                    p.getProductId(),
                    p.getName(),
                    p.getCategory(),
                    String.format("%.2f", p.getPrice()),
                    p.getQuantity(),
                    p.getUnit(),
                    p.getStockStatus()
            });
        }
        statusLabel.setText("Displayed " + filtered.size() + " inventory record(s).");
    }

    private void handleRestock() {
        String id = selectedIdField.getText().trim();
        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select a product from the table first.",
                    "Restock", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            int addQty = Integer.parseInt(restockQtyField.getText().trim());
            context.getInventoryService().restockProduct(id, addQty);
            saveInBackgroundAndRefresh("Restocked " + id + " by +" + addQty + " units.");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Enter a valid whole number for restock quantity.",
                    "Invalid Input", JOptionPane.ERROR_MESSAGE);
        } catch (InvalidInputException | InvalidProductException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Inventory Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleSetExactQuantity() {
        String id = selectedIdField.getText().trim();
        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select a product from the table first.",
                    "Update Stock", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            int newQty = Integer.parseInt(exactQtyField.getText().trim());
            context.getInventoryService().updateStockQuantity(id, newQty);
            saveInBackgroundAndRefresh("Updated stock for " + id + " to " + newQty + " units.");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Enter a valid whole number for stock quantity.",
                    "Invalid Input", JOptionPane.ERROR_MESSAGE);
        } catch (InvalidInputException | InvalidProductException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Inventory Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void saveInBackgroundAndRefresh(String message) {
        refreshTable();
        Product updated = context.getProductService().getProductById(selectedIdField.getText().trim());
        if (updated != null) {
            currentQtyField.setText(String.valueOf(updated.getQuantity()));
            exactQtyField.setText(String.valueOf(updated.getQuantity()));
        }
        if (onDataChanged != null) {
            onDataChanged.run();
        }
        statusLabel.setText("Saving inventory in background...");
        context.getInventoryService().saveInventoryInBackground(
                () -> statusLabel.setText(message + " Saved to data/products.txt."),
                err -> JOptionPane.showMessageDialog(this,
                        "Failed to save inventory: " + err.getMessage(),
                        "File Error", JOptionPane.ERROR_MESSAGE)
        );
    }
}
