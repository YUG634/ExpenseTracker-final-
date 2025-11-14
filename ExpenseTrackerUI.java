import java.awt.*;
import java.sql.Date;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;

public class ExpenseTrackerUI extends JFrame {
    
    private List<Transaction> transactions = new ArrayList<>();
    private DefaultTableModel tableModel;
    
    // User-specific fields
    private int currentUserId;
    private String currentUsername;
    private final NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(Locale.of("en", "IN"));
    
    // Fields to hold stat card labels for updating
    private JLabel balanceAmount;
    private JLabel incomeAmount;
    private JLabel expenseAmount;
    private JComboBox<String> catCombo; // Make it a field to update it

    // Fields to track financial totals
    private double totalBalance = 0.0;
    private double totalIncome = 0.0;
    private double totalExpenses = 0.0;

    private DataVisualizationPanel vizPanel; // Panel for data visualization

    // Default constructor
    public ExpenseTrackerUI(int userId, String username) {
        this(userId, username, 0); // Default to the first tab (Dashboard)
    }

    // New constructor to open a specific tab
    public ExpenseTrackerUI(int userId, String username, int selectedTab) {
        super("Expense Tracker - " + username);
        this.currentUserId = userId;
        this.currentUsername = username;

        // Ensure selectedTab is within bounds
        if (selectedTab < 0 || selectedTab > 2) selectedTab = 0;
        
        tableModel = new DefaultTableModel(new String[]{"Type", "Amount", "Category", "Description", "Edit", "Delete"}, 0);
        
        // Continue with UI setup
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1150, 720);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(new Color(245, 247, 250));

        // Main content panel that will be part of the first tab
        JPanel content = new JPanel(new GridBagLayout());
        content.setOpaque(false);
        content.setBorder(new EmptyBorder(0, 10, 0, 10));

        // Create the tabbed pane
        JTabbedPane tabbedPane = new JTabbedPane();
        

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(16, 20, 16, 20);
        c.fill = GridBagConstraints.BOTH;

        // ----- HEADER -----
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        // Left side - Title
        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        titlePanel.setOpaque(false);
        
        JLabel title = new JLabel("Expense Tracker");
        title.setFont(new Font("Segoe UI", Font.BOLD, 30));

        JLabel subtitle = new JLabel("Track your income and expenses with ease");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitle.setForeground(new Color(120, 130, 140));

        titlePanel.add(title);
        titlePanel.add(Box.createRigidArea(new Dimension(10, 0)));
        titlePanel.add(subtitle);

        // Right side - Logout button
        JPanel logoutPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        logoutPanel.setOpaque(false);

        JButton logoutButton = new JButton(" " + currentUsername);
        logoutButton.setBackground(new Color(231, 76, 60));
        logoutButton.setForeground(Color.BLACK);
        logoutButton.setFocusPainted(false);
        logoutButton.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        logoutButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        logoutButton.addActionListener(e -> logout());

        logoutPanel.add(logoutButton);

        header.add(titlePanel, BorderLayout.WEST);
        header.add(logoutPanel, BorderLayout.EAST);

        c.gridx = 0;
        c.gridy = 0;
        c.gridwidth = 3;
        c.weightx = 1;
        c.weighty = 0;
        content.add(header, c);

        // ----- STAT CARDS -----
        JPanel cards = new JPanel(new GridLayout(1, 3, 18, 0));
        cards.setOpaque(false);
        cards.add(createStatCard("Balance", "₹0.00", "Current balance", new Color(22, 169, 233)));
        cards.add(createStatCard("Income", "₹0.00", "Total income", new Color(34, 196, 126)));
        cards.add(createStatCard("Expenses", "₹0.00", "Total expenses", new Color(242, 92, 92)));
        c.gridy = 1;
        c.gridwidth = 3;
        c.weighty = 0;
        content.add(cards, c);

        // ----- LEFT PANEL: Add Transaction -----
        JPanel left = new RoundedPanel(14, Color.WHITE);
        left.setLayout(new GridBagLayout());
        left.setBorder(new EmptyBorder(18, 18, 18, 18));

        GridBagConstraints L = new GridBagConstraints();
        L.fill = GridBagConstraints.HORIZONTAL;
        L.insets = new Insets(8, 8, 8, 8);

        JLabel addLbl = new JLabel("Add Transaction");
        addLbl.setFont(new Font("Segoe UI", Font.BOLD, 16));

        L.gridx = 0;
        L.gridy = 0;
        L.gridwidth = 2;
        left.add(addLbl, L);

        L.gridwidth = 1;
        L.gridy++;
        left.add(new JLabel("Type"), L);

        L.gridx = 1;
        JComboBox<String> typeCombo = new JComboBox<>(new String[]{"Expense", "Income"});
        typeCombo.setBackground(Color.WHITE);
        left.add(typeCombo, L);

