
package com.autoxpress;

import javax.swing.*;
import java.awt.*;

public class Dashboard extends JFrame {

    private static final Color NAVY = new Color(30, 58, 95);
    private static final Color PAGE_BACKGROUND = new Color(246, 247, 249);
    private static final Color CARD_TOP = new Color(255, 255, 255);
    private static final Color CARD_BOTTOM = new Color(201, 220, 239);
    private static final Color CARD_BORDER = new Color(129, 151, 171);
    private static final Color TEXT = new Color(29, 35, 42);

    public Dashboard() {

        setTitle("AutoXpress Management System");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(PAGE_BACKGROUND);

        // HEADER
        JPanel header = new JPanel(new GridBagLayout());
        header.setBackground(NAVY);
        header.setPreferredSize(new Dimension(900, 105));

        JLabel title = new JLabel("AUTOXPRESS MANAGEMENT SYSTEM");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Arial", Font.BOLD, 30));

        header.add(title);

        // WELCOME MESSAGE
        JLabel welcome = new JLabel(
                "Welcome to AutoXpress! Select a module to continue.",
                SwingConstants.CENTER
        );

        welcome.setFont(new Font("Arial", Font.BOLD, 18));
        welcome.setForeground(TEXT);
        welcome.setOpaque(true);
        welcome.setBackground(new Color(242, 242, 242));
        welcome.setBorder(BorderFactory.createEmptyBorder(3, 0, 4, 0));
        welcome.setPreferredSize(new Dimension(900, 35));

        // MENU PANEL
        JPanel menuPanel = new JPanel(new GridLayout(3, 2, 20, 20));

        menuPanel.setBorder(
                BorderFactory.createEmptyBorder(39, 50, 39, 50)
        );

        menuPanel.setBackground(PAGE_BACKGROUND);

        // CREATE MODULE BUTTONS
        JButton inventoryButton = new ModuleButton("Inventory Management");
        JButton salesButton = new ModuleButton("Sales Management");
        JButton customersButton = new ModuleButton("Customer Management");
        JButton clinicButton = new ModuleButton("Tire Clinic");
        JButton suppliersButton = new ModuleButton("Suppliers & Imports");
        JButton reportsButton = new ModuleButton("Reports");

        // MODULE BUTTON ACTIONS
        inventoryButton.addActionListener(e ->
                showWebApplicationMessage("Inventory Management")
        );

        salesButton.addActionListener(e ->
                showWebApplicationMessage("Sales Management")
        );

        customersButton.addActionListener(e ->
                showWebApplicationMessage("Customer Management")
        );

        clinicButton.addActionListener(e ->
                showWebApplicationMessage("Tire Clinic")
        );

        suppliersButton.addActionListener(e ->
                showWebApplicationMessage("Suppliers & Imports")
        );

        reportsButton.addActionListener(e ->
                showWebApplicationMessage("Reports")
        );

        // ADD BUTTONS TO MENU
        JButton[] buttons = {
                inventoryButton,
                salesButton,
                customersButton,
                clinicButton,
                suppliersButton,
                reportsButton
        };

        for (JButton button : buttons) {
            styleModuleButton(button);
            menuPanel.add(button);
        }

        // CENTER CONTENT
        JPanel contentPanel = new JPanel(new BorderLayout());

        contentPanel.add(welcome, BorderLayout.NORTH);
        contentPanel.add(menuPanel, BorderLayout.CENTER);

        // FOOTER
        JLabel footer = new JLabel(
                "AutoXpress Uganda Limited",
                SwingConstants.CENTER
        );

        footer.setForeground(new Color(82, 89, 96));
        footer.setFont(new Font("Arial", Font.PLAIN, 13));

        footer.setBorder(
                BorderFactory.createEmptyBorder(7, 10, 13, 10)
        );

        // ADD COMPONENTS
        mainPanel.add(header, BorderLayout.NORTH);
        mainPanel.add(contentPanel, BorderLayout.CENTER);
        mainPanel.add(footer, BorderLayout.SOUTH);

        add(mainPanel);
    }

