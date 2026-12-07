package entity;

import java.util.Objects;

public class TeachingAssignment {

    private String assignmentId;
    private String staffId;
    private String courseCode;
    private String academicYear;
    private int semester;

    public TeachingAssignment() {
    }

    public TeachingAssignment(
        String assignmentId,
        String staffId,
        String courseCode,
        String academicYear,
        int semester
    ) {
        this.assignmentId = assignmentId;
        this.staffId = staffId;
        this.courseCode = courseCode;
        this.academicYear = academicYear;
        this.semester = semester;
    }

    public String getAssignmentId() {
        return assignmentId;
    }

    public void setAssignmentId(String assignmentId) {
        this.assignmentId = assignmentId;
    }

    public String getStaffId() {
        return staffId;
    }

    public void setStaffId(String staffId) {
        this.staffId = staffId;
    }

    public String getCourseCode() {
        return courseCode;
    }

    public void setCourseCode(String courseCode) {
        this.courseCode = courseCode;
    }

    public String getAcademicYear() {
        return academicYear;
    }

    public void setAcademicYear(String academicYear) {
        this.academicYear = academicYear;
    }

    public int getSemester() {
        return semester;
    }

    public void setSemester(int semester) {
        this.semester = semester;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof TeachingAssignment)) return false;
        TeachingAssignment that = (TeachingAssignment) o;
        return Objects.equals(assignmentId, that.assignmentId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(assignmentId);
    }

    @Override
    public String toString() {
        return "TeachingAssignment{" +
            "assignmentId='" + assignmentId + '\'' +
            ", staffId='" + staffId + '\'' +
            ", courseCode='" + courseCode + '\'' +
            ", academicYear='" + academicYear + '\'' +
            ", semester=" + semester +
            '}';
    }
}
