package entity;

import java.time.LocalDate;
import java.util.Objects;

public class Staff {

    private String staffId;
    private String staffNumber;
    private String name;
    private String rank;
    private LocalDate dateOfBirth;
    private String gender;
    private String deptId;

    public Staff() {
    }

    public Staff(
        String staffId,
        String staffNumber,
        String name,
        String rank,
        LocalDate dateOfBirth,
        String gender,
        String deptId
    ) {
        this.staffId = staffId;
        this.staffNumber = staffNumber;
        this.name = name;
        this.rank = rank;
        this.dateOfBirth = dateOfBirth;
        this.gender = gender;
        this.deptId = deptId;
    }

    public String getStaffId() {
        return staffId;
    }

    public void setStaffId(String staffId) {
        this.staffId = staffId;
    }

    public String getStaffNumber() {
        return staffNumber;
    }

    public void setStaffNumber(String staffNumber) {
        this.staffNumber = staffNumber;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getRank() {
        return rank;
    }

    public void setRank(String rank) {
        this.rank = rank;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getDeptId() {
        return deptId;
    }

    public void setDeptId(String deptId) {
        this.deptId = deptId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Staff)) return false;
        Staff staff = (Staff) o;
        return Objects.equals(staffId, staff.staffId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(staffId);
    }

    @Override
    public String toString() {
        return "Staff{" +
            "staffId='" + staffId + '\'' +
            ", staffNumber='" + staffNumber + '\'' +
            ", name='" + name + '\'' +
            ", rank='" + rank + '\'' +
            ", dateOfBirth=" + dateOfBirth +
            ", gender='" + gender + '\'' +
            ", deptId='" + deptId + '\'' +
            '}';
    }
}
