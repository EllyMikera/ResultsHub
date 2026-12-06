package models;

/**
 * Minimal model placeholder (not owned by Member 4). Replace/extend as needed by model owner.
 * Spec: Department(deptId String, name, hodStaffId nullable -> Staff.staffId).
 */
public class Department {
    private String deptId;
    private String name;
    private String hodStaffId; // nullable

    public Department(String deptId, String name, String hodStaffId) {
        this.deptId = deptId;
        this.name = name;
        this.hodStaffId = hodStaffId;
    }

    public String getDeptId() { return deptId; }
    public String getName() { return name; }
    public String getHodStaffId() { return hodStaffId; }

    public void setDeptId(String deptId) { this.deptId = deptId; }
    public void setName(String name) { this.name = name; }
    public void setHodStaffId(String hodStaffId) { this.hodStaffId = hodStaffId; }

    @Override
    public String toString() {
        return deptId + " - " + name;
    }
}
