package models;

import java.time.LocalDate;

/**
 * Minimal model placeholder (not owned by Member 4). Replace/extend as needed by model owner.
 * Spec: Staff(staffId, name, rank, dateOfBirth, gender, deptId).
 */
public class Staff {
    private String staffId;
    private String name;
    private String rank;
    private LocalDate dateOfBirth;
    private String gender;
    private String deptId;

    public Staff(String staffId, String name, String rank,
                 LocalDate dateOfBirth, String gender, String deptId) {
        this.staffId = staffId;
        this.name = name;
        this.rank = rank;
        this.dateOfBirth = dateOfBirth;
        this.gender = gender;
        this.deptId = deptId;
    }

    public String getStaffId() { return staffId; }
    public String getName() { return name; }
    public String getRank() { return rank; }
    public LocalDate getDateOfBirth() { return dateOfBirth; }
    public String getGender() { return gender; }
    public String getDeptId() { return deptId; }

    public void setStaffId(String staffId) { this.staffId = staffId; }
    public void setName(String name) { this.name = name; }
    public void setRank(String rank) { this.rank = rank; }
    public void setDateOfBirth(LocalDate dateOfBirth) { this.dateOfBirth = dateOfBirth; }
    public void setGender(String gender) { this.gender = gender; }
    public void setDeptId(String deptId) { this.deptId = deptId; }
}
