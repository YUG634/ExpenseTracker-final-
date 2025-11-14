import java.awt.*;
import java.util.List;
import java.util.Map;
import javax.swing.*;

public class FamilyPage extends JPanel {  // ← CHANGED: JPanel, not JFrame
    private int currentUserId;
    private String currentUsername;
    private JButton createFamilyButton, joinFamilyButton, backButton;
    private JPanel familiesPanel;
    
    // Color scheme
    private final Color primaryColor = new Color(67, 97, 238);
    private final Color backgroundColor = new Color(18, 18, 30);
    private final Color cardColor = new Color(30, 30, 45);
    private final Color textColor = new Color(240, 240, 240);
    private final Color successColor = new Color(46, 204, 113);

    public FamilyPage(int userId, String username) {
        this.currentUserId = userId;
        this.currentUsername = username;

        // ← REMOVED: JFrame setup (setSize, setUndecorated, setShape, etc.)
        setLayout(null);
        setBackground(backgroundColor);
        setPreferredSize(new Dimension(500, 600)); // Optional: helps in tab

        initializeComponents();
        setupLayout();
        loadUserFamilies();
    }

    private void initializeComponents() {
        createFamilyButton = createStyledButton("Create New Family", primaryColor);
        createFamilyButton.addActionListener(e -> createFamily());
        
        joinFamilyButton = createStyledButton("Join Existing Family", successColor);
        joinFamilyButton.addActionListener(e -> joinFamily());
        
        backButton = createStyledButton("Back to Dashboard", new Color(149, 165, 166));
        backButton.addActionListener(e -> {
            JTabbedPane tabbedPane = (JTabbedPane) SwingUtilities.getAncestorOfClass(JTabbedPane.class, this);
            if (tabbedPane != null) {
                tabbedPane.setSelectedIndex(0); // Go to Dashboard
            }
        });
        
        familiesPanel = new JPanel();
        familiesPanel.setLayout(new BoxLayout(familiesPanel, BoxLayout.Y_AXIS));
        familiesPanel.setOpaque(false);

        // ← REMOVED: Close "X" button — not needed in tab
    }

    private void setupLayout() {
        // Header
        JLabel headerLabel = new JLabel("Family Expenses");
        headerLabel.setBounds(0, 40, 500, 40);
        headerLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        headerLabel.setForeground(textColor);
        headerLabel.setHorizontalAlignment(SwingConstants.CENTER);
        add(headerLabel);

        JLabel subLabel = new JLabel("Manage shared family finances");
        subLabel.setBounds(0, 85, 500, 20);
        subLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subLabel.setForeground(new Color(180, 180, 180));
        subLabel.setHorizontalAlignment(SwingConstants.CENTER);
        add(subLabel);

        // Action buttons panel
        JPanel actionPanel = new JPanel();
        actionPanel.setBounds(50, 120, 400, 60);
        actionPanel.setOpaque(false);
        actionPanel.setLayout(new GridLayout(1, 2, 15, 0));
        actionPanel.add(createFamilyButton);
        actionPanel.add(joinFamilyButton);
        add(actionPanel);

        // Families list panel
        JScrollPane familiesScroll = new JScrollPane(familiesPanel);
        familiesScroll.setBounds(50, 200, 400, 300);
        familiesScroll.setBorder(BorderFactory.createEmptyBorder());
        familiesScroll.setOpaque(false);
        familiesScroll.getViewport().setOpaque(false);
        add(familiesScroll);

        // Back button
        backButton.setBounds(50, 520, 400, 40);
        add(backButton);
    }

    private void loadUserFamilies() {
        familiesPanel.removeAll();
        
        List<Map<String, Object>> families = TransactionDAO.getUserFamilies(currentUserId);
        
        if (families.isEmpty()) {
            JLabel noFamiliesLabel = new JLabel("<html><div style='text-align: center; color: #999;'>No families joined yet.<br>Create or join a family to get started!</div></html>");
            noFamiliesLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            noFamiliesLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            familiesPanel.add(noFamiliesLabel);
        } else {
            for (Map<String, Object> family : families) {
                familiesPanel.add(createFamilyCard(family));
                familiesPanel.add(Box.createRigidArea(new Dimension(0, 10)));
            }
        }
        
        familiesPanel.revalidate();
        familiesPanel.repaint();
    }

