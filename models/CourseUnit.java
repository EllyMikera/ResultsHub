package models;

/**
 * Minimal model placeholder (not owned by Member 4). Replace/extend as needed by model owner.
 * Spec: CourseUnit(code, name, creditUnits, homeDept -> Department.deptId).
 */
public class CourseUnit {
    private String code;
    private String name;
    private int creditUnits;
    private String homeDept;

    public CourseUnit(String code, String name, int creditUnits, String homeDept) {
        this.code = code;
        this.name = name;
        this.creditUnits = creditUnits;
        this.homeDept = homeDept;
    }

    public String getCode() { return code; }
    public String getName() { return name; }
    public int getCreditUnits() { return creditUnits; }
    public String getHomeDept() { return homeDept; }

    public void setCode(String code) { this.code = code; }
    public void setName(String name) { this.name = name; }
    public void setCreditUnits(int creditUnits) { this.creditUnits = creditUnits; }
    public void setHomeDept(String homeDept) { this.homeDept = homeDept; }
}
