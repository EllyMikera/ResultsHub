package services;

import config.DBConnection;
import models.CourseUnit;
import models.Department;
import models.Room;
import models.Staff;
import models.Student;
import models.StudentRegistration;
import models.UserAccount;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Admin management data access (Member 4 scope: students/staff/departments/course units).
 * No GUI code here. All SQL uses PreparedStatement + try-with-resources.
 *
 * NOTE: database/schema.sql is empty, so table/column names below are ASSUMED and must be confirmed.
 * Marked with: // TO CONFIRM WITH DB TEAM
 */
public class AdminManagementService {

    // TO CONFIRM WITH DB TEAM: table and column names (schema.sql is empty).
    private static final String T_STUDENTS = "students";
    private static final String T_STAFF = "staff";
    private static final String T_DEPARTMENTS = "departments";
    private static final String T_COURSE_UNITS = "course_units";
    private static final String T_REGISTRATIONS = "student_registrations"; // TO CONFIRM WITH DB TEAM
    private static final String T_ROOMS = "rooms"; // TO CONFIRM WITH DB TEAM
    private static final String T_ROOM_ALLOCATIONS = "room_allocations"; // TO CONFIRM WITH DB TEAM
    private static final String T_USER_ACCOUNTS = "user_accounts"; // TO CONFIRM WITH DB TEAM

    // ---------- Students ----------

