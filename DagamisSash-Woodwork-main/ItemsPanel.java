import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;

public class ItemsPanel extends JPanel {
    private JTable table;
    private DefaultTableModel model;
    private JTextField txtSearch;
    private JComboBox<String> categoryDropdown;
    private JButton addBtn;
    private CategoriesPanel categoriesPanel;

    private ArrayList<Item> items = new ArrayList<>();
    private int nextId = 1;

    // --- ITEM CLASS ---
    public static class Item {
        int id;
        String name;
        String category;
        double price;
        int stock;

        public Item(int id, String name, String category, double price, int stock) {
            this.id = id;
            this.name = name;
            this.category = category;
            this.price = price;
            this.stock = stock;
        }
    }

    public ItemsPanel(CategoriesPanel categoriesPanel) {
        this.categoriesPanel = categoriesPanel;
        setLayout(new BorderLayout(20, 20));
        setBackground(new Color(242, 245, 249));

        // --- TITLE BAR ---
        JPanel titleBar = new JPanel(new BorderLayout());
        titleBar.setBackground(new Color(242, 245, 249));
        titleBar.setBorder(new EmptyBorder(10, 20, 0, 20));

        JLabel title = new JLabel("Items Management");
        title.setFont(new Font("Segoe UI Semibold", Font.BOLD, 28));
        title.setForeground(new Color(55, 71, 79));

        titleBar.add(title, BorderLayout.WEST);

        // --- TOOLBAR ---
        JPanel toolBarPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        toolBarPanel.setBackground(Color.WHITE);
        toolBarPanel.setBorder(new CompoundBorder(
                new MatteBorder(0, 0, 1, 0, new Color(230, 230, 230)),
                new EmptyBorder(10, 20, 10, 20)
        ));

        txtSearch = new JTextField(25);
        txtSearch.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtSearch.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
                "Search Item Name",
                TitledBorder.LEFT, TitledBorder.TOP,
                new Font("Segoe UI", Font.PLAIN, 12),
                new Color(100, 100, 100)
        ));
        toolBarPanel.add(txtSearch);

        JLabel lblCategory = new JLabel("Category Filter:");
        lblCategory.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        toolBarPanel.add(lblCategory);

        categoryDropdown = new JComboBox<>();
        categoryDropdown.setPreferredSize(new Dimension(150, 30));
        toolBarPanel.add(categoryDropdown);

        addBtn = new JButton("Add New Item");
        addBtn.setPreferredSize(new Dimension(150, 40));
        addBtn.setFont(new Font("Segoe UI Semibold", Font.BOLD, 14));
        addBtn.setBackground(new Color(76, 175, 80));
        addBtn.setForeground(Color.WHITE);
        addBtn.setFocusPainted(false);
        toolBarPanel.add(addBtn);

        JPanel topWrapper = new JPanel(new BorderLayout());
        topWrapper.add(titleBar, BorderLayout.NORTH);
        topWrapper.add(toolBarPanel, BorderLayout.SOUTH);
        add(topWrapper, BorderLayout.NORTH);

        // --- TABLE SETUP ---
        String[] columns = {"Name", "Category", "Details", "Edit", "Delete"};
        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return col >= 2;
            }
        };

        table = new JTable(model);
        table.setRowHeight(40);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setSelectionBackground(new Color(227, 242, 253));
        table.setSelectionForeground(Color.BLACK);

        table.getTableHeader().setBackground(new Color(69, 90, 100));
        table.getTableHeader().setForeground(Color.WHITE);
        table.getTableHeader().setFont(new Font("Segoe UI Semibold", Font.BOLD, 14));

        // BUTTONS
        table.getColumn("Details").setCellRenderer(new ButtonRenderer("View", new Color(120, 144, 156)));
        table.getColumn("Edit").setCellRenderer(new ButtonRenderer("Edit", new Color(33, 150, 243)));
        table.getColumn("Delete").setCellRenderer(new ButtonRenderer("Delete", new Color(244, 67, 54)));

        table.getColumn("Details").setCellEditor(new ButtonEditor(new JTextField(), "View", e -> showItemDetails(table.getSelectedRow()), new Color(120, 144, 156)));
        table.getColumn("Edit").setCellEditor(new ButtonEditor(new JTextField(), "Edit", e -> editItem(table.getSelectedRow()), new Color(33, 150, 243)));
        table.getColumn("Delete").setCellEditor(new ButtonEditor(new JTextField(), "Delete", e -> deleteItem(table.getSelectedRow()), new Color(244, 67, 54)));

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(new EmptyBorder(10, 20, 20, 20));
        add(scroll, BorderLayout.CENTER);

        // Load categories and data
        loadCategories();

        for (DataStorage.Item dsItem : DataStorage.Items) {
            items.add(new Item(nextId++, dsItem.getName(), dsItem.getCategory(), dsItem.getPrice(), dsItem.getStock()));
        }

        loadItems();

        addBtn.addActionListener(e -> showAddItemModal());
        txtSearch.addKeyListener(new KeyAdapter() {
            public void keyReleased(KeyEvent e) {
                searchItems(txtSearch.getText());
            }
        });
        categoryDropdown.addActionListener(e -> filterItems());
    }

    // --- LOAD DATA ---
    public void loadCategories() {
        categoryDropdown.removeAllItems();
        categoryDropdown.addItem("All Categories");
        for (String cat : categoriesPanel.getCategories()) {
            categoryDropdown.addItem(cat);
        }
    }

    private void loadItems() {
        model.setRowCount(0);
        for (Item item : items) {
            model.addRow(new Object[]{item.name, item.category, "View", "Edit", "Delete"});
        }
    }

    private void filterItems() {
        searchItems(txtSearch.getText());
    }

    private void searchItems(String query) {
        query = query.toLowerCase();
        String selectedCategory = (String) categoryDropdown.getSelectedItem();
        boolean filterByCategory = selectedCategory != null && !selectedCategory.equals("All Categories");

        model.setRowCount(0);

        for (Item item : items) {
            boolean matchesName = item.name.toLowerCase().contains(query);
            boolean matchesCategory = !filterByCategory || item.category.equals(selectedCategory);

            if (matchesName && matchesCategory) {
                model.addRow(new Object[]{item.name, item.category, "View", "Edit", "Delete"});
            }
        }
    }

    // --- MODAL CREATION HELPER ---
    private JDialog createModernDialog(String title, Color bgColor, int width, int height) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), title, true);
        dialog.setSize(width, height);
        dialog.setUndecorated(true);
        dialog.setLocationRelativeTo(this);

        // --- Rounded Panel for shadow effect ---
        JPanel panel = new JPanel();
        panel.setBackground(bgColor);
        panel.setBorder(new CompoundBorder(
                new LineBorder(new Color(0, 0, 0, 50), 1, true),
                new EmptyBorder(15, 15, 15, 15)
        ));
        panel.setLayout(new BorderLayout());
        dialog.setContentPane(panel);

        // --- Draggable ---
        final Point[] mouseDownCompCoords = {null};
        panel.addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent e) {
                mouseDownCompCoords[0] = e.getPoint();
            }
        });
        panel.addMouseMotionListener(new MouseMotionAdapter() {
            public void mouseDragged(MouseEvent e) {
                Point currCoords = e.getLocationOnScreen();
                dialog.setLocation(currCoords.x - mouseDownCompCoords[0].x,
                                   currCoords.y - mouseDownCompCoords[0].y);
            }
        });

        // --- Animation: slide-down + fade-in ---
        dialog.setOpacity(0f);
        Point start = new Point(dialog.getX(), dialog.getY() - 50);
        Point end = dialog.getLocation();
        Timer timer = new Timer(10, null);
        timer.addActionListener(new ActionListener() {
            float opacity = 0f;
            int steps = 20;
            int step = 0;
            @Override
            public void actionPerformed(ActionEvent e) {
                step++;
                opacity = Math.min(1f, step / (float) steps);
                dialog.setOpacity(opacity);
                int y = start.y + (int)((end.y - start.y) * (step / (float)steps));
                dialog.setLocation(end.x, y);
                if (step >= steps) timer.stop();
            }
        });
        timer.start();

        return dialog;
    }

    // --- ADD ITEM MODAL ---
    private void showAddItemModal() {
        JDialog dialog = createModernDialog("Add New Item", new Color(255, 250, 240), 400, 350);

        JPanel content = new JPanel(new GridLayout(0, 1, 15, 15));
        content.setOpaque(false);
        content.setBorder(new EmptyBorder(10, 10, 10, 10));

        JTextField nameField = new JTextField();
        JComboBox<String> categoryBox = new JComboBox<>();
        JTextField priceField = new JTextField();
        for (String cat : categoriesPanel.getCategories()) categoryBox.addItem(cat);

        content.add(new JLabel("Item Name:"));
        content.add(nameField);
        content.add(new JLabel("Category:"));
        content.add(categoryBox);
        content.add(new JLabel("Price:"));
        content.add(priceField);

        JButton addButton = new JButton("Add Item");
        addButton.setBackground(new Color(76, 175, 80));
        addButton.setForeground(Color.WHITE);
        addButton.setFont(new Font("Segoe UI Semibold", Font.BOLD, 14));
        addButton.addActionListener(e -> {
            try {
                String name = nameField.getText().trim();
                String category = (String) categoryBox.getSelectedItem();
                double price = Double.parseDouble(priceField.getText().trim());
                if (!name.isEmpty() && category != null) {
                    items.add(new Item(nextId++, name, category, price, 5));
                    loadItems();
                    dialog.dispose();
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Invalid price.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        JButton cancelBtn = new JButton("Cancel");
        cancelBtn.setBackground(new Color(200, 50, 50));
        cancelBtn.setForeground(Color.WHITE);
        cancelBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        cancelBtn.addActionListener(e -> dialog.dispose());

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        bottom.setOpaque(false);
        bottom.add(addButton);
        bottom.add(cancelBtn);

        dialog.getContentPane().add(content, BorderLayout.CENTER);
        dialog.getContentPane().add(bottom, BorderLayout.SOUTH);

        dialog.setVisible(true);
    }

    // --- EDIT ITEM MODAL ---
    private void editItem(int row) {
        if (row < 0 || row >= items.size()) return;
        Item item = items.get(row);

        JDialog dialog = createModernDialog("Edit Item", new Color(240, 248, 255), 400, 300);

        JPanel content = new JPanel(new GridLayout(0, 1, 15, 15));
        content.setOpaque(false);
        content.setBorder(new EmptyBorder(10, 10, 10, 10));

        JComboBox<String> categoryBox = new JComboBox<>();
        JTextField priceField = new JTextField(String.valueOf(item.price));
        for (String cat : categoriesPanel.getCategories()) categoryBox.addItem(cat);
        categoryBox.setSelectedItem(item.category);

        content.add(new JLabel("Category:"));
        content.add(categoryBox);
        content.add(new JLabel("Price:"));
        content.add(priceField);

        JButton saveBtn = new JButton("Save Changes");
        saveBtn.setBackground(new Color(33, 150, 243));
        saveBtn.setForeground(Color.WHITE);
        saveBtn.setFont(new Font("Segoe UI Semibold", Font.BOLD, 14));
        saveBtn.addActionListener(e -> {
            try {
                item.category = (String) categoryBox.getSelectedItem();
                item.price = Double.parseDouble(priceField.getText().trim());
                loadItems();
                dialog.dispose();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Invalid price.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        JButton cancelBtn = new JButton("Cancel");
        cancelBtn.setBackground(new Color(200, 50, 50));
        cancelBtn.setForeground(Color.WHITE);
        cancelBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        cancelBtn.addActionListener(e -> dialog.dispose());

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        bottom.setOpaque(false);
        bottom.add(saveBtn);
        bottom.add(cancelBtn);

        dialog.getContentPane().add(content, BorderLayout.CENTER);
        dialog.getContentPane().add(bottom, BorderLayout.SOUTH);

        dialog.setVisible(true);
    }

    // --- VIEW DETAILS MODAL ---
    private void showItemDetails(int row) {
        if (row < 0 || row >= items.size()) return;
        Item item = items.get(row);

        JDialog dialog = createModernDialog("Item Details", new Color(245, 255, 250), 400, 280);

        JPanel card = new JPanel();
        card.setLayout(new GridLayout(0, 1, 10, 10));
        card.setBorder(new EmptyBorder(20, 20, 20, 20));
        card.setOpaque(false);

        JLabel nameLabel = new JLabel("Name: " + item.name);
        JLabel categoryLabel = new JLabel("Category: " + item.category);
        JLabel priceLabel = new JLabel("Price: ₱" + item.price);
        JLabel stockLabel = new JLabel("Stock: " + item.stock);

        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        categoryLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        priceLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        stockLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        card.add(nameLabel);
        card.add(categoryLabel);
        card.add(priceLabel);
        card.add(stockLabel);

        JButton close = new JButton("Close");
        close.setBackground(new Color(69, 90, 100));
        close.setForeground(Color.WHITE);
        close.setFont(new Font("Segoe UI Semibold", Font.BOLD, 14));
        close.addActionListener(e -> dialog.dispose());

        JPanel bottom = new JPanel();
        bottom.setOpaque(false);
        bottom.add(close);

        dialog.getContentPane().add(card, BorderLayout.CENTER);
        dialog.getContentPane().add(bottom, BorderLayout.SOUTH);

        dialog.setVisible(true);
    }

    // --- BUTTON RENDERER ---
    private static class ButtonRenderer extends JButton implements TableCellRenderer {
        public ButtonRenderer(String text, Color bg) {
            setOpaque(true);
            setText(text);
            setBackground(bg);
            setForeground(Color.WHITE);
            setFont(new Font("Segoe UI", Font.BOLD, 12));
            setBorder(new EmptyBorder(5, 10, 5, 10));
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus, int row, int column) {
            return this;
        }
    }

    // --- BUTTON EDITOR ---
    private class ButtonEditor extends DefaultCellEditor {
        private JButton button;
        private ActionListener listener;

        public ButtonEditor(JTextField txt, String label, ActionListener act, Color bg) {
            super(txt);
            this.listener = act;

            button = new JButton(label);
            button.setOpaque(true);
            button.setBackground(bg);
            button.setForeground(Color.WHITE);
            button.setFont(new Font("Segoe UI", Font.BOLD, 12));
            button.setBorder(new EmptyBorder(5, 10, 5, 10));

            button.addActionListener(e -> {
                fireEditingStopped();
                listener.actionPerformed(e);
            });
        }

        @Override
        public Component getTableCellEditorComponent(JTable table, Object value,
                                                     boolean isSelected, int row, int col) {
            return button;
        }
    }

    // --- DELETE ITEM ---
    private void deleteItem(int row) {
        if (row >= 0 && row < items.size()) {
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Delete '" + items.get(row).name + "'?",
                    "Confirm Deletion",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE);

            if (confirm == JOptionPane.YES_OPTION) {
                items.remove(row);
                loadItems();
            }
        }
    }
}