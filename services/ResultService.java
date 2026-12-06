package services;

import config.DBConnection;
import entity.CourseUnit;
import entity.Results;
import entity.Student;
import entity.StudentRegistration;
import entity.UserAccount;
import utils.UUIDUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Database operations for student registrations and results.
 *
 * Pass the UserAccount returned by a successful login when constructing this
 * service. Student ownership and staff/HoD permissions are enforced using it.
 */
public class ResultService {
    private static final BigDecimal MAX_MARK = new BigDecimal("100");
    private static final BigDecimal COURSEWORK_WEIGHT = new BigDecimal("0.30");
    private static final BigDecimal EXAM_WEIGHT = new BigDecimal("0.70");
    private static final BigDecimal GRADE_A = new BigDecimal("70");
    private static final BigDecimal GRADE_B = new BigDecimal("60");
    private static final BigDecimal GRADE_C = new BigDecimal("50");
    private static final BigDecimal GRADE_D = new BigDecimal("40");

    private final UserAccount authenticatedUser;

    /**
     * Creates an unscoped service. Operations requiring an authenticated role
     * will reject calls until a logged-in account is supplied.
     */
    public ResultService() {
        this(null);
    }

    public ResultService(UserAccount authenticatedUser) {
        this.authenticatedUser = authenticatedUser;
    }

    public Optional<Student> getStudentById(String studentId) {
        byte[] id = uuidBytes(studentId, "studentId");
        String sql = "SELECT studentNo, registrationNo, name, dateOfBirth, gender, nationality "
                   + "FROM Student WHERE studentNo = ?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setBytes(1, id);
            try (ResultSet rows = statement.executeQuery()) {
                return rows.next() ? Optional.of(mapStudent(rows)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw databaseFailure("Could not retrieve student.", e);
        }
    }

    public Optional<Student> getStudentByRegistrationNo(String registrationNo) {
        String value = requiredText(registrationNo, "registrationNo");
        String sql = "SELECT studentNo, registrationNo, name, dateOfBirth, gender, nationality "
                   + "FROM Student WHERE registrationNo = ?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, value);
            try (ResultSet rows = statement.executeQuery()) {
                return rows.next() ? Optional.of(mapStudent(rows)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw databaseFailure("Could not retrieve student.", e);
        }
    }

    public List<CourseUnit> getAllCourseUnits() {
        String sql = "SELECT code, unitCode, name, creditUnits, homeDept "
                   + "FROM CourseUnit ORDER BY unitCode";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rows = statement.executeQuery()) {
            List<CourseUnit> units = new ArrayList<>();
            while (rows.next()) {
                units.add(mapCourseUnit(rows));
            }
            return units;
        } catch (SQLException e) {
            throw databaseFailure("Could not retrieve course units.", e);
        }
    }

    public Optional<CourseUnit> getCourseUnitById(String courseCode) {
        byte[] id = uuidBytes(courseCode, "courseCode");
        String sql = "SELECT code, unitCode, name, creditUnits, homeDept "
                   + "FROM CourseUnit WHERE code = ?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setBytes(1, id);
            try (ResultSet rows = statement.executeQuery()) {
                return rows.next() ? Optional.of(mapCourseUnit(rows)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw databaseFailure("Could not retrieve course unit.", e);
        }
    }

    /**
     * Registers a student for a course unit. Only an authenticated administrator
     * can create registrations; the database unique constraint handles races.
     */
    public boolean registerStudent(String studentId, String courseCode,
                                   String academicYear, int semester) {
        requireRole("ADMIN");
        byte[] student = uuidBytes(studentId, "studentId");
        byte[] course = uuidBytes(courseCode, "courseCode");
        String year = validateAcademicYear(academicYear);
        validateSemester(semester);

        String studentSql = "SELECT 1 FROM Student WHERE studentNo = ?";
        String courseSql = "SELECT 1 FROM CourseUnit WHERE code = ?";
        String insertSql = "INSERT INTO StudentRegistration "
                         + "(registrationId, studentNo, courseCode, academicYear, semester) "
                         + "VALUES (?, ?, ?, ?, ?)";
        try (Connection connection = DBConnection.getConnection()) {
            if (!exists(connection, studentSql, student)
                    || !exists(connection, courseSql, course)) {
                return false;
            }
            try (PreparedStatement statement = connection.prepareStatement(insertSql)) {
                statement.setBytes(1, UUIDUtils.toBytes(UUIDUtils.generateUUID()));
                statement.setBytes(2, student);
                statement.setBytes(3, course);
                statement.setString(4, year);
                statement.setInt(5, semester);
                return statement.executeUpdate() == 1;
            } catch (SQLException e) {
                if (isDuplicateKey(e)) {
                    return false;
                }
                throw e;
            }
        } catch (SQLException e) {
            throw databaseFailure("Could not register student for course unit.", e);
        }
    }

    public List<StudentRegistration> getStudentRegistrations(String studentId) {
        byte[] student = uuidBytes(studentId, "studentId");
        requireRegistrationViewer(studentId);
        String sql = "SELECT registrationId, studentNo, courseCode, academicYear, semester "
                   + "FROM StudentRegistration WHERE studentNo = ? "
                   + "ORDER BY academicYear DESC, semester, courseCode";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setBytes(1, student);
            try (ResultSet rows = statement.executeQuery()) {
                List<StudentRegistration> registrations = new ArrayList<>();
                while (rows.next()) {
                    StudentRegistration registration = mapRegistration(rows);
                    if (canViewStudentRegistration(connection, studentId, registration)) {
                        registrations.add(registration);
                    }
                }
                return registrations;
            }
        } catch (SQLException e) {
            throw databaseFailure("Could not retrieve student registrations.", e);
        }
    }

    public List<StudentRegistration> getStudentRegistrationsByAcademicPeriod(
            String studentId, String academicYear, int semester) {
        byte[] student = uuidBytes(studentId, "studentId");
        String year = validateAcademicYear(academicYear);
        validateSemester(semester);
        requireRegistrationViewer(studentId);
        String sql = "SELECT registrationId, studentNo, courseCode, academicYear, semester "
                   + "FROM StudentRegistration WHERE studentNo = ? AND academicYear = ? "
                   + "AND semester = ? ORDER BY courseCode";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setBytes(1, student);
            statement.setString(2, year);
            statement.setInt(3, semester);
            try (ResultSet rows = statement.executeQuery()) {
                List<StudentRegistration> registrations = new ArrayList<>();
                while (rows.next()) {
                    StudentRegistration registration = mapRegistration(rows);
                    if (canViewStudentRegistration(connection, studentId, registration)) {
                        registrations.add(registration);
                    }
                }
                return registrations;
            }
        } catch (SQLException e) {
            throw databaseFailure("Could not retrieve registrations for academic period.", e);
        }
    }