    public void addStudent(Student student) throws SQLException {
        validateStudent(student);
        // TO CONFIRM WITH DB TEAM: students columns.
        final String sql = "INSERT INTO " + T_STUDENTS
                + " (student_no, registration_no, name, date_of_birth, gender, nationality)"
                + " VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, student.getStudentNo().trim());
            ps.setString(2, student.getRegistrationNo().trim());
            ps.setString(3, student.getName().trim());
            ps.setDate(4, Date.valueOf(student.getDateOfBirth()));
            ps.setString(5, student.getGender().trim());
            ps.setString(6, student.getNationality().trim());
            ps.executeUpdate();
        }
    }

    public void updateStudent(Student student) throws SQLException {
        validateStudent(student);
        // TO CONFIRM WITH DB TEAM: students columns.
        final String sql = "UPDATE " + T_STUDENTS
                + " SET registration_no = ?, name = ?, date_of_birth = ?, gender = ?, nationality = ?"
                + " WHERE student_no = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, student.getRegistrationNo().trim());
            ps.setString(2, student.getName().trim());
            ps.setDate(3, Date.valueOf(student.getDateOfBirth()));
            ps.setString(4, student.getGender().trim());
            ps.setString(5, student.getNationality().trim());
            ps.setString(6, student.getStudentNo().trim());
            int updated = ps.executeUpdate();
            if (updated == 0) {
                throw new SQLException("No student found with Student No: " + student.getStudentNo());
            }
        }
    }

    public List<Student> listStudents() throws SQLException {
        // TO CONFIRM WITH DB TEAM: students columns.
        final String sql = "SELECT student_no, registration_no, name, date_of_birth, gender, nationality"
                + " FROM " + T_STUDENTS + " ORDER BY student_no";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Student> result = new ArrayList<>();
            while (rs.next()) {
                result.add(mapStudent(rs));
            }
            return result;
        }
    }

    public List<Student> searchStudents(String query) throws SQLException {
        // TO CONFIRM WITH DB TEAM: students columns.
        final String sql = "SELECT student_no, registration_no, name, date_of_birth, gender, nationality"
                + " FROM " + T_STUDENTS
                + " WHERE student_no LIKE ? OR name LIKE ?"
                + " ORDER BY student_no";
        String like = "%" + (query == null ? "" : query.trim()) + "%";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, like);
            ps.setString(2, like);
            try (ResultSet rs = ps.executeQuery()) {
                List<Student> result = new ArrayList<>();
                while (rs.next()) {
                    result.add(mapStudent(rs));
                }
                return result;
            }
        }
    }

    private Student mapStudent(ResultSet rs) throws SQLException {
        Date dob = rs.getDate("date_of_birth"); // TO CONFIRM WITH DB TEAM
        LocalDate dateOfBirth = (dob == null) ? null : dob.toLocalDate();
        return new Student(
                rs.getString("student_no"),      // TO CONFIRM WITH DB TEAM
                rs.getString("registration_no"), // TO CONFIRM WITH DB TEAM
                rs.getString("name"),
                dateOfBirth,
                rs.getString("gender"),
                rs.getString("nationality")
        );
    }

    private void validateStudent(Student s) {
        if (s == null) throw new IllegalArgumentException("Student details are required.");
        requireText(s.getStudentNo(), "Student No");
        requireText(s.getRegistrationNo(), "Registration No");
        requireText(s.getName(), "Name");
        requireDate(s.getDateOfBirth(), "Date of Birth");
        requireText(s.getGender(), "Gender");
        requireText(s.getNationality(), "Nationality");
    }

    // ---------- Staff ----------

    public void addStaff(Staff staff) throws SQLException {
        validateStaff(staff);
        // TO CONFIRM WITH DB TEAM: staff columns.
        final String sql = "INSERT INTO " + T_STAFF
                + " (staff_id, name, rank, date_of_birth, gender, dept_id)"
                + " VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, staff.getStaffId().trim());
            ps.setString(2, staff.getName().trim());
            ps.setString(3, staff.getRank().trim());
            ps.setDate(4, Date.valueOf(staff.getDateOfBirth()));
            ps.setString(5, staff.getGender().trim());
            ps.setString(6, staff.getDeptId().trim());
            ps.executeUpdate();
        }
    }

    public void updateStaff(Staff staff) throws SQLException {
        validateStaff(staff);
        // TO CONFIRM WITH DB TEAM: staff columns.
        final String sql = "UPDATE " + T_STAFF
                + " SET name = ?, rank = ?, date_of_birth = ?, gender = ?, dept_id = ?"
                + " WHERE staff_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, staff.getName().trim());
            ps.setString(2, staff.getRank().trim());
            ps.setDate(3, Date.valueOf(staff.getDateOfBirth()));
            ps.setString(4, staff.getGender().trim());
            ps.setString(5, staff.getDeptId().trim());
            ps.setString(6, staff.getStaffId().trim());
            int updated = ps.executeUpdate();
            if (updated == 0) {
                throw new SQLException("No staff member found with Staff ID: " + staff.getStaffId());
            }
        }
    }

    public List<Staff> listStaff() throws SQLException {
        // TO CONFIRM WITH DB TEAM: staff columns.
        final String sql = "SELECT staff_id, name, rank, date_of_birth, gender, dept_id"
                + " FROM " + T_STAFF + " ORDER BY staff_id";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Staff> result = new ArrayList<>();
            while (rs.next()) {
                result.add(mapStaff(rs));
            }
            return result;
        }
    }

    public List<Staff> listStaffByDepartment(String deptId) throws SQLException {
        // TO CONFIRM WITH DB TEAM: staff columns.
        final String sql = "SELECT staff_id, name, rank, date_of_birth, gender, dept_id"
                + " FROM " + T_STAFF + " WHERE dept_id = ? ORDER BY name";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, deptId == null ? "" : deptId.trim());
            try (ResultSet rs = ps.executeQuery()) {
                List<Staff> result = new ArrayList<>();
                while (rs.next()) {
                    result.add(mapStaff(rs));
                }
                return result;
            }
        }
    }

    private Staff mapStaff(ResultSet rs) throws SQLException {
        Date dob = rs.getDate("date_of_birth"); // TO CONFIRM WITH DB TEAM
        LocalDate dateOfBirth = (dob == null) ? null : dob.toLocalDate();
        return new Staff(
                rs.getString("staff_id"), // TO CONFIRM WITH DB TEAM
                rs.getString("name"),
                rs.getString("rank"),
                dateOfBirth,
                rs.getString("gender"),
                rs.getString("dept_id")   // TO CONFIRM WITH DB TEAM
        );
    }

    private void validateStaff(Staff s) {
        if (s == null) throw new IllegalArgumentException("Staff details are required.");
        requireText(s.getStaffId(), "Staff ID");
        requireText(s.getName(), "Name");
        requireText(s.getRank(), "Rank");
        requireDate(s.getDateOfBirth(), "Date of Birth");
        requireText(s.getGender(), "Gender");
        requireText(s.getDeptId(), "Department");
    }

    // ---------- Departments ----------

    public void addDepartment(Department department) throws SQLException {
        validateDepartment(department);
        // TO CONFIRM WITH DB TEAM: departments columns.
        final String sql = "INSERT INTO " + T_DEPARTMENTS + " (dept_id, name, hod_staff_id) VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, department.getDeptId().trim());
            ps.setString(2, department.getName().trim());
            setNullableString(ps, 3, department.getHodStaffId());
            ps.executeUpdate();
        }
    }

    public void updateDepartment(Department department) throws SQLException {
        validateDepartment(department);
        // TO CONFIRM WITH DB TEAM: departments columns.
        final String sql = "UPDATE " + T_DEPARTMENTS + " SET name = ?, hod_staff_id = ? WHERE dept_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, department.getName().trim());
            setNullableString(ps, 2, department.getHodStaffId());
            ps.setString(3, department.getDeptId().trim());
            int updated = ps.executeUpdate();
            if (updated == 0) {
                throw new SQLException("No department found with Department ID: " + department.getDeptId());
            }
        }
    }

    public List<Department> listDepartments() throws SQLException {
        // TO CONFIRM WITH DB TEAM: departments columns.
        final String sql = "SELECT dept_id, name, hod_staff_id FROM " + T_DEPARTMENTS + " ORDER BY dept_id";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Department> result = new ArrayList<>();
            while (rs.next()) {
                result.add(new Department(
                        rs.getString("dept_id"),      // TO CONFIRM WITH DB TEAM
                        rs.getString("name"),
                        rs.getString("hod_staff_id")  // TO CONFIRM WITH DB TEAM (nullable)
                ));
            }
            return result;
        }
    }

    /**
     * Assigns a HoD to a department (BR-13). Verifies the staff member belongs to the same department
     * before saving. Pass a null/blank staffId to clear the HoD.
     */
    public void setHoD(String deptId, String staffId) throws SQLException {
        requireText(deptId, "Department");
        String normalizedDeptId = deptId.trim();
        String normalizedStaffId = (staffId == null) ? null : staffId.trim();

        if (normalizedStaffId != null && !normalizedStaffId.isEmpty()) {
            // TO CONFIRM WITH DB TEAM: staff columns.
            final String checkSql = "SELECT dept_id FROM " + T_STAFF + " WHERE staff_id = ?";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement checkPs = conn.prepareStatement(checkSql)) {
                checkPs.setString(1, normalizedStaffId);
                try (ResultSet rs = checkPs.executeQuery()) {
                    if (!rs.next()) {
                        throw new IllegalArgumentException("Selected staff member was not found.");
                    }
                    String staffDeptId = rs.getString("dept_id"); // TO CONFIRM WITH DB TEAM
                    if (staffDeptId == null || !staffDeptId.trim().equalsIgnoreCase(normalizedDeptId)) {
                        throw new IllegalArgumentException(
                                "Cannot assign HoD: the staff member must belong to the same department (BR-13).");
                    }
                }
            }

            final String updateSql = "UPDATE " + T_DEPARTMENTS + " SET hod_staff_id = ? WHERE dept_id = ?";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(updateSql)) {
                ps.setString(1, normalizedStaffId);
                ps.setString(2, normalizedDeptId);
                int updated = ps.executeUpdate();
                if (updated == 0) {
                    throw new SQLException("No department found with Department ID: " + normalizedDeptId);
                }
            }
        } else {
            // Clear HoD
            final String clearSql = "UPDATE " + T_DEPARTMENTS + " SET hod_staff_id = NULL WHERE dept_id = ?";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(clearSql)) {
                ps.setString(1, normalizedDeptId);
                int updated = ps.executeUpdate();
                if (updated == 0) {
                    throw new SQLException("No department found with Department ID: " + normalizedDeptId);
                }
            }
        }
    }

    private void validateDepartment(Department d) {
        if (d == null) throw new IllegalArgumentException("Department details are required.");
        requireText(d.getDeptId(), "Department ID");
        requireText(d.getName(), "Department Name");
        // hodStaffId is nullable.
    }

    // ---------- Course Units ----------

    public void addCourseUnit(CourseUnit courseUnit) throws SQLException {
        validateCourseUnit(courseUnit);
        // TO CONFIRM WITH DB TEAM: course_units columns.
        final String sql = "INSERT INTO " + T_COURSE_UNITS
                + " (code, name, credit_units, home_dept) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, courseUnit.getCode().trim());
            ps.setString(2, courseUnit.getName().trim());
            ps.setInt(3, courseUnit.getCreditUnits());
            ps.setString(4, courseUnit.getHomeDept().trim());
            ps.executeUpdate();
        }
    }

    public void updateCourseUnit(CourseUnit courseUnit) throws SQLException {
        validateCourseUnit(courseUnit);
        // TO CONFIRM WITH DB TEAM: course_units columns.
        final String sql = "UPDATE " + T_COURSE_UNITS
                + " SET name = ?, credit_units = ?, home_dept = ? WHERE code = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, courseUnit.getName().trim());
            ps.setInt(2, courseUnit.getCreditUnits());
            ps.setString(3, courseUnit.getHomeDept().trim());
            ps.setString(4, courseUnit.getCode().trim());
            int updated = ps.executeUpdate();
            if (updated == 0) {
                throw new SQLException("No course unit found with code: " + courseUnit.getCode());
            }
        }
    }

    public List<CourseUnit> listCourseUnits() throws SQLException {
        // TO CONFIRM WITH DB TEAM: course_units columns.
        final String sql = "SELECT code, name, credit_units, home_dept FROM " + T_COURSE_UNITS + " ORDER BY code";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<CourseUnit> result = new ArrayList<>();
            while (rs.next()) {
                result.add(mapCourseUnit(rs));
            }
            return result;
        }
    }

    public List<CourseUnit> listCourseUnitsByDepartment(String deptId) throws SQLException {
        // TO CONFIRM WITH DB TEAM: course_units columns.
        final String sql = "SELECT code, name, credit_units, home_dept FROM " + T_COURSE_UNITS
                + " WHERE home_dept = ? ORDER BY code";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, deptId == null ? "" : deptId.trim());
            try (ResultSet rs = ps.executeQuery()) {
                List<CourseUnit> result = new ArrayList<>();
                while (rs.next()) {
                    result.add(mapCourseUnit(rs));
                }
                return result;
            }
        }
    }

    private CourseUnit mapCourseUnit(ResultSet rs) throws SQLException {
        return new CourseUnit(
                rs.getString("code"),          // TO CONFIRM WITH DB TEAM
                rs.getString("name"),
                rs.getInt("credit_units"),     // TO CONFIRM WITH DB TEAM
                rs.getString("home_dept")      // TO CONFIRM WITH DB TEAM
        );
    }

    private void validateCourseUnit(CourseUnit c) {
        if (c == null) throw new IllegalArgumentException("Course unit details are required.");
        requireText(c.getCode(), "Course Code");
        requireText(c.getName(), "Course Name");
        if (c.getCreditUnits() <= 0) {
            throw new IllegalArgumentException("Credit Units must be a positive integer.");
        }
        requireText(c.getHomeDept(), "Home Department");
    }

    // ---------- Registrations ----------

    public void registerStudent(String studentNo, String courseCode, String academicYear, String semester) throws SQLException {
        requireText(studentNo, "Student");
        requireText(courseCode, "Course Unit");
        requireText(academicYear, "Academic Year");
        requireText(semester, "Semester");

        String sNo = studentNo.trim();
        String cCode = courseCode.trim();
        String year = academicYear.trim();
        String sem = semester.trim();

        // Reject duplicates (unique on student_no, course_code, academic_year, semester). // TO CONFIRM WITH DB TEAM
        final String checkSql = "SELECT COUNT(*) FROM " + T_REGISTRATIONS
                + " WHERE student_no = ? AND course_code = ? AND academic_year = ? AND semester = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement checkPs = conn.prepareStatement(checkSql)) {
            checkPs.setString(1, sNo);
            checkPs.setString(2, cCode);
            checkPs.setString(3, year);
            checkPs.setString(4, sem);
            try (ResultSet rs = checkPs.executeQuery()) {
                if (rs.next() && rs.getInt(1) > 0) {
                    throw new IllegalArgumentException(
                            "Duplicate registration: this student is already registered for this course unit in the selected academic year and semester.");
                }
            }
        }

        // TO CONFIRM WITH DB TEAM: student_registrations columns.
        final String sql = "INSERT INTO " + T_REGISTRATIONS
                + " (student_no, course_code, academic_year, semester) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, sNo);
            ps.setString(2, cCode);
            ps.setString(3, year);
            ps.setString(4, sem);
            ps.executeUpdate();
        }
    }

    public List<StudentRegistration> listRegistrations() throws SQLException {
        return listRegistrations(null, null, null);
    }

    /**
     * Lists registrations with optional filters. Null/blank filter means "any".
     */
    public List<StudentRegistration> listRegistrations(String courseCode, String academicYear, String semester) throws SQLException {
        // TO CONFIRM WITH DB TEAM: student_registrations columns.
        StringBuilder sql = new StringBuilder(
                "SELECT registration_id, student_no, course_code, academic_year, semester FROM " + T_REGISTRATIONS + " WHERE 1=1");
        List<String> params = new ArrayList<>();

        if (courseCode != null && !courseCode.trim().isEmpty()) {
            sql.append(" AND course_code = ?");
            params.add(courseCode.trim());
        }
        if (academicYear != null && !academicYear.trim().isEmpty()) {
            sql.append(" AND academic_year = ?");
            params.add(academicYear.trim());
        }
        if (semester != null && !semester.trim().isEmpty()) {
            sql.append(" AND semester = ?");
            params.add(semester.trim());
        }
        sql.append(" ORDER BY academic_year, semester, course_code, student_no");

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setString(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                List<StudentRegistration> result = new ArrayList<>();
                while (rs.next()) {
                    result.add(new StudentRegistration(
                            rs.getInt("registration_id"),      // TO CONFIRM WITH DB TEAM
                            rs.getString("student_no"),        // TO CONFIRM WITH DB TEAM
                            rs.getString("course_code"),       // TO CONFIRM WITH DB TEAM
                            rs.getString("academic_year"),     // TO CONFIRM WITH DB TEAM
                            rs.getString("semester")           // TO CONFIRM WITH DB TEAM
                    ));
                }
                return result;
            }
        }
    }

    // ---------- Rooms ----------

    public void addRoom(Room room) throws SQLException {
        validateRoom(room);
        // TO CONFIRM WITH DB TEAM: rooms columns.
        final String sql = "INSERT INTO " + T_ROOMS + " (room_id, room_name, capacity) VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, room.getRoomId().trim());
            ps.setString(2, room.getRoomName().trim());
            ps.setInt(3, room.getCapacity());
            ps.executeUpdate();
        }
    }

    public void updateRoom(Room room) throws SQLException {
        validateRoom(room);
        // TO CONFIRM WITH DB TEAM: rooms columns.
        final String sql = "UPDATE " + T_ROOMS + " SET room_name = ?, capacity = ? WHERE room_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, room.getRoomName().trim());
            ps.setInt(2, room.getCapacity());
            ps.setString(3, room.getRoomId().trim());
            int updated = ps.executeUpdate();
            if (updated == 0) {
                throw new SQLException("No room found with Room ID: " + room.getRoomId());
            }
        }
    }

    public List<Room> listRooms() throws SQLException {
        // TO CONFIRM WITH DB TEAM: rooms columns.
        final String sql = "SELECT room_id, room_name, capacity FROM " + T_ROOMS + " ORDER BY room_id";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Room> result = new ArrayList<>();
            while (rs.next()) {
                result.add(new Room(
                        rs.getString("room_id"),    // TO CONFIRM WITH DB TEAM
                        rs.getString("room_name"),  // TO CONFIRM WITH DB TEAM
                        rs.getInt("capacity")       // TO CONFIRM WITH DB TEAM
                ));
            }
            return result;
        }
    }

    public void deleteRoom(String roomId) throws SQLException {
        requireText(roomId, "Room ID");
        String id = roomId.trim();

        // Block deletion when RoomAllocation rows exist for this room. // TO CONFIRM WITH DB TEAM
        final String checkSql = "SELECT COUNT(*) FROM " + T_ROOM_ALLOCATIONS + " WHERE room_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement checkPs = conn.prepareStatement(checkSql)) {
            checkPs.setString(1, id);
            try (ResultSet rs = checkPs.executeQuery()) {
                if (rs.next() && rs.getInt(1) > 0) {
                    throw new IllegalArgumentException(
                            "Cannot delete room '" + id + "' because room allocation records exist for it. Remove the allocations first or keep the room.");
                }
            }
        }

        // TO CONFIRM WITH DB TEAM: rooms columns.
        final String deleteSql = "DELETE FROM " + T_ROOMS + " WHERE room_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(deleteSql)) {
            ps.setString(1, id);
            int deleted = ps.executeUpdate();
            if (deleted == 0) {
                throw new SQLException("No room found with Room ID: " + id);
            }
        }
    }

    private void validateRoom(Room r) {
        if (r == null) throw new IllegalArgumentException("Room details are required.");
        requireText(r.getRoomId(), "Room ID");
        requireText(r.getRoomName(), "Room Name");
        if (r.getCapacity() <= 0) {
            throw new IllegalArgumentException("Capacity must be a positive integer.");
        }
    }

    // ---------- User Accounts ----------

    public static class CreateAccountResult {
        private final UserAccount account;
        private final String initialPassword; // show once to admin, never stored

        public CreateAccountResult(UserAccount account, String initialPassword) {
            this.account = account;
            this.initialPassword = initialPassword;
        }

        public UserAccount getAccount() { return account; }
        public String getInitialPassword() { return initialPassword; }
    }

    public CreateAccountResult createAccount(UserAccount.Role role, String studentNo, String staffId, String adminChosenUsername) throws SQLException {
        if (role == null) {
            throw new IllegalArgumentException("Role is required.");
        }
        validateRoleLinkCombination(role, studentNo, staffId);

        String username;
        String initialPassword;

        if (role == UserAccount.Role.Student) {
            // TO CONFIRM WITH DESIGN PLAN SECTION 8: default username/password for students based on registration number.
            String regNo = getStudentRegistrationNo(studentNo);
            username = regNo;
            initialPassword = regNo;
        } else if (role == UserAccount.Role.Staff || role == UserAccount.Role.HoD) {
            // TO CONFIRM WITH DESIGN PLAN SECTION 8: staff username is staff ID or admin-chosen; initial password based on staff ID.
            String staffIdTrimmed = staffId.trim();
            username = (adminChosenUsername != null && !adminChosenUsername.trim().isEmpty())
                    ? adminChosenUsername.trim()
                    : staffIdTrimmed;
            initialPassword = staffIdTrimmed;
            // Ensure staff exists
            ensureStaffExists(staffIdTrimmed);
        } else { // Admin
            requireText(adminChosenUsername, "Username");
            username = adminChosenUsername.trim();
            // TO CONFIRM WITH DESIGN PLAN SECTION 8: initial admin password rule not specified; using admin-chosen username as temporary initial password.
            initialPassword = username;
        }

        ensureUsernameUnique(username, null);

        String passwordHash = PasswordUtil.hashPassword(initialPassword);
        boolean mustChangePassword = true;
        boolean isActive = true;

        // TO CONFIRM WITH DB TEAM: user_accounts columns.
        final String sql = "INSERT INTO " + T_USER_ACCOUNTS
                + " (username, password_hash, role, student_no, staff_id, must_change_password, is_active)"
                + " VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, passwordHash);
            ps.setString(3, role.name());
            setNullableString(ps, 4, studentNo);
            setNullableString(ps, 5, staffId);
            ps.setBoolean(6, mustChangePassword);
            ps.setBoolean(7, isActive);
            ps.executeUpdate();
        }

        // If HoD role, also set Department.hodStaffId (BR-13 rule reused via setHoD).
        if (role == UserAccount.Role.HoD) {
            String deptId = getStaffDeptId(staffId);
            setHoD(deptId, staffId);
        }

        UserAccount created = findAccountByUsername(username);
        return new CreateAccountResult(created, initialPassword);
    }

    public void updateAccount(int userId, String username, UserAccount.Role role, String studentNo, String staffId) throws SQLException {
        if (role == null) {
            throw new IllegalArgumentException("Role is required.");
        }
        requireText(username, "Username");
        validateRoleLinkCombination(role, studentNo, staffId);
        ensureUsernameUnique(username.trim(), userId);

        UserAccount existing = getAccountById(userId);
        if (existing == null) {
            throw new SQLException("No user account found with ID: " + userId);
        }

        // TO CONFIRM WITH DB TEAM: user_accounts columns.
        final String sql = "UPDATE " + T_USER_ACCOUNTS
                + " SET username = ?, role = ?, student_no = ?, staff_id = ? WHERE user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username.trim());
            ps.setString(2, role.name());
            setNullableString(ps, 3, studentNo);
            setNullableString(ps, 4, staffId);
            ps.setInt(5, userId);
            ps.executeUpdate();
        }

        // Keep HoD assignment consistent when role becomes HoD.
        if (role == UserAccount.Role.HoD) {
            String deptId = getStaffDeptId(staffId);
            setHoD(deptId, staffId);
        }
    }

    public void assignRole(int userId, UserAccount.Role newRole) throws SQLException {
        if (newRole == null) {
            throw new IllegalArgumentException("Role is required.");
        }
        UserAccount existing = getAccountById(userId);
        if (existing == null) {
            throw new SQLException("No user account found with ID: " + userId);
        }

        String studentNo = existing.getStudentNo();
        String staffId = existing.getStaffId();

        // Adjust links to satisfy role/link rule.
        if (newRole == UserAccount.Role.Admin) {
            studentNo = null;
            staffId = null;
        } else if (newRole == UserAccount.Role.Student) {
            if (studentNo == null || studentNo.trim().isEmpty()) {
                throw new IllegalArgumentException("Cannot assign Student role: this account has no linked student number.");
            }
            staffId = null;
        } else { // Staff or HoD
            if (staffId == null || staffId.trim().isEmpty()) {
                throw new IllegalArgumentException("Cannot assign Staff/HoD role: this account has no linked staff ID.");
            }
            studentNo = null;
        }

        validateRoleLinkCombination(newRole, studentNo, staffId);

        // TO CONFIRM WITH DB TEAM: user_accounts columns.
        final String sql = "UPDATE " + T_USER_ACCOUNTS + " SET role = ?, student_no = ?, staff_id = ? WHERE user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newRole.name());
            setNullableString(ps, 2, studentNo);
            setNullableString(ps, 3, staffId);
            ps.setInt(4, userId);
            ps.executeUpdate();
        }

        if (newRole == UserAccount.Role.HoD) {
            String deptId = getStaffDeptId(staffId);
            setHoD(deptId, staffId); // reuses BR-13 check
        }
    }

    public void deactivateAccount(int userId, int actingAdminUserId) throws SQLException {
        setAccountActive(userId, actingAdminUserId, false);
    }

    public void reactivateAccount(int userId) throws SQLException {
        UserAccount existing = getAccountById(userId);
        if (existing == null) {
            throw new SQLException("No user account found with ID: " + userId);
        }
        // TO CONFIRM WITH DB TEAM: user_accounts columns.
        final String sql = "UPDATE " + T_USER_ACCOUNTS + " SET is_active = ? WHERE user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBoolean(1, true);
            ps.setInt(2, userId);
            ps.executeUpdate();
        }
    }

    public String resetPassword(int userId) throws SQLException {
        UserAccount existing = getAccountById(userId);
        if (existing == null) {
            throw new SQLException("No user account found with ID: " + userId);
        }

        // TO CONFIRM WITH DESIGN PLAN SECTION 8: reset password defaults.
        String initialPassword;
        if (existing.getRole() == UserAccount.Role.Student) {
            String regNo = getStudentRegistrationNo(existing.getStudentNo());
            initialPassword = regNo;
        } else if (existing.getRole() == UserAccount.Role.Staff || existing.getRole() == UserAccount.Role.HoD) {
            if (existing.getStaffId() == null || existing.getStaffId().trim().isEmpty()) {
                throw new IllegalArgumentException("Cannot reset password: staff ID is missing for this account.");
            }
            initialPassword = existing.getStaffId().trim();
        } else {
            // Admin: reset to username (temporary) - TO CONFIRM WITH DESIGN PLAN SECTION 8.
            initialPassword = existing.getUsername();
        }

        String hash = PasswordUtil.hashPassword(initialPassword);
        // TO CONFIRM WITH DB TEAM: user_accounts columns.
        final String sql = "UPDATE " + T_USER_ACCOUNTS + " SET password_hash = ?, must_change_password = ? WHERE user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, hash);
            ps.setBoolean(2, true); // mustChangePassword = true on reset
            ps.setInt(3, userId);
            ps.executeUpdate();
        }
        return initialPassword; // show once
    }

    public List<UserAccount> listAccounts() throws SQLException {
        // TO CONFIRM WITH DB TEAM: user_accounts columns.
        final String sql = "SELECT user_id, username, password_hash, role, student_no, staff_id, must_change_password, is_active"
                + " FROM " + T_USER_ACCOUNTS + " ORDER BY username";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<UserAccount> result = new ArrayList<>();
            while (rs.next()) {
                result.add(mapUserAccount(rs));
            }
            return result;
        }
    }

    private void setAccountActive(int userId, int actingAdminUserId, boolean active) throws SQLException {
        UserAccount existing = getAccountById(userId);
        if (existing == null) {
            throw new SQLException("No user account found with ID: " + userId);
        }
        if (!active && userId == actingAdminUserId) {
            throw new IllegalArgumentException("You cannot deactivate your own admin account.");
        }
        // TO CONFIRM WITH DB TEAM: user_accounts columns.
        final String sql = "UPDATE " + T_USER_ACCOUNTS + " SET is_active = ? WHERE user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBoolean(1, active);
            ps.setInt(2, userId);
            ps.executeUpdate();
        }
    }

    private void validateRoleLinkCombination(UserAccount.Role role, String studentNo, String staffId) {
        boolean hasStudent = studentNo != null && !studentNo.trim().isEmpty();
        boolean hasStaff = staffId != null && !staffId.trim().isEmpty();

        switch (role) {
            case Admin:
                if (hasStudent || hasStaff) {
                    throw new IllegalArgumentException("Admin account must not be linked to a student or staff member.");
                }
                break;
            case Student:
                if (!hasStudent || hasStaff) {
                    throw new IllegalArgumentException("Student account must have a student number and no staff ID.");
                }
                break;
            case Staff:
            case HoD:
                if (!hasStaff || hasStudent) {
                    throw new IllegalArgumentException("Staff/HoD account must have a staff ID and no student number.");
                }
                break;
            default:
                throw new IllegalArgumentException("Unsupported role.");
        }
    }

    private void ensureUsernameUnique(String username, Integer excludeUserId) throws SQLException {
        // TO CONFIRM WITH DB TEAM: user_accounts columns.
        String sql = "SELECT COUNT(*) FROM " + T_USER_ACCOUNTS + " WHERE username = ?";
        if (excludeUserId != null) {
            sql += " AND user_id <> ?";
        }
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username.trim());
            if (excludeUserId != null) {
                ps.setInt(2, excludeUserId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getInt(1) > 0) {
                    throw new IllegalArgumentException("Username already exists. Choose a different username.");
                }
            }
        }
    }

    private String getStudentRegistrationNo(String studentNo) throws SQLException {
        requireText(studentNo, "Student No");
        // TO CONFIRM WITH DB TEAM: students columns.
        final String sql = "SELECT registration_no FROM " + T_STUDENTS + " WHERE student_no = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, studentNo.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String regNo = rs.getString("registration_no");
                    if (regNo == null || regNo.trim().isEmpty()) {
                        throw new IllegalArgumentException("Student registration number is missing; cannot create default credentials.");
                    }
                    return regNo.trim();
                }
            }
        }
        throw new IllegalArgumentException("Student not found: " + studentNo);
    }

    private void ensureStaffExists(String staffId) throws SQLException {
        // TO CONFIRM WITH DB TEAM: staff columns.
        final String sql = "SELECT COUNT(*) FROM " + T_STAFF + " WHERE staff_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, staffId.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getInt(1) == 0) {
                    throw new IllegalArgumentException("Staff member not found: " + staffId);
                }
            }
        }
    }

    private String getStaffDeptId(String staffId) throws SQLException {
        requireText(staffId, "Staff ID");
        // TO CONFIRM WITH DB TEAM: staff columns.
        final String sql = "SELECT dept_id FROM " + T_STAFF + " WHERE staff_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, staffId.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String deptId = rs.getString("dept_id");
                    if (deptId == null || deptId.trim().isEmpty()) {
                        throw new IllegalArgumentException("Staff member has no department; cannot assign HoD role.");
                    }
                    return deptId.trim();
                }
            }
        }
        throw new IllegalArgumentException("Staff member not found: " + staffId);
    }

    private UserAccount getAccountById(int userId) throws SQLException {
        // TO CONFIRM WITH DB TEAM: user_accounts columns.
        final String sql = "SELECT user_id, username, password_hash, role, student_no, staff_id, must_change_password, is_active"
                + " FROM " + T_USER_ACCOUNTS + " WHERE user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapUserAccount(rs);
                }
            }
        }
        return null;
    }

    private UserAccount findAccountByUsername(String username) throws SQLException {
        // TO CONFIRM WITH DB TEAM: user_accounts columns.
        final String sql = "SELECT user_id, username, password_hash, role, student_no, staff_id, must_change_password, is_active"
                + " FROM " + T_USER_ACCOUNTS + " WHERE username = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapUserAccount(rs);
                }
            }
        }
        return null;
    }

    private UserAccount mapUserAccount(ResultSet rs) throws SQLException {
        String roleText = rs.getString("role"); // TO CONFIRM WITH DB TEAM
        UserAccount.Role role = null;
        if (roleText != null) {
            for (UserAccount.Role r : UserAccount.Role.values()) {
                if (r.name().equalsIgnoreCase(roleText.trim())) {
                    role = r;
                    break;
                }
            }
        }
        return new UserAccount(
                rs.getInt("user_id"),
                rs.getString("username"),
                rs.getString("password_hash"),
                role,
                rs.getString("student_no"),
                rs.getString("staff_id"),
                rs.getBoolean("must_change_password"),
                rs.getBoolean("is_active")
        );
    }

    // ---------- Shared helpers ----------

    private void requireText(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " is required.");
        }
    }

    private void requireDate(LocalDate value, String fieldName) {
        if (value == null) {
            throw new IllegalArgumentException(fieldName + " is required.");
        }
    }

    private void setNullableString(PreparedStatement ps, int index, String value) throws SQLException {
        if (value == null || value.trim().isEmpty()) {
            ps.setNull(index, Types.VARCHAR);
        } else {
            ps.setString(index, value.trim());
        }
    }


    // ============================================================
    // Contract methods (BACKEND_INTEGRATION.md - Maina scope)
    // These use entity.* types and UUID (BINARY(16)) per contract.
    // Existing GUI/admin methods above are retained for compatibility.
    // TO CONFIRM WITH DB TEAM: table/column names follow contract mapping.
    // ============================================================

    public boolean createStaff(entity.Staff staff) {
        validateContractStaff(staff);
        final String sql = "INSERT INTO Staff (staffId, staffNumber, name, `rank`, dateofBirth, gender, deptId) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            String staffId = resolveOrGenerateUuid(staff.getStaffId());
            staff.setStaffId(staffId);
            ps.setBytes(1, utils.UUIDUtils.toBytes(staffId));
            ps.setString(2, staff.getStaffNumber().trim());
            ps.setString(3, staff.getName().trim());
            ps.setString(4, staff.getRank().trim());
            ps.setDate(5, Date.valueOf(staff.getDateOfBirth()));
            ps.setString(6, staff.getGender().trim());
            if (staff.getDeptId() == null || staff.getDeptId().trim().isEmpty()) {
                ps.setNull(7, Types.BINARY);
            } else {
                ps.setBytes(7, utils.UUIDUtils.toBytes(staff.getDeptId().trim()));
            }
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to create staff", e);
        }
    }

    public boolean updateStaff(entity.Staff staff) {
        validateContractStaff(staff);
        requireContractUuid(staff.getStaffId(), "Staff ID");
        final String sql = "UPDATE Staff SET staffNumber = ?, name = ?, `rank` = ?, dateofBirth = ?, gender = ?, deptId = ? WHERE staffId = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, staff.getStaffNumber().trim());
            ps.setString(2, staff.getName().trim());
            ps.setString(3, staff.getRank().trim());
            ps.setDate(4, Date.valueOf(staff.getDateOfBirth()));
            ps.setString(5, staff.getGender().trim());
            if (staff.getDeptId() == null || staff.getDeptId().trim().isEmpty()) {
                ps.setNull(6, Types.BINARY);
            } else {
                ps.setBytes(6, utils.UUIDUtils.toBytes(staff.getDeptId().trim()));
            }
            ps.setBytes(7, utils.UUIDUtils.toBytes(staff.getStaffId().trim()));
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to update staff", e);
        }
    }

    public List<entity.Staff> getAllStaff() {
        final String sql = "SELECT staffId, staffNumber, name, `rank`, dateofBirth, gender, deptId FROM Staff ORDER BY name";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<entity.Staff> result = new ArrayList<entity.Staff>();
            while (rs.next()) {
                result.add(mapContractStaff(rs));
            }
            return result;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to load staff", e);
        }
    }

    public java.util.Optional<entity.Staff> getStaffById(String staffId) {
        requireContractUuid(staffId, "Staff ID");
        final String sql = "SELECT staffId, staffNumber, name, `rank`, dateofBirth, gender, deptId FROM Staff WHERE staffId = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBytes(1, utils.UUIDUtils.toBytes(staffId.trim()));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return java.util.Optional.of(mapContractStaff(rs));
                }
                return java.util.Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to load staff by ID", e);
        }
    }

    public boolean createDepartment(entity.Department department) {
        validateContractDepartment(department);
        final String sql = "INSERT INTO Department (DeptId, name, hod) VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            String deptId = resolveOrGenerateUuid(department.getDeptId());
            department.setDeptId(deptId);
            ps.setBytes(1, utils.UUIDUtils.toBytes(deptId));
            ps.setString(2, department.getName().trim());
            if (department.getHod() == null || department.getHod().trim().isEmpty()) {
                ps.setNull(3, Types.BINARY);
            } else {
                ps.setBytes(3, utils.UUIDUtils.toBytes(department.getHod().trim()));
            }
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to create department", e);
        }
    }

    public boolean updateDepartment(entity.Department department) {
        validateContractDepartment(department);
        requireContractUuid(department.getDeptId(), "Department ID");
        final String sql = "UPDATE Department SET name = ?, hod = ? WHERE DeptId = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, department.getName().trim());
            if (department.getHod() == null || department.getHod().trim().isEmpty()) {
                ps.setNull(2, Types.BINARY);
            } else {
                ps.setBytes(2, utils.UUIDUtils.toBytes(department.getHod().trim()));
            }
            ps.setBytes(3, utils.UUIDUtils.toBytes(department.getDeptId().trim()));
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to update department", e);
        }
    }

    public List<entity.Department> getAllDepartments() {
        final String sql = "SELECT DeptId, name, hod FROM Department ORDER BY name";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<entity.Department> result = new ArrayList<entity.Department>();
            while (rs.next()) {
                result.add(mapContractDepartment(rs));
            }
            return result;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to load departments", e);
        }
    }

    public boolean assignHOD(String departmentId, String staffId) {
        requireContractUuid(departmentId, "Department ID");
        requireContractUuid(staffId, "Staff ID");

        final String staffSql = "SELECT deptId FROM Staff WHERE staffId = ?";
        final String updateSql = "UPDATE Department SET hod = ? WHERE DeptId = ?";
        try (Connection conn = DBConnection.getConnection()) {
            byte[] deptBytes = utils.UUIDUtils.toBytes(departmentId.trim());
            byte[] staffBytes = utils.UUIDUtils.toBytes(staffId.trim());

            try (PreparedStatement ps = conn.prepareStatement(staffSql)) {
                ps.setBytes(1, staffBytes);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new IllegalArgumentException("Staff member not found: " + staffId);
                    }
                    byte[] staffDeptBytes = rs.getBytes("deptId");
                    if (staffDeptBytes == null) {
                        throw new IllegalArgumentException("Staff member has no department; cannot assign HOD.");
                    }
                    String staffDeptId = utils.UUIDUtils.fromBytes(staffDeptBytes);
                    if (!staffDeptId.equalsIgnoreCase(departmentId.trim())) {
                        throw new IllegalArgumentException("Cannot assign HOD: staff member must belong to the same department.");
                    }
                }
            }

            try (PreparedStatement ps = conn.prepareStatement(updateSql)) {
                ps.setBytes(1, staffBytes);
                ps.setBytes(2, deptBytes);
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to assign HOD", e);
        }
    }

    public boolean createStaffAccount(String staffId, String username, String initialPassword) {
        requireContractUuid(staffId, "Staff ID");
        requireText(username, "Username");
        requireText(initialPassword, "Initial password");

        // Reuse existing BCrypt password hashing (PasswordUtil/BCrypt).
        String passwordHash = PasswordUtil.hashPassword(initialPassword);

        final String existsSql = "SELECT 1 FROM UserAccount WHERE username = ?";
        final String insertSql = "INSERT INTO UserAccount (userId, username, passwordHash, role, staffId, studentNo, mustChangePassword, isActive)"
            + " VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection()) {
            try (PreparedStatement check = conn.prepareStatement(existsSql)) {
                check.setString(1, username.trim());
                try (ResultSet rs = check.executeQuery()) {
                    if (rs.next()) {
                        throw new IllegalArgumentException("Username already exists.");
                    }
                }
            }
            try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
                ps.setBytes(1, utils.UUIDUtils.toBytes(utils.UUIDUtils.generateUUID()));
                ps.setString(2, username.trim());
                ps.setString(3, passwordHash);
                ps.setString(4, "STAFF");
                ps.setBytes(5, utils.UUIDUtils.toBytes(staffId.trim()));
                ps.setNull(6, Types.BINARY);
                ps.setBoolean(7, true);  // mustChangePassword on first login
                ps.setBoolean(8, true);  // active
                return ps.executeUpdate() == 1;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to create staff account", e);
        }
    }

    private entity.Staff mapContractStaff(ResultSet rs) throws SQLException {
        Date dob = rs.getDate("dateofBirth"); // contract column name
        if (dob == null) {
            dob = rs.getDate("dateOfBirth"); // fallback for alternate naming
        }
        byte[] deptBytes = rs.getBytes("deptId");
        return new entity.Staff(
            utils.UUIDUtils.fromBytes(rs.getBytes("staffId")),
            rs.getString("staffNumber"),
            rs.getString("name"),
            rs.getString("rank"),
            dob == null ? null : dob.toLocalDate(),
            rs.getString("gender"),
            deptBytes == null ? null : utils.UUIDUtils.fromBytes(deptBytes)
        );
    }

    private entity.Department mapContractDepartment(ResultSet rs) throws SQLException {
        byte[] hodBytes = rs.getBytes("hod");
        return new entity.Department(
            utils.UUIDUtils.fromBytes(rs.getBytes("DeptId")),
            rs.getString("name"),
            hodBytes == null ? null : utils.UUIDUtils.fromBytes(hodBytes)
        );
    }

    private void validateContractStaff(entity.Staff staff) {
        if (staff == null) throw new IllegalArgumentException("Staff details are required.");
        requireText(staff.getStaffNumber(), "Staff number");
        requireText(staff.getName(), "Name");
        requireText(staff.getRank(), "Rank");
        requireDate(staff.getDateOfBirth(), "Date of birth");
        requireText(staff.getGender(), "Gender");
        if (staff.getDeptId() != null && !staff.getDeptId().trim().isEmpty()) {
            utils.UUIDUtils.toBytes(staff.getDeptId().trim());
        }
    }

    private void validateContractDepartment(entity.Department department) {
        if (department == null) throw new IllegalArgumentException("Department details are required.");
        requireText(department.getName(), "Department name");
        if (department.getHod() != null && !department.getHod().trim().isEmpty()) {
            utils.UUIDUtils.toBytes(department.getHod().trim());
        }
    }

    private void requireContractUuid(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " is required.");
        }
        utils.UUIDUtils.toBytes(value.trim());
    }

    private String resolveOrGenerateUuid(String value) {
        if (value == null || value.trim().isEmpty()) {
            return utils.UUIDUtils.generateUUID();
        }
        String trimmed = value.trim();
        utils.UUIDUtils.toBytes(trimmed); // validate
        return trimmed;
    }
}

