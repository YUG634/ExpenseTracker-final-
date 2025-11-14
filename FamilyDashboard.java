import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.sql.Date;
import java.util.List;
import java.util.Map;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class FamilyDashboard extends JFrame {
    private int familyId;
    private String familyName;
    private int currentUserId;
    private String currentUsername;
    
    // Color scheme matching FamilyPage
    private final Color primaryColor = new Color(67, 97, 238);
    private final Color backgroundColor = new Color(18, 18, 30);
    private final Color cardColor = new Color(30, 30, 45);
    private final Color textColor = new Color(240, 240, 240);
    private final Color successColor = new Color(46, 204, 113);
    private final Color warningColor = new Color(241, 196, 15);
    private final Color dangerColor = new Color(231, 76, 60);
    
    private JLabel familyNameLabel;
    private JLabel totalExpensesLabel;
    private JTable expensesTable;
    private DefaultTableModel tableModel;
    private JButton addExpenseButton, addMemberButton, backButton, settleUpButton;

    public FamilyDashboard(int familyId, String familyName, int currentUserId, String currentUsername) {
        this.familyId = familyId;
        this.familyName = familyName;
        this.currentUserId = currentUserId;
        this.currentUsername = currentUsername;
        
        initializeFrame();
        initializeComponents();
        setupLayout();
        loadFamilyData();
    }

    private void initializeFrame() {
        setTitle("Family Dashboard - " + familyName);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(800, 700);
        setLocationRelativeTo(null);
        setUndecorated(true);
        setShape(new RoundRectangle2D.Double(0, 0, 800, 700, 30, 30));
        getContentPane().setBackground(backgroundColor);
    }

    private void initializeComponents() {
        // Family name label
        familyNameLabel = new JLabel(familyName, SwingConstants.CENTER);
        familyNameLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
        familyNameLabel.setForeground(textColor);

        // Total expenses label
        totalExpensesLabel = new JLabel("Loading...", SwingConstants.CENTER);
        totalExpensesLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        totalExpensesLabel.setForeground(primaryColor);

        // Expenses table
        String[] columns = {"Description", "Amount", "Paid By", "Date", "Category"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Make table non-editable
            }
        };
        expensesTable = new JTable(tableModel);
        expensesTable.setBackground(cardColor);
        expensesTable.setForeground(textColor);
        expensesTable.setSelectionBackground(primaryColor);
        expensesTable.setSelectionForeground(Color.WHITE);
        expensesTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        expensesTable.setRowHeight(30);
        expensesTable.getTableHeader().setBackground(primaryColor);
        expensesTable.getTableHeader().setForeground(Color.WHITE);
        expensesTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));

        // Buttons
        addExpenseButton = createStyledButton("Add Expense", successColor);
        addExpenseButton.addActionListener(e -> addExpense());

        addMemberButton = createStyledButton("Add Member", primaryColor);
        addMemberButton.addActionListener(e -> addMember());

        settleUpButton = createStyledButton("Settle Up", warningColor);
        settleUpButton.addActionListener(e -> settleUp());

        backButton = createStyledButton("Back to Families", new Color(149, 165, 166));
        backButton.addActionListener(e -> goBack());
    }

    private void setupLayout() {
        setLayout(null);

        // Close button
        JButton closeButton = createCloseButton();
        closeButton.setBounds(750, 10, 30, 30);
        add(closeButton);

        // Header
        familyNameLabel.setBounds(0, 40, 800, 40);
        add(familyNameLabel);

        totalExpensesLabel.setBounds(0, 90, 800, 30);
        add(totalExpensesLabel);

        // Action buttons panel
        JPanel actionPanel = new JPanel();
        actionPanel.setBounds(50, 140, 700, 50);
        actionPanel.setOpaque(false);
        actionPanel.setLayout(new GridLayout(1, 3, 15, 0));
        
        actionPanel.add(addExpenseButton);
        actionPanel.add(addMemberButton);
        actionPanel.add(settleUpButton);
        add(actionPanel);

        // Expenses table
        JScrollPane tableScroll = new JScrollPane(expensesTable);
        tableScroll.setBounds(50, 210, 700, 350);
        tableScroll.setBorder(BorderFactory.createLineBorder(new Color(60, 60, 80), 1));
        tableScroll.getViewport().setBackground(cardColor);
        add(tableScroll);

        // Back button
        backButton.setBounds(50, 580, 700, 40);
        add(backButton);
    }

    private void loadFamilyData() {
        // Load family expenses from database
        loadExpenses();
        updateTotalExpenses();
    }

    private void loadExpenses() {
        // Clear existing data
        tableModel.setRowCount(0);
        
        // Get real data from TransactionDAO
        List<Map<String, Object>> expenses = TransactionDAO.getFamilyTransactions(familyId);
        
        for (Map<String, Object> expense : expenses) {
            Object[] row = {
                expense.get("description"),
                expense.get("amount"),
                expense.get("username"),
                expense.get("date"),
                expense.get("category")
            };
            tableModel.addRow(row);
        }
        
        if (expenses.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "No expenses found for this family. Add your first expense!", 
                "No Data", 
                JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void updateTotalExpenses() {
        // Calculate total from database
        Map<String, Double> totals = TransactionDAO.getFamilyFinancialTotals(familyId);
        // The DAO method returns total spent per user. We sum them for a grand total.
        double totalFamilyExpenses = totals.values().stream().mapToDouble(Double::doubleValue).sum();

        totalExpensesLabel.setText(String.format("Total Family Expenses: Rs%.2f",
            totalFamilyExpenses));
    }

    private void addExpense() {
        JPanel panel = new JPanel(new GridLayout(0, 2, 10, 10));
        
        JTextField descriptionField = new JTextField();
        JTextField amountField = new JTextField();
        
        // Category dropdown
        String[] categories = {"Food", "Utilities", "Entertainment", "Transport", "Healthcare", "Education", "Other"};
        JComboBox<String> categoryCombo = new JComboBox<>(categories);

        panel.add(new JLabel("Description:")); // Removed Type dropdown
        panel.add(descriptionField);
        panel.add(new JLabel("Amount (Rs):"));
        panel.add(amountField);
        panel.add(new JLabel("Category:"));
        panel.add(categoryCombo);
        
        int result = JOptionPane.showConfirmDialog(this, panel, "Add New Family Transaction", 
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            
        if (result == JOptionPane.OK_OPTION) {
            String description = descriptionField.getText().trim();
            String amountStr = amountField.getText().trim();
            String category = (String) categoryCombo.getSelectedItem();
            
            if (description.isEmpty() || amountStr.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill in all fields", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            try {
                double amount = Double.parseDouble(amountStr);
                if (amount <= 0) {
                    JOptionPane.showMessageDialog(this, "Amount must be a positive number.", "Invalid Amount", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                // Create transaction object
                // For family expenses, the type is implicitly EXPENSE.
                Transaction transaction = new Transaction(
                    TransactionType.EXPENSE,
                    category, amount, description,
                    Date.valueOf(java.time.LocalDate.now()));
                
                // Add to database
                int transactionId = TransactionDAO.addFamilyTransaction(familyId, currentUserId, transaction);
                
                if (transactionId != -1) {
                    JOptionPane.showMessageDialog(this, "Transaction added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                    loadExpenses();
                    updateTotalExpenses();
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to add transaction", "Error", JOptionPane.ERROR_MESSAGE);
                }
                
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Please enter a valid amount", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void addMember() {
        // Get family code from database
        String familyCode = getFamilyCode();
        
        JPanel panel = new JPanel(new GridLayout(0, 1, 10, 10));
        panel.add(new JLabel("Share this family code with others:"));
        
        JLabel codeLabel = new JLabel("Family Code: " + familyCode);
        codeLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        codeLabel.setForeground(primaryColor);
        codeLabel.setHorizontalAlignment(SwingConstants.CENTER);
        panel.add(codeLabel);
        
        panel.add(new JLabel("<html><div style='text-align: center; color: #999;'>Others can join using this code in the Family Page</div></html>"));
        
        JOptionPane.showMessageDialog(this, panel, "Family Invitation Code", JOptionPane.INFORMATION_MESSAGE);
    }

    private void settleUp() {
        // Get family members and their balances
        Map<String, Double> memberBalances = calculateMemberBalances();
        
        if (memberBalances.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "No settlement calculations available. Add some transactions first.", 
                "Settle Up", 
                JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        StringBuilder settlementInfo = new StringBuilder();
        settlementInfo.append("<html><div style='text-align: center;'>");
        settlementInfo.append("<h3>Family Settlement Summary</h3>");
        
        for (Map.Entry<String, Double> entry : memberBalances.entrySet()) {
            String username = entry.getKey();
            double balance = entry.getValue();
            String status = balance >= 0 ? "gets Rs" + String.format("%.2f", balance) : "owes Rs" + String.format("%.2f", -balance);
            settlementInfo.append(username + ": " + status + "<br>");
        }
        
        settlementInfo.append("</div></html>");
        
        JOptionPane.showMessageDialog(this, settlementInfo.toString(), "Settle Up", JOptionPane.INFORMATION_MESSAGE);
    }

    private Map<String, Double> calculateMemberBalances() {
        Map<String, Double> balances = new java.util.HashMap<>();
        List<Map<String, Object>> transactions = TransactionDAO.getFamilyTransactions(familyId);

        for (Map<String, Object> transaction : transactions) {
            String username = (String) transaction.get("username");
            double amount = (Double) transaction.get("amount");

            // In a family context, all transactions are shared expenses.
            // The user who paid gets a positive credit.
            balances.put(username, balances.getOrDefault(username, 0.0) + amount);
        }
        return balances;
    }

    private void goBack() {
        dispose();
        new ExpenseTrackerUI(currentUserId, currentUsername, 3); // Re-opens main UI on the Family tab
    }

    private String getFamilyCode() {
        List<Map<String, Object>> userFamilies = TransactionDAO.getUserFamilies(currentUserId);
        for (Map<String, Object> family : userFamilies) {
            // Check if the current family's ID matches the one from the list
            if (family.get("FamilyID") != null && (Integer) family.get("FamilyID") == this.familyId) {
                return (String) family.get("FamilyCode");
            }
        }
        return "Unknown";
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
        
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.repaint();
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                button.repaint();
            }
        });
        
        return button;
    }

    private JButton createCloseButton() {
        JButton closeButton = new JButton("X") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                g2.setColor(dangerColor);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
                
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 14));
                FontMetrics fm = g2.getFontMetrics();
                int x = (getWidth() - fm.stringWidth("X")) / 2;
                int y = (getHeight() + fm.getAscent()) / 2 - 2;
                g2.drawString("X", x, y);
            }
        };
        closeButton.setBorder(BorderFactory.createEmptyBorder());
        closeButton.setContentAreaFilled(false);
        closeButton.setFocusPainted(false);
        closeButton.addActionListener(e -> dispose());
        return closeButton;
    }

    // For testing
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }
            new FamilyDashboard(1, "Smith Family", 1, "John").setVisible(true);
        });
    }
}
