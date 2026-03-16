package ui;

import service.MenuService;
import service.OrderService;
import service.VendorService;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;

public class VendorDashboardFrame extends JFrame {

    private final String vendorName;
    private final DefaultTableModel ordersModel;
    private final JTable ordersTable;
    private final DefaultTableModel menuModel;
    private final JTable menuTable;
    private final SimpleDateFormat timeFormat = new SimpleDateFormat("hh:mm a");
    private final JLabel todayRevenueLabel = UITheme.createTitle("Rs 0");
    private final JLabel weekRevenueLabel = UITheme.createTitle("Rs 0");
    private final JLabel totalRevenueLabel = UITheme.createTitle("Rs 0");
    private final JTextField upiIdField = UITheme.styleTextField(new JTextField());
    private final JLabel paymentHintLabel = UITheme.createSubtitle("No UPI ID saved");
    private final JPanel paymentPreviewPanel = new JPanel();

    public VendorDashboardFrame(String vendorName) {
        this.vendorName = vendorName;
        setTitle("Vendor Dashboard - " + vendorName);
        setSize(1020, 650);
        setLocationRelativeTo(null);

        ordersModel = new DefaultTableModel(new Object[]{
                "TOKEN",
                "STUDENT ID",
                "TOTAL PRICE",
                "PAYMENT TYPE",
                "ORDER TIME",
                "STATUS"
        }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        ordersTable = new JTable(ordersModel);
        UITheme.styleTable(ordersTable);
        ordersTable.setDefaultRenderer(Object.class, new StatusTableCellRenderer());

        menuModel = new DefaultTableModel(new Object[]{
                "ITEM ID",
                "ITEM NAME",
                "PRICE"
        }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        menuTable = new JTable(menuModel);
        UITheme.styleTable(menuTable);

        setContentPane(buildContent());
        loadOrders();
        loadMenu();
        loadRevenue();
        loadPaymentSettings();
        setVisible(true);
    }

    private JPanel buildContent() {
        JPanel root = UITheme.createPagePanel();
        root.setLayout(new BorderLayout(0, 18));

        JPanel header = UITheme.createCardPanel();
        header.setLayout(new BorderLayout());

        JPanel headerText = new JPanel();
        headerText.setOpaque(false);
        headerText.setLayout(new BoxLayout(headerText, BoxLayout.Y_AXIS));
        headerText.add(UITheme.createTitle("Vendor Dashboard - " + vendorName));
        headerText.add(Box.createVerticalStrut(8));
        headerText.add(UITheme.createSubtitle("Manage menu items, incoming orders, and revenue for your stall."));
        header.add(headerText, BorderLayout.CENTER);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tabs.addTab("Incoming Orders", buildOrdersPanel());
        tabs.addTab("Menu Management", buildMenuPanel());
        tabs.addTab("Revenue", buildRevenuePanel());
        tabs.addTab("Payment Settings", buildPaymentSettingsPanel());
        tabs.addChangeListener(e -> {
            int selectedIndex = tabs.getSelectedIndex();
            String selectedTitle = tabs.getTitleAt(selectedIndex);
            if ("Payment Settings".equals(selectedTitle)) {
                loadPaymentSettings();
            }
        });

        JButton logoutButton = UITheme.createSecondaryButton("Logout");
        logoutButton.addActionListener(e -> {
            new LoginFrame();
            dispose();
        });

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        footer.setOpaque(false);
        footer.add(logoutButton);

        root.add(header, BorderLayout.NORTH);
        root.add(tabs, BorderLayout.CENTER);
        root.add(footer, BorderLayout.SOUTH);
        return root;
    }

    private JPanel buildOrdersPanel() {
        JScrollPane scrollPane = new JScrollPane(ordersTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(UITheme.BORDER, 1, true));

        JPanel panel = UITheme.createCardPanel();
        panel.setLayout(new BorderLayout(0, 16));
        panel.add(scrollPane, BorderLayout.CENTER);

        JPanel actions = new JPanel(new GridLayout(1, 4, 12, 0));
        actions.setOpaque(false);

        JButton preparingButton = UITheme.createSecondaryButton("Mark Preparing");
        JButton readyButton = UITheme.createAccentButton("Mark Ready");
        JButton completedButton = UITheme.createSuccessButton("Mark Completed");
        JButton refreshButton = UITheme.createSecondaryButton("Refresh Orders");

        actions.add(preparingButton);
        actions.add(readyButton);
        actions.add(completedButton);
        actions.add(refreshButton);

        preparingButton.addActionListener(e -> updateSelectedOrder("Preparing"));
        readyButton.addActionListener(e -> updateSelectedOrder("Ready"));
        completedButton.addActionListener(e -> updateSelectedOrder("Completed"));
        refreshButton.addActionListener(e -> loadOrders());

        panel.add(actions, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildMenuPanel() {
        JScrollPane scrollPane = new JScrollPane(menuTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(UITheme.BORDER, 1, true));

        JPanel panel = UITheme.createCardPanel();
        panel.setLayout(new BorderLayout(0, 16));
        panel.add(scrollPane, BorderLayout.CENTER);

        JPanel actions = new JPanel(new GridLayout(1, 4, 12, 0));
        actions.setOpaque(false);

        JButton addButton = UITheme.createPrimaryButton("Add Food Item");
        JButton updatePriceButton = UITheme.createAccentButton("Update Price");
        JButton removeButton = UITheme.createSecondaryButton("Remove Item");
        JButton refreshMenuButton = UITheme.createSecondaryButton("Refresh Menu");

        actions.add(addButton);
        actions.add(updatePriceButton);
        actions.add(removeButton);
        actions.add(refreshMenuButton);

        addButton.addActionListener(e -> addMenuItem());
        updatePriceButton.addActionListener(e -> updateSelectedMenuPrice());
        removeButton.addActionListener(e -> removeSelectedMenuItem());
        refreshMenuButton.addActionListener(e -> loadMenu());

        panel.add(actions, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildRevenuePanel() {
        JPanel panel = UITheme.createPagePanel();
        panel.setLayout(new GridLayout(1, 3, 16, 0));
        panel.add(createRevenueCard("Today's Revenue", todayRevenueLabel));
        panel.add(createRevenueCard("This Week", weekRevenueLabel));
        panel.add(createRevenueCard("Total Income", totalRevenueLabel));
        return panel;
    }

    private JPanel buildPaymentSettingsPanel() {
        JPanel shell = UITheme.createPagePanel();
        shell.setLayout(new GridLayout(1, 2, 18, 0));

        JPanel formCard = UITheme.createCardPanel();
        formCard.setLayout(new BoxLayout(formCard, BoxLayout.Y_AXIS));
        formCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER, 1, true),
                BorderFactory.createEmptyBorder(34, 30, 30, 30)
        ));
        formCard.add(UITheme.createTitle("Payment Settings"));
        formCard.add(Box.createVerticalStrut(8));
        formCard.add(createWrappedInfoText("Use one UPI ID for direct vendor payment from the student app."));
        formCard.add(Box.createVerticalStrut(24));
        formCard.add(UITheme.createSectionLabel("UPI ID"));
        formCard.add(Box.createVerticalStrut(8));
        formCard.add(upiIdField);
        formCard.add(Box.createVerticalStrut(12));
        paymentHintLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        formCard.add(paymentHintLabel);
        formCard.add(Box.createVerticalGlue());

        JPanel actions = new JPanel(new GridLayout(1, 1, 0, 0));
        actions.setOpaque(false);
        JButton saveButton = UITheme.createPrimaryButton("Save UPI ID");
        saveButton.addActionListener(e -> savePaymentSettings());
        actions.add(saveButton);
        formCard.add(actions);

        JPanel previewCard = UITheme.createCardPanel();
        previewCard.setLayout(new BorderLayout(0, 18));
        previewCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER, 1, true),
                BorderFactory.createEmptyBorder(34, 30, 30, 30)
        ));

        JPanel previewHeader = new JPanel();
        previewHeader.setOpaque(false);
        previewHeader.setLayout(new BoxLayout(previewHeader, BoxLayout.Y_AXIS));
        previewHeader.add(UITheme.createTitle("Student Payment View"));
        previewHeader.add(Box.createVerticalStrut(8));
        previewHeader.add(createWrappedInfoText(
                "Students will see the vendor name, UPI ID, amount, and a payment confirmation step."
        ));

        paymentPreviewPanel.setOpaque(true);
        paymentPreviewPanel.setBackground(new Color(244, 247, 252));
        paymentPreviewPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER, 1, true),
                BorderFactory.createEmptyBorder(24, 24, 24, 24)
        ));
        paymentPreviewPanel.setLayout(new BoxLayout(paymentPreviewPanel, BoxLayout.Y_AXIS));

        JPanel previewMeta = new JPanel();
        previewMeta.setOpaque(false);
        previewMeta.setLayout(new BoxLayout(previewMeta, BoxLayout.Y_AXIS));
        JLabel previewVendor = UITheme.createSectionLabel("Vendor: " + vendorName);
        JLabel previewHint = UITheme.createSubtitle("Students complete payment in their UPI app and then confirm inside Chrono.");
        previewMeta.add(previewVendor);
        previewMeta.add(Box.createVerticalStrut(8));
        previewMeta.add(previewHint);

        previewCard.add(previewHeader, BorderLayout.NORTH);
        previewCard.add(paymentPreviewPanel, BorderLayout.CENTER);
        previewCard.add(previewMeta, BorderLayout.SOUTH);

        shell.add(formCard);
        shell.add(previewCard);
        return shell;
    }

    private JTextArea createWrappedInfoText(String text) {
        JTextArea info = new JTextArea(text);
        info.setWrapStyleWord(true);
        info.setLineWrap(true);
        info.setEditable(false);
        info.setOpaque(false);
        info.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        info.setForeground(UITheme.TEXT_MUTED);
        info.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        info.setAlignmentX(Component.LEFT_ALIGNMENT);
        return info;
    }

    private JPanel createRevenueCard(String heading, JLabel valueLabel) {
        JPanel card = UITheme.createCardPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.add(UITheme.createTitle(heading));
        card.add(Box.createVerticalStrut(12));
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 30));
        card.add(valueLabel);
        return card;
    }

    private void loadOrders() {
        ordersModel.setRowCount(0);
        try {
            OrderService orderService = new OrderService();
            ResultSet rs = orderService.getOrdersForVendor(vendorName);
            while (rs != null && rs.next()) {
                Timestamp createdAt = rs.getTimestamp("created_at");
                ordersModel.addRow(new Object[]{
                        "C" + rs.getInt("order_id"),
                        rs.getString("student_id"),
                        "Rs " + rs.getInt("total_price"),
                        rs.getString("payment_method"),
                        createdAt == null ? "-" : timeFormat.format(createdAt),
                        rs.getString("status")
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Unable to load orders.");
        }
    }

    private void loadMenu() {
        menuModel.setRowCount(0);
        try {
            MenuService menuService = new MenuService();
            ResultSet rs = menuService.getMenu(vendorName);
            while (rs != null && rs.next()) {
                menuModel.addRow(new Object[]{
                        rs.getInt("item_id"),
                        rs.getString("item_name"),
                        "Rs " + rs.getInt("price")
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Unable to load menu items.");
        }
    }

    private void loadRevenue() {
        OrderService orderService = new OrderService();
        todayRevenueLabel.setText("Rs " + orderService.getRevenueForVendor(vendorName, "today"));
        weekRevenueLabel.setText("Rs " + orderService.getRevenueForVendor(vendorName, "week"));
        totalRevenueLabel.setText("Rs " + orderService.getRevenueForVendor(vendorName, "all"));
    }

    private void loadPaymentSettings() {
        try {
            VendorService vendorService = new VendorService();
            ResultSet rs = vendorService.getVendorDetails(vendorName);
            if (rs != null && rs.next()) {
                upiIdField.setText(rs.getString("upi_id"));
                updatePaymentPreview();
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Unable to load payment settings.");
        }
    }

    private void updateSelectedOrder(String status) {
        int row = ordersTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select an order first.");
            return;
        }

        String token = ordersModel.getValueAt(row, 0).toString();
        int orderId = Integer.parseInt(token.substring(1));

        OrderService orderService = new OrderService();
        if (orderService.updateOrderStatus(orderId, status)) {
            loadOrders();
            loadRevenue();
        } else {
            JOptionPane.showMessageDialog(this, "Could not update order status.");
        }
    }

    private void addMenuItem() {
        JTextField itemNameField = UITheme.styleTextField(new JTextField());
        JTextField priceField = UITheme.styleTextField(new JTextField());

        JPanel form = new JPanel(new GridLayout(0, 1, 0, 8));
        form.add(new JLabel("Item Name"));
        form.add(itemNameField);
        form.add(new JLabel("Price"));
        form.add(priceField);

        int result = JOptionPane.showConfirmDialog(
                this,
                form,
                "Add Food Item",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result == JOptionPane.OK_OPTION) {
            try {
                String itemName = itemNameField.getText().trim();
                int price = Integer.parseInt(priceField.getText().trim());
                if (itemName.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Item name is required.");
                    return;
                }

                MenuService menuService = new MenuService();
                if (menuService.addMenuItem(vendorName, itemName, price)) {
                    loadMenu();
                } else {
                    JOptionPane.showMessageDialog(this, "Could not add menu item.");
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Enter a valid price.");
            }
        }
    }

    private void updateSelectedMenuPrice() {
        int row = menuTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a menu item first.");
            return;
        }

        String newPrice = JOptionPane.showInputDialog(this, "Enter new price:");
        if (newPrice == null || newPrice.trim().isEmpty()) {
            return;
        }

        try {
            int itemId = (int) menuModel.getValueAt(row, 0);
            int price = Integer.parseInt(newPrice.trim());
            MenuService menuService = new MenuService();
            if (menuService.updateMenuPrice(itemId, price)) {
                loadMenu();
            } else {
                JOptionPane.showMessageDialog(this, "Could not update price.");
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Enter a valid price.");
        }
    }

    private void removeSelectedMenuItem() {
        int row = menuTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a menu item first.");
            return;
        }

        int itemId = (int) menuModel.getValueAt(row, 0);
        MenuService menuService = new MenuService();
        if (menuService.removeMenuItem(itemId)) {
            loadMenu();
        } else {
            JOptionPane.showMessageDialog(this, "Could not remove menu item.");
        }
    }

    private void savePaymentSettings() {
        VendorService vendorService = new VendorService();
        if (vendorService.updatePaymentDetails(vendorName, upiIdField.getText().trim())) {
            updatePaymentPreview();
            JOptionPane.showMessageDialog(this, "UPI ID updated.");
        } else {
            JOptionPane.showMessageDialog(this, "Could not update UPI ID.");
        }
    }

    private void updatePaymentPreview() {
        String upiId = upiIdField.getText().trim();
        paymentPreviewPanel.removeAll();

        if (upiId.isEmpty()) {
            paymentHintLabel.setText("No UPI ID saved");
            JLabel emptyLabel = UITheme.createSubtitle("No UPI ID configured yet.");
            emptyLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
            paymentPreviewPanel.add(emptyLabel);
            paymentPreviewPanel.revalidate();
            paymentPreviewPanel.repaint();
            return;
        }

        paymentHintLabel.setText("Saved UPI ID: " + upiId);
        JLabel upiValue = new JLabel("UPI ID: " + upiId);
        upiValue.setFont(new Font("Segoe UI", Font.BOLD, 18));
        upiValue.setForeground(UITheme.TEXT_PRIMARY);
        upiValue.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel flowTitle = UITheme.createSectionLabel("Flow");
        flowTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        JTextArea flowText = createWrappedInfoText(
                "1. Student opens UPI app\n2. Pays exact amount\n3. Confirms payment in Chrono"
        );
        flowText.setForeground(UITheme.TEXT_PRIMARY);
        flowText.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));

        paymentPreviewPanel.add(upiValue);
        paymentPreviewPanel.add(Box.createVerticalStrut(14));
        paymentPreviewPanel.add(flowTitle);
        paymentPreviewPanel.add(Box.createVerticalStrut(6));
        paymentPreviewPanel.add(flowText);
        paymentPreviewPanel.revalidate();
        paymentPreviewPanel.repaint();
    }

    private static class StatusTableCellRenderer extends DefaultTableCellRenderer {

        @Override
        public Component getTableCellRendererComponent(
                JTable table,
                Object value,
                boolean isSelected,
                boolean hasFocus,
                int row,
                int column
        ) {
            Component component = super.getTableCellRendererComponent(
                    table, value, isSelected, hasFocus, row, column
            );

            if (isSelected) {
                component.setForeground(UITheme.TEXT_PRIMARY);
                component.setBackground(new Color(221, 233, 255));
                return component;
            }

            String status = table.getValueAt(row, 5).toString();
            component.setForeground(UITheme.TEXT_PRIMARY);

            if ("Completed".equalsIgnoreCase(status)) {
                component.setBackground(new Color(220, 245, 223));
            } else if ("Ready".equalsIgnoreCase(status)) {
                component.setBackground(new Color(255, 239, 221));
            } else {
                component.setBackground(Color.WHITE);
            }

            return component;
        }
    }
}
