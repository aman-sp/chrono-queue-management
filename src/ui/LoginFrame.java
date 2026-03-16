package ui;

import service.AuthService;

import javax.swing.*;
import java.awt.*;
import java.sql.ResultSet;

public class LoginFrame extends JFrame {

    private JTextField idField;
    private JPasswordField passField;

    public LoginFrame() {
        setTitle("Chrono Login");
        setSize(920, 560);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setContentPane(buildContent());
        setVisible(true);
    }

    private JPanel buildContent() {
        JPanel root = UITheme.createPagePanel();
        root.setLayout(new GridLayout(1, 2, 18, 0));

        JPanel hero = UITheme.createHeroPanel();
        hero.setLayout(new BorderLayout());
        hero.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));

        JPanel heroTop = new JPanel();
        heroTop.setOpaque(false);
        heroTop.setLayout(new BoxLayout(heroTop, BoxLayout.Y_AXIS));
        heroTop.setBorder(BorderFactory.createEmptyBorder(8, 18, 0, 24));

        JLabel brand = new JLabel("Chrono");
        brand.setFont(new Font("Segoe UI", Font.BOLD, 38));
        brand.setForeground(Color.WHITE);
        brand.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel punchline = new JLabel("Smart campus dining, without the queue.");
        punchline.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        punchline.setForeground(new Color(230, 239, 255));
        punchline.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextArea copy = new JTextArea("Browse stalls, build your cart, and place pickup orders from one clean dashboard.");
        copy.setWrapStyleWord(true);
        copy.setLineWrap(true);
        copy.setEditable(false);
        copy.setOpaque(false);
        copy.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        copy.setForeground(new Color(220, 232, 255));
        copy.setMaximumSize(new Dimension(360, 90));
        copy.setBorder(BorderFactory.createEmptyBorder(0, 18, 10, 24));

        heroTop.add(brand);
        heroTop.add(Box.createVerticalStrut(14));
        heroTop.add(punchline);

        hero.add(heroTop, BorderLayout.WEST);
        hero.add(copy, BorderLayout.SOUTH);

        JPanel shell = new JPanel(new GridBagLayout());
        shell.setOpaque(false);

        JPanel card = UITheme.createCardPanel();
        card.setPreferredSize(new Dimension(360, 420));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        idField = UITheme.styleTextField(new JTextField());
        passField = UITheme.stylePasswordField(new JPasswordField());

        JButton loginBtn = UITheme.createPrimaryButton("Login");
        JButton registerBtn = UITheme.createSecondaryButton("Create account");

        card.add(UITheme.createTitle("Welcome back"));
        card.add(Box.createVerticalStrut(8));
        card.add(UITheme.createSubtitle("Sign in as a student or vendor to access the campus canteen system."));
        card.add(Box.createVerticalStrut(26));
        card.add(UITheme.createSectionLabel("Enter the Login ID"));
        card.add(Box.createVerticalStrut(8));
        card.add(idField);
        card.add(Box.createVerticalStrut(16));
        card.add(UITheme.createSectionLabel("Password"));
        card.add(Box.createVerticalStrut(8));
        card.add(passField);
        card.add(Box.createVerticalGlue());
        card.add(loginBtn);
        card.add(Box.createVerticalStrut(12));
        card.add(registerBtn);

        loginBtn.addActionListener(e -> login());
        registerBtn.addActionListener(e -> {
            setVisible(false);
            new RegisterFrame(this);
        });

        shell.add(card);
        root.add(hero);
        root.add(shell);
        return root;
    }

    void login() {
        try {
            AuthService service = new AuthService();
            ResultSet rs = service.login(
                    idField.getText(),
                    new String(passField.getPassword())
            );

            if (rs.next()) {
                String role = rs.getString("role");
                String name = rs.getString("name");

                if (role.equals("student")) {
                    new StudentDashboardFrame(rs.getString("user_id"), name);
                } else {
                    new VendorDashboardFrame(name);
                }

                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Invalid login credentials");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
