import java.util.*;
import java.util.stream.Collectors;

public class DataStorage {
    // --- Centralized Data Lists ---
    public static List<Sale> Sales = new ArrayList<>();
    public static List<Item> Items = new ArrayList<>();
    public static List<String> Categories = new ArrayList<>();
    private static List<User> Users = new ArrayList<>();

    // --- Thresholds for Dashboard Alerts ---
    private static final int LOW_STOCK_THRESHOLD = 20; 
    private static final int CRITICAL_STOCK_THRESHOLD = 5;

    // Static initializer to populate initial data
    static {
        // Categories
        Categories.add("Solid Doors");
        Categories.add("Panel Doors");
        Categories.add("Cabinet Doors");
        Categories.add("Stair Components");
        Categories.add("Standard Furniture");
        Categories.add("Pre-Order Sets");
        Categories.add("Other");

        // Items (kept sample list from your original file)
        Items.add(new Item("Solid Door", "Solid Doors", 6500.00, 10));
        Items.add(new Item("Solid Spaghetti Door w/ Group", "Solid Doors", 5800.00, 8));
        Items.add(new Item("Six Panel Door", "Panel Doors", 3500.00, 15));
        Items.add(new Item("Panel Door w/ 8 Groups", "Panel Doors", 4200.00, 12));
        Items.add(new Item("Flush Door w/ Group", "Panel Doors", 2100.00, 25));
        Items.add(new Item("Cabinet Door", "Cabinet Doors", 950.00, 50));
        Items.add(new Item("Ventilation Door", "Cabinet Doors", 2500.00, 18));
        Items.add(new Item("Louver", "Cabinet Doors", 450.00, 80)); 
        Items.add(new Item("Hand Rail (8ft)", "Stair Components", 1500.00, 30));
        Items.add(new Item("King Post", "Stair Components", 1800.00, 20));
        Items.add(new Item("Ballouster", "Stair Components", 350.00, 150));
        Items.add(new Item("Cornissa (10ft)", "Stair Components", 800.00, 45));
        Items.add(new Item("Study Table w/ Drawer", "Standard Furniture", 3800.00, 7));
        Items.add(new Item("Dining Chair", "Pre-Order Sets", 1200.00, 14));
        Items.add(new Item("Living Room Chair", "Pre-Order Sets", 2500.00, 13));
        Items.add(new Item("Dining Set w/ Free Top Glass", "Pre-Order Sets", 18000.00, 50));
        Items.add(new Item("Bar Counter", "Pre-Order Sets", 15000.00, 90));
        Items.add(new Item("Loft Bed w/ Drawer", "Pre-Order Sets", 12500.00, 600));
        Items.add(new Item("Double Deck w/ Drawer", "Pre-Order Sets", 8900.00, 43));
        Items.add(new Item("Bed w/ Drawer", "Pre-Order Sets", 7500.00, 80));
        Items.add(new Item("Planks (per sq ft)", "Other", 55.00, 23));

        // NEW: Initial Users
        // NOTE: Passwords are plain text here, but should be HASHED in a real app.
        Users.add(new User("admin", "admin", "Admin", "Dagmis"));
        Users.add(new User("cashier", "cashier", "Cashier", "Dagmis"));
        Users.add(new User("janedoe", "password123", "Cashier", "Smith"));
    }

    // --- USER MANAGEMENT (NEW) ---
    public static User validateUser(String username, String password) {
        return Users.stream()
            .filter(u -> u.getUsername().equalsIgnoreCase(username) && u.getPassword().equals(password))
            .findFirst()
            .orElse(null);
    }
    
    public static User checkSecurityAnswer(String username, String securityAnswer) {
        return Users.stream()
            .filter(u -> u.getUsername().equalsIgnoreCase(username) && u.getSecurityAnswer().equalsIgnoreCase(securityAnswer))
            .findFirst()
            .orElse(null);
    }

    public static boolean updateUserPassword(User user, String newPassword) {
        if (user != null) {
            user.setPassword(newPassword);
            return true;
        }
        return false;
    }

    public static void addCategory(String category) {
        if (!Categories.contains(category)) {
            Categories.add(category);
        }
    }

    public static void addUser(User user) {
        Users.add(user);
    }

    public static void updateUserAccount(String username, String newPassword, String newRole) {
        for (User u : Users) {
            if (u.getUsername().equalsIgnoreCase(username)) {
                if (newPassword != null && !newPassword.isEmpty())
                    u.setPassword(newPassword);
                if (newRole != null && !newRole.isEmpty())
                    u.setRole(newRole);
            }
        }
    }

    // --- Inventory/Item Calculations ---
    public static int getTotalItems() {
        return Items.size();
    }

