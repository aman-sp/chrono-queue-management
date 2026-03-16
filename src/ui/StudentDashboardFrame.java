package ui;

import javax.swing.*;
import java.awt.*;

public class StudentDashboardFrame extends JFrame {

    private final String studentId;

    public StudentDashboardFrame(String id, String name) {
        studentId = id;
        setTitle("Chrono Dashboard");
        setSize(760, 480);
        setLocationRelativeTo(null);
        setContentPane(buildContent(name));
        setVisible(true);
    }

    private JPanel buildContent(String name) {
        JPanel root = UITheme.createPagePanel();
        root.setLayout(new BorderLayout(0, 18));

        JPanel hero = UITheme.createHeroPanel();
        hero.setLayout(new BorderLayout());
        hero.setPreferredSize(new Dimension(700, 170));
        hero.setBorder(BorderFactory.createEmptyBorder(28, 28, 28, 28));

        JPanel heroText = new JPanel();
        heroText.setOpaque(false);
        heroText.setLayout(new BoxLayout(heroText, BoxLayout.Y_AXIS));

        JLabel welcome = new JLabel("Welcome back, " + name);
        welcome.setFont(new Font("Segoe UI", Font.BOLD, 30));
        welcome.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel("Pick a stall, place an order, and collect it when it is ready.");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        subtitle.setForeground(new Color(228, 236, 255));

        heroText.add(welcome);
        heroText.add(Box.createVerticalStrut(8));
        heroText.add(subtitle);
        hero.add(heroText, BorderLayout.SOUTH);

        JPanel actions = new JPanel(new GridLayout(1, 2, 18, 0));
        actions.setOpaque(false);

        JPanel orderCard = UITheme.createCardPanel();
        orderCard.setLayout(new BoxLayout(orderCard, BoxLayout.Y_AXIS));
        orderCard.add(UITheme.createTitle("Start a new order"));
        orderCard.add(Box.createVerticalStrut(8));
        orderCard.add(UITheme.createSubtitle("Browse stalls, menus, and cart items in a cleaner flow."));
        orderCard.add(Box.createVerticalGlue());
        JButton orderBtn = UITheme.createPrimaryButton("Order now");
        orderCard.add(orderBtn);

        JPanel logoutCard = UITheme.createCardPanel();
        logoutCard.setLayout(new BoxLayout(logoutCard, BoxLayout.Y_AXIS));
        logoutCard.add(UITheme.createTitle("Exit session"));
        logoutCard.add(Box.createVerticalStrut(8));
        logoutCard.add(UITheme.createSubtitle("Return to the login screen."));
        logoutCard.add(Box.createVerticalGlue());
        JButton logoutBtn = UITheme.createSecondaryButton("Logout");
        logoutCard.add(logoutBtn);

        orderBtn.addActionListener(e -> {
            new StallSelectionFrame(studentId, name);
            dispose();
        });

        logoutBtn.addActionListener(e -> {
            new LoginFrame();
            dispose();
        });

        actions.add(orderCard);
        actions.add(logoutCard);
        root.add(hero, BorderLayout.NORTH);
        root.add(actions, BorderLayout.CENTER);
        return root;
    }
}
