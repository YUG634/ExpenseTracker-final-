import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TransactionDAO {

    public static void initializeDatabase() {
        // This method can be expanded to create tables if they don't exist
        try (Connection conn = DatabaseConnection.getConnection()) {
            System.out.println("Database connection successful.");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static Integer authenticateUser(String username, String password) {
        String sql = "SELECT id FROM Users WHERE username = ? AND password = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            pstmt.setString(2, password); // In a real app, use hashed passwords
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("id");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public static Integer authenticateAdmin(String username, String password) {
        String sql = "SELECT id FROM admins WHERE username = ? AND password = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            pstmt.setString(2, password); // In a real app, use hashed passwords
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("id");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public static boolean addAdmin(String username, String password) {
        String sql = "INSERT INTO admins (username, password) VALUES (?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            pstmt.setString(2, password); // Passwords should be hashed in a real-world application

            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            // This can fail if the username is not unique
            e.printStackTrace();
            return false;
        }
    }

    public static boolean registerUser(String username, String password, String email) {
        String sql = "INSERT INTO Users (username, password, email, created_at) VALUES (?, ?, ?, NOW())";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            pstmt.setString(3, email);
            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static int addTransaction(Transaction transaction, int userId) {
        String sql = "INSERT INTO Transactions (user_id, Type, Category, Amount, Description, Date) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setInt(1, userId);
            pstmt.setString(2, transaction.getType().name());
            pstmt.setString(3, transaction.getCategory());
            pstmt.setDouble(4, transaction.getAmount());
            pstmt.setString(5, transaction.getDescription());
            pstmt.setDate(6, transaction.getDate());
            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        return generatedKeys.getInt(1);
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    public static List<Transaction> getAllTransactions(int userId) {
        List<Transaction> transactions = new ArrayList<>();
        String sql = "SELECT * FROM Transactions WHERE user_id = ? ORDER BY Date DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                transactions.add(new Transaction(
                        rs.getInt("id"),
                        TransactionType.valueOf(rs.getString("Type")),
                        rs.getString("Category"),
                        rs.getDouble("Amount"),
                        rs.getString("Description"),
                        rs.getDate("Date")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return transactions;
    }

    public static boolean updateTransaction(Transaction transaction, int userId) {
        String sql = "UPDATE Transactions SET Type = ?, Category = ?, Amount = ?, Description = ?, Date = ? WHERE id = ? AND user_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, transaction.getType().name());
            pstmt.setString(2, transaction.getCategory());
            pstmt.setDouble(3, transaction.getAmount());
            pstmt.setString(4, transaction.getDescription());
            pstmt.setDate(5, transaction.getDate());
            pstmt.setInt(6, transaction.getId());
            pstmt.setInt(7, userId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean deleteTransaction(int transactionId, int userId) {
        String sql = "DELETE FROM Transactions WHERE id = ? AND user_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, transactionId);
            pstmt.setInt(2, userId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static double[] getFinancialTotals(int userId) {
        double[] totals = new double[2]; // [0] = total income, [1] = total expense
        String sql = "SELECT Type, SUM(Amount) as Total FROM Transactions WHERE user_id = ? GROUP BY Type";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                if (TransactionType.valueOf(rs.getString("Type")) == TransactionType.INCOME) {
                    totals[0] = rs.getDouble("Total");
                } else {
                    totals[1] = rs.getDouble("Total");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return totals;
    }

    public static List<Map<String, Object>> getUserFamilies(int userId) {
        List<Map<String, Object>> families = new ArrayList<>();
        String sql = "SELECT f.id, f.family_name, f.family_code FROM Families f JOIN family_members fm ON f.id = fm.family_id WHERE fm.user_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Map<String, Object> family = new HashMap<>();
                family.put("id", rs.getInt("id"));
                family.put("name", rs.getString("family_name"));
                family.put("code", rs.getString("family_code"));
                families.add(family);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return families;
    }

    public static boolean createFamily(String familyName, String familyCode, int userId) {
        // This should be a transaction: create family, then add user as member
        String sqlFamily = "INSERT INTO Families (family_name, family_code, created_by, created_at) VALUES (?, ?, ?, NOW())";
        String sqlMember = "INSERT INTO family_members (family_id, user_id) VALUES (?, ?)";
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);
 
            int familyId = -1;
            try (PreparedStatement pstmtFamily = conn.prepareStatement(sqlFamily, Statement.RETURN_GENERATED_KEYS)) {
                pstmtFamily.setString(1, familyName);
                pstmtFamily.setString(2, familyCode);
                pstmtFamily.setInt(3, userId);
                pstmtFamily.executeUpdate();
                ResultSet rs = pstmtFamily.getGeneratedKeys();
                if (rs.next()) familyId = rs.getInt(1);
            }

            if (familyId != -1) {
                try (PreparedStatement pstmtMember = conn.prepareStatement(sqlMember)) {
                    pstmtMember.setInt(1, familyId);
                    pstmtMember.setInt(2, userId);
                    pstmtMember.executeUpdate();
                }
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            if (conn != null) try { conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            return false;
        } finally {
            if (conn != null) try { conn.setAutoCommit(true); conn.close(); } catch (SQLException e) { e.printStackTrace(); }
        }
    }

    public static boolean joinFamily(String familyCode, int userId) {
        String sql = "INSERT INTO family_members (family_id, user_id) SELECT id, ? FROM Families WHERE family_code = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            pstmt.setString(2, familyCode); // This should be family_code
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            // Could be a duplicate entry if user is already in family, which is okay
            System.out.println("Could not join family: " + e.getMessage());
            return false;
        }
    }

    public static List<Map<String, Object>> getFamilyTransactions(int familyId) {
        List<Map<String, Object>> transactions = new ArrayList<>();
        String sql = "SELECT ft.*, u.Username FROM FamilyTransactions ft JOIN Users u ON ft.user_id = u.id WHERE ft.family_id = ? ORDER BY ft.transaction_date DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, familyId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Map<String, Object> t = new HashMap<>();
                t.put("id", rs.getInt("id"));
                t.put("username", rs.getString("Username"));
                t.put("category", rs.getString("Category"));
                t.put("amount", rs.getDouble("Amount"));
                t.put("description", rs.getString("Description"));
                t.put("date", rs.getDate("transaction_date"));
                transactions.add(t);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return transactions;
    }

    public static int addFamilyTransaction(int familyId, int userId, Transaction transaction) {
        String sql = "INSERT INTO FamilyTransactions (family_id, user_id, Category, Amount, Description, transaction_date) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setInt(1, familyId);
            pstmt.setInt(2, userId);
            pstmt.setString(3, transaction.getCategory());
            pstmt.setDouble(4, transaction.getAmount());
            pstmt.setString(5, transaction.getDescription());
            pstmt.setDate(6, transaction.getDate());
            
            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        return generatedKeys.getInt(1);
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    public static Map<String, Double> getFamilyFinancialTotals(int familyId) {
        Map<String, Double> userTotals = new HashMap<>();
        String sql = "SELECT u.Username, SUM(ft.Amount) as TotalSpent FROM FamilyTransactions ft JOIN Users u ON ft.user_id = u.id WHERE ft.family_id = ? GROUP BY u.Username";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, familyId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                userTotals.put(rs.getString("Username"), rs.getDouble("TotalSpent"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return userTotals;
    }

    /**
     * Retrieves all distinct categories from the transactions table.
     * @return A list of unique category names.
     */
    public static List<String> getAllCategories() {
        List<String> categories = new ArrayList<>();
        String sql = "SELECT DISTINCT category FROM transactions WHERE category IS NOT NULL AND category != '' ORDER BY category";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                categories.add(rs.getString("category"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return categories;
    }

    /**
     * Adds a new category by creating a placeholder transaction.
     * This ensures the category exists in the transactions table.
     * @param categoryName The name of the category to add.
     * @return true if the category was added successfully, false otherwise.
     */
    public static boolean addCategory(String categoryName) {
        // To "create" a category in this design, we add a placeholder transaction.
        // We use a default user_id (e.g., 1 for the first admin) or a dedicated system user ID.
        // This transaction won't affect user balances if its amount is 0.
        Transaction placeholder = new Transaction(TransactionType.EXPENSE, categoryName, 0.0, "Admin-created category", new java.sql.Date(System.currentTimeMillis()));
        
        // Assuming user_id 1 is a valid admin/system user.
        int newId = addTransaction(placeholder, 1);
        return newId != -1;
    }

    public static List<Admin> getAllAdmins() {
        List<Admin> admins = new ArrayList<>();
        // Assuming admins table has 'id', 'username', and 'created_at' columns.
        // If 'created_at' does not exist, you can remove it from the query.
        String sql = "SELECT id, username FROM admins ORDER BY id";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                admins.add(new Admin(rs.getInt("id"), rs.getString("username"), null));
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return null; // Return null on error to indicate failure
        }
        return admins;
    }

    public static List<Family> getAllFamilies() {
        List<Family> families = new ArrayList<>();
        // This query joins with family_members to get the count of members in each family.
        String sql = "SELECT f.id, f.family_name, f.family_code, f.created_by, f.created_at, COUNT(fm.user_id) as member_count " +
                     "FROM Families f " +
                     "LEFT JOIN family_members fm ON f.id = fm.family_id " +
                     "GROUP BY f.id, f.family_name, f.family_code, f.created_by, f.created_at " +
                     "ORDER BY f.id";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                families.add(new Family(rs.getInt("id"), rs.getString("family_name"), rs.getString("family_code"),
                        rs.getInt("created_by"), rs.getDate("created_at"), rs.getInt("member_count")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return null; // Return null on error
        }
        return families;
    }

    public static boolean deleteAdmin(int adminId, int currentAdminId) {
        if (adminId == currentAdminId) {
            return false; // Prevent self-deletion
        }
        String sql = "DELETE FROM admins WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, adminId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean deleteCategory(String categoryName) {
        // This deletes the placeholder transaction that "created" the category.
        // Note: This will not prevent the category from reappearing if other users have used it.
        String sql = "DELETE FROM transactions WHERE category = ? AND amount = 0.0 AND description = 'Admin-created category'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, categoryName);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean deleteFamily(int familyId) {
        // For safety, we should use a transaction to delete members first, then the family.
        String sqlMembers = "DELETE FROM family_members WHERE family_id = ?";
        String sqlFamily = "DELETE FROM Families WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement psMembers = conn.prepareStatement(sqlMembers)) { psMembers.setInt(1, familyId); psMembers.executeUpdate(); }
            try (PreparedStatement psFamily = conn.prepareStatement(sqlFamily)) { psFamily.setInt(1, familyId); psFamily.executeUpdate(); }
            conn.commit();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}