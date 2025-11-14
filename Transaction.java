import java.sql.Date;

public class Transaction {
    private int id;
    private TransactionType type;
    private String category;
    private double amount;
    private String description;
    private Date date;

    // Constructor for creating a new transaction
    public Transaction(TransactionType type, String category, double amount, String description, Date date) {
        this.type = type;
        this.category = category;
        this.amount = amount;
        this.description = description;
        this.date = date;
    }

    // Constructor for fetching a transaction from the database (includes ID)
    public Transaction(int id, TransactionType type, String category, double amount, String description, Date date) {
        this.id = id;
        this.type = type;
        this.category = category;
        this.amount = amount;
        this.description = description;
        this.date = date;
    }

    // Getters
    public int getId() {
        return id;
    }

    public TransactionType getType() {
        return type;
    }

    public String getCategory() {
        return category;
    }

    public double getAmount() {
        return amount;
    }

    public String getDescription() {
        return description;
    }

    public Date getDate() {
        return date;
    }

    public void setId(int id) {
        this.id = id;
    }
}