    private JPanel createFamilyCard(Map<String, Object> family) {
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(cardColor);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
                g2.setColor(new Color(0, 0, 0, 50));
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 15, 15);
            }
        };
        card.setLayout(new BorderLayout());
        card.setOpaque(false);
        card.setMaximumSize(new Dimension(380, 80));

        JPanel infoPanel = new JPanel(new BorderLayout());
        infoPanel.setOpaque(false);
        infoPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        String familyName = (String) family.get("name");
        JLabel nameLabel = new JLabel(familyName);
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        nameLabel.setForeground(textColor);

        String familyCode = (String) family.get("code");
        Integer memberCount = (Integer) family.get("memberCount");
        JLabel detailsLabel = new JLabel("Code: " + familyCode + " • Members: " + memberCount);
        detailsLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        detailsLabel.setForeground(new Color(180, 180, 180));

        infoPanel.add(nameLabel, BorderLayout.NORTH);
        infoPanel.add(detailsLabel, BorderLayout.SOUTH);

        JButton openButton = createSmallButton("Open");
        openButton.addActionListener(e -> openFamilyDashboard((Integer) family.get("id"), familyName));

        card.add(infoPanel, BorderLayout.CENTER);
        card.add(openButton, BorderLayout.EAST);

        return card;
    }

    private void createFamily() {
        JTextField nameField = new JTextField();
        JTextField codeField = new JTextField();
        
        JPanel panel = new JPanel(new GridLayout(0, 1, 5, 5));
        panel.add(new JLabel("Family Name:"));
        panel.add(nameField);
        panel.add(new JLabel("Family Code (unique):"));
        panel.add(codeField);
        
        int result = JOptionPane.showConfirmDialog(this, panel, "Create New Family", 
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            
        if (result == JOptionPane.OK_OPTION) {
            String familyName = nameField.getText().trim();
            String familyCode = codeField.getText().trim();
            
            if (familyName.isEmpty() || familyCode.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill in all fields", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            if (TransactionDAO.createFamily(familyName, familyCode, currentUserId)) {
                JOptionPane.showMessageDialog(this, "Family created successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                loadUserFamilies();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to create family. Code might already exist.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void joinFamily() {
        JTextField codeField = new JTextField();
        
        JPanel panel = new JPanel(new GridLayout(0, 1, 5, 5));
        panel.add(new JLabel("Enter Family Code:"));
        panel.add(codeField);
        
        int result = JOptionPane.showConfirmDialog(this, panel, "Join Family", 
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            
        if (result == JOptionPane.OK_OPTION) {
            String familyCode = codeField.getText().trim();
            
            if (familyCode.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter a family code", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            if (TransactionDAO.joinFamily(familyCode, currentUserId)) {
                JOptionPane.showMessageDialog(this, "Joined family successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                loadUserFamilies();
            } else {
                JOptionPane.showMessageDialog(this, "Invalid family code or already a member", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void openFamilyDashboard(int familyId, String familyName) {
        // Open in a new window (or embed in tab later)
        FamilyDashboard dashboard = new FamilyDashboard(familyId, familyName, currentUserId, currentUsername);
        dashboard.setVisible(true);
        // ← REMOVED: dispose() — keep tab open
    }

    private JButton createStyledButton(String text, Color color) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(color);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 14));
                FontMetrics fm = g2.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(getText())) / 2;
                int y = (getHeight() + fm.getAscent()) / 2 - 2;
                g2.drawString(getText(), x, y);
            }
        };
        button.setBorder(BorderFactory.createEmptyBorder());
        button.setContentAreaFilled(false);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }

    private JButton createSmallButton(String text) {
        JButton button = new JButton(text);
        button.setBackground(primaryColor);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setBorder(BorderFactory.createEmptyBorder(5, 15, 5, 15));
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }

    // ← REMOVED: main() method — not needed in JPanel
}