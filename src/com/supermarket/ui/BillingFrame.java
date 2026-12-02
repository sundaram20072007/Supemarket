package com.supermarket.ui;

import com.supermarket.exception.InvalidInputException;
import com.supermarket.model.Bill;
import com.supermarket.model.BillItem;
import com.supermarket.model.CartItem;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

/**
 * Billing and checkout screen showing itemized bill, discount controls,
 * configurable GST calculation, payment method, and SwingWorker checkout execution.
 */
public class BillingFrame extends JFrame {
    private final AppContext context;
    private final Runnable onCheckoutSuccess;

    private final JLabel billIdLabel;
    private final JLabel cashierLabel;
    private final JLabel dateTimeLabel;

    private final DefaultTableModel itemsTableModel;
    private final JTextField discountField;
    private final JTextField gstRateField;
    private final JComboBox<String> paymentMethodCombo;

    private final JLabel subtotalValueLabel;
    private final JLabel discountValueLabel;
    private final JLabel taxableValueLabel;
    private final JLabel gstValueLabel;
    private final JLabel finalTotalValueLabel;
    private final JButton confirmSaleBtn;

    private boolean adminDiscountAuthorized;

    public BillingFrame(AppContext context, Runnable onCheckoutSuccess) {
        this.context = context;
        this.onCheckoutSuccess = onCheckoutSuccess;
        this.adminDiscountAuthorized = context.getCurrentUser() != null
                && "ADMIN".equalsIgnoreCase(context.getCurrentUser().getRole());

        setTitle("Billing & Checkout - Supermarket Management System");
        setSize(920, 620);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout(0, 10));
        root.setBackground(UITheme.BG_LIGHT_GREY);

