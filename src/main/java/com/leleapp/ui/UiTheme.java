package com.leleapp.ui;

import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.table.JTableHeader;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.Insets;
import java.awt.RenderingHints;

public final class UiTheme {
    public static final Color PRIMARY = new Color(16, 118, 120);
    public static final Color PRIMARY_DARK = new Color(10, 80, 82);
    public static final Color ACCENT = new Color(242, 147, 57);
    public static final Color BACKGROUND = new Color(245, 248, 250);
    public static final Color SURFACE = Color.WHITE;
    public static final Color BORDER = new Color(220, 229, 233);
    public static final Color TEXT = new Color(31, 41, 55);
    public static final Color MUTED = new Color(99, 116, 129);
    public static final Color DANGER = new Color(198, 57, 57);

    private UiTheme() {
    }

    public static JPanel page(String title, String subtitle) {
        JPanel panel = new JPanel();
        panel.setBackground(BACKGROUND);
        panel.setBorder(new EmptyBorder(20, 24, 24, 24));
        panel.setLayout(new java.awt.BorderLayout(0, 16));

        JPanel header = new JPanel(new java.awt.GridLayout(0, 1, 0, 4));
        header.setOpaque(false);
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(TEXT);
        JLabel subtitleLabel = new JLabel(subtitle);
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitleLabel.setForeground(MUTED);
        header.add(titleLabel);
        header.add(subtitleLabel);
        panel.add(header, java.awt.BorderLayout.NORTH);
        return panel;
    }

    public static JPanel card() {
        JPanel panel = new JPanel();
        panel.setBackground(SURFACE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                new EmptyBorder(16, 16, 16, 16)
        ));
        return panel;
    }

    public static JLabel label(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        label.setForeground(TEXT);
        return label;
    }

    public static JTextField textField() {
        JTextField field = new JTextField();
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                new EmptyBorder(7, 8, 7, 8)
        ));
        return field;
    }

    public static JPasswordField passwordField() {
        JPasswordField field = new JPasswordField();
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        field.setBorder(new EmptyBorder(7, 8, 7, 8));
        return field;
    }

    public static JComponent passwordFieldWithToggle(JPasswordField field) {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(SURFACE);
        wrapper.setBorder(BorderFactory.createLineBorder(BORDER));

        char defaultEchoChar = field.getEchoChar();
        JButton toggleButton = new JButton(new EyeIcon(false));
        toggleButton.setToolTipText("Lihat password");
        toggleButton.setBorder(new EmptyBorder(0, 10, 0, 10));
        toggleButton.setFocusPainted(false);
        toggleButton.setContentAreaFilled(false);
        toggleButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        toggleButton.addActionListener(event -> {
            boolean visible = field.getEchoChar() != 0;
            field.setEchoChar(visible ? (char) 0 : defaultEchoChar);
            toggleButton.setIcon(new EyeIcon(visible));
            toggleButton.setToolTipText(visible ? "Sembunyikan password" : "Lihat password");
            field.requestFocusInWindow();
        });

        wrapper.add(field, BorderLayout.CENTER);
        wrapper.add(toggleButton, BorderLayout.EAST);
        return wrapper;
    }

    public static JTextArea textArea(int rows) {
        JTextArea area = new JTextArea(rows, 20);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        area.setBorder(new EmptyBorder(8, 8, 8, 8));
        return area;
    }

    public static JScrollPane scroll(Component component) {
        JScrollPane scrollPane = new JScrollPane(component);
        scrollPane.setBorder(BorderFactory.createLineBorder(BORDER));
        scrollPane.getViewport().setBackground(SURFACE);
        return scrollPane;
    }

    public static JButton primaryButton(String text) {
        JButton button = baseButton(text);
        button.setBackground(PRIMARY);
        button.setForeground(Color.WHITE);
        return button;
    }

    public static JButton secondaryButton(String text) {
        JButton button = baseButton(text);
        button.setBackground(new Color(233, 241, 244));
        button.setForeground(TEXT);
        return button;
    }

    public static JButton dangerButton(String text) {
        JButton button = baseButton(text);
        button.setBackground(DANGER);
        button.setForeground(Color.WHITE);
        return button;
    }

    public static void table(JTable table) {
        table.setRowHeight(30);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setForeground(TEXT);
        table.setGridColor(new Color(235, 240, 242));
        table.setSelectionBackground(new Color(207, 235, 236));
        table.setSelectionForeground(TEXT);
        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 12));
        header.setBackground(new Color(229, 239, 242));
        header.setForeground(TEXT);
    }

    public static GridBagConstraints constraints(int x, int y) {
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = x;
        constraints.gridy = y;
        constraints.insets = new Insets(4, 4, 8, 4);
        constraints.anchor = GridBagConstraints.WEST;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.weightx = 1;
        return constraints;
    }

    public static void setFixedWidth(JComponent component, int width) {
        component.setPreferredSize(new java.awt.Dimension(width, component.getPreferredSize().height));
    }

    private static JButton baseButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(9, 14, 9, 14));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    private static final class EyeIcon implements Icon {
        private final boolean slashed;

        private EyeIcon(boolean slashed) {
            this.slashed = slashed;
        }

        @Override
        public int getIconWidth() {
            return 18;
        }

        @Override
        public int getIconHeight() {
            return 18;
        }

        @Override
        public void paintIcon(Component component, Graphics graphics, int x, int y) {
            Graphics2D g2 = (Graphics2D) graphics.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(MUTED);
            g2.setStroke(new BasicStroke(1.7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            int centerY = y + 9;
            g2.drawArc(x + 1, centerY - 6, 16, 12, 0, 180);
            g2.drawArc(x + 1, centerY - 6, 16, 12, 180, 180);
            g2.fillOval(x + 7, centerY - 2, 4, 4);
            if (slashed) {
                g2.drawLine(x + 3, y + 15, x + 15, y + 3);
            }
            g2.dispose();
        }
    }
}
