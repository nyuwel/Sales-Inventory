import java.awt.*;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;

public class InventoryPanel extends JPanel {

    private JTable table;
    private DefaultTableModel model;
    private JTextField txtSearch;
    private JButton btnAddStock;
    private ArrayList<InventoryItem> items = new ArrayList<>();

    public InventoryPanel() {

        setLayout(new BorderLayout(20, 20));
        setBackground(new Color(242, 245, 249));

        // === TITLE BAR ===
        JPanel titleBar = new JPanel(new BorderLayout());
        titleBar.setBackground(new Color(242, 245, 249));
        titleBar.setBorder(new EmptyBorder(15, 20, 5, 20));

        JLabel title = new JLabel("Inventory");
        title.setFont(new Font("Segoe UI Semibold", Font.BOLD, 28));
        title.setForeground(new Color(45, 60, 70));

        titleBar.add(title, BorderLayout.WEST);
        add(titleBar, BorderLayout.NORTH);

        // === SEARCH + ADD STOCK PANEL ===
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 12));
        searchPanel.setBackground(Color.WHITE);

        txtSearch = new JTextField(25);
        txtSearch.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtSearch.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(180, 180, 180), 1, true),
                "Search Item or Category",
                TitledBorder.LEFT,
                TitledBorder.TOP,
                new Font("Segoe UI", Font.PLAIN, 12),
                new Color(120, 120, 120)
        ));

        JButton btnSearch = styledButton("Search", new Color(33, 150, 243));
        btnSearch.setPreferredSize(new Dimension(120, 43));

        btnAddStock = styledButton("Add Stock", new Color(76, 175, 80));
        btnAddStock.setPreferredSize(new Dimension(130, 43));

        // Hover effects
        installHover(btnSearch, new Color(30, 136, 229), new Color(33, 150, 243));
        installHover(btnAddStock, new Color(67, 160, 71), new Color(76, 175, 80));

        searchPanel.setBorder(new CompoundBorder(
                new MatteBorder(0, 0, 1, 0, new Color(220, 220, 220)),
                new EmptyBorder(10, 20, 10, 20)
        ));

        searchPanel.add(txtSearch);
        searchPanel.add(btnSearch);
        searchPanel.add(btnAddStock);

        add(searchPanel, BorderLayout.SOUTH);

        // === TABLE DESIGN ===
        String[] columns = {"Item Name", "Category", "Quantity"};
        model = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int col) { return false; }
        };

        table = new JTable(model);
        table.setRowHeight(34);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        table.getTableHeader().setFont(new Font("Segoe UI Semibold", Font.BOLD, 15));
        table.getTableHeader().setBackground(new Color(245, 245, 245));
        table.getTableHeader().setForeground(new Color(70, 70, 70));

        table.setSelectionBackground(new Color(200, 220, 250));
        table.setGridColor(new Color(230, 230, 230));

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(new CompoundBorder(
                new EmptyBorder(10, 20, 20, 20),
                new LineBorder(new Color(220, 220, 220), 1, true)
        ));

        add(scroll, BorderLayout.CENTER);

        // === LOAD SAMPLE DATA ===
        for (DataStorage.Item item : DataStorage.Items) {
            items.add(new InventoryItem(item.getName(), item.getCategory(), item.getStock()));
        }

        loadItems();

        // SEARCH ACTION
        btnSearch.addActionListener(e -> search());

        // ADD STOCK ACTION
        btnAddStock.addActionListener(e -> openAddStockDialog());
    }

    private JButton styledButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI Semibold", Font.BOLD, 14));
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(new LineBorder(bg.darker(), 1, true));
        return btn;
    }

    private void installHover(JButton btn, Color hover, Color normal) {
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) { btn.setBackground(hover); }
            public void mouseExited(java.awt.event.MouseEvent evt) { btn.setBackground(normal); }
        });
    }

    public void loadItems() {
        model.setRowCount(0);
        for (InventoryItem item : items) {
            model.addRow(new Object[]{item.name, item.category, item.quantity});
        }
    }

    private void search() {
        String query = txtSearch.getText().trim().toLowerCase();
        model.setRowCount(0);

        for (InventoryItem item : items) {
            if (item.name.toLowerCase().contains(query) ||
                item.category.toLowerCase().contains(query)) {

                model.addRow(new Object[]{
                    item.name,
                    item.category,
                    item.quantity
                });
            }
        }
    }

    // === ADD STOCK POPUP ===
    private void openAddStockDialog() {
        int row = table.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this,
                    "Please select an item first.",
                    "No Item Selected",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        String name = (String) model.getValueAt(row, 0);
        InventoryItem selectedItem = null;

        for (InventoryItem it : items) {
            if (it.name.equals(name)) {
                selectedItem = it;
                break;
            }
        }

        if (selectedItem == null) return;

        String amountStr = JOptionPane.showInputDialog(
                this,
                "Enter stock amount to add:",
                "Add Stock",
                JOptionPane.PLAIN_MESSAGE
        );

        if (amountStr == null) return;

        try {
            int amount = Integer.parseInt(amountStr);
            if (amount < 1) throw new NumberFormatException();

            selectedItem.quantity += amount;
            loadItems();

            JOptionPane.showMessageDialog(this,
                    "Stock added successfully!",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Invalid amount entered.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    // === MODEL CLASS ===
    static class InventoryItem {
        String name, category;
        int quantity;

        public InventoryItem(String name, String category, int quantity) {
            this.name = name;
            this.category = category;
            this.quantity = quantity;
        }
    }
}