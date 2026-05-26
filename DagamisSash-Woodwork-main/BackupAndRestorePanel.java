import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class BackupAndRestorePanel extends JPanel {

    private static final Color CARD_COLOR = Color.WHITE; 
    private static final Color TEXT_DARK = new Color(68, 68, 68); 

    public BackupAndRestorePanel() {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setOpaque(false);
        
        // Wrap the content in a card for better visual appeal
        JPanel contentCard = createCardPanel("Data Backup and Recovery");
        
        // Add content to the card
        JPanel cardContent = new JPanel();
        cardContent.setLayout(new BoxLayout(cardContent, BoxLayout.Y_AXIS));
        cardContent.setOpaque(false);

        JLabel lastBackup = new JLabel("Last successful backup: 2025-11-22 10:00 AM");
        lastBackup.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lastBackup.setForeground(TEXT_DARK);
        
        // Horizontal grouping for action buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        buttonPanel.setOpaque(false); 

        JButton backupNow = SettingsPanel.createPrimaryButton("Run Backup Now");
        // Reusing the createTextButton logic from the previous answer, 
        // you would need to make that helper static or reuse the logic here.
        JButton restoreData = new JButton("Restore from File..."); 
        restoreData.setFont(new Font("Segoe UI Semibold", Font.PLAIN, 14));
        restoreData.setForeground(new Color(33, 150, 243));

        buttonPanel.add(backupNow);
        buttonPanel.add(restoreData);

        cardContent.add(lastBackup);
        cardContent.add(Box.createRigidArea(new Dimension(0, 15)));
        cardContent.add(buttonPanel);
        
        contentCard.add(cardContent, BorderLayout.CENTER);
        
        // Add the card to this main panel
        add(contentCard);
        add(Box.createVerticalGlue()); // Push content to the top
    }

    // Helper method to create the visual card container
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