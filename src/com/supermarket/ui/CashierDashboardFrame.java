package com.supermarket.ui;

import com.supermarket.model.Bill;
import com.supermarket.model.Product;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;

/**
 * Dashboard for Cashiers providing quick access to product browsing,
 * shopping cart, billing checkout, and personal sales history.
 */
public class CashierDashboardFrame extends JFrame {
    private final AppContext context;

    private JLabel availableProductsVal;
    private JLabel cartItemsVal;
    private JLabel myBillsVal;
    private JLabel mySalesVal;

    public CashierDashboardFrame(AppContext context) {
        this.context = context;
        setTitle("Supermarket Management System - Cashier Dashboard");
        setSize(820, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout(0, 12));
        root.setBackground(UITheme.BG_LIGHT_GREY);

        String cashierLabel = context.getCurrentUser() != null
                ? context.getCurrentUser().getDisplayLabel()
                : "Cashier";
        JPanel header = UITheme.createHeaderPanel(
                "Cashier POS Dashboard",
                "Logged in as: " + cashierLabel + " | GST Rate: "
                        + context.getBillingService().getGstRate() + "%");

        JPanel headerRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 6));
        headerRight.setOpaque(false);
        JButton refreshBtn = UITheme.createSecondaryButton("Refresh");
        JButton logoutBtn = UITheme.createDangerButton("Logout");
        headerRight.add(refreshBtn);
        headerRight.add(logoutBtn);
        header.add(headerRight, BorderLayout.EAST);
        root.add(header, BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(16, 16));
        body.setBackground(UITheme.BG_LIGHT_GREY);
        body.setBorder(BorderFactory.createEmptyBorder(12, 22, 22, 22));

        JPanel statsGrid = new JPanel(new GridLayout(1, 4, 14, 14));
        statsGrid.setOpaque(false);
        availableProductsVal = new JLabel("0");
        cartItemsVal = new JLabel("0");
        myBillsVal = new JLabel("0");
        mySalesVal = new JLabel("Rs. 0.00");

        statsGrid.add(createCard("In-Stock Products", availableProductsVal, UITheme.PRIMARY_GREEN));
        statsGrid.add(createCard("Items in Cart", cartItemsVal, UITheme.PRIMARY_DARK_GREEN));
        statsGrid.add(createCard("My Bills", myBillsVal, UITheme.PRIMARY_GREEN));
        statsGrid.add(createCard("My Total Sales", mySalesVal, UITheme.PRIMARY_DARK_GREEN));
        body.add(statsGrid, BorderLayout.NORTH);

        JPanel actionsCard = new JPanel(new GridLayout(2, 2, 16, 16));
        actionsCard.setBackground(UITheme.CARD_WHITE);
        actionsCard.setBorder(UITheme.createCardBorder("Cashier Operations"));

        JButton browseCartBtn = UITheme.createPrimaryButton("Browse Products & Shopping Cart");
        JButton billingBtn = UITheme.createDarkButton("Billing & Checkout");
        JButton salesHistoryBtn = UITheme.createSecondaryButton("My Sales History");
        JButton navLogoutBtn = UITheme.createDangerButton("Logout");

        actionsCard.add(browseCartBtn);
        actionsCard.add(billingBtn);
        actionsCard.add(salesHistoryBtn);
        actionsCard.add(navLogoutBtn);
        body.add(actionsCard, BorderLayout.CENTER);

        root.add(body, BorderLayout.CENTER);
        setContentPane(root);

        refreshSummary();

        refreshBtn.addActionListener(e -> refreshSummary());

        browseCartBtn.addActionListener(e -> {
            ShoppingCartFrame cartFrame = new ShoppingCartFrame(context, this::refreshSummary);
            cartFrame.setVisible(true);
        });

        billingBtn.addActionListener(e -> {
            if (context.getShoppingCart().isEmpty()) {
                JOptionPane.showMessageDialog(
                        this,
                        "Your shopping cart is currently empty. Add products from Browse Products & Cart first.",
                        "Empty Cart",
                        JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            BillingFrame billingFrame = new BillingFrame(context, this::refreshSummary);
            billingFrame.setVisible(true);
        });

        salesHistoryBtn.addActionListener(e -> {
            SalesHistoryFrame historyFrame = new SalesHistoryFrame(context, this::refreshSummary);
            historyFrame.setVisible(true);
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

    private JPanel createCard(String label, JLabel valueLabel, Color accent) {
        JPanel card = new JPanel(new BorderLayout(4, 6));
        card.setBackground(UITheme.CARD_WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 4, 0, 0, accent),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(UITheme.BORDER_GREY, 1),
                        BorderFactory.createEmptyBorder(14, 14, 14, 14))));

        JLabel title = new JLabel(label);
        title.setFont(UITheme.FONT_SMALL);
        title.setForeground(UITheme.TEXT_MUTED);

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        valueLabel.setForeground(accent);

        card.add(title, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    public final void refreshSummary() {
        int inStockCount = 0;
        for (Product p : context.getProductService().getAllProducts()) {
            if (!p.isOutOfStock()) {
                inStockCount++;
            }
        }
        availableProductsVal.setText(String.valueOf(inStockCount));
        cartItemsVal.setText(String.valueOf(context.getShoppingCart().size()));

        String cashierName = context.getCurrentUser() != null
                ? context.getCurrentUser().getFullName()
                : "";
        List<Bill> myBills = context.getBillingService().getBillsByCashier(cashierName);
        double myTotal = 0.0;
        for (Bill bill : myBills) {
            myTotal += bill.getFinalTotal();
        }
        myBillsVal.setText(String.valueOf(myBills.size()));
        mySalesVal.setText(UITheme.formatCurrency(myTotal));
    }

    private void performLogout() {
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Save data and log out?",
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
