import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class FamilyManagementPanel extends JPanel {

    private JTable familyTable;
    private DefaultTableModel tableModel;

    public FamilyManagementPanel() {
        super(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // --- Title ---
        JLabel titleLabel = new JLabel("Manage Families");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        add(titleLabel, BorderLayout.NORTH);

        // --- Family Table ---
        String[] columnNames = {"Family ID", "Family Name", "Family Code", "Members Count"};
        tableModel = new DefaultTableModel(columnNames, 0);
        familyTable = new JTable(tableModel);
        familyTable.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        familyTable.setRowHeight(28);

        JScrollPane scrollPane = new JScrollPane(familyTable);
        add(scrollPane, BorderLayout.CENTER);

        // --- Action Buttons Panel ---
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));

        JButton viewButton = new JButton("View/Manage Members");
        viewButton.addActionListener(e -> viewFamily());

        JButton deleteButton = new JButton("Delete Selected Family");
        deleteButton.addActionListener(e -> deleteFamily());

        buttonPanel.add(viewButton);
        buttonPanel.add(deleteButton);

        add(buttonPanel, BorderLayout.SOUTH);

        // Load initial data
        loadFamilies();
    }

    public void loadFamilies() {
        tableModel.setRowCount(0); // Clear existing data

        List<Family> families = TransactionDAO.getAllFamilies();
        if (families != null) {
            for (Family family : families) {
                tableModel.addRow(new Object[]{
                        family.getId(),
                        family.getFamilyName(),
                        family.getFamilyCode(),
                        family.getMemberCount()
                });
            }
        } else {
            JOptionPane.showMessageDialog(this, "Could not load families from the database.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void viewFamily() {
        int selectedRow = familyTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a family to view.", "No Family Selected", JOptionPane.WARNING_MESSAGE);
            return;
        }
        // This is a placeholder for a future, more detailed member management screen.
        JOptionPane.showMessageDialog(this, "Managing family members will be implemented in a future update.", "Manage Members", JOptionPane.INFORMATION_MESSAGE);
    }

    private void deleteFamily() {
        int selectedRow = familyTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a family to delete.", "No Family Selected", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int familyId = (int) tableModel.getValueAt(selectedRow, 0);
        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to permanently delete this family and all its members?", "Confirm Deletion", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION && TransactionDAO.deleteFamily(familyId)) {
            JOptionPane.showMessageDialog(this, "Family deleted successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
            loadFamilies();
        }
    }
}