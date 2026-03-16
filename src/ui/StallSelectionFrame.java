package ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;

public class StallSelectionFrame extends JFrame {

    private final String studentId;
    private final String studentName;

    public StallSelectionFrame(String id) {
        this(id, id);
    }

    public StallSelectionFrame(String id, String studentName) {
        studentId = id;
        this.studentName = studentName;
        setTitle("Select Stall");
        setSize(760, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setContentPane(buildContent());
        setVisible(true);
    }

    private JPanel buildContent() {
        JPanel root = UITheme.createPagePanel();
        root.setLayout(new BorderLayout(0, 18));

        JPanel header = UITheme.createCardPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.add(UITheme.createTitle("Choose a stall"));
        header.add(Box.createVerticalStrut(8));
        header.add(UITheme.createSubtitle("Pick where you want to order from."));
        header.add(Box.createVerticalStrut(18));
        JButton backBtn = UITheme.createSecondaryButton("Back");
        backBtn.addActionListener(e -> {
            new StudentDashboardFrame(studentId, studentName);
            dispose();
        });
        header.add(backBtn);

        JPanel grid = new JPanel(new GridLayout(3, 2, 16, 16));
        grid.setOpaque(false);

        String[] stalls = {
                "Mingos",
                "Hangyo",
                "Break Time",
                "Surf & Turf",
                "Falcon",
                "Cake Boutique"
        };

        for (String stall : stalls) {
            JButton stallButton = createStallButton(stall);
            stallButton.addActionListener(e -> {
                new MenuFrame(studentId, studentName, stall);
                dispose();
            });
            grid.add(stallButton);
        }

        root.add(header, BorderLayout.NORTH);
        root.add(grid, BorderLayout.CENTER);
        return root;
    }

    private JButton createStallButton(String stall) {
        JButton button = new JButton(stall);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setFont(new Font("Segoe UI", Font.BOLD, 18));
        button.setBackground(UITheme.CARD_BACKGROUND);
        button.setForeground(UITheme.TEXT_PRIMARY);
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(UITheme.BORDER, 1, true),
                new EmptyBorder(24, 28, 24, 28)
        ));
        button.setToolTipText("Open the menu and add items to cart.");
        return button;
    }
}
