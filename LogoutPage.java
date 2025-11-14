import javax.swing.*;
import java.awt.*;

public class LogoutPage extends JFrame {

    public LogoutPage() {
        super("Logged Out");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(400, 250);
        setLocationRelativeTo(null);
        setLayout(new GridBagLayout());
        getContentPane().setBackground(new Color(245, 247, 250));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        JLabel logoutMessage = new JLabel("You have been successfully logged out.");
        logoutMessage.setFont(new Font("Segoe UI", Font.BOLD, 16));
        gbc.gridy = 0;
        add(logoutMessage, gbc);

        JButton loginButton = new JButton("Return to Login");
        loginButton.addActionListener(e -> {
            dispose();
            new LoginPage();
        });
        gbc.gridy = 1;
        add(loginButton, gbc);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            LogoutPage logoutPage = new LogoutPage();
            logoutPage.setVisible(true);
        });
    }
}