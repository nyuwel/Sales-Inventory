import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class DocumentsPanel extends JPanel {

    private static final Color CARD_COLOR = Color.WHITE; 
    private static final Color TEXT_DARK = new Color(68, 68, 68); 

    public DocumentsPanel() {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setOpaque(false);
        
        JPanel contentCard = createCardPanel("Documents and Receipt Formats");
        
        JPanel cardContent = new JPanel();
        cardContent.setLayout(new BoxLayout(cardContent, BoxLayout.Y_AXIS));
        cardContent.setOpaque(false);
        
        // Receipt Format Selector
        JComboBox<String> receiptFormatSelector = new JComboBox<>(new String[]{"Standard (80mm Thermal)", "Letter (A4 Invoice)", "Plain Text"});
        receiptFormatSelector.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        // Logo Checkbox
        JCheckBox logoCheckbox = new JCheckBox("Include Business Logo on Receipt");
        logoCheckbox.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        logoCheckbox.setSelected(true);
        logoCheckbox.setOpaque(false);
        
        // Footer Field
        JTextField footerField = new JTextField("Thank you for choosing Dagamis Woodwork!");
        footerField.setFont(new Font("Segoe UI", Font.ITALIC, 14));

        cardContent.add(SettingsPanel.createInputRow("Default Receipt Format:", receiptFormatSelector));
        cardContent.add(Box.createRigidArea(new Dimension(0, 10)));
        cardContent.add(logoCheckbox);
        cardContent.add(Box.createRigidArea(new Dimension(0, 15)));
        cardContent.add(SettingsPanel.createInputRow("Receipt Footer Text:", footerField));
        cardContent.add(Box.createRigidArea(new Dimension(0, 20)));
        
        cardContent.add(SettingsPanel.createPrimaryButton("Save Document Settings"));

        contentCard.add(cardContent, BorderLayout.CENTER);
        
        add(contentCard);
        add(Box.createVerticalGlue()); 
    }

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