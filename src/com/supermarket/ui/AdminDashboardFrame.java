package com.supermarket.ui;

import com.supermarket.model.Product;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;

/**
 * Main management dashboard for Administrators displaying KPI summary cards,
 * low-stock/out-of-stock alerts, and module navigation buttons.
 */
public class AdminDashboardFrame extends JFrame {
    private final AppContext context;

    private JLabel totalProductsVal;
    private JLabel totalStockVal;
    private JLabel lowStockVal;
    private JLabel outOfStockVal;
    private JLabel totalSalesVal;
    private JLabel totalBillsVal;
    private DefaultTableModel alertTableModel;

    public AdminDashboardFrame(AppContext context) {
        this.context = context;
        setTitle("Supermarket Management System - Admin Dashboard");
        setSize(980, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout(0, 12));
        root.setBackground(UITheme.BG_LIGHT_GREY);

        String userLabel = context.getCurrentUser() != null
                ? context.getCurrentUser().getDisplayLabel()
                : "Admin";
        JPanel header = UITheme.createHeaderPanel(
                "Admin Dashboard",
                "Logged in as: " + userLabel + " | Configurable GST: "
                        + context.getBillingService().getGstRate() + "%");

        JPanel headerRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 6));
        headerRight.setOpaque(false);
        JButton refreshBtn = UITheme.createSecondaryButton("Refresh");
        JButton logoutBtn = UITheme.createDangerButton("Logout");
        headerRight.add(refreshBtn);
        headerRight.add(logoutBtn);
        header.add(headerRight, BorderLayout.EAST);
        root.add(header, BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(14, 14));
        body.setBackground(UITheme.BG_LIGHT_GREY);
        body.setBorder(BorderFactory.createEmptyBorder(6, 18, 16, 18));

        // Summary KPI Grid
        JPanel summaryGrid = new JPanel(new GridLayout(2, 3, 14, 14));
        summaryGrid.setOpaque(false);

        totalProductsVal = new JLabel("0");
        totalStockVal = new JLabel("0");
        lowStockVal = new JLabel("0");
        outOfStockVal = new JLabel("0");
        totalSalesVal = new JLabel("Rs. 0.00");
        totalBillsVal = new JLabel("0");

        summaryGrid.add(createStatCard("Total Products", totalProductsVal, UITheme.PRIMARY_DARK_GREEN));
        summaryGrid.add(createStatCard("Total Stock Units", totalStockVal, UITheme.PRIMARY_GREEN));
        summaryGrid.add(createStatCard("Low Stock Products (<= 5)", lowStockVal, UITheme.WARNING_AMBER));
        summaryGrid.add(createStatCard("Out-of-Stock Products", outOfStockVal, UITheme.DANGER_RED));
        summaryGrid.add(createStatCard("Total Sales Revenue", totalSalesVal, UITheme.PRIMARY_DARK_GREEN));
        summaryGrid.add(createStatCard("Total Completed Bills", totalBillsVal, UITheme.PRIMARY_GREEN));

        body.add(summaryGrid, BorderLayout.NORTH);

        // Center: Navigation + Low Stock Alert Table
        JPanel centerPanel = new JPanel(new BorderLayout(14, 14));
        centerPanel.setOpaque(false);

        JPanel navPanel = new JPanel(new GridLayout(2, 3, 12, 12));
        navPanel.setBackground(UITheme.CARD_WHITE);
        navPanel.setBorder(UITheme.createCardBorder("Management Modules"));

        JButton productMgmtBtn = UITheme.createPrimaryButton("Product Management");
        JButton inventoryMgmtBtn = UITheme.createPrimaryButton("Inventory Management");
        JButton lowStockBtn = UITheme.createStyledButton("Low Stock Products", UITheme.WARNING_AMBER, Color.WHITE);
        JButton salesHistoryBtn = UITheme.createDarkButton("Sales History");
        JButton viewAllProductsBtn = UITheme.createSecondaryButton("View All Products");
        JButton navLogoutBtn = UITheme.createDangerButton("Logout");

        navPanel.add(productMgmtBtn);
        navPanel.add(inventoryMgmtBtn);
        navPanel.add(lowStockBtn);
        navPanel.add(salesHistoryBtn);
        navPanel.add(viewAllProductsBtn);
        navPanel.add(navLogoutBtn);

        centerPanel.add(navPanel, BorderLayout.NORTH);

        JPanel alertPanel = new JPanel(new BorderLayout(6, 6));
        alertPanel.setBackground(UITheme.CARD_WHITE);
        alertPanel.setBorder(UITheme.createCardBorder("Low Stock & Out-of-Stock Alerts (Threshold <= "
                + Product.LOW_STOCK_THRESHOLD + " units)"));

        alertTableModel = new DefaultTableModel(
                new String[]{"Product ID", "Product Name", "Category", "Stock Qty", "Unit", "Alert Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable alertTable = new JTable(alertTableModel);
        UITheme.styleTable(alertTable);
        alertPanel.add(new JScrollPane(alertTable), BorderLayout.CENTER);
        centerPanel.add(alertPanel, BorderLayout.CENTER);

        body.add(centerPanel, BorderLayout.CENTER);
        root.add(body, BorderLayout.CENTER);
        setContentPane(root);

        refreshSummary();

        refreshBtn.addActionListener(e -> refreshSummary());

        productMgmtBtn.addActionListener(e -> openProductManagement());
        viewAllProductsBtn.addActionListener(e -> openProductManagement());

        inventoryMgmtBtn.addActionListener(e -> openInventoryFrame("All Products"));
        lowStockBtn.addActionListener(e -> openInventoryFrame("Low Stock (<= 5)"));

        salesHistoryBtn.addActionListener(e -> {
            SalesHistoryFrame frame = new SalesHistoryFrame(context, this::refreshSummary);
            frame.setVisible(true);
        });

        logoutBtn.addActionListener(e -> performLogout());
        navLogoutBtn.addActionListener(e -> performLogout());

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                context.saveAllOnExit();
                dispose();
                System.exit(0);
            }
        });
    }

    private JPanel createStatCard(String title, JLabel valueLabel, Color accentColor) {
        JPanel card = new JPanel(new BorderLayout(4, 6));
        card.setBackground(UITheme.CARD_WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 4, 0, 0, accentColor),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(UITheme.BORDER_GREY, 1),
                        BorderFactory.createEmptyBorder(12, 14, 12, 14))));

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(UITheme.FONT_SMALL);
        titleLbl.setForeground(UITheme.TEXT_MUTED);

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        valueLabel.setForeground(accentColor);

        card.add(titleLbl, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    private void openProductManagement() {
        ProductManagementFrame frame = new ProductManagementFrame(context, this::refreshSummary);
        frame.setVisible(true);
    }

    private void openInventoryFrame(String initialFilter) {
        InventoryFrame frame = new InventoryFrame(context, initialFilter, this::refreshSummary);
        frame.setVisible(true);
    }

    public final void refreshSummary() {
        List<Product> all = context.getProductService().getAllProducts();
        List<Product> low = context.getInventoryService().getLowStockProducts();
        List<Product> out = context.getInventoryService().getOutOfStockProducts();
        int totalUnits = context.getInventoryService().getTotalStockUnits();
        double totalSales = context.getBillingService().getTotalSalesAmount();
        int totalBills = context.getBillingService().getTotalBillCount();

        totalProductsVal.setText(String.valueOf(all.size()));
        totalStockVal.setText(String.valueOf(totalUnits));
        lowStockVal.setText(String.valueOf(low.size()));
        outOfStockVal.setText(String.valueOf(out.size()));
        totalSalesVal.setText(UITheme.formatCurrency(totalSales));
        totalBillsVal.setText(String.valueOf(totalBills));

        alertTableModel.setRowCount(0);
        for (Product p : out) {
            alertTableModel.addRow(new Object[]{
                    p.getProductId(), p.getName(), p.getCategory(),
                    p.getQuantity(), p.getUnit(), "OUT OF STOCK"
            });
        }
        for (Product p : low) {
            alertTableModel.addRow(new Object[]{
                    p.getProductId(), p.getName(), p.getCategory(),
                    p.getQuantity(), p.getUnit(), "LOW STOCK"
            });
        }
    }

    private void performLogout() {
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Save data and log out of Admin session?",
                "Confirm Logout",
                JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            context.saveAllOnExit();
            context.setCurrentUser(null);
            context.clearCart();
            new LoginFrame(context).setVisible(true);
            dispose();
        }
    }
}
