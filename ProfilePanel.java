import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.Locale;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class ProfilePanel extends JPanel {
    private final Color backgroundDark = new Color(18, 18, 30);
    private final Color panelLight = new Color(30, 30, 45);
    private final Color cardColor = new Color(40, 40, 55);
    private final Color textLight = new Color(240, 240, 240);
    private final Color textMuted = new Color(180, 180, 180);
    private final Color primaryColor = new Color(67, 97, 238);
    private final Color successColor = new Color(46, 204, 113);
    private final Color dangerColor = new Color(231, 76, 60);
    
    private final Font titleFont = new Font("Segoe UI", Font.BOLD, 28);
    private final Font nameFont = new Font("Segoe UI", Font.BOLD, 24);
    private final Font labelFont = new Font("Segoe UI", Font.PLAIN, 14);
    private final Font valueFont = new Font("Segoe UI", Font.BOLD, 16);
    private final Font statFont = new Font("Segoe UI", Font.BOLD, 20);
    private final Font buttonFont = new Font("Segoe UI", Font.BOLD, 14);

    private final int userId;
    private final String username;
    private String email = "Loading...";
    private String createdAt = "Loading...";
    private final NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(Locale.of("en", "IN"));

    // UI Components
    private JLabel emailValueLabel;
    private JLabel memberSinceValueLabel;
    private JLabel transactionCountValueLabel;
    private JLabel balanceValueLabel;
    private JLabel incomeValueLabel;
    private JLabel expenseValueLabel;

    public ProfilePanel(int userId, String username) {
        this.userId = userId;
        this.username = username;
        
        setBackground(backgroundDark);
        setLayout(new BorderLayout());
        
        initializeUI();
        loadUserData();
    }

    private void initializeUI() {
        // Main container with padding
        JPanel mainContainer = new JPanel(new BorderLayout());
        mainContainer.setBackground(backgroundDark);
        mainContainer.setBorder(new EmptyBorder(20, 40, 20, 40));
        
        // Header
        JLabel headerLabel = new JLabel("User Profile", SwingConstants.CENTER);
        headerLabel.setFont(titleFont);
        headerLabel.setForeground(textLight);
        headerLabel.setBorder(new EmptyBorder(0, 0, 30, 0));
        
        // Content panel
        JPanel contentPanel = new JPanel(new GridLayout(1, 2, 30, 0));
        contentPanel.setOpaque(false);
        
        // Left panel - User info
        contentPanel.add(createUserInfoPanel());
        
        // Right panel - Financial stats
        contentPanel.add(createFinancialPanel());
        
        mainContainer.add(headerLabel, BorderLayout.NORTH);
        mainContainer.add(contentPanel, BorderLayout.CENTER);
        
        add(mainContainer);
    }

    private JPanel createUserInfoPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(panelLight);
        panel.setLayout(new BorderLayout());
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(60, 60, 80), 1),
            new EmptyBorder(25, 25, 25, 25)
        ));

        JPanel userInfo = new JPanel();
        userInfo.setOpaque(false);
        userInfo.setLayout(new BoxLayout(userInfo, BoxLayout.Y_AXIS));

        // Profile icon and name
        JPanel namePanel = new JPanel(new BorderLayout(15, 0));
        namePanel.setOpaque(false);
        
        // REMOVED ICON
        JLabel nameLabel = new JLabel(username);
        nameLabel.setFont(nameFont);
        nameLabel.setForeground(textLight);
        
        namePanel.add(nameLabel, BorderLayout.CENTER);
        userInfo.add(namePanel);
        
        userInfo.add(Box.createRigidArea(new Dimension(0, 30)));

        // User details
        userInfo.add(createDetailRow("Email:"));
        userInfo.add(Box.createRigidArea(new Dimension(0, 15)));
        userInfo.add(createDetailRow("Member Since:"));
        userInfo.add(Box.createRigidArea(new Dimension(0, 15)));
        userInfo.add(createDetailRow("Total Transactions:"));

        userInfo.add(Box.createVerticalGlue());

        // Refresh button
        JButton refreshButton = new JButton("Refresh Data");
        refreshButton.setBackground(primaryColor);
        refreshButton.setForeground(Color.BLACK);
        refreshButton.setFont(buttonFont);
        refreshButton.setFocusPainted(false);
        refreshButton.setBorder(BorderFactory.createEmptyBorder(12, 25, 12, 25));
        refreshButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        refreshButton.addActionListener(e -> loadUserData());
        
        userInfo.add(refreshButton);

        panel.add(userInfo, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createDetailRow(String label) {
        JPanel panel = new JPanel(new BorderLayout(10, 0));
        panel.setOpaque(false);
        panel.setMaximumSize(new Dimension(400, 25));

        JPanel textPanel = new JPanel(new BorderLayout());
        textPanel.setOpaque(false);

        JLabel labelLabel = new JLabel(label);
        labelLabel.setFont(labelFont);
        labelLabel.setForeground(textMuted);

        JLabel valueLabel = new JLabel("Loading...");
        valueLabel.setFont(valueFont);
        valueLabel.setForeground(textLight);
        valueLabel.setHorizontalAlignment(SwingConstants.RIGHT);

        textPanel.add(labelLabel, BorderLayout.WEST);
        textPanel.add(valueLabel, BorderLayout.CENTER);

        panel.add(textPanel, BorderLayout.CENTER);

        // Store reference to value labels
        switch (label) {
            case "Email:":
                emailValueLabel = valueLabel;
                break;
            case "Member Since:":
                memberSinceValueLabel = valueLabel;
                break;
            case "Total Transactions:":
                transactionCountValueLabel = valueLabel;
                break;
        }

        return panel;
    }

    private JPanel createFinancialPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(panelLight);
        panel.setLayout(new BorderLayout());
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(60, 60, 80), 1),
            new EmptyBorder(25, 25, 25, 25)
        ));

        JLabel statsHeader = new JLabel("Financial Summary");
        statsHeader.setFont(valueFont);
        statsHeader.setForeground(textLight);
        statsHeader.setBorder(new EmptyBorder(0, 0, 20, 0));

        JPanel statsPanel = new JPanel();
        statsPanel.setOpaque(false);
        statsPanel.setLayout(new GridLayout(3, 1, 15, 15));

        // Create financial cards
        statsPanel.add(createFinancialCard("Current Balance", "₹0.00", successColor));
        statsPanel.add(createFinancialCard("Total Income", "₹0.00", successColor));
        statsPanel.add(createFinancialCard("Total Expenses", "₹0.00", dangerColor));

        panel.add(statsHeader, BorderLayout.NORTH);
        panel.add(statsPanel, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createFinancialCard(String title, String value, Color color) {
        JPanel card = new JPanel(new BorderLayout(15, 0));
        card.setBackground(cardColor);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(60, 60, 80), 1),
            new EmptyBorder(15, 15, 15, 15)
        ));

        // Text content
        JPanel textPanel = new JPanel();
        textPanel.setOpaque(false);
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(labelFont);
        titleLabel.setForeground(textMuted);

        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(statFont);
        valueLabel.setForeground(color);

        textPanel.add(titleLabel);
        textPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        textPanel.add(valueLabel);

        card.add(textPanel, BorderLayout.CENTER);

        // Store reference to value labels
        switch (title) {
            case "Current Balance":
                balanceValueLabel = valueLabel;
                break;
            case "Total Income":
                incomeValueLabel = valueLabel;
                break;
            case "Total Expenses":
                expenseValueLabel = valueLabel;
                break;
        }

        return card;
    }

    private void loadUserData() {
        System.out.println("Loading user data for ID: " + userId);
        
        // Load user profile data
        loadUserProfileFromDB();
        
        // Load financial data using TransactionDAO
        loadFinancialData();
        
        // Update UI with loaded data
        refreshUI();
    }

    private void loadUserProfileFromDB() {
        String sql = "SELECT email, created_at FROM users WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                email = rs.getString("email");
                if (email == null) email = "Not set";
                
                createdAt = rs.getTimestamp("created_at").toString();
                System.out.println("Loaded profile: " + email + ", " + createdAt);
            } else {
                email = "User not found";
                createdAt = "Unknown";
            }
        } catch (SQLException e) {
            e.printStackTrace();
            email = "Error loading";
            createdAt = "Error loading";
            System.err.println("Error loading user profile: " + e.getMessage());
        }
    }

    private void loadFinancialData() {
        try {
            // Use TransactionDAO to get financial data
            double[] totals = TransactionDAO.getFinancialTotals(userId);
            if (totals != null && totals.length >= 2) {
                double income = totals[0];
                double expenses = totals[1];
                double balance = income - expenses;
                int transactionCount = TransactionDAO.getAllTransactions(userId).size();
                
                System.out.println("Financial data - Balance: " + balance + ", Income: " + income + ", Expenses: " + expenses);
                
                // Update the UI components
                updateFinancialUI(balance, income, expenses, transactionCount);
            } else {
                System.err.println("TransactionDAO returned null or insufficient data");
                updateFinancialUI(0, 0, 0, 0);
            }
        } catch (Exception e) {
            System.err.println("Error loading financial data: " + e.getMessage());
            e.printStackTrace();
            updateFinancialUI(0, 0, 0, 0);
        }
    }

    private void updateFinancialUI(double balance, double income, double expenses, int transactionCount) {
        // Update the financial cards
        if (balanceValueLabel != null) balanceValueLabel.setText(formatAmount(balance));
        if (incomeValueLabel != null) incomeValueLabel.setText(formatAmount(income));
        if (expenseValueLabel != null) expenseValueLabel.setText(formatAmount(expenses));
        
        // Update user info labels
        if (emailValueLabel != null) emailValueLabel.setText(email);
        if (memberSinceValueLabel != null) memberSinceValueLabel.setText(createdAt != null ? createdAt.substring(0, 10) : "N/A");
        if (transactionCountValueLabel != null) transactionCountValueLabel.setText(String.valueOf(transactionCount));
    }

    private void refreshUI() {
        // Force UI refresh
        revalidate();
        repaint();
        
        System.out.println("UI refreshed with latest data");
    }

    private String formatAmount(double amount) {
        return currencyFormat.format(amount);
    }
}