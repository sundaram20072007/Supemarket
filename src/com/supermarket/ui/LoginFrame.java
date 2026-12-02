package com.supermarket.ui;

import com.supermarket.exception.InvalidInputException;
import com.supermarket.model.Admin;
import com.supermarket.model.Cashier;
import com.supermarket.model.User;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

/**
 * Application login window supporting Admin and Cashier role authentication.
 * Demonstrates ActionListener, ItemListener, WindowListener, and custom exception handling.
 */
public class LoginFrame extends JFrame {
    public static final String ADMIN_USERNAME = "admin";
    public static final String ADMIN_PASSWORD = "admin123";

    private final AppContext context;
    private final JComboBox<String> roleCombo;
    private final CardLayout formCards;
    private final JPanel dynamicFormPanel;

    private final JTextField adminUsernameField;
    private final JPasswordField adminPasswordField;
    private final JTextField cashierNameField;
    private final JTextField cashierIdField;

    public LoginFrame(AppContext context) {
        this.context = context;
        setTitle("Supermarket Management System - Login");
        setSize(520, 440);
        setLocationRelativeTo(null);
        setResizable(false);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.BG_LIGHT_GREY);

        JPanel header = UITheme.createHeaderPanel(
                "Supermarket Management System",
                "FreshMart Retail POS & Inventory Suite");
        root.add(header, BorderLayout.NORTH);

        JPanel cardContainer = new JPanel(new BorderLayout());
        cardContainer.setBackground(UITheme.BG_LIGHT_GREY);
        cardContainer.setBorder(BorderFactory.createEmptyBorder(20, 28, 20, 28));

        JPanel card = new JPanel(new BorderLayout(0, 14));
        card.setBackground(UITheme.CARD_WHITE);
        card.setBorder(UITheme.createCardBorder("Sign In"));

        JPanel rolePanel = new JPanel(new GridLayout(1, 2, 10, 0));
        rolePanel.setOpaque(false);
        JLabel roleLabel = new JLabel("Select Role:");
        roleLabel.setFont(UITheme.FONT_BOLD);
        roleCombo = new JComboBox<>(new String[]{"Admin", "Cashier"});
        roleCombo.setFont(UITheme.FONT_REGULAR);
        rolePanel.add(roleLabel);
        rolePanel.add(roleCombo);
        card.add(rolePanel, BorderLayout.NORTH);

        formCards = new CardLayout();
        dynamicFormPanel = new JPanel(formCards);
        dynamicFormPanel.setOpaque(false);

        // Admin card
        JPanel adminPanel = new JPanel(new GridLayout(3, 2, 10, 12));
        adminPanel.setOpaque(false);
        adminPanel.setBorder(BorderFactory.createEmptyBorder(8, 0, 8, 0));
        JLabel userLbl = new JLabel("Admin Username:");
        userLbl.setFont(UITheme.FONT_REGULAR);
        adminUsernameField = new JTextField("admin");
        adminUsernameField.setFont(UITheme.FONT_REGULAR);
        JLabel passLbl = new JLabel("Password:");
        passLbl.setFont(UITheme.FONT_REGULAR);
        adminPasswordField = new JPasswordField();
        adminPasswordField.setFont(UITheme.FONT_REGULAR);
        JLabel hintLbl = new JLabel("Default Login:");
        hintLbl.setFont(UITheme.FONT_SMALL);
        hintLbl.setForeground(UITheme.TEXT_MUTED);
        JLabel hintVal = new JLabel("admin / admin123");
        hintVal.setFont(UITheme.FONT_SMALL);
        hintVal.setForeground(UITheme.TEXT_MUTED);

        adminPanel.add(userLbl);
        adminPanel.add(adminUsernameField);
        adminPanel.add(passLbl);
        adminPanel.add(adminPasswordField);
        adminPanel.add(hintLbl);
        adminPanel.add(hintVal);