    // DISPLAY MESSAGE
    private void showWebApplicationMessage(String moduleName) {

        JOptionPane.showMessageDialog(
                this,
                moduleName + " is available in the AutoXpress Spring Boot web application.",
                moduleName,
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    // STYLE MODULE BUTTONS
    private void styleModuleButton(JButton button) {

        button.setFont(new Font("Arial", Font.BOLD, 20));
        button.setForeground(TEXT);
        button.setFocusPainted(false);
        button.setContentAreaFilled(false);
        button.setOpaque(false);
        button.setBorder(new ModuleButtonBorder());
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setMargin(new Insets(0, 12, 0, 12));

        button.addMouseListener(new java.awt.event.MouseAdapter() {

            @Override
            public void mouseEntered(java.awt.event.MouseEvent event) {
                button.putClientProperty("hover", Boolean.TRUE);
                button.repaint();
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent event) {
                button.putClientProperty("hover", Boolean.FALSE);
                button.repaint();
            }

            @Override
            public void mousePressed(java.awt.event.MouseEvent event) {
                button.putClientProperty("pressed", Boolean.TRUE);
                button.repaint();
            }

            @Override
            public void mouseReleased(java.awt.event.MouseEvent event) {
                button.putClientProperty("pressed", Boolean.FALSE);
                button.repaint();
            }
        });
    }

    // CUSTOM MODULE BUTTON
    private static class ModuleButton extends JButton {

        private ModuleButton(String text) {
            super(text);
        }

        @Override
        protected void paintComponent(Graphics graphics) {

            Graphics2D g2 = (Graphics2D) graphics.create();

            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            g2.setRenderingHint(
                    RenderingHints.KEY_TEXT_ANTIALIASING,
                    RenderingHints.VALUE_TEXT_ANTIALIAS_ON
            );

            boolean hover = Boolean.TRUE.equals(
                    getClientProperty("hover")
            );

            boolean pressed = Boolean.TRUE.equals(
                    getClientProperty("pressed")
            );

            Color top = pressed
                    ? new Color(185, 207, 229)
                    : hover ? new Color(247, 251, 255) : CARD_TOP;

            Color bottom = pressed
                    ? new Color(168, 194, 219)
                    : hover ? new Color(183, 210, 235) : CARD_BOTTOM;

            g2.setPaint(
                    new GradientPaint(
                            0, 0, top,
                            0, getHeight(), bottom
                    )
            );

            g2.fillRect(0, 0, getWidth(), getHeight());

            g2.setColor(
                    new Color(255, 255, 255, hover ? 115 : 80)
            );

            g2.fillRect(
                    1, 1,
                    getWidth() - 2,
                    Math.max(1, getHeight() / 2)
            );

            g2.setFont(getFont());
            g2.setColor(getForeground());

            FontMetrics metrics = g2.getFontMetrics();

            int textX = (getWidth() -
                    metrics.stringWidth(getText())) / 2;

            int textY = (getHeight() -
                    metrics.getHeight()) / 2 +
                    metrics.getAscent();

            g2.drawString(getText(), textX, textY);

            g2.dispose();
        }
    }

    // CUSTOM BUTTON BORDER
    private static class ModuleButtonBorder
            extends javax.swing.border.AbstractBorder {

        @Override
        public void paintBorder(
                Component component,
                Graphics graphics,
                int x,
                int y,
                int width,
                int height) {

            JButton button = (JButton) component;

            Graphics2D g2 = (Graphics2D) graphics.create();

            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            boolean hover = Boolean.TRUE.equals(
                    button.getClientProperty("hover")
            );

            g2.setColor(
                    hover ? new Color(67, 105, 143) : CARD_BORDER
            );

            g2.drawRect(x, y, width - 1, height - 1);

            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(Component component) {
            return new Insets(1, 1, 1, 1);
        }
    }

    // MAIN METHOD
    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            Dashboard dashboard = new Dashboard();
            dashboard.setVisible(true);
        });
    }
}
