import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class AdminManagementPanel extends JPanel {

    private JTable adminTable;
    private DefaultTableModel tableModel;

    public AdminManagementPanel() {
        super(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // --- Title ---
        JLabel titleLabel = new JLabel("Manage Administrators");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        add(titleLabel, BorderLayout.NORTH);

        // --- Admin Table ---
        String[] columnNames = {"Admin ID", "Username"};
        tableModel = new DefaultTableModel(columnNames, 0);
        adminTable = new JTable(tableModel);
        adminTable.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        adminTable.setRowHeight(28);

        JScrollPane scrollPane = new JScrollPane(adminTable);
        add(scrollPane, BorderLayout.CENTER);

        // --- Action Buttons Panel ---
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        
        JButton deleteButton = new JButton("Delete Selected");
        deleteButton.addActionListener(e -> deleteAdmin());
        buttonPanel.add(deleteButton);
        
        JButton refreshButton = new JButton("Refresh List");
        refreshButton.addActionListener(e -> loadAdmins());
        buttonPanel.add(refreshButton);
        add(buttonPanel, BorderLayout.SOUTH);

        // Load initial data
        loadAdmins();
    }

    public void loadAdmins() {
        // Clear existing data
        tableModel.setRowCount(0);

        List<Admin> admins = TransactionDAO.getAllAdmins();
        if (admins != null) {
            for (Admin admin : admins) {
                tableModel.addRow(new Object[]{
                        admin.getId(),
                        admin.getUsername()
                });
            }
        } else {
            JOptionPane.showMessageDialog(this, "Could not load admins from the database.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteAdmin() {
        int selectedRow = adminTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select an admin to delete.", "No Admin Selected", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int adminId = (int) tableModel.getValueAt(selectedRow, 0);
        
        // We need the current admin's ID to prevent self-deletion. We can get it from the top-level frame.
        AdminDashboardUI topFrame = (AdminDashboardUI) SwingUtilities.getWindowAncestor(this);
        int currentAdminId = topFrame.getAdminId();

        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this admin account?", "Confirm Deletion", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            if (TransactionDAO.deleteAdmin(adminId, currentAdminId)) {
                JOptionPane.showMessageDialog(this, "Admin deleted successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
                loadAdmins();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to delete admin. You cannot delete your own account.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}