        L.gridx = 0;
        L.gridy++;
        left.add(new JLabel("Amount"), L);

        L.gridx = 1;
        JTextField amountField = new JTextField("0.00");
        left.add(amountField, L);

        L.gridx = 0;
        L.gridy++;
        left.add(new JLabel("Category"), L);

        L.gridx = 1;
        // JComboBox<String> catCombo = new JComboBox<>(new String[]{"Select category", "Food", "Transport", "Shopping", "Salary", "Other"}); // Removed hardcoded categories
        catCombo = new JComboBox<>();
        loadCategoryComboBox(); // Load categories dynamically
        catCombo.setBackground(Color.WHITE);
        left.add(catCombo, L);

        L.gridx = 0;
        L.gridy++;
        L.gridwidth = 2;
        left.add(new JLabel("Description (Optional)"), L);

        L.gridy++;
        JTextField descField = new JTextField();
        left.add(descField, L);

        L.gridy++;
        JButton addBtn = new JButton("Add Transaction");
        addBtn.setBackground(new Color(10, 145, 210));
        addBtn.setForeground(Color.BLACK);
        addBtn.setFocusPainted(false);
        addBtn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(10, 145, 210), 1),
            BorderFactory.createEmptyBorder(6, 12, 6, 12)
        ));
        left.add(addBtn, L);

        c.gridy = 2;
        c.gridx = 0;
        c.gridwidth = 1;
        c.weightx = 0.45;
        c.weighty = 1;
        content.add(left, c);

        // ----- RIGHT PANEL: Recent Transactions -----
        JPanel right = new RoundedPanel(14, Color.WHITE);
        right.setLayout(new BorderLayout());
        right.setBorder(new EmptyBorder(18, 18, 18, 18)); 

        JLabel recentTitle = new JLabel("Recent Transactions");
        recentTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        right.add(recentTitle, BorderLayout.NORTH);

        JTable txnTable = new JTable(tableModel);
        txnTable.setRowHeight(36);
        txnTable.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txnTable.setShowGrid(false);
        txnTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 15));
        txnTable.getTableHeader().setReorderingAllowed(false);
        txnTable.getTableHeader().setBackground(new Color(240, 240, 240));

        JScrollPane scrollPane = new JScrollPane(txnTable);
        scrollPane.setBorder(null);
        right.add(scrollPane, BorderLayout.CENTER);

        c.gridx = 1;
        c.gridwidth = 2;
        c.weightx = 0.55;
        content.add(right, c);

        // --- Set Renderers and Editors for Button Columns ---
        txnTable.getColumn("Edit").setCellRenderer(new ButtonRenderer("Edit"));
        txnTable.getColumn("Edit").setCellEditor(new ButtonEditor(new JCheckBox(), "Edit", this, txnTable));

        txnTable.getColumn("Delete").setCellRenderer(new ButtonRenderer("Delete"));
        txnTable.getColumn("Delete").setCellEditor(new ButtonEditor(new JCheckBox(), "Delete", this, txnTable));

        // --- SETUP TABS (vizPanel must be created BEFORE addBtn listener) ---
        vizPanel = new DataVisualizationPanel(transactions, currentUserId);
        
        tabbedPane.addTab("Dashboard", content);
        tabbedPane.addTab("Profile", new ProfilePanel(currentUserId, currentUsername));
        tabbedPane.addTab("Data Visualization", vizPanel);
        FamilyPage familyPanel = new FamilyPage(currentUserId, currentUsername);
        tabbedPane.addTab("Family", familyPanel);

        // Set the selected tab based on the constructor parameter
        tabbedPane.setSelectedIndex(selectedTab);

        add(tabbedPane, BorderLayout.CENTER);

        // --- ACTION LISTENERS (Now safe: vizPanel is initialized) ---
        addBtn.addActionListener(e -> {
            String type = (String) typeCombo.getSelectedItem();
            String amountStr = amountField.getText().trim();
            String category = (String) catCombo.getSelectedItem();
            String desc = descField.getText().trim();
            
            double amount;
            try {
                amount = Double.parseDouble(amountStr);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Please enter a valid numeric amount.", "Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (amount <= 0 || category.equals("Select category")) {
                JOptionPane.showMessageDialog(this, "Please enter a valid amount and select a category.", "Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            TransactionType transactionType = "Income".equals(type) ? TransactionType.INCOME : TransactionType.EXPENSE;            
            Transaction newTransaction = new Transaction(transactionType, category, amount, desc, new Date(System.currentTimeMillis()));
            
            // Save to MySQL database
            int newId = TransactionDAO.addTransaction(newTransaction, currentUserId); // This line should now work
            if (newId != -1) {
                // Reload all data from the database to ensure UI is fully consistent
                loadTransactionsFromDatabase();
                vizPanel.updateData(transactions);

                loadCategoryComboBox(); // Reload categories in case they were updated
                // Clear input fields
                amountField.setText("0.00");
                descField.setText("");
                catCombo.setSelectedIndex(0);

                JOptionPane.showMessageDialog(this, "Transaction added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Failed to save transaction to database.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        // Load initial data from the database AFTER all UI components are initialized
        loadTransactionsFromDatabase();

        setVisible(true);
    }

    // === FIXED: SINGLE, CONSISTENT DATABASE & UI METHODS ===

    private void loadTransactionsFromDatabase() {
        transactions.clear();
        transactions.addAll(TransactionDAO.getAllTransactions(currentUserId));
        
        double[] totals = TransactionDAO.getFinancialTotals(currentUserId);
        totalIncome = totals[0];
        totalExpenses = totals[1];
        totalBalance = totalIncome - totalExpenses;
        
        updateStatCards();
        refreshTransactionTable();
        loadCategoryComboBox(); // Also refresh categories on initial load
    }

    private void updateStatCards() {
        if (balanceAmount != null) {
            balanceAmount.setText(currencyFormat.format(totalBalance));
            incomeAmount.setText(currencyFormat.format(totalIncome));
            expenseAmount.setText(currencyFormat.format(totalExpenses));
        }
    }

    private void loadCategoryComboBox() {
        catCombo.removeAllItems();
        catCombo.addItem("Select category");
        List<String> categories = TransactionDAO.getAllCategories();
        for (String category : categories) {
            if (category == null || category.trim().isEmpty()) continue; // Defensive check
            catCombo.addItem(category);
        }
    }

    private void refreshTransactionTable() {
        tableModel.setRowCount(0);
        for (Transaction transaction : transactions) {
            String type = transaction.getType() == TransactionType.INCOME ? "Income" : "Expense";
            tableModel.addRow(new Object[]{
                type, 
                currencyFormat.format(transaction.getAmount()),
                transaction.getCategory(), 
                transaction.getDescription(),
                "Edit", 
                "Delete"
            });
        }
    }

    private void editTransaction(int row) {
        if (row < 0 || row >= transactions.size()) return;
        
        Transaction transactionToEdit = transactions.get(row);

        JComboBox<String> typeCombo = new JComboBox<>(new String[]{"Expense", "Income"});
        typeCombo.setSelectedItem(transactionToEdit.getType() == TransactionType.INCOME ? "Income" : "Expense");
        
        JTextField amountField = new JTextField(String.valueOf(transactionToEdit.getAmount()));
        JComboBox<String> catCombo = new JComboBox<>(new String[]{"Food", "Transport", "Shopping", "Salary", "Other"});
        catCombo.setSelectedItem(transactionToEdit.getCategory());
        JTextField descField = new JTextField(transactionToEdit.getDescription());

        JPanel editPanel = new JPanel(new GridLayout(0, 2, 5, 5));
        editPanel.add(new JLabel("Type:"));
        editPanel.add(typeCombo);
        editPanel.add(new JLabel("Amount:"));
        editPanel.add(amountField);
        editPanel.add(new JLabel("Category:"));
        editPanel.add(catCombo);
        editPanel.add(new JLabel("Description:"));
        editPanel.add(descField);

        int result = JOptionPane.showConfirmDialog(this, editPanel, "Edit Transaction", 
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            try {
                TransactionType newType = "Income".equals(typeCombo.getSelectedItem()) ? TransactionType.INCOME : TransactionType.EXPENSE;
                double newAmount = Double.parseDouble(amountField.getText());
                String newCategory = (String) catCombo.getSelectedItem();
                String newDesc = descField.getText();

                Transaction updatedTransaction = new Transaction(
                    transactionToEdit.getId(), newType, newCategory, newAmount, newDesc, transactionToEdit.getDate()
                );

                if (TransactionDAO.updateTransaction(updatedTransaction, currentUserId)) {
                    transactions.set(row, updatedTransaction);
                    recalculateTotals();
                    refreshTransactionTable();
                    updateStatCards();
                    vizPanel.updateData(transactions);
                    JOptionPane.showMessageDialog(this, "Transaction updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Please enter a valid amount.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void deleteTransaction(int row) {
        if (row < 0 || row >= transactions.size()) return;
        
        int result = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this transaction?", "Delete Transaction", JOptionPane.YES_NO_OPTION);
        if (result == JOptionPane.YES_OPTION) {
            Transaction deletedTransaction = transactions.get(row);
            
            if (TransactionDAO.deleteTransaction(deletedTransaction.getId(), currentUserId)) {
                transactions.remove(row);
                if (deletedTransaction.getType() == TransactionType.INCOME) {
                    totalIncome -= deletedTransaction.getAmount();
                } else {
                    totalExpenses -= deletedTransaction.getAmount();
                }
                totalBalance = totalIncome - totalExpenses;

                updateStatCards();
                refreshTransactionTable();
                vizPanel.updateData(transactions);
                JOptionPane.showMessageDialog(this, "Transaction deleted successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Failed to delete transaction from database.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void recalculateTotals() {
        totalIncome = 0;
        totalExpenses = 0;
        for (Transaction transaction : transactions) {
            if (transaction.getType() == TransactionType.INCOME) {
                totalIncome += transaction.getAmount();
            } else {
                totalExpenses += transaction.getAmount();
            }
        }
        totalBalance = totalIncome - totalExpenses;
    }

    private JPanel createStatCard(String title, String amount, String subtitle, Color color) {
        JPanel card = new RoundedPanel(12, Color.WHITE);
        card.setLayout(new BorderLayout());
        card.setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel top = new JPanel();
        top.setPreferredSize(new Dimension(10, 50));
        top.setBackground(color);
        top.setLayout(new BorderLayout());

        JLabel titleLbl = new JLabel(title);
        titleLbl.setForeground(Color.WHITE);
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
        titleLbl.setBorder(new EmptyBorder(8, 10, 0, 0));
        top.add(titleLbl, BorderLayout.WEST);

        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

        JLabel amtLbl = new JLabel(amount);
        if ("Balance".equals(title)) {
            this.balanceAmount = amtLbl;
        } else if ("Income".equals(title)) {
            this.incomeAmount = amtLbl;
        } else if ("Expenses".equals(title)) {
            this.expenseAmount = amtLbl;
        }
        amtLbl.setFont(new Font("Segoe UI", Font.BOLD, 22));
        amtLbl.setBorder(new EmptyBorder(12, 6, 6, 6));

        JLabel subLbl = new JLabel(subtitle);
        subLbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subLbl.setForeground(new Color(110, 120, 130));
        subLbl.setBorder(new EmptyBorder(0, 6, 10, 6));

        content.add(amtLbl);
        content.add(subLbl);

        card.add(top, BorderLayout.NORTH);
        card.add(content, BorderLayout.CENTER);

        return card;
    }

    // Rounded white panels
    private static class RoundedPanel extends JPanel {
        private int radius;
        private Color bgColor;

        public RoundedPanel(int radius, Color bgColor) {
            this.radius = radius;
            this.bgColor = bgColor;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setColor(new Color(200, 205, 208, 60));
            g2.fillRoundRect(3, 3, getWidth() - 6, getHeight() - 6, radius + 8, radius + 8);

            g2.setColor(bgColor);
            g2.fillRoundRect(0, 0, getWidth() - 6, getHeight() - 6, radius + 6, radius + 6);

            g2.dispose();
        }
    }

    // Button Renderer and Editor Classes
    static class ButtonRenderer extends JButton implements TableCellRenderer {
        public ButtonRenderer(String text) {
            setText(text);
            setFocusPainted(false);
            setBorderPainted(false);
            setBackground(new Color(10, 145, 210));
            setForeground(Color.WHITE);
        }

        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            return this;
        }
    }

    static class ButtonEditor extends DefaultCellEditor {
        protected JButton button;
        private String label;
        private boolean isPushed;
        private ExpenseTrackerUI app;
        private JTable table;

        public ButtonEditor(JCheckBox checkBox, String buttonText, ExpenseTrackerUI app, JTable table) {
            super(checkBox);
            this.app = app;
            this.table = table;
            this.label = buttonText;

            button = new JButton();
            button.setOpaque(true);
            button.addActionListener(e -> fireEditingStopped());
            button.setText(buttonText);
            button.setFocusPainted(false);
            button.setBorderPainted(false);
            button.setBackground(new Color(229, 57, 53));
            button.setForeground(Color.WHITE);
        }

        public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int column) {
            isPushed = true;
            return button;
        }

        public Object getCellEditorValue() {
            if (isPushed) {
                int row = table.convertRowIndexToModel(table.getEditingRow());
                if ("Edit".equals(label)) {
                    app.editTransaction(row);
                } else if ("Delete".equals(label)) {
                    app.deleteTransaction(row);
                }
            }
            isPushed = false;
            return label; 
        }

        public boolean stopCellEditing() {
            isPushed = false;
            return super.stopCellEditing();
        }

        protected void fireEditingStopped() {
            super.fireEditingStopped();
        }
    }

    public static void main(String[] args) {
        try { 
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); 
        } catch (Exception ignored) {}
        SwingUtilities.invokeLater(() -> new ExpenseTrackerUI(1, "DemoUser"));
    }
    
    // === ADD LOGOUT METHOD HERE ===
    private void logout() {
        // Open the logout page
        LogoutPage logoutPage = new LogoutPage();
        logoutPage.setVisible(true);
        
        // Close the main application when logout page opens
        dispose();
    }
}