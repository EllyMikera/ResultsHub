package entity;

import java.util.Objects;

public class Department {

    private String deptId;
    private String name;
    private String hod;

    public Department() {
    }

    public Department(
        String deptId,
        String name,
        String hod
    ) {
        this.deptId = deptId;
        this.name = name;
        this.hod = hod;
    }

    public String getDeptId() {
        return deptId;
    }

    public void setDeptId(String deptId) {
        this.deptId = deptId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getHod() {
        return hod;
    }

    public void setHod(String hod) {
        this.hod = hod;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Department)) return false;
        Department that = (Department) o;
        return Objects.equals(deptId, that.deptId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(deptId);
    }

    @Override
    public String toString() {
        return "Department{" +
            "deptId='" + deptId + '\'' +
            ", name='" + name + '\'' +
            ", hod='" + hod + '\'' +
            '}';
    }
}
