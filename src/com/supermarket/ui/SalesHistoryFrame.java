package com.supermarket.ui;

import com.supermarket.model.Bill;
import com.supermarket.model.BillItem;

import javax.swing.BorderFactory;
import javax.swing.JButton;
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
import java.util.ArrayList;
import java.util.List;

/**
 * Displays completed sales records and itemized bill details.
 * Admin can view all sales, search by Bill ID, filter by date, and see revenue summaries.
 * Cashier views their own completed sales and bill details.
 */
public class SalesHistoryFrame extends JFrame {
    private final AppContext context;
    private final Runnable onCloseCallback;
    private final boolean isAdmin;

    private final JTextField billSearchField;
    private final JTextField dateFilterField;
    private final JLabel summaryLabel;

    private final DefaultTableModel billsTableModel;
    private final JTable billsTable;
    private final DefaultTableModel detailsTableModel;

    public SalesHistoryFrame(AppContext context, Runnable onCloseCallback) {
        this.context = context;
        this.onCloseCallback = onCloseCallback;
        this.isAdmin = context.getCurrentUser() != null
                && "ADMIN".equalsIgnoreCase(context.getCurrentUser().getRole());

        setTitle("Sales History - Supermarket Management System");
        setSize(1020, 640);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout(0, 10));
        root.setBackground(UITheme.BG_LIGHT_GREY);

        String subtitle = isAdmin
                ? "Admin View: All completed bills, search by Bill ID or date (read-only audit log)"
                : "Cashier View: Sales records for " + (context.getCurrentUser() != null
                ? context.getCurrentUser().getDisplayLabel() : "Cashier");

