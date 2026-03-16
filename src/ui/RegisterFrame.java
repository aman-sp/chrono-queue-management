package ui;

import database.DBConnection;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;

public class RegisterFrame extends JFrame {

    private JTextField nameField;
    private JTextField idField;
    private JPasswordField passField;
    private final LoginFrame previousFrame;

    public RegisterFrame() {
        this(null);
    }

    public RegisterFrame(LoginFrame previousFrame) {
        this.previousFrame = previousFrame;
        setTitle("Register");
        setSize(600, 620);
        setLocationRelativeTo(null);
        setContentPane(buildContent());
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setVisible(true);
    }

    private JPanel buildContent() {
        JPanel root = UITheme.createPagePanel();
        root.setLayout(new GridBagLayout());

        JPanel card = UITheme.createCardPanel();
        card.setPreferredSize(new Dimension(460, 470));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        nameField = UITheme.styleTextField(new JTextField());
        idField = UITheme.styleTextField(new JTextField());
        passField = UITheme.stylePasswordField(new JPasswordField());

        JButton registerBtn = UITheme.createAccentButton("Register");
        JButton backBtn = UITheme.createSecondaryButton("Back");
        Dimension buttonSize = new Dimension(120, 36);
        backBtn.setPreferredSize(buttonSize);
        registerBtn.setPreferredSize(buttonSize);

        card.add(UITheme.createTitle("Create account"));
        card.add(Box.createVerticalStrut(8));
        card.add(UITheme.createSubtitle("Register as a student to start placing orders."));
        card.add(Box.createVerticalStrut(16));
        card.add(UITheme.createSectionLabel("Name"));
        card.add(Box.createVerticalStrut(4));
        card.add(nameField);
        card.add(Box.createVerticalStrut(10));
        card.add(UITheme.createSectionLabel("Student ID"));
        card.add(Box.createVerticalStrut(4));
        card.add(idField);
        card.add(Box.createVerticalStrut(10));
        card.add(UITheme.createSectionLabel("Password"));
        card.add(Box.createVerticalStrut(4));
        card.add(passField);
        card.add(Box.createVerticalStrut(18));

        JPanel actionRow = new JPanel(new GridLayout(1, 2, 12, 0));
        actionRow.setOpaque(false);
        actionRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        actionRow.add(backBtn);
        actionRow.add(registerBtn);
        card.add(actionRow);

        backBtn.addActionListener(e -> {
            if (previousFrame != null) {
                previousFrame.setVisible(true);
            } else {
                new LoginFrame();
            }
            dispose();
        });
        registerBtn.addActionListener(e -> register());
        root.add(card);
        return root;
    }

    void register() {
        try {
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement("INSERT INTO users VALUES(?,?,?,?)");

            ps.setString(1, idField.getText());
            ps.setString(2, nameField.getText());
            ps.setString(3, new String(passField.getPassword()));
            ps.setString(4, "student");

            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Registration successful");
            if (previousFrame != null) {
                previousFrame.setVisible(true);
            } else {
                new LoginFrame();
            }
            dispose();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