    public List<StudentRegistration> getRegistrationsByCourse(
            String courseCode, String academicYear, int semester) {
        byte[] course = uuidBytes(courseCode, "courseCode");
        String year = validateAcademicYear(academicYear);
        validateSemester(semester);
        String sql = "SELECT registrationId, studentNo, courseCode, academicYear, semester "
                   + "FROM StudentRegistration WHERE courseCode = ? AND academicYear = ? "
                   + "AND semester = ? ORDER BY studentNo";
        try (Connection connection = DBConnection.getConnection()) {
            requireCourseAccess(connection, courseCode, year, semester);
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setBytes(1, course);
                statement.setString(2, year);
                statement.setInt(3, semester);
                try (ResultSet rows = statement.executeQuery()) {
                    List<StudentRegistration> registrations = new ArrayList<>();
                    while (rows.next()) {
                        StudentRegistration registration = mapRegistration(rows);
                        if (!isStudentAccount()
                                || authenticatedUser.getStudentNo().equals(registration.getStudentNo())) {
                            registrations.add(registration);
                        }
                    }
                    return registrations;
                }
            }
        } catch (SQLException e) {
            throw databaseFailure("Could not retrieve course registrations.", e);
        }
    }

    public List<StudentRegistration> getRegistrationsByAcademicPeriod(
            String academicYear, int semester) {
        String year = validateAcademicYear(academicYear);
        validateSemester(semester);
        requireAuthenticatedUser();
        String sql = "SELECT registrationId, studentNo, courseCode, academicYear, semester "
                   + "FROM StudentRegistration WHERE academicYear = ? AND semester = ? "
                   + "ORDER BY courseCode, studentNo";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, year);
            statement.setInt(2, semester);
            try (ResultSet rows = statement.executeQuery()) {
                List<StudentRegistration> registrations = new ArrayList<>();
                while (rows.next()) {
                    StudentRegistration registration = mapRegistration(rows);
                    if (canViewStudentRegistration(connection, registration.getStudentNo(), registration)) {
                        registrations.add(registration);
                    }
                }
                return registrations;
            }
        } catch (SQLException e) {
            throw databaseFailure("Could not retrieve registrations for academic period.", e);
        }
    }

    public List<Student> getStudentsByCourse(String courseCode,
                                             String academicYear, int semester) {
        List<Student> students = new ArrayList<>();
        String sql = "SELECT s.studentNo, s.registrationNo, s.name, s.dateOfBirth, s.gender, s.nationality "
                   + "FROM Student s JOIN StudentRegistration sr ON sr.studentNo = s.studentNo "
                   + "WHERE sr.courseCode = ? AND sr.academicYear = ? AND sr.semester = ? "
                   + "ORDER BY s.registrationNo";
        byte[] course = uuidBytes(courseCode, "courseCode");
        String year = validateAcademicYear(academicYear);
        validateSemester(semester);
        try (Connection connection = DBConnection.getConnection()) {
            requireCourseAccess(connection, courseCode, year, semester);
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setBytes(1, course);
                statement.setString(2, year);
                statement.setInt(3, semester);
                try (ResultSet rows = statement.executeQuery()) {
                    while (rows.next()) {
                        Student student = mapStudent(rows);
                        if (!isStudentAccount()
                                || authenticatedUser.getStudentNo().equals(student.getStudentNo())) {
                            students.add(student);
                        }
                    }
                }
            }
            return students;
        } catch (SQLException e) {
            throw databaseFailure("Could not retrieve students registered for course unit.", e);
        }
    }

    public boolean recordResult(String registrationId, BigDecimal courseWork, BigDecimal exam) {
        byte[] registration = uuidBytes(registrationId, "registrationId");
        validateMark(courseWork, "courseWork");
        validateMark(exam, "exam");
        String sql = "INSERT INTO Results (resultId, registrationId, courseWork, exam) "
                   + "VALUES (?, ?, ?, ?)";
        try (Connection connection = DBConnection.getConnection()) {
            requireCanEditResults(connection, registrationId);
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setBytes(1, UUIDUtils.toBytes(UUIDUtils.generateUUID()));
                statement.setBytes(2, registration);
                statement.setBigDecimal(3, courseWork);
                statement.setBigDecimal(4, exam);
                return statement.executeUpdate() == 1;
            } catch (SQLException e) {
                if (isDuplicateKey(e)) {
                    return false;
                }
                throw e;
            }
        } catch (SQLException e) {
            throw databaseFailure("Could not record result.", e);
        }
    }

    public boolean recordCourseworkMark(String registrationId, BigDecimal courseWork) {
        return saveSingleMark(registrationId, courseWork, true);
    }

    public boolean recordExamMark(String registrationId, BigDecimal exam) {
        return saveSingleMark(registrationId, exam, false);
    }

    public boolean updateResult(String registrationId, BigDecimal courseWork, BigDecimal exam) {
        byte[] registration = uuidBytes(registrationId, "registrationId");
        validateMark(courseWork, "courseWork");
        validateMark(exam, "exam");
        String sql = "UPDATE Results SET courseWork = ?, exam = ? WHERE registrationId = ?";
        try (Connection connection = DBConnection.getConnection()) {
            requireCanEditResults(connection, registrationId);
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setBigDecimal(1, courseWork);
                statement.setBigDecimal(2, exam);
                statement.setBytes(3, registration);
                if (statement.executeUpdate() > 0) {
                    return true;
                }
            }
            try (PreparedStatement statement = connection.prepareStatement(
                    "SELECT 1 FROM Results WHERE registrationId = ?")) {
                statement.setBytes(1, registration);
                try (ResultSet rows = statement.executeQuery()) {
                    return rows.next();
                }
            }
        } catch (SQLException e) {
            throw databaseFailure("Could not update result.", e);
        }
    }

    public Optional<Results> getResultByRegistration(String registrationId) {
        byte[] registration = uuidBytes(registrationId, "registrationId");
        String sql = "SELECT resultId, registrationId, courseWork, exam "
                   + "FROM Results WHERE registrationId = ?";
        try (Connection connection = DBConnection.getConnection()) {
            if (!canAccessRegistration(connection, registrationId)) {
                if (registrationExists(connection, registration)) {
                    throw new SecurityException("You are not authorized to access this result.");
                }
                return Optional.empty();
            }
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setBytes(1, registration);
                try (ResultSet rows = statement.executeQuery()) {
                    return rows.next() ? Optional.of(mapResult(rows)) : Optional.empty();
                }
            }
        } catch (SQLException e) {
            throw databaseFailure("Could not retrieve result.", e);
        }
    }

    public List<Results> getResultsByStudent(String studentId) {
        byte[] student = uuidBytes(studentId, "studentId");
        if (isStudentAccount() && !authenticatedUser.getStudentNo().equals(studentId)) {
            throw new SecurityException("Students can only access their own results.");
        }
        String sql = "SELECT r.resultId, r.registrationId, r.courseWork, r.exam "
                   + "FROM Results r JOIN StudentRegistration sr ON sr.registrationId = r.registrationId "
                   + "WHERE sr.studentNo = ? ORDER BY sr.academicYear DESC, sr.semester, sr.courseCode";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            requireAuthenticatedUser();
            statement.setBytes(1, student);
            try (ResultSet rows = statement.executeQuery()) {
                List<Results> results = new ArrayList<>();
                while (rows.next()) {
                    Results result = mapResult(rows);
                    if (canAccessRegistration(connection, result.getRegistrationId())) {
                        results.add(result);
                    }
                }
                return results;
            }
        } catch (SQLException e) {
            throw databaseFailure("Could not retrieve student results.", e);
        }
    }

    public List<Results> getResultsByCourseUnit(String courseCode) {
        byte[] course = uuidBytes(courseCode, "courseCode");
        String sql = "SELECT r.resultId, r.registrationId, r.courseWork, r.exam "
                   + "FROM Results r JOIN StudentRegistration sr ON sr.registrationId = r.registrationId "
                   + "WHERE sr.courseCode = ? ORDER BY sr.academicYear DESC, sr.semester, sr.studentNo";
        try (Connection connection = DBConnection.getConnection()) {
            requireAuthenticatedUser();
            requireCourseReadAccess(connection, courseCode);
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setBytes(1, course);
                try (ResultSet rows = statement.executeQuery()) {
                    List<Results> results = new ArrayList<>();
                    while (rows.next()) {
                        Results result = mapResult(rows);
                        if (canAccessRegistration(connection, result.getRegistrationId())) {
                            results.add(result);
                        }
                    }
                    return results;
                }
            }
        } catch (SQLException e) {
            throw databaseFailure("Could not retrieve course results.", e);
        }
    }

    public List<Results> getResultsByAcademicPeriod(String academicYear, int semester) {
        String year = validateAcademicYear(academicYear);
        validateSemester(semester);
        String sql = "SELECT r.resultId, r.registrationId, r.courseWork, r.exam "
                   + "FROM Results r JOIN StudentRegistration sr ON sr.registrationId = r.registrationId "
                   + "WHERE sr.academicYear = ? AND sr.semester = ? "
                   + "ORDER BY sr.courseCode, sr.studentNo";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            requireAuthenticatedUser();
            statement.setString(1, year);
            statement.setInt(2, semester);
            try (ResultSet rows = statement.executeQuery()) {
                List<Results> results = new ArrayList<>();
                while (rows.next()) {
                    Results result = mapResult(rows);
                    if (canAccessRegistration(connection, result.getRegistrationId())) {
                        results.add(result);
                    }
                }
                return results;
            }
        } catch (SQLException e) {
            throw databaseFailure("Could not retrieve results for academic period.", e);
        }
    }

    public BigDecimal calculateTotal(BigDecimal courseWork, BigDecimal exam) {
        validateMark(courseWork, "courseWork");
        validateMark(exam, "exam");
        return courseWork.multiply(COURSEWORK_WEIGHT)
                .add(exam.multiply(EXAM_WEIGHT))
                .setScale(2, RoundingMode.HALF_UP);
    }

    public String calculateGrade(BigDecimal total) {
        if (total == null || total.compareTo(BigDecimal.ZERO) < 0
                || total.compareTo(MAX_MARK) > 0) {
            throw new IllegalArgumentException("Total must be between 0 and 100.");
        }
        if (total.compareTo(GRADE_A) >= 0) {
            return "A";
        }
        if (total.compareTo(GRADE_B) >= 0) {
            return "B";
        }
        if (total.compareTo(GRADE_C) >= 0) {
            return "C";
        }
        if (total.compareTo(GRADE_D) >= 0) {
            return "D";
        }
        return "F";
    }

    private boolean saveSingleMark(String registrationId, BigDecimal mark, boolean coursework) {
        byte[] registration = uuidBytes(registrationId, "registrationId");
        validateMark(mark, coursework ? "courseWork" : "exam");
        String column = coursework ? "courseWork" : "exam";
        String sql = "INSERT INTO Results (resultId, registrationId, " + column + ") "
                   + "VALUES (?, ?, ?) ON DUPLICATE KEY UPDATE " + column + " = ?";
        try (Connection connection = DBConnection.getConnection()) {
            requireCanEditResults(connection, registrationId);
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setBytes(1, UUIDUtils.toBytes(UUIDUtils.generateUUID()));
                statement.setBytes(2, registration);
                statement.setBigDecimal(3, mark);
                statement.setBigDecimal(4, mark);
                statement.executeUpdate();
                return true;
            }
        } catch (SQLException e) {
            throw databaseFailure("Could not save " + (coursework ? "coursework" : "examination")
                    + " mark.", e);
        }
    }

    private void requireCanEditResults(Connection connection, String registrationId)
            throws SQLException {
        UserAccount user = requireAuthenticatedUser();
        if (!"STAFF".equals(user.getRole()) || user.getStaffId() == null) {
            throw new SecurityException("Only an assigned lecturer can record or update results.");
        }
        byte[] staffId = uuidBytes(user.getStaffId(), "authenticated staffId");
        byte[] registration = uuidBytes(registrationId, "registrationId");
        String sql = "SELECT 1 FROM TeachingAssignment ta "
                   + "JOIN StudentRegistration sr ON sr.courseCode = ta.courseCode "
                   + "AND sr.academicYear = ta.academicYear AND sr.semester = ta.semester "
                   + "WHERE ta.staffId = ? AND sr.registrationId = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setBytes(1, staffId);
            statement.setBytes(2, registration);
            try (ResultSet rows = statement.executeQuery()) {
                if (!rows.next()) {
                    if (!registrationExists(connection, registration)) {
                        throw new IllegalArgumentException("Student registration does not exist.");
                    }
                    throw new SecurityException("You are not assigned to this course unit and academic period.");
                }
            }
        }
    }

    private boolean canAccessRegistration(Connection connection, String registrationId)
            throws SQLException {
        UserAccount user = requireAuthenticatedUser();
        byte[] registration = uuidBytes(registrationId, "registrationId");
        String sql = "SELECT sr.studentNo, sr.courseCode, sr.academicYear, sr.semester, cu.homeDept "
                   + "FROM StudentRegistration sr JOIN CourseUnit cu ON cu.code = sr.courseCode "
                   + "WHERE sr.registrationId = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setBytes(1, registration);
            try (ResultSet rows = statement.executeQuery()) {
                if (!rows.next()) {
                    return false;
                }
                String role = user.getRole();
                if ("ADMIN".equals(role)) {
                    return true;
                }
                if ("STUDENT".equals(role)) {
                    return user.getStudentNo() != null
                            && user.getStudentNo().equals(UUIDUtils.fromBytes(rows.getBytes("studentNo")));
                }
                if ("STAFF".equals(role)) {
                    return isAssignedLecturer(connection, user.getStaffId(),
                            rows.getBytes("courseCode"), rows.getString("academicYear"),
                            rows.getInt("semester"));
                }
                if ("HOD".equals(role)) {
                    return isDepartmentHead(connection, user.getStaffId(), rows.getBytes("homeDept"));
                }
                throw new SecurityException("This account role cannot access results.");
            }
        }
    }

    private boolean canViewStudentRegistration(Connection connection, String studentId,
                                                 StudentRegistration registration)
            throws SQLException {
        UserAccount user = requireAuthenticatedUser();
        String role = user.getRole();
        if ("ADMIN".equals(role)) {
            return true;
        }
        if ("STUDENT".equals(role)) {
            if (!studentId.equals(user.getStudentNo())) {
                throw new SecurityException("Students can only access their own registrations.");
            }
            return true;
        }
        byte[] course = uuidBytes(registration.getCourseCode(), "courseCode");
        if ("STAFF".equals(role)) {
            return isAssignedLecturer(connection, user.getStaffId(), course,
                    registration.getAcademicYear(), registration.getSemester());
        }
        if ("HOD".equals(role)) {
            return isDepartmentHeadForCourse(connection, user.getStaffId(), course);
        }
        throw new SecurityException("This account role cannot access registrations.");
    }

    private void requireCourseAccess(Connection connection, String courseCode,
                                     String academicYear, int semester) throws SQLException {
        UserAccount user = requireAuthenticatedUser();
        if ("ADMIN".equals(user.getRole()) || "STUDENT".equals(user.getRole())) {
            return;
        }
        if ("STAFF".equals(user.getRole())
                && isAssignedLecturer(connection, user.getStaffId(),
                uuidBytes(courseCode, "courseCode"), academicYear, semester)) {
            return;
        }
        if ("HOD".equals(user.getRole())
                && isDepartmentHeadForCourse(connection, user.getStaffId(),
                uuidBytes(courseCode, "courseCode"))) {
            return;
        }
        throw new SecurityException("You are not authorized to view registrations for this course unit.");
    }

    private void requireCourseReadAccess(Connection connection, String courseCode) throws SQLException {
        UserAccount user = requireAuthenticatedUser();
        if ("ADMIN".equals(user.getRole()) || "STUDENT".equals(user.getRole())) {
            return;
        }
        byte[] course = uuidBytes(courseCode, "courseCode");
        if ("STAFF".equals(user.getRole())) {
            if (user.getStaffId() != null) {
                String sql = "SELECT 1 FROM TeachingAssignment WHERE staffId = ? AND courseCode = ?";
                try (PreparedStatement statement = connection.prepareStatement(sql)) {
                    statement.setBytes(1, uuidBytes(user.getStaffId(), "authenticated staffId"));
                    statement.setBytes(2, course);
                    try (ResultSet rows = statement.executeQuery()) {
                        if (rows.next()) {
                            return;
                        }
                    }
                }
            }
        } else if ("HOD".equals(user.getRole())
                && isDepartmentHeadForCourse(connection, user.getStaffId(), course)) {
            return;
        }
        throw new SecurityException("You are not authorized to view results for this course unit.");
    }

    private boolean isAssignedLecturer(Connection connection, String staffId, byte[] courseCode,
                                       String academicYear, int semester) throws SQLException {
        if (staffId == null) {
            return false;
        }
        String sql = "SELECT 1 FROM TeachingAssignment WHERE staffId = ? AND courseCode = ? "
                   + "AND academicYear = ? AND semester = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setBytes(1, uuidBytes(staffId, "authenticated staffId"));
            statement.setBytes(2, courseCode);
            statement.setString(3, academicYear);
            statement.setInt(4, semester);
            try (ResultSet rows = statement.executeQuery()) {
                return rows.next();
            }
        }
    }

    private boolean isDepartmentHead(Connection connection, String staffId, byte[] departmentId)
            throws SQLException {
        if (staffId == null) {
            return false;
        }
        String sql = "SELECT 1 FROM Department WHERE hod = ? AND DeptId = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setBytes(1, uuidBytes(staffId, "authenticated staffId"));
            statement.setBytes(2, departmentId);
            try (ResultSet rows = statement.executeQuery()) {
                return rows.next();
            }
        }
    }

    private boolean isDepartmentHeadForCourse(Connection connection, String staffId, byte[] courseCode)
            throws SQLException {
        if (staffId == null) {
            return false;
        }
        String sql = "SELECT 1 FROM CourseUnit cu JOIN Department d ON d.DeptId = cu.homeDept "
                   + "WHERE cu.code = ? AND d.hod = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setBytes(1, courseCode);
            statement.setBytes(2, uuidBytes(staffId, "authenticated staffId"));
            try (ResultSet rows = statement.executeQuery()) {
                return rows.next();
            }
        }
    }

    private boolean registrationExists(Connection connection, byte[] registration) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT 1 FROM StudentRegistration WHERE registrationId = ?")) {
            statement.setBytes(1, registration);
            try (ResultSet rows = statement.executeQuery()) {
                return rows.next();
            }
        }
    }

    private boolean exists(Connection connection, String sql, byte[] id) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setBytes(1, id);
            try (ResultSet rows = statement.executeQuery()) {
                return rows.next();
            }
        }
    }

    private UserAccount requireAuthenticatedUser() {
        if (authenticatedUser == null || !authenticatedUser.isActive()) {
            throw new SecurityException("An active authenticated account is required.");
        }
        String role = authenticatedUser.getRole();
        if (!"ADMIN".equals(role) && !"HOD".equals(role)
                && !"STAFF".equals(role) && !"STUDENT".equals(role)) {
            throw new SecurityException("The authenticated account has an unsupported role.");
        }
        return authenticatedUser;
    }

    private void requireRegistrationViewer(String studentId) {
        UserAccount user = requireAuthenticatedUser();
        if ("STUDENT".equals(user.getRole())) {
            if (user.getStudentNo() == null || !user.getStudentNo().equals(studentId)) {
                throw new SecurityException("Students can only access their own registrations.");
            }
            return;
        }
        if (!"ADMIN".equals(user.getRole()) && !"STAFF".equals(user.getRole())
                && !"HOD".equals(user.getRole())) {
            throw new SecurityException("This account role cannot access registrations.");
        }
    }

    private void requireRole(String role) {
        if (!role.equals(requireAuthenticatedUser().getRole())) {
            throw new SecurityException("This operation requires the " + role + " role.");
        }
    }

    private boolean isStudentAccount() {
        return "STUDENT".equals(requireAuthenticatedUser().getRole());
    }

    private Student mapStudent(ResultSet rows) throws SQLException {
        java.sql.Date dateOfBirth = rows.getDate("dateOfBirth");
        return new Student(UUIDUtils.fromBytes(rows.getBytes("studentNo")),
                rows.getString("registrationNo"), rows.getString("name"),
                dateOfBirth == null ? null : dateOfBirth.toLocalDate(),
                rows.getString("gender"), rows.getString("nationality"));
    }

    private CourseUnit mapCourseUnit(ResultSet rows) throws SQLException {
        return new CourseUnit(UUIDUtils.fromBytes(rows.getBytes("code")),
                rows.getString("unitCode"), rows.getString("name"),
                rows.getInt("creditUnits"), UUIDUtils.fromBytes(rows.getBytes("homeDept")));
    }

    private StudentRegistration mapRegistration(ResultSet rows) throws SQLException {
        return new StudentRegistration(UUIDUtils.fromBytes(rows.getBytes("registrationId")),
                UUIDUtils.fromBytes(rows.getBytes("studentNo")),
                UUIDUtils.fromBytes(rows.getBytes("courseCode")),
                rows.getString("academicYear"), rows.getInt("semester"));
    }

    private Results mapResult(ResultSet rows) throws SQLException {
        return new Results(UUIDUtils.fromBytes(rows.getBytes("resultId")),
                UUIDUtils.fromBytes(rows.getBytes("registrationId")),
                rows.getBigDecimal("courseWork"), rows.getBigDecimal("exam"));
    }

    private String validateAcademicYear(String academicYear) {
        String year = requiredText(academicYear, "academicYear");
        if (!year.matches("\\d{4}/\\d{4}")) {
            throw new IllegalArgumentException("Academic year must use the format YYYY/YYYY.");
        }
        int firstYear = Integer.parseInt(year.substring(0, 4));
        int secondYear = Integer.parseInt(year.substring(5, 9));
        if (secondYear != firstYear + 1) {
            throw new IllegalArgumentException("Academic year must contain consecutive years.");
        }
        return year;
    }

    private void validateSemester(int semester) {
        if (semester != 1 && semester != 2) {
            throw new IllegalArgumentException("Semester must be 1 or 2.");
        }
    }

    private void validateMark(BigDecimal mark, String fieldName) {
        if (mark == null || mark.compareTo(BigDecimal.ZERO) < 0 || mark.compareTo(MAX_MARK) > 0) {
            throw new IllegalArgumentException(fieldName + " must be between 0 and 100.");
        }
    }

    private String requiredText(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " is required.");
        }
        return value.trim();
    }

    private byte[] uuidBytes(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " is required.");
        }
        return UUIDUtils.toBytes(value.trim());
    }

    private boolean isDuplicateKey(SQLException exception) {
        for (SQLException current = exception; current != null; current = current.getNextException()) {
            if (current.getErrorCode() == 1062) {
                return true;
            }
        }
        return false;
    }

    private IllegalStateException databaseFailure(String message, SQLException cause) {
        return new IllegalStateException(message, cause);
    }
}