package entity;

import org.mindrot.jbcrypt.BCrypt;

import java.util.UUID;

public class UserAccount {
    private String userId;
    private String username;
    private String passwordHash;
    private String role;
    private String studentNo;
    private String staffId;
    private boolean mustChangePassword;
    private boolean isActive;

    public UserAccount() {
    }

    public UserAccount(String userId, String username, String passwordHash, String role,
                       String studentNo, String staffId, boolean mustChangePassword, boolean isActive) {
        this.userId = userId;
        this.username = username;
        this.passwordHash = passwordHash;
        this.role = role;
        this.studentNo = studentNo;
        this.staffId = staffId;
        this.mustChangePassword = mustChangePassword;
        this.isActive = isActive;
    }

    public String getUserId() { return userId; }
    public String getUsername() { return username; }
    public String getPasswordHash() { return passwordHash; }
    public String getRole() { return role; }
    public String getStudentNo() { return studentNo; }
    public String getStaffId() { return staffId; }
    public boolean isMustChangePassword() { return mustChangePassword; }
    public boolean isActive() { return isActive; }

    public void createAccount(String username, String passwordHash, String role,
                              String studentNo, String staffId) {
        this.userId = UUID.randomUUID().toString();
        this.passwordHash = passwordHash;
        this.mustChangePassword = true;
        this.isActive = true;
        assignRole(role);
        updateAccount(username, studentNo, staffId);
    }

    public void updateAccount(String username, String studentNo, String staffId) {
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Username is required.");
        }
        boolean hasStudent = studentNo != null && !studentNo.trim().isEmpty();
        boolean hasStaff = staffId != null && !staffId.trim().isEmpty();
        switch (role) {
            case "STUDENT":
                if (!hasStudent) {
                    throw new IllegalArgumentException("A student account must be linked to a student.");
                }
                this.studentNo = studentNo.trim();
                this.staffId = null;
                break;
            case "STAFF":
            case "HOD":
                if (!hasStaff) {
                    throw new IllegalArgumentException("A staff or HoD account must be linked to a staff member.");
                }
                this.staffId = staffId.trim();
                this.studentNo = null;
                break;
            default:
                this.studentNo = null;
                this.staffId = null;
                break;
        }
        this.username = username.trim();
    }

    public void changePassword(String newPasswordHash) {
        this.passwordHash = newPasswordHash;
        this.mustChangePassword = false;
    }

    public void assignRole(String role) {
        String value = role == null ? "" : role.trim().toUpperCase();
        if (!value.equals("ADMIN") && !value.equals("HOD")
                && !value.equals("STAFF") && !value.equals("STUDENT")) {
            throw new IllegalArgumentException("Role must be ADMIN, HOD, STAFF or STUDENT.");
        }
        this.role = value;
    }

    public void deactivateAccount() {
        this.isActive = false;
    }

    public boolean authenticateUser(String plainPassword) {
        if (plainPassword == null || passwordHash == null) {
            return false;
        }
        try {
            return BCrypt.checkpw(plainPassword, passwordHash);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}