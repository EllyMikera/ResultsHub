package entity;

public class CourseUnit {
    private String code;
    private String unitCode;
    private String name;
    private int creditUnits;
    private String homeDept;

    public CourseUnit() {
    }

    public CourseUnit(String code, String unitCode, String name,
                      int creditUnits, String homeDept) {
        this.code = code;
        this.unitCode = unitCode;
        this.name = name;
        this.creditUnits = creditUnits;
        this.homeDept = homeDept;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getUnitCode() {
        return unitCode;
    }

    public void setUnitCode(String unitCode) {
        this.unitCode = unitCode;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getCreditUnits() {
        return creditUnits;
    }

    public void setCreditUnits(int creditUnits) {
        this.creditUnits = creditUnits;
    }

    public String getHomeDept() {
        return homeDept;
    }

    public void setHomeDept(String homeDept) {
        this.homeDept = homeDept;
    }
}