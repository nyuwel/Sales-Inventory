import java.awt.*;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.text.AbstractDocument;

public class EmployeePanel extends JPanel {

    private JTable table;
    private DefaultTableModel tableModel;

    private JTextField txtFirstName, txtUsername, txtEmail, txtPhone, txtAddress;
    private JPasswordField txtPassword;
    private JComboBox<String> cbRole;
    private JButton btnAdd, btnUpdate, btnDelete, btnClear;

    private ArrayList<Employee> employees = new ArrayList<>();
    private int selectedIndex = -1;

    // Enhanced Colors for a more modern look
    private final Color PRIMARY_COLOR = new Color(0, 123, 255); // Blue
    private final Color SUCCESS_COLOR = new Color(40, 167, 69); // Green
    private final Color DANGER_COLOR = new Color(220, 53, 69); // Red
    private final Color SECONDARY_COLOR = new Color(108, 117, 125); // Gray
    private final Color BACKGROUND_COLOR = new Color(245, 245, 245); // Light Gray Background
    private final Color CARD_COLOR = Color.WHITE; // White card background
    private final Font LABEL_FONT = new Font("Segoe UI", Font.BOLD, 12);
    private final Font INPUT_FONT = new Font("Segoe UI", Font.PLAIN, 14);

    public EmployeePanel() {
        // Use a slightly different background color for the overall panel
        setLayout(new BorderLayout(15, 15)); // Increased gaps
        setBackground(BACKGROUND_COLOR);
        setBorder(new EmptyBorder(20, 20, 20, 20)); // Increased padding

        // ===== TITLE =====
        JLabel title = new JLabel("Employee Management ");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28)); // Larger, bolder title
        title.setForeground(PRIMARY_COLOR);
        add(title, BorderLayout.NORTH);

        // ===== LEFT FORM PANEL (Container) =====
        JPanel left = new JPanel();
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setPreferredSize(new Dimension(400, 0)); // Slightly wider form panel
        left.setBackground(BACKGROUND_COLOR);

        // Personal Info Card
        JPanel personalCard = createCard("Personal Information");
        // We will use GridBagLayout for better alignment inside the card
        personalCard.setLayout(new GridBagLayout()); 
        setupPersonalInfoForm(personalCard);

        left.add(personalCard);
        left.add(Box.createVerticalStrut(20)); // Increased vertical space

        // Account Info Card
        JPanel accountCard = createCard("Account Details"); // Improved title
        accountCard.setLayout(new GridBagLayout());
        setupAccountInfoForm(accountCard);

        left.add(accountCard);
        left.add(Box.createVerticalStrut(30)); 

        // Action Buttons
        JPanel actions = new JPanel(new GridLayout(2, 2, 15, 15)); // Increased button gaps
        actions.setBackground(BACKGROUND_COLOR);
        
        // Use more descriptive button names and consistent styling
        btnAdd = createButton("Add Employee", SUCCESS_COLOR);
        btnUpdate = createButton("Update Details", PRIMARY_COLOR);
        btnDelete = createButton("Delete Employee", DANGER_COLOR);
        btnClear = createButton("Clear Form", SECONDARY_COLOR);

        actions.add(btnAdd);
        actions.add(btnUpdate);
        actions.add(btnDelete);
        actions.add(btnClear);

        left.add(actions);
        left.add(Box.createVerticalGlue()); // Push buttons to the top of the remaining space
        add(left, BorderLayout.WEST);

        // ===== CENTER TABLE =====
        String[] cols = {"First Name","Username","Role","Email","Phone","Address"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };

        table = new JTable(tableModel);
        styleTable(table); // Apply table styling

        JScrollPane scroll = new JScrollPane(table);
        // Add border to the scroll pane to make it look like a floating card
        scroll.setBorder(BorderFactory.createEmptyBorder()); 
        add(scroll, BorderLayout.CENTER);

        // ===== EVENTS (Keep as is) =====
        btnAdd.addActionListener(e -> addEmployee());
        btnUpdate.addActionListener(e -> updateEmployee());
        btnDelete.addActionListener(e -> deleteEmployee());
        btnClear.addActionListener(e -> clearForm());

        table.getSelectionModel().addListSelectionListener(e -> selectRow());
    }

    // --- New/Enhanced Helper Methods ---

    // 💡 Enhancement 1: Simplified and styled card
    private JPanel createCard(String title) {
        JPanel card = new JPanel();
        card.setBackground(CARD_COLOR);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createEmptyBorder(0, 0, 10, 0), // External margin
            BorderFactory.createTitledBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(220, 220, 220)), // Subtle bottom separator
                " " + title + " ", // Title with space padding
                javax.swing.border.TitledBorder.LEFT,
                javax.swing.border.TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 14),
                PRIMARY_COLOR // Highlight the title
            )
        ));
        card.setLayout(new FlowLayout(FlowLayout.LEFT)); // Temporary layout for internal components
        card.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15)); // Internal padding
        return card;
    }

    // 💡 Enhancement 2: Styled Buttons
    private JButton createButton(String text, Color bg) {
        JButton b = new JButton(text);
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setFont(new Font("Segoe UI", Font.BOLD, 14)); // Slightly larger font
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15)); // Add padding
        b.putClientProperty("JButton.buttonType", "roundRect"); // Look and feel hint for rounded corners
        return b;
    }

    // 💡 Enhancement 3: Styled Table
    private void styleTable(JTable table) {
        table.setRowHeight(32); // Taller rows
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        table.getTableHeader().setBackground(PRIMARY_COLOR);
        table.getTableHeader().setForeground(Color.WHITE);
        table.setGridColor(new Color(230, 230, 230)); // Lighter grid lines
        table.setShowVerticalLines(false);
        table.setSelectionBackground(new Color(200, 220, 255));
        table.setSelectionForeground(Color.BLACK);
    }
    
    // 💡 Enhancement 4: Better Form Layout with GridBagLayout

    // Utility method for adding label/field pairs to a GridBagLayout panel
    private void addField(JPanel panel, String labelText, JComponent component, GridBagConstraints gbc, int row) {
        JLabel label = new JLabel(labelText);
        label.setFont(LABEL_FONT);
        label.setForeground(SECONDARY_COLOR.darker());
        
        // Label settings
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.anchor = GridBagConstraints.WEST; // Align labels to the left
        gbc.fill = GridBagConstraints.NONE; // Don't stretch the label
        gbc.weightx = 0; // Don't take extra horizontal space
        panel.add(label, gbc);

        // Component settings
        gbc.gridx = 1;
        gbc.gridy = row;
        gbc.fill = GridBagConstraints.HORIZONTAL; // Make field take up horizontal space
        gbc.weightx = 1.0; // Allow field to grow
        panel.add(component, gbc);
    }

    private void setupPersonalInfoForm(JPanel panel) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 5, 8, 5); // Padding around each component

        txtFirstName = new JTextField(); 
        txtPhone = new JTextField();
        txtEmail = new JTextField();
        txtAddress = new JTextField();
        
        // Apply consistent styling to all text fields
        styleInputField(txtFirstName);
        styleInputField(txtPhone);
        styleInputField(txtEmail);
        styleInputField(txtAddress);
        
        int PHONE_MAX_LENGTH = 11; 
        ((AbstractDocument) txtPhone.getDocument()).setDocumentFilter(new NumericDocumentFilter(PHONE_MAX_LENGTH));
        addField(panel, "First Name:", txtFirstName, gbc, 0);
        addField(panel, "Phone Number:", txtPhone, gbc, 1); // Improved label
        addField(panel, "Email Address:", txtEmail, gbc, 2); // Improved label
        addField(panel, "Residential Address:", txtAddress, gbc, 3); // Improved label
    }

    private void setupAccountInfoForm(JPanel panel) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 5, 8, 5); // Padding around each component

        txtUsername = new JTextField();
        txtPassword = new JPasswordField();
        cbRole = new JComboBox<>(new String[]{"Admin","Cashier"}); // Reordered roles
        
        styleInputField(txtUsername);
        styleInputField(txtPassword);
        cbRole.setFont(INPUT_FONT); // Style the combobox as well

        addField(panel, "Username (Login ID):", txtUsername, gbc, 0); // Improved label
        addField(panel, "Password:", txtPassword, gbc, 1);
        addField(panel, "Employee Role:", cbRole, gbc, 2); // Improved label
    }
    
    // Style text fields for a modern look
    private void styleInputField(JTextField field) {
        field.setFont(INPUT_FONT);
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 1), // Subtle border
            BorderFactory.createEmptyBorder(5, 8, 5, 8) // Internal padding
        ));
    }


    // The rest of the methods (addEmployee, updateEmployee, deleteEmployee, refreshTable, selectRow, clearForm, Employee class) remain the same

    // ===== EMPLOYEE CRUD (Keeping your original logic) =====
    private void addEmployee() {
        String firstName = txtFirstName.getText().trim();
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());
        String email = txtEmail.getText().trim();
        String phone = txtPhone.getText().trim();
        String address = txtAddress.getText().trim();
        String role = (String) cbRole.getSelectedItem();

        if(firstName.isEmpty() || username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Name, Username, and Password are required!", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Employee emp = new Employee(firstName, username, password, email, phone, address, role);
        employees.add(emp);
        refreshTable();
        clearForm();
        JOptionPane.showMessageDialog(this, "Employee **" + firstName + "** added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            DataStorage.addUser(new DataStorage.User(username, password, role, "default"));
    }


    private void updateEmployee() {
        if(selectedIndex < 0) {
            JOptionPane.showMessageDialog(this, "Select an employee to update!", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String role = (String) cbRole.getSelectedItem();
        String FirstName = txtFirstName.getText().trim();
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());
        
        if(FirstName.isEmpty() || username.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Name and Username are required!", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }


        Employee emp = employees.get(selectedIndex);
        emp.FirstName = FirstName;
        emp.username = username;
        String pw = new String(txtPassword.getPassword());
        if(!pw.isEmpty()) emp.password = pw;
        emp.email = txtEmail.getText().trim();
        emp.phone = txtPhone.getText().trim();
        emp.address = txtAddress.getText().trim();
        emp.role = (String) cbRole.getSelectedItem();
        DataStorage.updateUserAccount(username, password, role);
        refreshTable();
        clearForm();
        JOptionPane.showMessageDialog(this, "Employee **" + FirstName + "** updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    private void deleteEmployee() {
        if(selectedIndex < 0) {
            JOptionPane.showMessageDialog(this, "Select an employee to delete!", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String nameToDelete = employees.get(selectedIndex).FirstName;
        
        int confirm = JOptionPane.showConfirmDialog(this, 
            "Are you sure you want to delete employee **" + nameToDelete + "**?", 
            "Confirm Deletion", 
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);
        
        if (confirm == JOptionPane.YES_OPTION) {
            employees.remove(selectedIndex);
            refreshTable();
            clearForm();
            JOptionPane.showMessageDialog(this, "Employee **" + nameToDelete + "** deleted successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        for(Employee emp : employees) {
            tableModel.addRow(new Object[]{
                emp.FirstName, emp.username, emp.role, emp.email, emp.phone, emp.address
            });
        }
    }

    private void selectRow() {
        selectedIndex = table.getSelectedRow();
        if(selectedIndex < 0) return;

        Employee emp = employees.get(selectedIndex);
        txtFirstName.setText(emp.FirstName);
        txtUsername.setText(emp.username);
        txtPassword.setText("");
        txtEmail.setText(emp.email);
        txtPhone.setText(emp.phone);
        txtAddress.setText(emp.address);
        cbRole.setSelectedItem(emp.role);
        
        // Optional: Change button states when a row is selected
        btnAdd.setEnabled(false);
        btnUpdate.setEnabled(true);
        btnDelete.setEnabled(true);
    }

    private void clearForm() {
        txtFirstName.setText("");
        txtUsername.setText("");
        txtPassword.setText("");
        txtEmail.setText("");
        txtPhone.setText("");
        txtAddress.setText("");
        cbRole.setSelectedIndex(0);
        table.clearSelection();
        selectedIndex = -1;
        
        // Optional: Change button states when form is cleared
        btnAdd.setEnabled(true);
        btnUpdate.setEnabled(false);
        btnDelete.setEnabled(false);
    }

    // ===== EMPLOYEE MODEL (Keeping your original class) =====
    private static class Employee {
        String FirstName, username, password, email, phone, address, role;
        Employee(String FirstName, String username, String password, String email,
                 String phone, String address, String role) {
            this.FirstName = FirstName;
            this.username = username;
            this.password = password;
            this.email = email;
            this.phone = phone;
            this.address = address;
            this.role = role;
        }
    }
}