package ui;

import service.OrderService;
import service.VendorService;

import javax.swing.*;
import java.awt.*;
import java.sql.ResultSet;

public class PaymentFrame extends JFrame {

    public PaymentFrame(String studentId, String vendor, int total) {
        this(studentId, studentId, vendor, total);
    }

    public PaymentFrame(String studentId, String studentName, String vendor, int total) {
        setTitle("Payment");
        setSize(560, 460);
        setLocationRelativeTo(null);
        setContentPane(buildContent(studentId, studentName, vendor, total));
        setVisible(true);
    }

    private JPanel buildContent(String studentId, String studentName, String vendor, int total) {
        JPanel root = UITheme.createPagePanel();
        root.setLayout(new GridBagLayout());

        JPanel card = UITheme.createCardPanel();
        card.setPreferredSize(new Dimension(400, 320));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        JButton backBtn = UITheme.createSecondaryButton("Back");
        JButton online = UITheme.createPrimaryButton("Pay online");
        JButton counter = UITheme.createSecondaryButton("Pay at counter");

        card.add(UITheme.createTitle("Choose payment"));
        card.add(Box.createVerticalStrut(8));
        card.add(UITheme.createSubtitle("Total payable: Rs " + total));
        card.add(Box.createVerticalStrut(28));
        card.add(backBtn);
        card.add(Box.createVerticalStrut(12));
        card.add(online);
        card.add(Box.createVerticalStrut(12));
        card.add(counter);
        card.add(Box.createVerticalGlue());

        backBtn.addActionListener(e -> {
            new CartFrame(studentId, studentName, vendor);
            dispose();
        });
        online.addActionListener(e -> handleOnlinePayment(studentId, studentName, vendor, total));
        counter.addActionListener(e -> placeOrder(studentId, studentName, vendor, total, "counter"));

        root.add(card);
        return root;
    }

    void handleOnlinePayment(String studentId, String studentName, String vendor, int total) {
        String upiId = fetchVendorUpiId(vendor);
        if (upiId == null || upiId.isBlank()) {
            JOptionPane.showMessageDialog(
                    this,
                    "This vendor has not configured a UPI ID yet."
            );
            return;
        }

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setPreferredSize(new Dimension(360, 240));

        JLabel title = new JLabel("Pay vendor using UPI");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel vendorLabel = new JLabel("Vendor: " + vendor);
        vendorLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        vendorLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextField upiField = UITheme.styleTextField(new JTextField(upiId));
        upiField.setEditable(false);
        upiField.setAlignmentX(Component.LEFT_ALIGNMENT);
        upiField.setMaximumSize(new Dimension(320, 42));

        JLabel amountLabel = new JLabel("Amount: Rs " + total);
        amountLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        amountLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextArea instructions = new JTextArea(
                "Open any UPI app, pay the exact amount to this UPI ID, then click Yes to confirm payment."
        );
        instructions.setWrapStyleWord(true);
        instructions.setLineWrap(true);
        instructions.setEditable(false);
        instructions.setOpaque(false);
        instructions.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        instructions.setAlignmentX(Component.LEFT_ALIGNMENT);
        instructions.setMaximumSize(new Dimension(320, 72));

        content.add(title);
        content.add(Box.createVerticalStrut(12));
        content.add(vendorLabel);
        content.add(Box.createVerticalStrut(12));
        content.add(UITheme.createSectionLabel("UPI ID"));
        content.add(Box.createVerticalStrut(6));
        content.add(upiField);
        content.add(Box.createVerticalStrut(12));
        content.add(amountLabel);
        content.add(Box.createVerticalStrut(12));
        content.add(instructions);

        int choice = JOptionPane.showConfirmDialog(
                this,
                content,
                "UPI Payment",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.INFORMATION_MESSAGE
        );

        if (choice == JOptionPane.YES_OPTION) {
            placeOrder(studentId, studentName, vendor, total, "online");
        }
    }

    private String fetchVendorUpiId(String vendor) {
        try {
            VendorService vendorService = new VendorService();
            ResultSet rs = vendorService.getVendorDetails(vendor);
            if (rs != null && rs.next()) {
                return rs.getString("upi_id");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    void placeOrder(String studentId, String studentName, String vendor, int total, String method) {
        int orderId = new OrderService().createOrder(studentId, vendor, total, method);
        if (orderId < 0) {
            JOptionPane.showMessageDialog(
                    this,
                    "Order could not be placed. Verify that the selected stall exists in the vendors table."
            );
            return;
        }

        JOptionPane.showMessageDialog(
                this,
                "Order placed\nToken: C" + orderId
        );
        MenuFrame.cart.clear();
        new StallSelectionFrame(studentId, studentName);
        dispose();
    }
}
