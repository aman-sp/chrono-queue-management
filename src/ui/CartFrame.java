package ui;

import model.CartItem;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;

public class CartFrame extends JFrame {

    public CartFrame(String studentId, String vendor) {
        this(studentId, studentId, vendor);
    }

    public CartFrame(String studentId, String studentName, String vendor) {
        setTitle("Cart");
        setSize(640, 460);
        setLocationRelativeTo(null);
        setContentPane(buildContent(studentId, studentName, vendor));
        setVisible(true);
    }

    private JPanel buildContent(String studentId, String studentName, String vendor) {
        DefaultTableModel model = new DefaultTableModel();
        JTable table = new JTable(model);
        model.addColumn("Item");
        model.addColumn("Quantity");
        model.addColumn("Unit Price");
        model.addColumn("Total");
        UITheme.styleTable(table);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        table.getColumnModel().getColumn(0).setPreferredWidth(300);
        table.getColumnModel().getColumn(1).setPreferredWidth(90);
        table.getColumnModel().getColumn(2).setPreferredWidth(110);
        table.getColumnModel().getColumn(3).setPreferredWidth(110);

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        table.getColumnModel().getColumn(1).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(2).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(3).setCellRenderer(centerRenderer);

        int total = 0;
        for (CartItem c : MenuFrame.cart) {
            int lineTotal = c.price * c.qty;
            model.addRow(new Object[]{
                    c.name,
                    c.qty,
                    "Rs " + c.price,
                    "Rs " + lineTotal
            });
            total += lineTotal;
        }

        JPanel root = UITheme.createPagePanel();
        root.setLayout(new BorderLayout(0, 18));

        JPanel header = UITheme.createCardPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.add(UITheme.createTitle("Your cart"));
        header.add(Box.createVerticalStrut(8));
        header.add(UITheme.createSubtitle("Review items before choosing a payment method."));

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(UITheme.BORDER, 1, true));
        scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setPreferredSize(new Dimension(0, 220));

        JPanel content = UITheme.createCardPanel();
        content.setLayout(new BorderLayout(0, 16));
        content.add(scrollPane, BorderLayout.CENTER);

        JLabel totalLabel = UITheme.createTitle("Total: Rs " + total);
        totalLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));

        JPanel footer = new JPanel(new BorderLayout(12, 0));
        footer.setOpaque(false);
        footer.add(totalLabel, BorderLayout.WEST);

        JPanel actions = new JPanel(new GridLayout(1, 2, 12, 0));
        actions.setOpaque(false);
        JButton addMoreItems = UITheme.createSecondaryButton("Add more items");
        JButton checkout = UITheme.createAccentButton("Checkout");
        actions.add(addMoreItems);
        actions.add(checkout);
        footer.add(actions, BorderLayout.EAST);
        content.add(footer, BorderLayout.SOUTH);

        addMoreItems.addActionListener(e -> {
            new MenuFrame(studentId, studentName, vendor);
            dispose();
        });

        int finalTotal = total;
        checkout.addActionListener(e -> {
            new PaymentFrame(studentId, studentName, vendor, finalTotal);
            dispose();
        });

        root.add(header, BorderLayout.NORTH);
        root.add(content, BorderLayout.CENTER);
        return root;
    }
}
