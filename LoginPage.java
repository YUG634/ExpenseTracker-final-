import javax.swing.*;
import java.awt.*;

public class LoginPage extends JFrame {

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JComboBox<String> roleComboBox;
    private JButton loginButton;
    private JButton createAccountButton;
    private JLabel statusLabel;

    public LoginPage() {
        super("Expense Tracker Login");

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(400, 350);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(new Color(245, 247, 250));

        // --- Header ---
        JLabel titleLabel = new JLabel("Welcome Back!", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(20, 0, 10, 0));
        add(titleLabel, BorderLayout.NORTH);

        // --- Form Panel ---
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(false);
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 40, 10, 40));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Role
        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(new JLabel("Login as:"), gbc);
        gbc.gridx = 1;
        roleComboBox = new JComboBox<>(new String[]{"User", "Admin"});
        formPanel.add(roleComboBox, gbc);

        // Username
        gbc.gridx = 0;
        gbc.gridy = 1;
        formPanel.add(new JLabel("Username:"), gbc);
        gbc.gridx = 1;
        usernameField = new JTextField(20);
        formPanel.add(usernameField, gbc);

        // Password
        gbc.gridx = 0;
        gbc.gridy = 2;
        formPanel.add(new JLabel("Password:"), gbc);
        gbc.gridx = 1;
        passwordField = new JPasswordField(20);
        formPanel.add(passwordField, gbc);

        add(formPanel, BorderLayout.CENTER);

        // --- Button and Status Panel ---
        JPanel southPanel = new JPanel(new BorderLayout(10, 10));
        southPanel.setOpaque(false);
        southPanel.setBorder(BorderFactory.createEmptyBorder(0, 40, 20, 40));

        JPanel buttonContainer = new JPanel(new GridLayout(1, 2, 10, 0));
        buttonContainer.setOpaque(false);

        loginButton = new JButton("Login");
        loginButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        loginButton.addActionListener(e -> handleLogin());
        buttonContainer.add(loginButton);

        createAccountButton = new JButton("Create Account");
        createAccountButton.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        createAccountButton.addActionListener(e -> handleRegistration());
        buttonContainer.add(createAccountButton);

        southPanel.add(buttonContainer, BorderLayout.CENTER);

        statusLabel = new JLabel(" ", SwingConstants.CENTER);
        statusLabel.setForeground(Color.RED);
        southPanel.add(statusLabel, BorderLayout.SOUTH);

        add(southPanel, BorderLayout.SOUTH);

        setVisible(true);
    }

    private void handleLogin() {
        String username = usernameField.getText();
        String password = new String(passwordField.getPassword());
        String role = (String) roleComboBox.getSelectedItem();

        if ("User".equals(role)) {
            Integer userId = TransactionDAO.authenticateUser(username, password);
            if (userId != null) {
                statusLabel.setText("Login successful!");
                dispose();
                new ExpenseTrackerUI(userId, username);
            } else {
                statusLabel.setText("Invalid user credentials.");
            }
        } else if ("Admin".equals(role)) {
            Integer adminId = TransactionDAO.authenticateAdmin(username, password);
            if (adminId != null) {
                statusLabel.setText("Admin login successful!");
                dispose();
                new AdminDashboardUI(adminId, username);
            } else {
                statusLabel.setText("Invalid admin credentials.");
            }
        }
    }

    private void handleRegistration() {
        String role = (String) roleComboBox.getSelectedItem();

        if ("User".equals(role)) {
            AddUserDialog dialog = new AddUserDialog(this);
            dialog.setVisible(true);

            if (dialog.isConfirmed()) {
                User newUser = dialog.getNewUser();
                UserDAO userDAO = new UserDAO();
                if (userDAO.addUser(newUser)) {
                    JOptionPane.showMessageDialog(this, "User account created successfully! You can now log in.", "Success", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to create user account. The username might already exist.", "Database Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        } else if ("Admin".equals(role)) {
            AddAdminDialog dialog = new AddAdminDialog(this);
            dialog.setVisible(true);

            if (dialog.isConfirmed()) {
                if (TransactionDAO.addAdmin(dialog.getUsername(), dialog.getPassword())) {
                    JOptionPane.showMessageDialog(this, "Admin account created successfully! You can now log in.", "Success", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to create admin account. The username might already exist.", "Database Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }
    }

    public static void main(String[] args) {
        // Initialize database connection first
        TransactionDAO.initializeDatabase();
        
        // Run the UI on the Event Dispatch Thread
        SwingUtilities.invokeLater(LoginPage::new);
    }
}