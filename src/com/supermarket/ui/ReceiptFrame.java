package com.supermarket.ui;

import com.supermarket.model.Bill;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import java.awt.BorderLayout;
import java.awt.FlowLayout;

/**
 * Dedicated receipt display window showing the finalized formatted supermarket bill.
 */
public class ReceiptFrame extends JFrame {

    public ReceiptFrame(Bill bill) {
        setTitle("Receipt - " + bill.getBillId());
        setSize(520, 560);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout(0, 10));
        root.setBackground(UITheme.BG_LIGHT_GREY);

        JPanel header = UITheme.createHeaderPanel(
                "Payment Successful - Receipt",
                "Bill ID: " + bill.getBillId() + " | Total Paid: " + UITheme.formatCurrency(bill.getFinalTotal()));
        root.add(header, BorderLayout.NORTH);

        JTextArea receiptArea = new JTextArea(BillingFrame.formatReceiptText(bill));
        receiptArea.setFont(UITheme.FONT_MONO);
        receiptArea.setEditable(false);
        receiptArea.setBackground(UITheme.CARD_WHITE);
        receiptArea.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));

        JScrollPane scrollPane = new JScrollPane(receiptArea);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(8, 16, 4, 16));
        root.add(scrollPane, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 10));
        footer.setOpaque(false);
        JButton closeBtn = UITheme.createPrimaryButton("Close Receipt");
        closeBtn.addActionListener(e -> dispose());
        footer.add(closeBtn);
        root.add(footer, BorderLayout.SOUTH);

        setContentPane(root);
    }
}
