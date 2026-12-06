package models;

/**
 * Minimal placeholder model so GUI/admin compiles.
 * NOT owned by Member 4 (admin GUI). The model owner should replace/extend this.
 * Fields follow the design spec: UserAccount(userId, username, passwordHash, role,
 * studentNo nullable, staffId nullable, mustChangePassword, isActive).
 */
public class UserAccount {

    public enum Role {
        Admin, Student, Staff, HoD
    }

    private int userId;
    private String username;
    private String passwordHash;
    private Role role;
    private String studentNo; // nullable
    private String staffId;   // nullable
    private boolean mustChangePassword;
    private boolean isActive;

    public UserAccount(int userId, String username, String passwordHash, Role role,
                       String studentNo, String staffId,
                       boolean mustChangePassword, boolean isActive) {
        this.userId = userId;
        this.username = username;
        this.passwordHash = passwordHash;
        this.role = role;
        this.studentNo = studentNo;
        this.staffId = staffId;
        this.mustChangePassword = mustChangePassword;
        this.isActive = isActive;
    }

    public int getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public Role getRole() {
        return role;
    }

    public String getStudentNo() {
        return studentNo;
    }

    public String getStaffId() {
        return staffId;
    }

    public boolean isMustChangePassword() {
        return mustChangePassword;
    }

    public boolean isActive() {
        return isActive;
    }
}
