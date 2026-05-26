import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class FinancialPanel extends JPanel {

    private static final Color CARD_COLOR = Color.WHITE; 
    private static final Color TEXT_DARK = new Color(68, 68, 68); 

    public FinancialPanel() {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setOpaque(false);
        
        // Wrap the content in a card
        JPanel contentCard = createCardPanel("Financial and Tax Rates");
        
        JPanel cardContent = new JPanel();
        cardContent.setLayout(new BoxLayout(cardContent, BoxLayout.Y_AXIS));
        cardContent.setOpaque(false);

        // Tax Rate Input
        JTextField taxRateField = new JTextField("12.0");
        taxRateField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        // Currency Selector
        JComboBox<String> currencySelector = new JComboBox<>(new String[]{"PHP (₱)", "USD ($)", "EUR (€)"});
        currencySelector.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        // Add inputs using the helper from SettingsPanelMain
        cardContent.add(SettingsPanel.createInputRow("Sales Tax Rate (%):", taxRateField));
        cardContent.add(Box.createRigidArea(new Dimension(0, 10)));
        cardContent.add(SettingsPanel.createInputRow("Default Currency:", currencySelector));
        cardContent.add(Box.createRigidArea(new Dimension(0, 20)));
        
        // Save Button
        cardContent.add(SettingsPanel.createPrimaryButton("Update Financial Settings"));

        contentCard.add(cardContent, BorderLayout.CENTER);
        
        add(contentCard);
        add(Box.createVerticalGlue()); // Push content to the top
    }

    // Helper method to create the visual card container (reused from previous response)
    private JPanel createCardPanel(String titleText) {
        JPanel card = new JPanel();
        card.setLayout(new BorderLayout(0, 15));
        card.setBackground(CARD_COLOR);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 220, 220), 1), 
            new EmptyBorder(25, 30, 25, 30)
        ));
        card.setAlignmentX(Component.LEFT_ALIGNMENT); 

        JLabel title = new JLabel(titleText);
        title.setFont(new Font("Segoe UI Semibold", Font.BOLD, 18));
        title.setForeground(TEXT_DARK);
        
        card.add(title, BorderLayout.NORTH);

        return card;
    }
}