import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;

public class SettingsPanel extends JPanel {

    // --- Modern Color Palette ---
    private static final Color BACKGROUND_COLOR = new Color(242, 245, 249); 
    private static final Color CARD_COLOR = Color.WHITE; 
    private static final Color PRIMARY_BLUE = new Color(33, 150, 243); 
    private static final Color HOVER_BLUE = new Color(30, 136, 229); 
    private static final Color SELECTED_TAB_COLOR = new Color(220, 235, 255); // Light selection color
    private static final Color TEXT_DARK = new Color(68, 68, 68); 

    private JPanel cardContainer;
    private CardLayout cardLayout;
    private JButton[] navButtons;
    
    // Define the card names
    private final String BACKUP_CARD = "BackupAndRestore";
    private final String FINANCIAL_CARD = "Financial";
    private final String DOCUMENTS_CARD = "Documents";
    private final String ABOUT_CARD = "About"; // Using your existing sections as cards

    public SettingsPanel() {
        setLayout(new BorderLayout());
        setBackground(BACKGROUND_COLOR);

        // 1. Initialize CardLayout and Card Container
        cardLayout = new CardLayout();
        cardContainer = new JPanel(cardLayout);
        cardContainer.setBorder(new EmptyBorder(0, 40, 30, 40)); 
        cardContainer.setBackground(BACKGROUND_COLOR);

        // 2. Add Content Cards
        cardContainer.add(new BackupAndRestorePanel(), BACKUP_CARD);
        cardContainer.add(new FinancialPanel(), FINANCIAL_CARD);
        cardContainer.add(new DocumentsPanel(), DOCUMENTS_CARD);
        cardContainer.add(new AboutPanel(), ABOUT_CARD);
        
        // 3. Create and add Header/Navigation
        JPanel headerPanel = createHeaderPanel();
        add(headerPanel, BorderLayout.NORTH);
        
        // 4. Add the Card Container to the main view
        add(cardContainer, BorderLayout.CENTER);

        // Set initial state
        if (navButtons.length > 0) {
            selectButton(navButtons[0]);
            cardLayout.show(cardContainer, BACKUP_CARD);
        }
    }

    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(CARD_COLOR);
        headerPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(220, 220, 220))); // Separator line

        JPanel navPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 15)); // 15px horizontal gap
        navPanel.setBackground(CARD_COLOR);
        navPanel.setBorder(new EmptyBorder(10, 30, 0, 30));
        
        // Create Buttons matching the structure: Backup & Restore, Financial, Documents, Appearance, About
        navButtons = new JButton[]{
            createTabButton("Backup & Restore", BACKUP_CARD),
            createTabButton("Financial & Tax", FINANCIAL_CARD),
            createTabButton("Documents & Receipts", DOCUMENTS_CARD),
            createTabButton("About System", ABOUT_CARD)
        };

        for (JButton btn : navButtons) {
            navPanel.add(btn);
        }
        
        // Add the main title (Application Settings) above the tabs
        JLabel titleLabel = new JLabel("Settings");
        titleLabel.setFont(new Font("Segoe UI Semibold", Font.BOLD, 28));
        titleLabel.setForeground(TEXT_DARK);
        titleLabel.setBorder(new EmptyBorder(30, 40, 15, 40)); // Top/Bottom padding
        headerPanel.add(titleLabel, BorderLayout.NORTH);

        headerPanel.add(navPanel, BorderLayout.CENTER);
        
        return headerPanel;
    }

    private JButton createTabButton(String text, String cardName) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI Semibold", Font.PLAIN, 14));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false); 
        btn.setOpaque(true);
        btn.setBackground(CARD_COLOR); 
        btn.setForeground(TEXT_DARK);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(10, 15, 10, 15)); // Padding inside button

        // Action Listener to switch cards
        btn.addActionListener((ActionEvent e) -> {
            cardLayout.show(cardContainer, cardName);
            selectButton(btn);
        });
        
        // Mouse Listener for hover and selection effects
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                if (btn.getBackground().equals(CARD_COLOR)) {
                    btn.setBackground(new Color(245, 245, 245)); // Light gray hover
                }
            }
            @Override
            public void mouseExited(java.awt.event.MouseEvent evt) {
                if (btn.getBackground().equals(new Color(245, 245, 245))) {
                    btn.setBackground(CARD_COLOR);
                }
            }
        });
        
        return btn;
    }
    
    // Highlights the selected button and deselects others
    private void selectButton(JButton selectedButton) {
        for (JButton btn : navButtons) {
            if (btn == selectedButton) {
                // Selected state: Light blue background, bold font
                btn.setBackground(SELECTED_TAB_COLOR);
                btn.setForeground(PRIMARY_BLUE);
            } else {
                // Deselected state: White background, normal font color
                btn.setBackground(CARD_COLOR);
                btn.setForeground(TEXT_DARK);
            }
        }
    }
    
    // The rest of the helper methods (createPrimaryButton, createTextButton, etc.) 
    // and section panels need to be moved into their own classes (B, C, D, etc.).
    // For simplicity, here are the button helpers:

    // ----- Button: Primary (Solid Blue) -----
    public static JButton createPrimaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI Semibold", Font.PLAIN, 14));
        btn.setFocusPainted(false);
        btn.setBackground(PRIMARY_BLUE);
        btn.setForeground(Color.WHITE);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(10, 20, 10, 20));

        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btn.setBackground(HOVER_BLUE);
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                btn.setBackground(PRIMARY_BLUE);
            }
        });

        return btn;
    }
    
    // ----- Helper for Creating Input Rows -----
    public static JPanel createInputRow(String labelText, JComponent inputComponent) {
        JPanel panel = new JPanel(new BorderLayout(10, 0));
        panel.setOpaque(false);
        
        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        label.setForeground(TEXT_DARK);
        label.setPreferredSize(new Dimension(150, label.getPreferredSize().height)); 

        panel.add(label, BorderLayout.WEST);
        panel.add(inputComponent, BorderLayout.CENTER);
        
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        return panel;
    }
}