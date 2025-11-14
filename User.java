import java.sql.Date;

public class User {
    private int id;
    private String username;
    private String fullName;
    private String email;
    private String password; // Be cautious with handling passwords
    private Date dateJoined;

    // Constructor for fetching users
    public User(int id, String username, String fullName, String email, Date dateJoined) {
        this.id = id;
        this.username = username;
        this.fullName = fullName;
        this.email = email;
        this.dateJoined = dateJoined;
    }

    // Constructor for creating new users
    public User(String username, String fullName, String email, String password) {
        this.username = username;
        this.fullName = fullName;
        this.email = email;
        this.password = password;
    }

    // Getters
    public int getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }

    public Date getDateJoined() {
        return dateJoined;
    }
}