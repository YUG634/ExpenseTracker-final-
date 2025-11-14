public class DatabaseConfig {
    private static final String URL = "jdbc:mysql://localhost:3307/expense_trackerdb";
    private static final String USERNAME = "Shaunak";
    private static final String PASSWORD = "sapg16012204"; 
    
    public static String getUrl() {
        return URL;
    }
 
    public static String getUsername() {
        return USERNAME;
    }
 
    public static String getPassword() {
        return PASSWORD;
    }
}