        JPanel header = UITheme.createHeaderPanel("Sales History", subtitle);
        JButton backBtn = UITheme.createSecondaryButton("Back to Dashboard");
        JPanel headerRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 6));
        headerRight.setOpaque(false);
        headerRight.add(backBtn);
        header.add(headerRight, BorderLayout.EAST);
        root.add(header, BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout(10, 10));
        content.setBackground(UITheme.BG_LIGHT_GREY);
        content.setBorder(BorderFactory.createEmptyBorder(4, 16, 14, 16));

        // Top Filter & Summary Bar
        JPanel topBar = new JPanel(new BorderLayout(10, 6));
        topBar.setBackground(UITheme.CARD_WHITE);
        topBar.setBorder(UITheme.createCardBorder("Search & Filter Sales"));

        JPanel filterInputs = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        filterInputs.setOpaque(false);
        filterInputs.add(new JLabel("Bill ID:"));
        billSearchField = new JTextField(10);
        filterInputs.add(billSearchField);
        JButton searchIdBtn = UITheme.createPrimaryButton("Find Bill");
        filterInputs.add(searchIdBtn);

        dateFilterField = new JTextField(10);
        JButton filterDateBtn = UITheme.createDarkButton("Filter Date (YYYY-MM-DD)");
        if (isAdmin) {
            filterInputs.add(new JLabel("Date:"));
            filterInputs.add(dateFilterField);
            filterInputs.add(filterDateBtn);
        }
        JButton showAllBtn = UITheme.createSecondaryButton("Show All");
        JButton viewReceiptBtn = UITheme.createPrimaryButton("View Receipt");
        filterInputs.add(showAllBtn);
        filterInputs.add(viewReceiptBtn);

        summaryLabel = new JLabel("Total Bills: 0 | Total Sales: Rs. 0.00");
        summaryLabel.setFont(UITheme.FONT_BOLD);
        summaryLabel.setForeground(UITheme.PRIMARY_DARK_GREEN);
        summaryLabel.setBorder(BorderFactory.createEmptyBorder(2, 6, 2, 6));

        topBar.add(filterInputs, BorderLayout.NORTH);
        topBar.add(summaryLabel, BorderLayout.SOUTH);
        content.add(topBar, BorderLayout.NORTH);

        // Split Tables: Bills on Top, Bill Items on Bottom
        billsTableModel = new DefaultTableModel(new String[]{
                "Bill ID", "Cashier", "Date & Time", "Subtotal", "Discount", "GST", "Final Total", "Payment"
        }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        billsTable = new JTable(billsTableModel);
        billsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        UITheme.styleTable(billsTable);

        detailsTableModel = new DefaultTableModel(new String[]{
                "Product ID", "Product Name", "Quantity", "Unit Price (Rs.)", "Item Total (Rs.)"
        }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable detailsTable = new JTable(detailsTableModel);
        UITheme.styleTable(detailsTable);

        JScrollPane billsScroll = new JScrollPane(billsTable);
        billsScroll.setBorder(UITheme.createCardBorder("Completed Bills"));

        JScrollPane detailsScroll = new JScrollPane(detailsTable);
        detailsScroll.setBorder(UITheme.createCardBorder("Selected Bill Item Details"));

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, billsScroll, detailsScroll);
        split.setDividerLocation(250);
        split.setResizeWeight(0.58);
        content.add(split, BorderLayout.CENTER);

        root.add(content, BorderLayout.CENTER);
        setContentPane(root);

        loadSalesTable(getBaseBillsForUser());

        billsTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                loadSelectedBillDetails();
            }
        });

        searchIdBtn.addActionListener(e -> handleSearchByBillId());
        billSearchField.addActionListener(e -> handleSearchByBillId());
        filterDateBtn.addActionListener(e -> handleFilterByDate());
        showAllBtn.addActionListener(e -> {
            billSearchField.setText("");
            dateFilterField.setText("");
            loadSalesTable(getBaseBillsForUser());
        });

        viewReceiptBtn.addActionListener(e -> {
            int row = billsTable.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Please select a bill record first.",
                        "View Receipt", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String billId = String.valueOf(billsTableModel.getValueAt(row, 0));
            Bill bill = context.getBillingService().searchByBillId(billId);
            if (bill != null) {
                new ReceiptFrame(bill).setVisible(true);
            }
        });

        backBtn.addActionListener(e -> {
            if (onCloseCallback != null) {
                onCloseCallback.run();
            }
            dispose();
        });
    }

    private List<Bill> getBaseBillsForUser() {
        if (isAdmin) {
            return context.getBillingService().getAllBills();
        }
        String cashierName = context.getCurrentUser() != null
                ? context.getCurrentUser().getFullName()
                : "";
        return context.getBillingService().getBillsByCashier(cashierName);
    }

    private void loadSalesTable(List<Bill> bills) {
        billsTableModel.setRowCount(0);
        detailsTableModel.setRowCount(0);
        double totalSum = 0.0;
        for (Bill bill : bills) {
            totalSum += bill.getFinalTotal();
            billsTableModel.addRow(new Object[]{
                    bill.getBillId(),
                    bill.getCashierName(),
                    bill.getDateTime(),
                    String.format("%.2f", bill.getSubtotal()),
                    String.format("%.2f", bill.getDiscount()),
                    String.format("%.2f", bill.getGstAmount()),
                    String.format("%.2f", bill.getFinalTotal()),
                    bill.getPaymentMethod()
            });
        }
        summaryLabel.setText("Displayed Bills: " + bills.size()
                + " | Total Sales Amount: " + UITheme.formatCurrency(totalSum));
    }

    private void loadSelectedBillDetails() {
        int row = billsTable.getSelectedRow();
        detailsTableModel.setRowCount(0);
        if (row < 0) {
            return;
        }
        String billId = String.valueOf(billsTableModel.getValueAt(row, 0));
        Bill bill = context.getBillingService().searchByBillId(billId);
        if (bill != null) {
            for (BillItem item : bill.getItems()) {
                detailsTableModel.addRow(new Object[]{
                        item.getProductId(),
                        item.getProductName(),
                        item.getQuantity(),
                        String.format("%.2f", item.getUnitPrice()),
                        String.format("%.2f", item.getItemTotal())
                });
            }
        }
    }

    private void handleSearchByBillId() {
        String id = billSearchField.getText().trim();
        if (id.isEmpty()) {
            loadSalesTable(getBaseBillsForUser());
            return;
        }
        List<Bill> matches = new ArrayList<>();
        for (Bill b : getBaseBillsForUser()) {
            if (b.getBillId().equalsIgnoreCase(id)) {
                matches.add(b);
            }
        }
        loadSalesTable(matches);
        if (matches.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No bill found with ID '" + id + "'.",
                    "Search Result", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void handleFilterByDate() {
        String dateQuery = dateFilterField.getText().trim();
        if (dateQuery.isEmpty()) {
            loadSalesTable(getBaseBillsForUser());
            return;
        }
        List<Bill> matches = context.getBillingService().getBillsByDate(dateQuery);
        loadSalesTable(matches);
        if (matches.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No bills found for date '" + dateQuery + "'.",
                    "Filter Result", JOptionPane.INFORMATION_MESSAGE);
        }
    }
}
