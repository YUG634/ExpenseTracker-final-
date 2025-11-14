import java.sql.Date;

public class Family {
    private int id;
    private String familyName;
    private String familyCode;
    private int createdBy;
    private Date createdAt;
    private int memberCount;

    public Family(int id, String familyName, String familyCode, int createdBy, Date createdAt, int memberCount) {
        this.id = id;
        this.familyName = familyName;
        this.familyCode = familyCode;
        this.createdBy = createdBy;
        this.createdAt = createdAt;
        this.memberCount = memberCount;
    }

    public int getId() {
        return id;
    }

    public String getFamilyName() {
        return familyName;
    }

    public String getFamilyCode() {
        return familyCode;
    }

    public int getMemberCount() {
        return memberCount;
    }
}