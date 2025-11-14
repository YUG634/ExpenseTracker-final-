import java.sql.Timestamp;

public class Admin {
    private int id;
    private String username;
    private Timestamp createdAt;

    public Admin(int id, String username, Timestamp createdAt) {
        this.id = id;
        this.username = username;
        this.createdAt = createdAt;
    }

    public int getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }
}