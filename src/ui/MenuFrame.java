package ui;

import model.CartItem;
import service.MenuService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.ResultSet;
import java.util.ArrayList;

public class MenuFrame extends JFrame {

    static ArrayList<CartItem> cart = new ArrayList<>();

    private final JTable table;
    private final DefaultTableModel model;
    private final String studentId;
    private final String studentName;
    private final String vendor;

    public MenuFrame(String id, String vendor) {
        this(id, id, vendor);
    }

    public MenuFrame(String id, String studentName, String vendor) {
        studentId = id;
        this.studentName = studentName;
        this.vendor = vendor;

        setTitle(vendor + " Menu");
        setSize(760, 520);
        setLocationRelativeTo(null);

        model = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(model);
        model.addColumn("ID");
        model.addColumn("Item");
        model.addColumn("Price");
        UITheme.styleTable(table);
        table.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);

        setContentPane(buildContent());
        loadMenu();
        setVisible(true);
    }

    private JPanel buildContent() {
        JPanel root = UITheme.createPagePanel();
        root.setLayout(new BorderLayout(0, 18));

        JPanel header = UITheme.createCardPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.add(UITheme.createTitle(vendor));
        header.add(Box.createVerticalStrut(8));
        header.add(UITheme.createSubtitle("Fresh menu items ready for pickup ordering."));

        JScrollPane tableScroll = new JScrollPane(table);
        tableScroll.setBorder(BorderFactory.createLineBorder(UITheme.BORDER, 1, true));

        JPanel content = UITheme.createCardPanel();
        content.setLayout(new BorderLayout(0, 16));
        content.add(tableScroll, BorderLayout.CENTER);

        JPanel actions = new JPanel(new GridLayout(1, 2, 12, 0));
        actions.setOpaque(false);
        JButton backBtn = UITheme.createSecondaryButton("Back to stalls");
        JButton addBtn = UITheme.createPrimaryButton("Add to cart");
        actions.add(backBtn);
        actions.add(addBtn);
        content.add(actions, BorderLayout.SOUTH);

        backBtn.addActionListener(e -> {
            new StallSelectionFrame(studentId, studentName);
            dispose();
        });
        addBtn.addActionListener(e -> addToCart());

        root.add(header, BorderLayout.NORTH);
        root.add(content, BorderLayout.CENTER);
        return root;
    }

    void loadMenu() {
        try {
            MenuService service = new MenuService();
            ResultSet rs = service.getMenu(vendor);

            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("item_id"),
                        rs.getString("item_name"),
                        "Rs " + rs.getInt("price")
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    void addToCart() {
        int[] rows = table.getSelectedRows();
        if (rows.length == 0) {
            JOptionPane.showMessageDialog(this, "Select one or more items first");
            return;
        }

        for (int row : rows) {
            int id = (int) model.getValueAt(row, 0);
            String name = (String) model.getValueAt(row, 1);
            int price = Integer.parseInt(model.getValueAt(row, 2).toString().replace("Rs ", ""));
            addOrIncrementCartItem(id, name, price);
        }

        JOptionPane.showMessageDialog(this, rows.length + " item(s) added to cart");
        new CartFrame(studentId, studentName, vendor);
        dispose();
    }

    private void addOrIncrementCartItem(int id, String name, int price) {
        for (CartItem item : cart) {
            if (item.itemId == id) {
                item.qty++;
                return;
            }
        }
        cart.add(new CartItem(id, name, price, 1));
    }
}
