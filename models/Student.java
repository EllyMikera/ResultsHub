package models;

import java.time.LocalDate;

/**
 * Minimal model placeholder (not owned by Member 4). Replace/extend as needed by model owner.
 * Spec: Student(studentNo, registrationNo, name, dateOfBirth, gender, nationality) (no email/phone).
 */
public class Student {
    private String studentNo;
    private String registrationNo;
    private String name;
    private LocalDate dateOfBirth;
    private String gender;
    private String nationality;

    public Student(String studentNo, String registrationNo, String name,
                   LocalDate dateOfBirth, String gender, String nationality) {
        this.studentNo = studentNo;
        this.registrationNo = registrationNo;
        this.name = name;
        this.dateOfBirth = dateOfBirth;
        this.gender = gender;
        this.nationality = nationality;
    }

    public String getStudentNo() { return studentNo; }
    public String getRegistrationNo() { return registrationNo; }
    public String getName() { return name; }
    public LocalDate getDateOfBirth() { return dateOfBirth; }
    public String getGender() { return gender; }
    public String getNationality() { return nationality; }

    public void setStudentNo(String studentNo) { this.studentNo = studentNo; }
    public void setRegistrationNo(String registrationNo) { this.registrationNo = registrationNo; }
    public void setName(String name) { this.name = name; }
    public void setDateOfBirth(LocalDate dateOfBirth) { this.dateOfBirth = dateOfBirth; }
    public void setGender(String gender) { this.gender = gender; }
    public void setNationality(String nationality) { this.nationality = nationality; }
}
