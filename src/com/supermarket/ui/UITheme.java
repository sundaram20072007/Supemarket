package com.supermarket.ui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.border.Border;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;

/**
 * Shared visual constants and component factory helpers for consistent
 * supermarket-themed Java Swing styling (dark green, white, and light grey).
 */
public final class UITheme {
    public static final Color PRIMARY_DARK_GREEN = new Color(27, 94, 32);
    public static final Color PRIMARY_GREEN = new Color(46, 125, 50);
    public static final Color SOFT_GREEN = new Color(232, 245, 233);
    public static final Color BG_LIGHT_GREY = new Color(244, 246, 245);
    public static final Color CARD_WHITE = Color.WHITE;
    public static final Color BORDER_GREY = new Color(213, 221, 215);
    public static final Color TEXT_DARK = new Color(33, 37, 41);
    public static final Color TEXT_MUTED = new Color(92, 102, 96);
    public static final Color DANGER_RED = new Color(198, 40, 40);
    public static final Color DANGER_BG = new Color(255, 235, 238);
    public static final Color WARNING_AMBER = new Color(230, 81, 0);
    public static final Color WARNING_BG = new Color(255, 243, 224);

    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 22);
    public static final Font FONT_SUBTITLE = new Font("Segoe UI", Font.BOLD, 16);
    public static final Font FONT_SECTION = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font FONT_REGULAR = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_BOLD = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_SMALL = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font FONT_MONO = new Font("Consolas", Font.PLAIN, 13);

    private UITheme() {
    }

    public static JPanel createHeaderPanel(String titleText, String subtitleText) {
        JPanel header = new JPanel(new BorderLayout(10, 4));
        header.setBackground(PRIMARY_DARK_GREEN);
        header.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));

        JLabel titleLabel = new JLabel(titleText);
        titleLabel.setFont(FONT_TITLE);
        titleLabel.setForeground(Color.WHITE);

        JLabel subtitleLabel = new JLabel(subtitleText);
        subtitleLabel.setFont(FONT_SMALL);
        subtitleLabel.setForeground(new Color(210, 235, 212));

        JPanel left = new JPanel(new BorderLayout(2, 2));
        left.setOpaque(false);
        left.add(titleLabel, BorderLayout.NORTH);
        left.add(subtitleLabel, BorderLayout.SOUTH);

        header.add(left, BorderLayout.WEST);
        return header;
    }

    public static JButton createPrimaryButton(String text) {
        return createStyledButton(text, PRIMARY_GREEN, Color.WHITE);
    }

    public static JButton createDarkButton(String text) {
        return createStyledButton(text, PRIMARY_DARK_GREEN, Color.WHITE);
    }

    public static JButton createDangerButton(String text) {
        return createStyledButton(text, DANGER_RED, Color.WHITE);
    }

    public static JButton createSecondaryButton(String text) {
        JButton btn = createStyledButton(text, new Color(232, 236, 233), TEXT_DARK);
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_GREY),
                BorderFactory.createEmptyBorder(7, 14, 7, 14)));
        return btn;
    }

    public static JButton createStyledButton(String text, Color bg, Color fg) {
        JButton button = new JButton(text);
        button.setUI(new BasicButtonUI());
        button.setFont(FONT_BOLD);
        button.setBackground(bg);
        button.setForeground(fg);
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorderPainted(true);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(bg.darker(), 1),
                BorderFactory.createEmptyBorder(8, 16, 8, 16)));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    public static Border createCardBorder(String title) {
        if (title == null || title.isEmpty()) {
            return BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(BORDER_GREY, 1),
                    BorderFactory.createEmptyBorder(12, 12, 12, 12));
        }
        return BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(
                        BorderFactory.createLineBorder(BORDER_GREY, 1),
                        title,
                        0, 0, FONT_SECTION, PRIMARY_DARK_GREEN),
                BorderFactory.createEmptyBorder(8, 10, 10, 10));
    }

    public static void styleTable(JTable table) {
        table.setFont(FONT_REGULAR);
        table.setRowHeight(28);
        table.setGridColor(BORDER_GREY);
        table.setSelectionBackground(SOFT_GREEN);
        table.setSelectionForeground(TEXT_DARK);
        table.setShowVerticalLines(false);
        table.setFillsViewportHeight(true);

        JTableHeader header = table.getTableHeader();
        header.setFont(FONT_BOLD);
        header.setBackground(PRIMARY_DARK_GREEN);
        header.setForeground(Color.WHITE);
        header.setPreferredSize(new Dimension(header.getWidth(), 32));
        header.setReorderingAllowed(false);
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(
                        tbl, value, isSelected, hasFocus, row, column);
                lbl.setBackground(PRIMARY_DARK_GREEN);
                lbl.setForeground(Color.WHITE);
                lbl.setFont(FONT_BOLD);
                lbl.setOpaque(true);
                lbl.setHorizontalAlignment(JLabel.LEFT);
                lbl.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 1, new Color(46, 125, 50)),
                        BorderFactory.createEmptyBorder(4, 8, 4, 8)));
                return lbl;
            }
        });
    }

    public static void setFixedSize(JComponent comp, int width, int height) {
        Dimension dim = new Dimension(width, height);
        comp.setPreferredSize(dim);
    }

    public static String formatCurrency(double amount) {
        return String.format("Rs. %.2f", amount);
    }
}
