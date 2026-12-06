package models;

/**
 * Minimal model placeholder (not owned by Member 4). Replace/extend as needed by model owner.
 * Spec: StudentRegistration(registrationId, studentNo, courseCode, academicYear, semester),
 * unique on (studentNo, courseCode, academicYear, semester).
 */
public class StudentRegistration {
    private int registrationId;
    private String studentNo;
    private String courseCode;
    private String academicYear;
    private String semester;

    public StudentRegistration(int registrationId, String studentNo, String courseCode,
                               String academicYear, String semester) {
        this.registrationId = registrationId;
        this.studentNo = studentNo;
        this.courseCode = courseCode;
        this.academicYear = academicYear;
        this.semester = semester;
    }

    public int getRegistrationId() { return registrationId; }
    public String getStudentNo() { return studentNo; }
    public String getCourseCode() { return courseCode; }
    public String getAcademicYear() { return academicYear; }
    public String getSemester() { return semester; }

    public void setRegistrationId(int registrationId) { this.registrationId = registrationId; }
    public void setStudentNo(String studentNo) { this.studentNo = studentNo; }
    public void setCourseCode(String courseCode) { this.courseCode = courseCode; }
    public void setAcademicYear(String academicYear) { this.academicYear = academicYear; }
    public void setSemester(String semester) { this.semester = semester; }
}
