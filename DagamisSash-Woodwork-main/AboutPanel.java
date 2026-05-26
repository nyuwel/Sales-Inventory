import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class AboutPanel extends JPanel {

    private static final Color CARD_COLOR = Color.WHITE; 
    private static final Color TEXT_DARK = new Color(68, 68, 68); 
    private static final Color DETAIL_TEXT_COLOR = new Color(100, 100, 100); // Slightly lighter for values

    public AboutPanel() {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setOpaque(false);
        
        JPanel contentCard = createCardPanel("System Information");

        JPanel infoContainer = new JPanel();
        infoContainer.setLayout(new BoxLayout(infoContainer, BoxLayout.Y_AXIS));
        infoContainer.setOpaque(false);
        infoContainer.setBorder(new EmptyBorder(10, 0, 0, 0));

        // Subtitle (for "View system details and status")
        JLabel subtitle = new JLabel("View system details and status");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitle.setForeground(DETAIL_TEXT_COLOR);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        // Add the detailed stat rows
        infoContainer.add(subtitle);
        infoContainer.add(Box.createRigidArea(new Dimension(0, 15)));
        infoContainer.add(createStatRow("System Version", "1.0.0"));
        infoContainer.add(createStatRow("Database Size", "2.4 MB"));
        infoContainer.add(createStatRow("Total Products", "342"));
        infoContainer.add(createStatRow("Total Transactions", "0"));
        infoContainer.add(createStatRow("Active Users", "2"));
        infoContainer.add(createStatRow("Server Status", "Online")); 
        
        contentCard.add(infoContainer, BorderLayout.CENTER);
        
        add(contentCard);
        add(Box.createVerticalGlue()); // Push content to the top
    }

    // ----- Helper to create a single row for a statistic -----
    private JPanel createStatRow(String label, String value) {
        // Use BorderLayout to easily place label on left and value on right
        JPanel row = new JPanel(new BorderLayout());
        row.setBackground(CARD_COLOR);
        
        // Use a compound border for the visual card effect on each row
        row.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(230, 230, 230), 1), // Light border
            new EmptyBorder(12, 15, 12, 15) // Inner padding
        ));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        // Label (Description) - Left side
        JLabel labelComp = new JLabel(label);
        labelComp.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        labelComp.setForeground(TEXT_DARK);
        
        // Value (Statistic) - Right side
        JLabel valueComp = new JLabel(value);
        valueComp.setFont(new Font("Segoe UI Semibold", Font.BOLD, 14));
        valueComp.setForeground(DETAIL_TEXT_COLOR);
        valueComp.setHorizontalAlignment(SwingConstants.RIGHT); // Align text to the right

        row.add(labelComp, BorderLayout.WEST);
        row.add(valueComp, BorderLayout.EAST);

        return row;
    }

    // Helper method to create the visual card container (reused from previous response)
    private JPanel createCardPanel(String titleText) {
        JPanel card = new JPanel();
        card.setLayout(new BorderLayout(0, 15));
        card.setBackground(CARD_COLOR);
        // Remove the outer card border since the rows now have individual borders
        // card.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220), 1));
        card.setBorder(new EmptyBorder(25, 30, 25, 30)); 
        card.setAlignmentX(Component.LEFT_ALIGNMENT); 

        JLabel title = new JLabel(titleText);
        title.setFont(new Font("Segoe UI Semibold", Font.BOLD, 18));
        title.setForeground(TEXT_DARK);
        
        card.add(title, BorderLayout.NORTH);

        return card;
    }
}