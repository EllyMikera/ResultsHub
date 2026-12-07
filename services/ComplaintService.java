package services;

import config.DBConnection;
import entity.Complaint;
import utils.UUIDUtils;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public class ComplaintService {

    // TO CONFIRM WITH DB TEAM: table/column names (schema.sql is placeholder).
    private static final String T_COMPLAINT = "Complaint";
    private static final String T_REGISTRATION = "StudentRegistration";
    private static final String T_TEACHING_ASSIGNMENT = "TeachingAssignment";

    private static final Set<String> ALLOWED_STATUSES = new HashSet<String>(Arrays.asList(
        Complaint.STATUS_PENDING,
        Complaint.STATUS_IN_REVIEW,
        Complaint.STATUS_RESOLVED
    ));

    public boolean submitComplaint(
        String registrationId,
        String description
    ) {
        requireUuid(registrationId, "Registration ID");
        requireText(description, "Complaint description");

        final String registrationSql = "SELECT 1 FROM " + T_REGISTRATION + " WHERE registrationId = ?";
        final String insertSql = "INSERT INTO " + T_COMPLAINT
            + " (complaintId, registrationId, complaintDescription, response, status, dateSubmitted)"
            + " VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection connection = DBConnection.getConnection()) {
            if (!existsByUuid(connection, registrationSql, registrationId)) {
                throw new IllegalArgumentException("Registration not found: " + registrationId);
            }

            String complaintId = UUIDUtils.generateUUID();
            try (PreparedStatement statement = connection.prepareStatement(insertSql)) {
                statement.setBytes(1, UUIDUtils.toBytes(complaintId));
                statement.setBytes(2, UUIDUtils.toBytes(registrationId));
                statement.setString(3, description.trim());
                statement.setNull(4, Types.VARCHAR);
                statement.setString(5, Complaint.STATUS_PENDING);
                statement.setTimestamp(6, Timestamp.valueOf(LocalDateTime.now()));
                return statement.executeUpdate() == 1;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to submit complaint", e);
        }
    }

    public List<Complaint> getComplaintsByStudent(
        String studentId
    ) {
        requireUuid(studentId, "Student ID");

        // Join through registration so a student can only see their own complaints.
        final String sql = "SELECT c.complaintId, c.registrationId, c.complaintDescription, c.response, c.status, c.dateSubmitted"
            + " FROM " + T_COMPLAINT + " c"
            + " JOIN " + T_REGISTRATION + " r ON c.registrationId = r.registrationId"
            + " WHERE r.studentNo = ?"
            + " ORDER BY c.dateSubmitted DESC";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setBytes(1, UUIDUtils.toBytes(studentId));
            try (ResultSet resultSet = statement.executeQuery()) {
                List<Complaint> result = new ArrayList<Complaint>();
                while (resultSet.next()) {
                    result.add(mapComplaint(resultSet));
                }
                return result;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to load student complaints", e);
        }
    }

    public List<Complaint> getComplaintsByLecturer(
        String staffId
    ) {
        requireUuid(staffId, "Staff ID");

        // Only complaints for course units the lecturer is assigned to (same course + academic period).
        final String sql = "SELECT DISTINCT c.complaintId, c.registrationId, c.complaintDescription, c.response, c.status, c.dateSubmitted"
            + " FROM " + T_COMPLAINT + " c"
            + " JOIN " + T_REGISTRATION + " r ON c.registrationId = r.registrationId"
            + " JOIN " + T_TEACHING_ASSIGNMENT + " ta ON ta.courseCode = r.courseCode"
            + "   AND ta.academicYear = r.academicYear AND ta.semester = r.semester"
            + " WHERE ta.staffId = ?"
            + " ORDER BY c.dateSubmitted DESC";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setBytes(1, UUIDUtils.toBytes(staffId));
            try (ResultSet resultSet = statement.executeQuery()) {
                List<Complaint> result = new ArrayList<Complaint>();
                while (resultSet.next()) {
                    result.add(mapComplaint(resultSet));
                }
                return result;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to load lecturer complaints", e);
        }
    }

    public List<Complaint> getPendingComplaints() {
        final String sql = "SELECT complaintId, registrationId, complaintDescription, response, status, dateSubmitted"
            + " FROM " + T_COMPLAINT + " WHERE status = ? ORDER BY dateSubmitted ASC";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, Complaint.STATUS_PENDING);
            try (ResultSet resultSet = statement.executeQuery()) {
                List<Complaint> result = new ArrayList<Complaint>();
                while (resultSet.next()) {
                    result.add(mapComplaint(resultSet));
                }
                return result;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to load pending complaints", e);
        }
    }

    public Optional<Complaint> getComplaintById(
        String complaintId
    ) {
        requireUuid(complaintId, "Complaint ID");
        final String sql = "SELECT complaintId, registrationId, complaintDescription, response, status, dateSubmitted"
            + " FROM " + T_COMPLAINT + " WHERE complaintId = ?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setBytes(1, UUIDUtils.toBytes(complaintId));
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapComplaint(resultSet));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to load complaint", e);
        }
    }

    public boolean respondToComplaint(
        String complaintId,
        String staffId,
        String response
    ) {
        requireUuid(complaintId, "Complaint ID");
        requireUuid(staffId, "Staff ID");
        requireText(response, "Response");

        // Verify the lecturer is assigned to the complaint's course unit for the same academic period.
        final String authSql = "SELECT 1 FROM " + T_COMPLAINT + " c"
            + " JOIN " + T_REGISTRATION + " r ON c.registrationId = r.registrationId"
            + " JOIN " + T_TEACHING_ASSIGNMENT + " ta ON ta.courseCode = r.courseCode"
            + "   AND ta.academicYear = r.academicYear AND ta.semester = r.semester"
            + " WHERE c.complaintId = ? AND ta.staffId = ?";
        final String existsSql = "SELECT 1 FROM " + T_COMPLAINT + " WHERE complaintId = ?";
        final String updateSql = "UPDATE " + T_COMPLAINT + " SET response = ?, status = ? WHERE complaintId = ?";

        try (Connection connection = DBConnection.getConnection()) {
            if (!existsByUuid(connection, existsSql, complaintId)) {
                throw new IllegalArgumentException("Complaint not found: " + complaintId);
            }
            if (!isAuthorizedForComplaint(connection, authSql, complaintId, staffId)) {
                throw new SecurityException("Lecturer is not authorized to respond to this complaint.");
            }

            try (PreparedStatement statement = connection.prepareStatement(updateSql)) {
                statement.setString(1, response.trim());
                statement.setString(2, Complaint.STATUS_RESOLVED);
                statement.setBytes(3, UUIDUtils.toBytes(complaintId));
                return statement.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to respond to complaint", e);
        }
    }

    public boolean updateComplaintStatus(
        String complaintId,
        String status
    ) {
        requireUuid(complaintId, "Complaint ID");
        requireText(status, "Status");
        String normalizedStatus = status.trim().toUpperCase();
        if (!ALLOWED_STATUSES.contains(normalizedStatus)) {
            throw new IllegalArgumentException("Invalid complaint status: " + status);
        }

        final String sql = "UPDATE " + T_COMPLAINT + " SET status = ? WHERE complaintId = ?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, normalizedStatus);
            statement.setBytes(2, UUIDUtils.toBytes(complaintId));
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to update complaint status", e);
        }
    }

    public List<Complaint> getComplaintsByStudentForOwner(
        String studentId,
        String authenticatedStudentId
    ) {
        requireUuid(studentId, "Student ID");
        requireUuid(authenticatedStudentId, "Authenticated student ID");
        if (!studentId.trim().equalsIgnoreCase(authenticatedStudentId.trim())) {
            throw new SecurityException("A student may only access their own complaints.");
        }
        return getComplaintsByStudent(studentId);
    }

    private boolean isAuthorizedForComplaint(Connection connection, String sql, String complaintId, String staffId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setBytes(1, UUIDUtils.toBytes(complaintId));
            statement.setBytes(2, UUIDUtils.toBytes(staffId));
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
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

    private Complaint mapComplaint(ResultSet resultSet) throws SQLException {
        Timestamp submitted = resultSet.getTimestamp("dateSubmitted");
        return new Complaint(
            UUIDUtils.fromBytes(resultSet.getBytes("complaintId")),
            UUIDUtils.fromBytes(resultSet.getBytes("registrationId")),
            resultSet.getString("complaintDescription"),
            resultSet.getString("response"),
            resultSet.getString("status"),
            submitted == null ? null : submitted.toLocalDateTime()
        );
    }

    private void requireUuid(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " is required.");
        }
        UUIDUtils.toBytes(value.trim());
    }

    private void requireText(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " is required.");
        }
    }

    public List<Complaint> getComplaintHistory(String registrationId) {
        requireUuid(registrationId, "Registration ID");
        final String sql = "SELECT complaintId, registrationId, complaintDescription, response, status, dateSubmitted"
            + " FROM " + T_COMPLAINT + " WHERE registrationId = ? ORDER BY dateSubmitted DESC";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setBytes(1, UUIDUtils.toBytes(registrationId));
            try (ResultSet resultSet = statement.executeQuery()) {
                List<Complaint> result = new ArrayList<Complaint>();
                while (resultSet.next()) {
                    result.add(mapComplaint(resultSet));
                }
                return result;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to load complaint history", e);
        }
    }

    public Optional<Complaint> getComplaintByIdForStudent(String complaintId, String studentId) {
        requireUuid(complaintId, "Complaint ID");
        requireUuid(studentId, "Student ID");
        final String sql = "SELECT c.complaintId, c.registrationId, c.complaintDescription, c.response, c.status, c.dateSubmitted"
            + " FROM " + T_COMPLAINT + " c"
            + " JOIN " + T_REGISTRATION + " r ON c.registrationId = r.registrationId"
            + " WHERE c.complaintId = ? AND r.studentNo = ?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setBytes(1, UUIDUtils.toBytes(complaintId));
            statement.setBytes(2, UUIDUtils.toBytes(studentId));
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapComplaint(resultSet));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to load complaint for student", e);
        }
    }
}
