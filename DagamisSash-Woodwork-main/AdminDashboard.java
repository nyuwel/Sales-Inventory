    import java.awt.*;
    import java.awt.event.*;
    import java.text.NumberFormat;
    import java.text.SimpleDateFormat;
    import java.util.List;
    import java.util.Locale;
    import java.text.NumberFormat;
    import java.util.Locale;

    import javax.swing.*;
    import javax.swing.border.*;

    public class AdminDashboard extends JFrame {

        private CardLayout cardLayout;
        private JPanel mainPanel, sidebar, topNavbar;
        private JButton btnDashboard, btnInventory, btnItems, btnCategories, btnReports, btnEmployees, btnSettings, btnLogout;
        private JLabel titleLabel;

        private String username, role;

        private InventoryPanel inventoryPanel;
        private ReportsPanel reportsPanel;
        private CategoriesPanel categoriesPanel;
        private ItemsPanel itemsPanel;
        private EmployeePanel employeesPanel;

        // --- Dashboard UI components to update dynamically ---
        private JLabel lblTotalSales;
        private JLabel lblLowStock;
        private JLabel lblOutOfStock;
        private JLabel lblEmployeeCount;
        private JPanel topSellingListPanel;

        public AdminDashboard(String username, String role) {
            this.username = username;
            this.role = role;

            setTitle("Dagamis Sash and Woodwork - Admin Dashboard");
            setSize(1450, 850);
            setLocationRelativeTo(null);
            setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            setLayout(new BorderLayout());

            // ===== TOP NAVBAR =====
            topNavbar = new JPanel() {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g;
                    GradientPaint gp = new GradientPaint(0, 0, new Color(33, 150, 243),
                            getWidth(), 0, new Color(30, 136, 229));
                    g2.setPaint(gp);
                    g2.fillRect(0, 0, getWidth(), getHeight());
                }
            };
            topNavbar.setPreferredSize(new Dimension(1400, 70));
            topNavbar.setLayout(new BorderLayout());
            topNavbar.setBorder(new MatteBorder(0, 0, 3, 0, new Color(21, 101, 192)));

            titleLabel = new JLabel("Dashboard");
            titleLabel.setFont(new Font("Segoe UI Semibold", Font.PLAIN, 24));
            titleLabel.setForeground(Color.WHITE);
            titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 30, 0, 0));
            topNavbar.add(titleLabel, BorderLayout.WEST);

            JPanel profilePanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 15));
            profilePanel.setOpaque(false);
            JLabel userInfo = new JLabel(username + " | " + role + "  ");
            userInfo.setFont(new Font("Segoe UI", Font.PLAIN, 16));
            userInfo.setForeground(Color.WHITE);
            profilePanel.add(userInfo);
            topNavbar.add(profilePanel, BorderLayout.EAST); 

            add(topNavbar, BorderLayout.NORTH);

            // ===== SIDEBAR =====
            sidebar = new JPanel();
            sidebar.setPreferredSize(new Dimension(260, 740));
            sidebar.setBackground(new Color(28, 37, 48));
            sidebar.setLayout(new GridLayout(12, 1, 0, 2));
            sidebar.setBorder(new MatteBorder(0, 0, 0, 2, new Color(45, 57, 69)));

            btnDashboard = createSidebarButton("Dashboard");
            btnInventory = createSidebarButton("Inventory");
            btnItems = createSidebarButton("Items");
            btnCategories = createSidebarButton("Categories");
            btnReports = createSidebarButton("Reports");
            btnEmployees = createSidebarButton("Employee");
            btnSettings = createSidebarButton("Setting");
            btnLogout = createSidebarButton("Logout");

            sidebar.add(btnDashboard);
            sidebar.add(btnInventory);
            sidebar.add(btnItems);
            sidebar.add(btnCategories);
            sidebar.add(btnReports);
            sidebar.add(btnEmployees);
            sidebar.add(btnSettings);
            sidebar.add(Box.createVerticalGlue());
            sidebar.add(btnLogout);

            add(sidebar, BorderLayout.WEST);

            // ===== MAIN CONTENT =====
            cardLayout = new CardLayout();
            mainPanel = new JPanel(cardLayout);
            mainPanel.setBackground(new Color(242, 245, 249));

            categoriesPanel = new CategoriesPanel();
            itemsPanel = new ItemsPanel(categoriesPanel);
            categoriesPanel.setItemsPanel(itemsPanel);
            inventoryPanel = new InventoryPanel();
            reportsPanel = new ReportsPanel();
            employeesPanel = new EmployeePanel();
            SettingsPanel settingsPanel = new SettingsPanel();

            JPanel dashboardUI = createDashboardUI();
            JScrollPane dashboardScroll = new JScrollPane(dashboardUI);
            dashboardScroll.setBorder(BorderFactory.createEmptyBorder());
            dashboardScroll.getVerticalScrollBar().setUnitIncrement(20);

            mainPanel.add(dashboardScroll, "dashboard");
            mainPanel.add(inventoryPanel, "inventory");
            mainPanel.add(itemsPanel, "items");
            mainPanel.add(categoriesPanel, "categories");
            mainPanel.add(reportsPanel, "reports");
            mainPanel.add(employeesPanel, "employees");
            mainPanel.add(settingsPanel, "settings");

            add(mainPanel, BorderLayout.CENTER);

            // ===== ACTION LISTENERS =====
            btnDashboard.addActionListener(e -> switchPanel("dashboard", "Dashboard"));
            btnInventory.addActionListener(e -> switchPanel("inventory", "Inventory"));
            btnItems.addActionListener(e -> switchPanel("items", "Items"));
            btnCategories.addActionListener(e -> switchPanel("categories", "Categories"));
            btnReports.addActionListener(e -> switchPanel("reports", "Reports"));
            btnEmployees.addActionListener(e -> switchPanel("employees", "Employees"));
            btnSettings.addActionListener(e -> switchPanel("settings", "Settings"));

            btnLogout.addActionListener(e -> {
                dispose();
                new Login().setVisible(true);
            });

            setExtendedState(JFrame.MAXIMIZED_BOTH);
            setVisible(true);

            // Set initial dashboard data
            refreshDashboardData();
        }

        private JButton createSidebarButton(String text) {
            JButton btn = new JButton("   " + text);
            btn.setFont(new Font("Segoe UI", Font.PLAIN, 17));
            btn.setForeground(Color.WHITE);
            btn.setBackground(new Color(28, 37, 48));
            btn.setFocusPainted(false);
            btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            btn.setHorizontalAlignment(SwingConstants.LEFT);
            btn.setBorder(new EmptyBorder(12, 25, 12, 10));

            addHoverEffect(btn, new Color(28, 37, 48), new Color(55, 71, 79));
            return btn;
        }

        private void addHoverEffect(JButton btn, Color normal, Color hover) {
            btn.setBackground(normal);
            btn.addMouseListener(new java.awt.event.MouseAdapter() {
                public void mouseEntered(java.awt.event.MouseEvent evt) {
                    btn.setBackground(hover);
                }
                public void mouseExited(java.awt.event.MouseEvent evt) {
                    btn.setBackground(normal);
                }
            });
        }

        private void switchPanel(String panelName, String title) {
            cardLayout.show(mainPanel, panelName);
            titleLabel.setText(title);
            if (panelName.equals("dashboard")) {
                refreshDashboardData();
            }
        }

        // ===== Dashboard UI =====
        private JPanel createDashboardUI() {
            JPanel panel = new JPanel();
            panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
            panel.setBackground(new Color(242, 245, 249));
            panel.setBorder(new EmptyBorder(20, 20, 20, 20));

            JPanel cardsPanel = new JPanel(new GridLayout(1, 4, 20, 20));
            cardsPanel.setOpaque(false);

            lblTotalSales = new JLabel("₱0.00");
            lblTotalSales.setFont(new Font("Segoe UI Semibold", Font.BOLD, 30));
            lblTotalSales.setForeground(new Color(3, 169, 244));
            cardsPanel.add(createDashboardCard("Total Sales (Today)", lblTotalSales));

            lblLowStock = new JLabel("0");
            lblLowStock.setFont(new Font("Segoe UI Semibold", Font.BOLD, 30));
            lblLowStock.setForeground(new Color(255, 111, 0));
            cardsPanel.add(createDashboardCard("Low Stock", lblLowStock));

            lblOutOfStock = new JLabel("0");
            lblOutOfStock.setFont(new Font("Segoe UI Semibold", Font.BOLD, 30));
            lblOutOfStock.setForeground(new Color(244, 67, 54));
            cardsPanel.add(createDashboardCard("Out of Stock Items", lblOutOfStock));

            JLabel lblEmployees = new JLabel("1");
            lblEmployees.setFont(new Font("Segoe UI Semibold", Font.BOLD, 30));
            lblEmployees.setForeground(new Color(102, 187, 106));
            cardsPanel.add(createDashboardCard("Employees", lblEmployees));

            panel.add(cardsPanel);
            panel.add(Box.createRigidArea(new Dimension(0, 25)));
            panel.add(createLowerContentSection());

            return panel;
        }

        private JPanel createDashboardCard(String title, JLabel valueLabel) {
            RoundedPanel card = new RoundedPanel(new BorderLayout(), 15);
            card.setPreferredSize(new Dimension(200, 130));
            card.setBackground(Color.WHITE);

            JLabel lblTitle = new JLabel(title);
            lblTitle.setBorder(new EmptyBorder(10, 15, 0, 0));
            card.add(lblTitle, BorderLayout.NORTH);
            JPanel centerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
            centerPanel.setOpaque(false);
            centerPanel.add(valueLabel);
            card.add(centerPanel, BorderLayout.CENTER);

            return card;
        }

        private JPanel createLowerContentSection() {
            JPanel lowerPanel = new JPanel();
            lowerPanel.setOpaque(false);
            lowerPanel.setLayout(new BoxLayout(lowerPanel, BoxLayout.Y_AXIS));

            JPanel topSellingPanel = new RoundedPanel(new BorderLayout(), 15);
            topSellingPanel.setBackground(Color.WHITE);
            topSellingPanel.setBorder(new EmptyBorder(15, 15, 15, 15));
            JLabel title = new JLabel("Top Selling Woodwork Items");
            title.setFont(new Font("Segoe UI Semibold", Font.BOLD, 18));
            topSellingPanel.add(title, BorderLayout.NORTH);

            topSellingListPanel = new JPanel();
            topSellingListPanel.setLayout(new BoxLayout(topSellingListPanel, BoxLayout.Y_AXIS));
            topSellingListPanel.setOpaque(false);

            JScrollPane listScroll = new JScrollPane(topSellingListPanel);
            listScroll.setBorder(BorderFactory.createEmptyBorder());
            listScroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
            listScroll.getVerticalScrollBar().setUnitIncrement(20);

            topSellingPanel.add(listScroll, BorderLayout.CENTER);

            lowerPanel.add(topSellingPanel);
            lowerPanel.add(Box.createRigidArea(new Dimension(0, 20)));

            JPanel split = new JPanel(new GridLayout(1, 2, 20, 0));
            split.setOpaque(false);
            split.add(createRecentActivityPanel());
            split.add(createStockAlertsPanel());

            lowerPanel.add(split);
            return lowerPanel;
        }

        private JPanel createProductItem(String name, String soldText, int stock, int rank) {
        // Main panel using BorderLayout to put content left and rank badge right
        JPanel finalItem = new JPanel(new BorderLayout());
        // Set a very light gray background for the item row to match the design style
        finalItem.setBackground(new Color(248, 248, 248)); 
        // Add padding around the content
        finalItem.setBorder(new EmptyBorder(12, 15, 12, 15)); 

        // --- Determine Stock Status and Color ---
        Color stockColor = new Color(76, 175, 80); // Green: In Stock
        String stockText = "In Stock";
        Color detailColor = new Color(110, 110, 110); // Subtle gray for details

        if (stock <= 20 && stock > 5) {
            stockColor = new Color(255, 152, 0); // Orange: Low Stock
            stockText = "Low Stock";
        } else if (stock <= 5) {
            stockColor = new Color(244, 67, 54); // Red: CRITICAL STOCK
            stockText = "OUT OF STOCK";
        }

        // --- Left Content Panel (Name + Details Stacked) ---
        JPanel leftContent = new JPanel();
        leftContent.setLayout(new BoxLayout(leftContent, BoxLayout.Y_AXIS));
        leftContent.setOpaque(false);
        leftContent.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Product Name (Primary Focus)
        JLabel lblName = new JLabel(name);
        lblName.setFont(new Font("Segoe UI Semibold", Font.BOLD, 17));
        lblName.setForeground(new Color(33, 33, 33)); // Darker text for name
        leftContent.add(lblName);
        
        // Details Panel (sold count | stock count + badge)
        JPanel detailsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        detailsPanel.setOpaque(false);
        detailsPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Sales and Stock Count Text
        JLabel lblSoldStock = new JLabel(soldText + " | " + stock + " in stock");
        lblSoldStock.setForeground(detailColor); 
        lblSoldStock.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        // Stock Badge
        JLabel badge = new JLabel(" " + stockText + " ");
        badge.setOpaque(true);
        badge.setBackground(stockColor);
        badge.setForeground(Color.WHITE);
        badge.setFont(new Font("Segoe UI", Font.BOLD, 10));
        // Added radius effect through custom border (assuming a RoundedBorder utility exists, 
        // but using a standard empty border for compatibility)
        badge.setBorder(new EmptyBorder(3, 5, 3, 5)); 

        detailsPanel.add(lblSoldStock);
        detailsPanel.add(badge);

        leftContent.add(detailsPanel);

        // --- Rank Badge (Right Side) ---
        JLabel lblRank = new JLabel(" #" + rank + " ");
        lblRank.setOpaque(true);
        // Use the dark, full-height gray for the rank background
        lblRank.setBackground(new Color(158, 158, 158)); 
        lblRank.setForeground(Color.WHITE);
        lblRank.setFont(new Font("Segoe UI Semibold", Font.BOLD, 16));
        // Remove border/padding, let the BorderLayout handle the sizing
        lblRank.setBorder(BorderFactory.createEmptyBorder(0, 15, 0, 15)); 
        lblRank.setVerticalAlignment(SwingConstants.CENTER); 
        
        // Wrap the rank label to ensure it stretches vertically (Visual trick)
        JPanel rankWrapper = new JPanel(new BorderLayout());
        rankWrapper.add(lblRank, BorderLayout.CENTER);
        rankWrapper.setBackground(new Color(158, 158, 158)); // Match color

        // --- Final Assembly ---
        finalItem.add(leftContent, BorderLayout.CENTER);
        finalItem.add(rankWrapper, BorderLayout.EAST);

        return finalItem;
    }

        private JPanel createRecentActivityPanel() {
            RoundedPanel panel = new RoundedPanel(new BorderLayout(), 15);
            panel.setBackground(Color.WHITE);
            panel.setBorder(new EmptyBorder(15, 15, 15, 15));

            JLabel title = new JLabel("Recent Activity");
            title.setFont(new Font("Segoe UI Semibold", Font.BOLD, 18));
            panel.add(title, BorderLayout.NORTH);

            JPanel list = new JPanel();
            list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
            list.setOpaque(false);

            // You can refresh this with live data from DataStorage if desired
            list.add(new JLabel("• New order processed — " + new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new java.util.Date())));
            panel.add(list, BorderLayout.CENTER);
            return panel;
        }

        private JPanel createStockAlertsPanel() {
            RoundedPanel panel = new RoundedPanel(new BorderLayout(), 15);
            panel.setBackground(Color.WHITE);
            panel.setBorder(new EmptyBorder(15, 15, 15, 15));

            JLabel title = new JLabel("Stock Alerts");
            title.setFont(new Font("Segoe UI Semibold", Font.BOLD, 18));
            panel.add(title, BorderLayout.NORTH);

            JPanel list = new JPanel();
            list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
            list.setOpaque(false);

            int lowStock = DataStorage.getLowStockCount();
            int outOfStock = DataStorage.getOutOfStockCount();

            list.add(createAlertCard("Low Stock Items", "Need restocking soon", String.valueOf(lowStock), new Color(255, 152, 0)));
            list.add(Box.createRigidArea(new Dimension(0, 10)));
            list.add(createAlertCard("Total Products", "Active in inventory", String.valueOf(DataStorage.getTotalItems()), new Color(76, 175, 80)));

            panel.add(list, BorderLayout.CENTER);
            return panel;
        }

        private JPanel createAlertCard(String title, String subtitle, String value, Color color) {
            JPanel card = new JPanel(new BorderLayout());
            card.setBackground(new Color(250, 250, 250));
            card.setBorder(new CompoundBorder(new LineBorder(new Color(230, 230, 230), 1, true),
                    new EmptyBorder(10, 15, 10, 15)));

            JLabel lblTitle = new JLabel(title);
            JLabel lblSubtitle = new JLabel(subtitle);
            JLabel lblValue = new JLabel(value);

            lblValue.setFont(new Font("Segoe UI Semibold", Font.BOLD, 28));
            lblValue.setForeground(color);

            JPanel text = new JPanel(new BorderLayout());
            text.setOpaque(false);
            text.add(lblTitle, BorderLayout.NORTH);
            text.add(lblSubtitle, BorderLayout.SOUTH);

            card.add(text, BorderLayout.CENTER);
            card.add(lblValue, BorderLayout.EAST);

            return card;
        }

        // ==== DATA REFRESH LOGIC ====
        private void refreshDashboardData() {
        double todaySales = DataStorage.getTodaysSales();
        int lowStockCount = DataStorage.getLowStockCount();
        int outOfStockCount = DataStorage.getOutOfStockCount();
        Locale phLocale = Locale.forLanguageTag("fil-PH");
        NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(phLocale);

        lblTotalSales.setText(currencyFormat.format(todaySales));
        lblLowStock.setText(String.valueOf(lowStockCount));
        lblOutOfStock.setText(String.valueOf(outOfStockCount));

        List<DataStorage.TopSeller> topList = DataStorage.getTopSellingItems(5);

        topSellingListPanel.removeAll();
        int rank = 1;
        for (DataStorage.TopSeller ts : topList) {
            topSellingListPanel.add(createProductItem(ts.getItemName(),
                                                    ts.getQuantitySold() + " sold",
                                                    ts.getCurrentStock(),
                                                    rank));
            // Add a tiny vertical spacer to ensure visual separation between the light gray rows
            if (rank < topList.size()) {
                topSellingListPanel.add(Box.createRigidArea(new Dimension(0, 1)));
            }
            rank++;
        }
        topSellingListPanel.revalidate();
        topSellingListPanel.repaint();
    }

        private JSeparator createSeparator() {
            JSeparator sep = new JSeparator(SwingConstants.HORIZONTAL);
            sep.setForeground(new Color(235, 235, 235));
            return sep;
        }

        public static void main(String[] args) {
            SwingUtilities.invokeLater(() -> new AdminDashboard("admin", "Admin"));
        }
    }