        JPanel header = UITheme.createHeaderPanel(
                "Billing & Checkout",
                "Verify items, apply discount/GST, select payment method, and confirm sale");
        JButton backBtn = UITheme.createSecondaryButton("Back");
        JPanel headerRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 6));
        headerRight.setOpaque(false);
        headerRight.add(backBtn);
        header.add(headerRight, BorderLayout.EAST);
        root.add(header, BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(12, 12));
        body.setBackground(UITheme.BG_LIGHT_GREY);
        body.setBorder(BorderFactory.createEmptyBorder(4, 16, 14, 16));

        // Top Metadata Strip
        JPanel metaPanel = new JPanel(new GridLayout(1, 3, 12, 0));
        metaPanel.setBackground(UITheme.CARD_WHITE);
        metaPanel.setBorder(UITheme.createCardBorder("Invoice Header"));

        String nextBillId = context.getBillingService().generateNextBillId();
        String cashierName = context.getCurrentUser() != null
                ? context.getCurrentUser().getDisplayLabel()
                : "Cashier";
        String nowStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

        billIdLabel = new JLabel("Bill ID (Pending): " + nextBillId);
        billIdLabel.setFont(UITheme.FONT_BOLD);
        cashierLabel = new JLabel("Cashier: " + cashierName);
        cashierLabel.setFont(UITheme.FONT_BOLD);
        dateTimeLabel = new JLabel("Date & Time: " + nowStr);
        dateTimeLabel.setFont(UITheme.FONT_REGULAR);

        metaPanel.add(billIdLabel);
        metaPanel.add(cashierLabel);
        metaPanel.add(dateTimeLabel);
        body.add(metaPanel, BorderLayout.NORTH);

        // Center Itemized Table
        itemsTableModel = new DefaultTableModel(new String[]{
                "Product ID", "Product Name", "Quantity", "Unit Price (Rs.)", "Item Total (Rs.)"
        }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable itemsTable = new JTable(itemsTableModel);
        UITheme.styleTable(itemsTable);
        JScrollPane tableScroll = new JScrollPane(itemsTable);
        tableScroll.setBorder(UITheme.createCardBorder("Bill Line Items"));
        body.add(tableScroll, BorderLayout.CENTER);

        // Bottom Controls & Calculation Summary
        JPanel bottomSplit = new JPanel(new GridLayout(1, 2, 14, 0));
        bottomSplit.setOpaque(false);

        JPanel configPanel = new JPanel(new GridLayout(4, 2, 8, 10));
        configPanel.setBackground(UITheme.CARD_WHITE);
        configPanel.setBorder(UITheme.createCardBorder("Billing Options"));

        discountField = new JTextField("0.00");
        discountField.setEditable(adminDiscountAuthorized);
        JButton unlockDiscountBtn = UITheme.createSecondaryButton(
                adminDiscountAuthorized ? "Admin Unlocked" : "Admin Override");
        unlockDiscountBtn.setEnabled(!adminDiscountAuthorized);

        gstRateField = new JTextField(String.format("%.2f", context.getBillingService().getGstRate()));
        gstRateField.setEditable(adminDiscountAuthorized);

        paymentMethodCombo = new JComboBox<>(new String[]{"Cash", "UPI", "Card"});
        JButton recalcBtn = UITheme.createDarkButton("Recalculate");

        JPanel discountInputWrap = new JPanel(new BorderLayout(4, 0));
        discountInputWrap.setOpaque(false);
        discountInputWrap.add(discountField, BorderLayout.CENTER);
        discountInputWrap.add(unlockDiscountBtn, BorderLayout.EAST);

        configPanel.add(new JLabel("Discount (Rs.):"));
        configPanel.add(discountInputWrap);
        configPanel.add(new JLabel("GST Rate (%):"));
        configPanel.add(gstRateField);
        configPanel.add(new JLabel("Payment Method:"));
        configPanel.add(paymentMethodCombo);
        configPanel.add(new JLabel("Update Summary:"));
        configPanel.add(recalcBtn);

        JPanel summaryPanel = new JPanel(new BorderLayout(0, 8));
        summaryPanel.setBackground(UITheme.CARD_WHITE);
        summaryPanel.setBorder(UITheme.createCardBorder("Amount Breakdown"));

        JPanel totalsGrid = new JPanel(new GridLayout(5, 2, 8, 6));
        totalsGrid.setOpaque(false);

        subtotalValueLabel = new JLabel("Rs. 0.00", JLabel.RIGHT);
        discountValueLabel = new JLabel("Rs. 0.00", JLabel.RIGHT);
        taxableValueLabel = new JLabel("Rs. 0.00", JLabel.RIGHT);
        gstValueLabel = new JLabel("Rs. 0.00", JLabel.RIGHT);
        finalTotalValueLabel = new JLabel("Rs. 0.00", JLabel.RIGHT);
        finalTotalValueLabel.setFont(UITheme.FONT_SUBTITLE);
        finalTotalValueLabel.setForeground(UITheme.PRIMARY_DARK_GREEN);

        totalsGrid.add(new JLabel("Subtotal:"));
        totalsGrid.add(subtotalValueLabel);
        totalsGrid.add(new JLabel("Discount:"));
        totalsGrid.add(discountValueLabel);
        totalsGrid.add(new JLabel("Taxable Amount:"));
        totalsGrid.add(taxableValueLabel);
        totalsGrid.add(new JLabel("GST Amount:"));
        totalsGrid.add(gstValueLabel);
        totalsGrid.add(new JLabel("Final Total:"));
        totalsGrid.add(finalTotalValueLabel);

        summaryPanel.add(totalsGrid, BorderLayout.CENTER);

        confirmSaleBtn = UITheme.createPrimaryButton("Confirm & Complete Sale");
        summaryPanel.add(confirmSaleBtn, BorderLayout.SOUTH);

        bottomSplit.add(configPanel);
        bottomSplit.add(summaryPanel);
        body.add(bottomSplit, BorderLayout.SOUTH);

        root.add(body, BorderLayout.CENTER);
        setContentPane(root);

        populateCartItems();
        recalculateTotals(false);

        recalcBtn.addActionListener(e -> recalculateTotals(true));
        unlockDiscountBtn.addActionListener(e -> authorizeAdminDiscount(unlockDiscountBtn));
        confirmSaleBtn.addActionListener(e -> handleConfirmSale());
        backBtn.addActionListener(e -> dispose());
    }

    private void populateCartItems() {
        itemsTableModel.setRowCount(0);
        for (CartItem item : context.getShoppingCart()) {
            double itemTotal = context.getBillingService().calculateTotal(item.getQuantity(), item.getUnitPrice());
            itemsTableModel.addRow(new Object[]{
                    item.getProduct().getProductId(),
                    item.getProduct().getName(),
                    item.getQuantity(),
                    String.format("%.2f", item.getUnitPrice()),
                    String.format("%.2f", itemTotal)
            });
        }
    }

    private void authorizeAdminDiscount(JButton unlockBtn) {
        JPanel authPanel = new JPanel(new GridLayout(2, 2, 8, 8));
        JTextField userField = new JTextField("admin");
        JPasswordField passField = new JPasswordField();
        authPanel.add(new JLabel("Admin Username:"));
        authPanel.add(userField);
        authPanel.add(new JLabel("Admin Password:"));
        authPanel.add(passField);

        int result = JOptionPane.showConfirmDialog(
                this,
                authPanel,
                "Admin Authorization for Discount / GST Override",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);
        if (result == JOptionPane.OK_OPTION) {
            String u = userField.getText().trim();
            String p = new String(passField.getPassword());
            if (LoginFrame.ADMIN_USERNAME.equals(u) && LoginFrame.ADMIN_PASSWORD.equals(p)) {
                adminDiscountAuthorized = true;
                discountField.setEditable(true);
                gstRateField.setEditable(true);
                unlockBtn.setText("Authorized");
                unlockBtn.setEnabled(false);
            } else {
                JOptionPane.showMessageDialog(this, "Invalid Admin credentials.",
                        "Authorization Failed", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private boolean recalculateTotals(boolean showErrors) {
        try {
            ArrayList<CartItem> cart = context.getShoppingCart();
            double subtotal = context.getBillingService().calculateSubtotal(cart);
            double discount = Double.parseDouble(discountField.getText().trim());
            double gstRate = Double.parseDouble(gstRateField.getText().trim());

            if (discount < 0 || discount > subtotal) {
                throw new InvalidInputException("Discount must be between 0 and Subtotal ("
                        + UITheme.formatCurrency(subtotal) + ").");
            }
            if (gstRate < 0 || gstRate > 100) {
                throw new InvalidInputException("GST Rate must be between 0% and 100%.");
            }

            double taxable = context.getBillingService().calculateTaxableAmount(subtotal, discount);
            double gstAmt = context.getBillingService().calculateGstAmount(taxable, gstRate);
            double finalTotal = context.getBillingService().calculateFinalTotal(taxable, gstAmt);

            subtotalValueLabel.setText(UITheme.formatCurrency(subtotal));
            discountValueLabel.setText(UITheme.formatCurrency(discount));
            taxableValueLabel.setText(UITheme.formatCurrency(taxable));
            gstValueLabel.setText(UITheme.formatCurrency(gstAmt) + " (" + String.format("%.2f", gstRate) + "%)");
            finalTotalValueLabel.setText(UITheme.formatCurrency(finalTotal));
            return true;
        } catch (NumberFormatException ex) {
            if (showErrors) {
                JOptionPane.showMessageDialog(this, "Enter valid numeric values for Discount and GST Rate.",
                        "Invalid Input", JOptionPane.ERROR_MESSAGE);
            }
            return false;
        } catch (InvalidInputException ex) {
            if (showErrors) {
                JOptionPane.showMessageDialog(this, ex.getMessage(),
                        "Billing Validation Error", JOptionPane.ERROR_MESSAGE);
            }
            return false;
        }
    }

    private void handleConfirmSale() {
        if (!recalculateTotals(true)) {
            return;
        }
        double discount = Double.parseDouble(discountField.getText().trim());
        double gstRate = Double.parseDouble(gstRateField.getText().trim());
        String paymentMethod = String.valueOf(paymentMethodCombo.getSelectedItem());
        String cashierName = context.getCurrentUser() != null
                ? context.getCurrentUser().getDisplayLabel()
                : "Cashier";

        String summaryMsg = String.format(
                "Confirm Checkout?\n\nCashier: %s\nItems: %d\nSubtotal: %s\nDiscount: %s\nTaxable: %s\nGST: %s\nFinal Total: %s\nPayment: %s",
                cashierName,
                context.getShoppingCart().size(),
                subtotalValueLabel.getText(),
                discountValueLabel.getText(),
                taxableValueLabel.getText(),
                gstValueLabel.getText(),
                finalTotalValueLabel.getText(),
                paymentMethod);

        int confirm = JOptionPane.showConfirmDialog(
                this,
                summaryMsg,
                "Confirm Sale",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        confirmSaleBtn.setEnabled(false);
        confirmSaleBtn.setText("Processing...");

        context.getBillingService().checkoutAsync(
                context.getShoppingCart(),
                cashierName,
                discount,
                gstRate,
                paymentMethod,
                completedBill -> {
                    context.clearCart();
                    if (onCheckoutSuccess != null) {
                        onCheckoutSuccess.run();
                    }
                    new ReceiptFrame(completedBill).setVisible(true);
                    dispose();
                },
                error -> {
                    confirmSaleBtn.setEnabled(true);
                    confirmSaleBtn.setText("Confirm & Complete Sale");
                    JOptionPane.showMessageDialog(this, error.getMessage(),
                            "Checkout Failed", JOptionPane.ERROR_MESSAGE);
                }
        );
    }

    /**
     * Generates a formatted plain-text receipt string for display in ReceiptFrame or SalesHistoryFrame.
     */
    public static String formatReceiptText(Bill bill) {
        StringBuilder sb = new StringBuilder();
        sb.append("====================================================\n");
        sb.append("             FRESHMART SUPERMARKET\n");
        sb.append("          Official Customer Tax Invoice\n");
        sb.append("====================================================\n");
        sb.append(String.format("Bill ID     : %s%n", bill.getBillId()));
        sb.append(String.format("Date & Time : %s%n", bill.getDateTime()));
        sb.append(String.format("Cashier     : %s%n", bill.getCashierName()));
        sb.append(String.format("Payment     : %s%n", bill.getPaymentMethod()));
        sb.append("----------------------------------------------------\n");
        sb.append(String.format("%-22s %5s %9s %10s%n", "Item", "Qty", "Price", "Total"));
        sb.append("----------------------------------------------------\n");
        for (BillItem item : bill.getItems()) {
            String name = item.getProductName();
            if (name.length() > 22) {
                name = name.substring(0, 19) + "...";
            }
            sb.append(String.format("%-22s %5d %9.2f %10.2f%n",
                    name, item.getQuantity(), item.getUnitPrice(), item.getItemTotal()));
        }
        sb.append("----------------------------------------------------\n");
        double taxable = Math.max(0.0, bill.getSubtotal() - bill.getDiscount());
        sb.append(String.format("%-38s %10.2f%n", "Subtotal (Rs.):", bill.getSubtotal()));
        sb.append(String.format("%-38s %10.2f%n", "Discount (Rs.):", bill.getDiscount()));
        sb.append(String.format("%-38s %10.2f%n", "Taxable Amount (Rs.):", taxable));
        sb.append(String.format("%-38s %10.2f%n",
                String.format("GST @ %.2f%% (Rs.):", bill.getGstRate()), bill.getGstAmount()));
        sb.append("====================================================\n");
        sb.append(String.format("%-38s %10.2f%n", "FINAL TOTAL (Rs.):", bill.getFinalTotal()));
        sb.append("====================================================\n");
        sb.append("        Thank you for shopping with us!\n");
        return sb.toString();
    }
}
