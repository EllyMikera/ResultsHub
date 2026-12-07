package services;

import config.DBConnection;
import entity.TeachingAssignment;
import utils.UUIDUtils;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class TeachingAssignmentService {

    // TO CONFIRM WITH DB TEAM: table/column names (schema.sql is placeholder).
    private static final String T_TEACHING_ASSIGNMENT = "TeachingAssignment";
    private static final String T_STAFF = "Staff";
    private static final String T_COURSE_UNIT = "CourseUnit";

    public boolean assignLecturer(
        String staffId,
        String courseCode,
        String academicYear,
        int semester
    ) {
        validateStaffId(staffId);
        validateCourseCode(courseCode);
        validateAcademicYear(academicYear);
        validateSemester(semester);

        final String staffSql = "SELECT 1 FROM " + T_STAFF + " WHERE staffId = ?";
        final String courseSql = "SELECT 1 FROM " + T_COURSE_UNIT + " WHERE code = ?";
        final String duplicateSql = "SELECT 1 FROM " + T_TEACHING_ASSIGNMENT
            + " WHERE staffId = ? AND courseCode = ? AND academicYear = ? AND semester = ?";
        final String insertSql = "INSERT INTO " + T_TEACHING_ASSIGNMENT
            + " (assignmentId, staffId, courseCode, academicYear, semester) VALUES (?, ?, ?, ?, ?)";

        try (Connection connection = DBConnection.getConnection()) {
            if (!existsByUuid(connection, staffSql, staffId)) {
                throw new IllegalArgumentException("Staff member not found: " + staffId);
            }
            if (!existsByUuid(connection, courseSql, courseCode)) {
                throw new IllegalArgumentException("Course unit not found: " + courseCode);
            }
            if (assignmentExists(connection, duplicateSql, staffId, courseCode, academicYear, semester, null)) {
                throw new IllegalArgumentException("Duplicate assignment: lecturer is already assigned to this course for the selected academic period.");
            }

            String assignmentId = UUIDUtils.generateUUID();
            try (PreparedStatement statement = connection.prepareStatement(insertSql)) {
                statement.setBytes(1, UUIDUtils.toBytes(assignmentId));
                statement.setBytes(2, UUIDUtils.toBytes(staffId));
                statement.setBytes(3, UUIDUtils.toBytes(courseCode));
                statement.setString(4, academicYear.trim());
                statement.setInt(5, semester);
                return statement.executeUpdate() == 1;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to assign lecturer", e);
        }
    }

    public boolean updateAssignment(
        String assignmentId,
        String staffId,
        String courseCode,
        String academicYear,
        int semester
    ) {
        validateAssignmentId(assignmentId);
        validateStaffId(staffId);
        validateCourseCode(courseCode);
        validateAcademicYear(academicYear);
        validateSemester(semester);

        final String staffSql = "SELECT 1 FROM " + T_STAFF + " WHERE staffId = ?";
        final String courseSql = "SELECT 1 FROM " + T_COURSE_UNIT + " WHERE code = ?";
        final String duplicateSql = "SELECT 1 FROM " + T_TEACHING_ASSIGNMENT
            + " WHERE staffId = ? AND courseCode = ? AND academicYear = ? AND semester = ? AND assignmentId <> ?";
        final String updateSql = "UPDATE " + T_TEACHING_ASSIGNMENT
            + " SET staffId = ?, courseCode = ?, academicYear = ?, semester = ? WHERE assignmentId = ?";

        try (Connection connection = DBConnection.getConnection()) {
            if (!existsByUuid(connection, staffSql, staffId)) {
                throw new IllegalArgumentException("Staff member not found: " + staffId);
            }
            if (!existsByUuid(connection, courseSql, courseCode)) {
                throw new IllegalArgumentException("Course unit not found: " + courseCode);
            }
            if (assignmentExists(connection, duplicateSql, staffId, courseCode, academicYear, semester, assignmentId)) {
                throw new IllegalArgumentException("Duplicate assignment: lecturer is already assigned to this course for the selected academic period.");
            }

            try (PreparedStatement statement = connection.prepareStatement(updateSql)) {
                statement.setBytes(1, UUIDUtils.toBytes(staffId));
                statement.setBytes(2, UUIDUtils.toBytes(courseCode));
                statement.setString(3, academicYear.trim());
                statement.setInt(4, semester);
                statement.setBytes(5, UUIDUtils.toBytes(assignmentId));
                return statement.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to update teaching assignment", e);
        }
    }

    public boolean deleteAssignment(String assignmentId) {
        validateAssignmentId(assignmentId);

        final String sql = "DELETE FROM " + T_TEACHING_ASSIGNMENT + " WHERE assignmentId = ?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setBytes(1, UUIDUtils.toBytes(assignmentId));
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to delete teaching assignment", e);
        }
    }

    public List<TeachingAssignment> getAllAssignments() {
        final String sql = "SELECT assignmentId, staffId, courseCode, academicYear, semester FROM "
            + T_TEACHING_ASSIGNMENT + " ORDER BY academicYear, semester, courseCode";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            List<TeachingAssignment> result = new ArrayList<TeachingAssignment>();
            while (resultSet.next()) {
                result.add(mapAssignment(resultSet));
            }
            return result;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to load teaching assignments", e);
        }
    }

    public List<TeachingAssignment> getAssignmentsByLecturer(
        String staffId
    ) {
        validateStaffId(staffId);
        final String sql = "SELECT assignmentId, staffId, courseCode, academicYear, semester FROM "
            + T_TEACHING_ASSIGNMENT + " WHERE staffId = ? ORDER BY academicYear, semester, courseCode";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setBytes(1, UUIDUtils.toBytes(staffId));
            try (ResultSet resultSet = statement.executeQuery()) {
                List<TeachingAssignment> result = new ArrayList<TeachingAssignment>();
                while (resultSet.next()) {
                    result.add(mapAssignment(resultSet));
                }
                return result;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to load lecturer teaching assignments", e);
        }
    }

    public List<TeachingAssignment> getAssignmentsByCourse(
        String courseCode
    ) {
        validateCourseCode(courseCode);
        final String sql = "SELECT assignmentId, staffId, courseCode, academicYear, semester FROM "
            + T_TEACHING_ASSIGNMENT + " WHERE courseCode = ? ORDER BY academicYear, semester, staffId";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setBytes(1, UUIDUtils.toBytes(courseCode));
            try (ResultSet resultSet = statement.executeQuery()) {
                List<TeachingAssignment> result = new ArrayList<TeachingAssignment>();
                while (resultSet.next()) {
                    result.add(mapAssignment(resultSet));
                }
                return result;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to load course teaching assignments", e);
        }
    }

    public List<TeachingAssignment> getAssignmentsByAcademicPeriod(
        String academicYear,
        int semester
    ) {
        validateAcademicYear(academicYear);
        validateSemester(semester);
        final String sql = "SELECT assignmentId, staffId, courseCode, academicYear, semester FROM "
            + T_TEACHING_ASSIGNMENT + " WHERE academicYear = ? AND semester = ? ORDER BY courseCode, staffId";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, academicYear.trim());
            statement.setInt(2, semester);
            try (ResultSet resultSet = statement.executeQuery()) {
                List<TeachingAssignment> result = new ArrayList<TeachingAssignment>();
                while (resultSet.next()) {
                    result.add(mapAssignment(resultSet));
                }
                return result;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to load teaching assignments for academic period", e);
        }
    }

    public boolean isLecturerAssigned(
        String staffId,
        String courseCode,
        String academicYear,
        int semester
    ) {
        validateStaffId(staffId);
        validateCourseCode(courseCode);
        validateAcademicYear(academicYear);
        validateSemester(semester);

        final String sql = "SELECT 1 FROM " + T_TEACHING_ASSIGNMENT
            + " WHERE staffId = ? AND courseCode = ? AND academicYear = ? AND semester = ?";
        try (Connection connection = DBConnection.getConnection()) {
            return assignmentExists(connection, sql, staffId, courseCode, academicYear, semester, null);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to verify lecturer assignment", e);
        }
    }

    public Optional<TeachingAssignment> getAssignmentById(String assignmentId) {
        validateAssignmentId(assignmentId);
        final String sql = "SELECT assignmentId, staffId, courseCode, academicYear, semester FROM "
            + T_TEACHING_ASSIGNMENT + " WHERE assignmentId = ?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setBytes(1, UUIDUtils.toBytes(assignmentId));
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapAssignment(resultSet));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to load teaching assignment", e);
        }
    }

    private boolean existsByUuid(Connection connection, String sql, String uuid) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setBytes(1, UUIDUtils.toBytes(uuid));
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        }
    }

    private boolean assignmentExists(Connection connection, String sql, String staffId, String courseCode,
                                     String academicYear, int semester, String excludeAssignmentId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setBytes(1, UUIDUtils.toBytes(staffId));
            statement.setBytes(2, UUIDUtils.toBytes(courseCode));
            statement.setString(3, academicYear.trim());
            statement.setInt(4, semester);
            if (excludeAssignmentId != null) {
                statement.setBytes(5, UUIDUtils.toBytes(excludeAssignmentId));
            }
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        }
    }

    private TeachingAssignment mapAssignment(ResultSet resultSet) throws SQLException {
        return new TeachingAssignment(
            UUIDUtils.fromBytes(resultSet.getBytes("assignmentId")),
            UUIDUtils.fromBytes(resultSet.getBytes("staffId")),
            UUIDUtils.fromBytes(resultSet.getBytes("courseCode")),
            resultSet.getString("academicYear"),
            resultSet.getInt("semester")
        );
    }

    private void validateAssignmentId(String assignmentId) {
        requireUuid(assignmentId, "Assignment ID");
    }

    private void validateStaffId(String staffId) {
        requireUuid(staffId, "Staff ID");
    }

    private void validateCourseCode(String courseCode) {
        requireUuid(courseCode, "Course code");
    }

    private void validateAcademicYear(String academicYear) {
        if (academicYear == null || academicYear.trim().isEmpty()) {
            throw new IllegalArgumentException("Academic year is required.");
        }
    }

    private void validateSemester(int semester) {
        if (semester <= 0) {
            throw new IllegalArgumentException("Semester must be a positive integer.");
        }
    }

    private void requireUuid(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " is required.");
        }
        // Validate format early for clearer errors.
        UUIDUtils.toBytes(value.trim());
    }
}
