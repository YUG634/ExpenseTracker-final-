import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.stream.IntStream;

public class CategoryManagementPanel extends JPanel {

    private JTable categoryTable;
    private DefaultTableModel tableModel;

    public CategoryManagementPanel() {
        super(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // --- Title ---
        JLabel titleLabel = new JLabel("Manage Transaction Categories");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        add(titleLabel, BorderLayout.NORTH);

        // --- Category Table ---
        String[] columnNames = {"Category ID", "Category Name"};
        tableModel = new DefaultTableModel(columnNames, 0);
        categoryTable = new JTable(tableModel);
        categoryTable.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        categoryTable.setRowHeight(28);

        JScrollPane scrollPane = new JScrollPane(categoryTable);
        add(scrollPane, BorderLayout.CENTER);

        // --- Action Buttons Panel ---
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));

        JButton addButton = new JButton("Add Category");
        addButton.addActionListener(e -> addCategory());

        JButton editButton = new JButton("Edit Selected");
        editButton.addActionListener(e -> editCategory());

        JButton deleteButton = new JButton("Delete Selected");
        deleteButton.addActionListener(e -> deleteCategory());

        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);

        add(buttonPanel, BorderLayout.SOUTH);

        // Load categories when the panel is initialized
        loadCategories();
    }

    private void loadCategories() {
        // Clear existing data
        tableModel.setRowCount(0);

        List<String> categories = TransactionDAO.getAllCategories();

        // Add categories to the table model
        // We use index + 1 as a simple "Category ID" for display purposes
        IntStream.range(0, categories.size()).forEach(i -> tableModel.addRow(new Object[]{i + 1, categories.get(i)}));
    }

    public void addCategory() {
        String categoryName = JOptionPane.showInputDialog(
                this,
                "Enter the name for the new category:",
                "Add New Category",
                JOptionPane.PLAIN_MESSAGE
        );

        if (categoryName != null && !categoryName.trim().isEmpty()) {
            if (TransactionDAO.addCategory(categoryName.trim())) {
                JOptionPane.showMessageDialog(this, "Category added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                loadCategories(); // Refresh the table to show the new category
            } else {
                JOptionPane.showMessageDialog(this, "Failed to add category. It might already exist or there was a database error.", "Database Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void editCategory() {
        JOptionPane.showMessageDialog(this, "To edit a category, please delete the old one and create a new one.", "Manage Category", JOptionPane.INFORMATION_MESSAGE);
    }

    private void deleteCategory() {
        int selectedRow = categoryTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a category to delete.", "No Category Selected", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String categoryName = (String) tableModel.getValueAt(selectedRow, 1);

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete the '" + categoryName + "' category?\n" +
                "This will only remove the admin-created placeholder.",
                "Confirm Deletion",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (confirm == JOptionPane.YES_OPTION) {
            if (TransactionDAO.deleteCategory(categoryName)) {
                JOptionPane.showMessageDialog(this, "Category placeholder deleted successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
                loadCategories(); // Refresh the list
            } else {
                JOptionPane.showMessageDialog(this, "Failed to delete category placeholder.", "Database Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}