        // Cashier card
        JPanel cashierPanel = new JPanel(new GridLayout(3, 2, 10, 12));
        cashierPanel.setOpaque(false);
        cashierPanel.setBorder(BorderFactory.createEmptyBorder(8, 0, 8, 0));
        JLabel cNameLbl = new JLabel("Cashier Name:");
        cNameLbl.setFont(UITheme.FONT_REGULAR);
        cashierNameField = new JTextField();
        cashierNameField.setFont(UITheme.FONT_REGULAR);
        JLabel cIdLbl = new JLabel("Employee ID:");
        cIdLbl.setFont(UITheme.FONT_REGULAR);
        cashierIdField = new JTextField();
        cashierIdField.setFont(UITheme.FONT_REGULAR);
        JLabel cHintLbl = new JLabel("Access:");
        cHintLbl.setFont(UITheme.FONT_SMALL);
        cHintLbl.setForeground(UITheme.TEXT_MUTED);
        JLabel cHintVal = new JLabel("Browsing, Cart, Billing & Sales");
        cHintVal.setFont(UITheme.FONT_SMALL);
        cHintVal.setForeground(UITheme.TEXT_MUTED);

        cashierPanel.add(cNameLbl);
        cashierPanel.add(cashierNameField);
        cashierPanel.add(cIdLbl);
        cashierPanel.add(cashierIdField);
        cashierPanel.add(cHintLbl);
        cashierPanel.add(cHintVal);

        dynamicFormPanel.add(adminPanel, "Admin");
        dynamicFormPanel.add(cashierPanel, "Cashier");
        card.add(dynamicFormPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setOpaque(false);
        JButton clearBtn = UITheme.createSecondaryButton("Clear");
        JButton loginBtn = UITheme.createPrimaryButton("Login");
        buttonPanel.add(clearBtn);
        buttonPanel.add(loginBtn);
        card.add(buttonPanel, BorderLayout.SOUTH);

        cardContainer.add(card, BorderLayout.CENTER);
        root.add(cardContainer, BorderLayout.CENTER);

        JLabel footerLabel = new JLabel("22IT321 Object Oriented Programming | Offline Desktop Billing System", JLabel.CENTER);
        footerLabel.setFont(UITheme.FONT_SMALL);
        footerLabel.setForeground(UITheme.TEXT_MUTED);
        footerLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        root.add(footerLabel, BorderLayout.SOUTH);

        setContentPane(root);
        getRootPane().setDefaultButton(loginBtn);

        roleCombo.addItemListener(new ItemListener() {
            @Override
            public void itemStateChanged(ItemEvent e) {
                if (e.getStateChange() == ItemEvent.SELECTED) {
                    formCards.show(dynamicFormPanel, String.valueOf(roleCombo.getSelectedItem()));
                }
            }
        });

        loginBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                attemptLogin();
            }
        });

        clearBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                adminUsernameField.setText("");
                adminPasswordField.setText("");
                cashierNameField.setText("");
                cashierIdField.setText("");
            }
        });

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                context.saveAllOnExit();
                dispose();
                System.exit(0);
            }
        });
    }

    private void attemptLogin() {
        String selectedRole = String.valueOf(roleCombo.getSelectedItem());
        try {
            User authenticatedUser;
            if ("Admin".equals(selectedRole)) {
                String username = adminUsernameField.getText().trim();
                String password = new String(adminPasswordField.getPassword());
                if (username.isEmpty() || password.isEmpty()) {
                    throw new InvalidInputException("Please enter both Admin username and password.");
                }
                if (!ADMIN_USERNAME.equals(username) || !ADMIN_PASSWORD.equals(password)) {
                    throw new InvalidInputException("Invalid Admin credentials. Please check username and password.");
                }
                authenticatedUser = new Admin(username, "Store Administrator");
                context.setCurrentUser(authenticatedUser);
                context.clearCart();
                AdminDashboardFrame adminFrame = new AdminDashboardFrame(context);
                adminFrame.setVisible(true);
                dispose();
            } else {
                String cashierName = cashierNameField.getText().trim();
                String empId = cashierIdField.getText().trim();
                if (cashierName.isEmpty() || empId.isEmpty()) {
                    throw new InvalidInputException("Please enter both Cashier Name and Employee ID.");
                }
                if (cashierName.contains(",")) {
                    throw new InvalidInputException("Cashier Name cannot contain commas.");
                }
                authenticatedUser = new Cashier(empId, cashierName);
                context.setCurrentUser(authenticatedUser);
                context.clearCart();
                CashierDashboardFrame cashierFrame = new CashierDashboardFrame(context);
                cashierFrame.setVisible(true);
                dispose();
            }
        } catch (InvalidInputException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Login Failed", JOptionPane.ERROR_MESSAGE);
        }
    }
}