    public static int getLowStockCount() {
        int count = 0;
        int LOW_STOCK_THRESHOLD = 20; 
        for (Item item : Items) {
            // Check for low stock: Stock is greater than 0 but less than or equal to the threshold
            if (item.getStock() > 0 && item.getStock() <= LOW_STOCK_THRESHOLD) {
                count++;
            }
        }
        return count;
    }

    public static int getOutOfStockCount() {
        int count = 0;
        for (Item item : Items) {
            if (item.getStock() == 0) {
                count++;
            }
        }
        return count;
    }

    // --- Sales Calculations ---
    public static double getTodaysSales() {
        Date today = new Date();
        Calendar cal1 = Calendar.getInstance();
        cal1.setTime(today);
        return Sales.stream()
            .filter(s -> {
                Calendar cal2 = Calendar.getInstance();
                cal2.setTime(s.getTime());
                return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR)
                    && cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR);
            })
            .mapToDouble(Sale::getTotal)
            .sum();
    }

    // --- Top Selling Logic ---
    public static List<TopSeller> getTopSellingItems(int limit) {
        // Group sales by item name and sum quantities
        Map<String, Integer> qtyByItem = new HashMap<>();
        for (Sale s : Sales) {
            qtyByItem.put(s.getItemName(), qtyByItem.getOrDefault(s.getItemName(), 0) + s.getQuantity());
        }

        // Create list of TopSeller objects
        List<TopSeller> sellers = qtyByItem.entrySet().stream()
            .map(entry -> {
                String itemName = entry.getKey();
                int qty = entry.getValue();
                Item storageItem = findItemByName(itemName);
                int currStock = (storageItem != null) ? storageItem.getStock() : 0;
                return new TopSeller(itemName, qty, currStock);
            })
            .sorted((a, b) -> Integer.compare(b.getQuantitySold(), a.getQuantitySold()))
            .limit(limit)
            .collect(Collectors.toList());

        return sellers;
    }

    // Helper: find storage item by name (case-insensitive)
    public static Item findItemByName(String name) {
        for (Item i : Items) {
            if (i.getName().equalsIgnoreCase(name)) return i;
        }
        return null;
    }

    // Synchronized add sale helper (simple thread-safety for list mutation)
    public static synchronized void addSale(Sale s) {
        Sales.add(s);
    }

    // --- MODEL CLASSES ---
    // USER Model Class
    static class User {
        private String username;
        private String password; // Should be HASHED in production
        private String role; // Admin or Cashier
        private String securityAnswer; // Mother's Maiden Name (Example)

        public User(String username, String password, String role, String securityAnswer) {
            this.username = username;
            this.password = password;
            this.role = role;
            this.securityAnswer = securityAnswer;
        }

        public void setRole(String newRole) {
            this.role = newRole;
        }

        // Getters
        public String getUsername() { return username; }
        public String getPassword() { return password; }
        public String getRole() { return role; }
        public String getSecurityAnswer() { return securityAnswer; }

        // Setters
        public void setPassword(String password) { this.password = password; }
    }

    // ITEM Model Class
    static class Item {
        private String name;
        private String category;
        private double price;
        private int stock;

        public Item(String name, String category, double price, int stock) {
            this.name = name;
            this.category = category;
            this.price = price;
            this.stock = stock;
        }

        public String getName() { return name; }
        public String getCategory() { return category; }
        public double getPrice() { return price; }
        public int getStock() { return stock; }
        public void setStock(int stock) { this.stock = stock; }
    }

    // SALE Model Class
    static class Sale {
        private Date time;
        private int orderNumber; // store numeric order counter
        private String itemName;
        private int quantity;
        private double total;

        public Sale(Date time, int orderNumber, String itemName, int quantity, double total) {
            this.time = time;
            this.orderNumber = orderNumber;
            this.itemName = itemName;
            this.quantity = quantity;
            this.total = total;
        }

        public Date getTime() { return time; }
        public int getOrderNumber() { return orderNumber; }
        public String getItemName() { return itemName; }
        public int getQuantity() { return quantity; }
        public double getTotal() { return total; }
    }

    // Helper Model for Top Selling Items
    static class TopSeller {
        private String itemName;
        private int quantitySold;
        private int currentStock;

        public TopSeller(String itemName, int quantitySold, int currentStock) {
            this.itemName = itemName;
            this.quantitySold = quantitySold;
            this.currentStock = currentStock;
        }

        public String getItemName() { return itemName; }
        public int getQuantitySold() { return quantitySold; }
        public int getCurrentStock() { return currentStock; }
        public static List<String> getCategories() {return Categories;}
    }
}
