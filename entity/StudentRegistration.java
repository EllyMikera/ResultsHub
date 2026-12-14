package entity;

public class StudentRegistration {
    private String registrationId;
    private String studentNo;
    private String courseCode;
    private String academicYear;
    private int semester;

    public StudentRegistration() {
    }

    public StudentRegistration(String registrationId, String studentNo, String courseCode,
                               String academicYear, int semester) {
        this.registrationId = registrationId;
        this.studentNo = studentNo;
        this.courseCode = courseCode;
        this.academicYear = academicYear;
        this.semester = semester;
    }

    public String getRegistrationId() {
        return registrationId;
    }

    public void setRegistrationId(String registrationId) {
        this.registrationId = registrationId;
    }

    public String getStudentNo() {
        return studentNo;
    }

    public void setStudentNo(String studentNo) {
        this.studentNo = studentNo;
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
}