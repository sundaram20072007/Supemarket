package com.supermarket.ui;

import com.supermarket.exception.InvalidInputException;
import com.supermarket.exception.InvalidProductException;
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
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;

/**
 * Admin interface for adding, updating, removing, searching, and filtering products.
 * Demonstrates JTable, ListSelectionListener, ItemListener, ActionListener, and SwingWorker.
 */
public class ProductManagementFrame extends JFrame {
    private final AppContext context;
    private final Runnable onDataChanged;

    private final JTextField idField;
    private final JTextField nameField;
    private final JComboBox<String> categoryCombo;
    private final JTextField brandField;
    private final JTextField priceField;
    private final JTextField quantityField;
    private final JComboBox<String> unitCombo;
    private final JTextField expiryField;

    private final JTextField searchField;
    private final JComboBox<String> filterCategoryCombo;
    private final DefaultTableModel tableModel;
    private final JTable productTable;
    private final JLabel statusLabel;

    public ProductManagementFrame(AppContext context, Runnable onDataChanged) {
        this.context = context;
        this.onDataChanged = onDataChanged;

        setTitle("Product Management - Supermarket Management System");
        setSize(1080, 680);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout(0, 10));
        root.setBackground(UITheme.BG_LIGHT_GREY);

        JPanel header = UITheme.createHeaderPanel(
                "Product Management",
                "Add, update, remove, search, and categorize supermarket products");
        JButton closeBtn = UITheme.createSecondaryButton("Back to Dashboard");
        JPanel headerRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 6));
        headerRight.setOpaque(false);
        headerRight.add(closeBtn);
        header.add(headerRight, BorderLayout.EAST);
        root.add(header, BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout(12, 12));
        content.setBackground(UITheme.BG_LIGHT_GREY);
        content.setBorder(BorderFactory.createEmptyBorder(4, 16, 12, 16));

        // Left: Product Form
        JPanel formCard = new JPanel(new BorderLayout(0, 10));
        formCard.setBackground(UITheme.CARD_WHITE);
        formCard.setBorder(UITheme.createCardBorder("Product Details"));
        UITheme.setFixedSize(formCard, 340, 480);

        JPanel fieldsPanel = new JPanel(new GridLayout(8, 2, 8, 10));
        fieldsPanel.setOpaque(false);

        idField = new JTextField();
        nameField = new JTextField();
        categoryCombo = new JComboBox<>(ProductService.DEFAULT_CATEGORIES.toArray(new String[0]));
        brandField = new JTextField();
        priceField = new JTextField();
        quantityField = new JTextField();
        unitCombo = new JComboBox<>(new String[]{
                "Kg", "Litre", "Packet", "Piece", "Cup", "Jar", "Bottle", "Bar", "Tube", "Dozen"
        });
        unitCombo.setEditable(true);
        expiryField = new JTextField("2027-12-31");

        fieldsPanel.add(new JLabel("Product ID:"));
        fieldsPanel.add(idField);
        fieldsPanel.add(new JLabel("Product Name:"));
        fieldsPanel.add(nameField);
        fieldsPanel.add(new JLabel("Category:"));
        fieldsPanel.add(categoryCombo);
        fieldsPanel.add(new JLabel("Brand:"));
        fieldsPanel.add(brandField);
        fieldsPanel.add(new JLabel("Price (Rs.):"));
        fieldsPanel.add(priceField);
        fieldsPanel.add(new JLabel("Quantity:"));
        fieldsPanel.add(quantityField);
        fieldsPanel.add(new JLabel("Unit:"));
        fieldsPanel.add(unitCombo);
        fieldsPanel.add(new JLabel("Expiry (YYYY-MM-DD):"));
        fieldsPanel.add(expiryField);

        formCard.add(fieldsPanel, BorderLayout.CENTER);

        JPanel formButtons = new JPanel(new GridLayout(2, 2, 8, 8));
        formButtons.setOpaque(false);
        JButton addBtn = UITheme.createPrimaryButton("Add Product");
        JButton updateBtn = UITheme.createDarkButton("Update Product");
        JButton removeBtn = UITheme.createDangerButton("Remove Product");
        JButton clearBtn = UITheme.createSecondaryButton("Clear Form");
        formButtons.add(addBtn);
        formButtons.add(updateBtn);
        formButtons.add(removeBtn);
        formButtons.add(clearBtn);
        formCard.add(formButtons, BorderLayout.SOUTH);

        content.add(formCard, BorderLayout.WEST);

        // Right: Search/Filter + Product Table
        JPanel tableCard = new JPanel(new BorderLayout(0, 10));
        tableCard.setBackground(UITheme.CARD_WHITE);
        tableCard.setBorder(UITheme.createCardBorder("Product Catalog"));

        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        searchBar.setOpaque(false);
        searchBar.add(new JLabel("Search (Name / ID):"));
        searchField = new JTextField(16);
        searchBar.add(searchField);
        JButton searchBtn = UITheme.createPrimaryButton("Search");
        searchBar.add(searchBtn);

        searchBar.add(new JLabel("Category:"));
        filterCategoryCombo = new JComboBox<>();
        filterCategoryCombo.addItem("All");
        for (String cat : ProductService.DEFAULT_CATEGORIES) {
            filterCategoryCombo.addItem(cat);
        }
        searchBar.add(filterCategoryCombo);
        JButton resetFilterBtn = UITheme.createSecondaryButton("Show All");
        searchBar.add(resetFilterBtn);

        tableCard.add(searchBar, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(new String[]{
                "ID", "Product Name", "Category", "Type", "Brand", "Price (Rs.)", "Qty", "Unit", "Expiry"
        }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        productTable = new JTable(tableModel);
        productTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        UITheme.styleTable(productTable);

        tableCard.add(new JScrollPane(productTable), BorderLayout.CENTER);

        statusLabel = new JLabel("Ready.");
        statusLabel.setFont(UITheme.FONT_SMALL);
        statusLabel.setForeground(UITheme.TEXT_MUTED);
        tableCard.add(statusLabel, BorderLayout.SOUTH);

        content.add(tableCard, BorderLayout.CENTER);
        root.add(content, BorderLayout.CENTER);
        setContentPane(root);

        loadTable(context.getProductService().getAllProducts());

        // Event Listeners
        addBtn.addActionListener(e -> handleAddProduct());
        updateBtn.addActionListener(e -> handleUpdateProduct());
        removeBtn.addActionListener(e -> handleRemoveProduct());
        clearBtn.addActionListener(e -> clearForm());
        searchBtn.addActionListener(e -> applyFilters());
        searchField.addActionListener(e -> applyFilters());

        resetFilterBtn.addActionListener(e -> {
            searchField.setText("");
            filterCategoryCombo.setSelectedIndex(0);
            loadTable(context.getProductService().getAllProducts());
        });

        filterCategoryCombo.addItemListener(new ItemListener() {
            @Override
            public void itemStateChanged(ItemEvent e) {
                if (e.getStateChange() == ItemEvent.SELECTED) {
                    applyFilters();
                }
            }
        });

        productTable.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting()) {
                    populateFormFromSelection();
                }
            }
        });

        closeBtn.addActionListener(e -> closeAndNotify());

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

    private void loadTable(List<Product> products) {
        tableModel.setRowCount(0);
        for (Product p : products) {
            tableModel.addRow(new Object[]{
                    p.getProductId(),
                    p.getName(),
                    p.getCategory(),
                    p.getProductType(),
                    p.getBrand(),
                    String.format("%.2f", p.getPrice()),
                    p.getQuantity(),
                    p.getUnit(),
                    p.getExpiryDate()
            });
        }
        statusLabel.setText("Showing " + products.size() + " product(s).");
    }

    private void applyFilters() {
        String query = searchField.getText().trim();
        String category = String.valueOf(filterCategoryCombo.getSelectedItem());
        List<Product> filtered = context.getProductService().searchProducts(query, category);
        loadTable(filtered);
    }

    private void populateFormFromSelection() {
        int row = productTable.getSelectedRow();
        if (row < 0) {
            return;
        }
        String productId = String.valueOf(tableModel.getValueAt(row, 0));
        Product p = context.getProductService().getProductById(productId);
        if (p != null) {
            idField.setText(p.getProductId());
            nameField.setText(p.getName());
            categoryCombo.setSelectedItem(p.getCategory());
            brandField.setText(p.getBrand());
            priceField.setText(String.format("%.2f", p.getPrice()));
            quantityField.setText(String.valueOf(p.getQuantity()));
            unitCombo.setSelectedItem(p.getUnit());
            expiryField.setText(p.getExpiryDate());
        }
    }

    private void handleAddProduct() {
        try {
            double price = parsePrice(priceField.getText().trim());
            int qty = parseQuantity(quantityField.getText().trim());
            String unit = String.valueOf(unitCombo.getSelectedItem()).trim();

            context.getProductService().addProduct(
                    idField.getText().trim(),
                    nameField.getText().trim(),
                    String.valueOf(categoryCombo.getSelectedItem()),
                    brandField.getText().trim(),
                    price,
                    qty,
                    unit,
                    expiryField.getText().trim()
            );
            persistAndRefresh("Product added successfully.");
            clearForm();
        } catch (InvalidInputException | InvalidProductException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleUpdateProduct() {
        try {
            double price = parsePrice(priceField.getText().trim());
            int qty = parseQuantity(quantityField.getText().trim());
            String unit = String.valueOf(unitCombo.getSelectedItem()).trim();

            context.getProductService().updateProduct(
                    idField.getText().trim(),
                    nameField.getText().trim(),
                    String.valueOf(categoryCombo.getSelectedItem()),
                    brandField.getText().trim(),
                    price,
                    qty,
                    unit,
                    expiryField.getText().trim()
            );
            persistAndRefresh("Product updated successfully.");
        } catch (InvalidInputException | InvalidProductException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Update Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleRemoveProduct() {
        String id = idField.getText().trim();
        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Select a product or enter a Product ID to remove.",
                    "Remove Product", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to remove product '" + id + "'?",
                "Confirm Removal",
                JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            context.getProductService().removeProduct(id);
            persistAndRefresh("Product removed successfully.");
            clearForm();
        } catch (InvalidProductException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Remove Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void persistAndRefresh(String successMsg) {
        statusLabel.setText("Saving changes in background...");
        applyFilters();
        if (onDataChanged != null) {
            onDataChanged.run();
        }
        context.getProductService().saveProductsInBackground(
                () -> statusLabel.setText(successMsg + " Saved to data/products.txt."),
                err -> JOptionPane.showMessageDialog(this,
                        "Failed to save products: " + err.getMessage(),
                        "File Error",
                        JOptionPane.ERROR_MESSAGE)
        );
    }

    private double parsePrice(String text) throws InvalidInputException {
        try {
            return Double.parseDouble(text);
        } catch (NumberFormatException e) {
            throw new InvalidInputException("Please enter a valid numeric price.");
        }
    }

    private int parseQuantity(String text) throws InvalidInputException {
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            throw new InvalidInputException("Please enter a valid whole number for quantity.");
        }
    }

    private void clearForm() {
        idField.setText("");
        nameField.setText("");
        brandField.setText("");
        priceField.setText("");
        quantityField.setText("");
        expiryField.setText("2027-12-31");
        productTable.clearSelection();
    }

    private void closeAndNotify() {
        if (onDataChanged != null) {
            onDataChanged.run();
        }
        dispose();
    }
}
