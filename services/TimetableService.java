package services;

import config.DBConnection;
import models.RoomAllocation;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Timetable/room-allocation data access.
 * NOTE: database/schema.sql is empty, so table/column names below are ASSUMED and must be confirmed.
 * Marked with: // TO CONFIRM WITH DB TEAM
 */
public class TimetableService {

    // TO CONFIRM WITH DB TEAM: room_allocations table/column names (schema.sql is empty).
    private static final String T_ROOM_ALLOCATIONS = "room_allocations";

    /**
     * Creates a room-allocation (timetable) row. Validates time range and rejects room clashes.
     */
    public void createTimetable(RoomAllocation allocation) throws SQLException {
        validateAllocation(allocation);
        requirePositiveIdForUpdateNotNeeded(allocation);

        RoomAllocation conflict = checkTimetableClash(
                allocation.getRoomId(),
                allocation.getDate(),
                allocation.getStartTime(),
                allocation.getEndTime(),
                null
        );
        if (conflict != null) {
            throw new IllegalArgumentException(buildClashMessage(conflict));
        }

        // TO CONFIRM WITH DB TEAM: room_allocations columns.
        final String sql = "INSERT INTO " + T_ROOM_ALLOCATIONS
                + " (room_id, course_unit, date, start_time, end_time, assessment_type)"
                + " VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, allocation.getRoomId().trim());
            ps.setString(2, allocation.getCourseUnit().trim());
            ps.setDate(3, Date.valueOf(allocation.getDate()));
            ps.setTime(4, Time.valueOf(allocation.getStartTime()));
            ps.setTime(5, Time.valueOf(allocation.getEndTime()));
            ps.setString(6, allocation.getAssessmentType().name()); // TO CONFIRM WITH DB TEAM (stored as text)
            ps.executeUpdate();
        }
    }

    /**
     * Updates an existing room-allocation row. Validates time range and rejects room clashes,
     * excluding the row being edited.
     */
    public void updateTimetable(RoomAllocation allocation) throws SQLException {
        validateAllocation(allocation);
        if (allocation.getAllocationId() <= 0) {
            throw new IllegalArgumentException("Select an allocation to update.");
        }

        RoomAllocation conflict = checkTimetableClash(
                allocation.getRoomId(),
                allocation.getDate(),
                allocation.getStartTime(),
                allocation.getEndTime(),
                allocation.getAllocationId()
        );
        if (conflict != null) {
            throw new IllegalArgumentException(buildClashMessage(conflict));
        }

        // TO CONFIRM WITH DB TEAM: room_allocations columns.
        final String sql = "UPDATE " + T_ROOM_ALLOCATIONS
                + " SET room_id = ?, course_unit = ?, date = ?, start_time = ?, end_time = ?, assessment_type = ?"
                + " WHERE allocation_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, allocation.getRoomId().trim());
            ps.setString(2, allocation.getCourseUnit().trim());
            ps.setDate(3, Date.valueOf(allocation.getDate()));
            ps.setTime(4, Time.valueOf(allocation.getStartTime()));
            ps.setTime(5, Time.valueOf(allocation.getEndTime()));
            ps.setString(6, allocation.getAssessmentType().name()); // TO CONFIRM WITH DB TEAM
            ps.setInt(7, allocation.getAllocationId());
            int updated = ps.executeUpdate();
            if (updated == 0) {
                throw new SQLException("No room allocation found with ID: " + allocation.getAllocationId());
            }
        }
    }

    /**
     * Checks for a room clash on the same room and date.
     * Conflict rule: existingStart < proposedEnd AND proposedStart < existingEnd.
     * Back-to-back (end == start) is allowed. On update, pass excludeAllocationId to ignore the edited row.
     *
     * @return the conflicting allocation, or null if there is no clash
     */
    public RoomAllocation checkTimetableClash(String roomId, LocalDate date, LocalTime startTime, LocalTime endTime,
                                              Integer excludeAllocationId) throws SQLException {
        if (roomId == null || roomId.trim().isEmpty() || date == null || startTime == null || endTime == null) {
            throw new IllegalArgumentException("Room, date, start time, and end time are required for clash checking.");
        }

        // TO CONFIRM WITH DB TEAM: room_allocations columns.
        StringBuilder sql = new StringBuilder(
                "SELECT allocation_id, room_id, course_unit, date, start_time, end_time, assessment_type"
                        + " FROM " + T_ROOM_ALLOCATIONS
                        + " WHERE room_id = ? AND date = ?"
                        + " AND start_time < ? AND ? < end_time");
        if (excludeAllocationId != null) {
            sql.append(" AND allocation_id <> ?");
        }
        sql.append(" ORDER BY start_time LIMIT 1");

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            ps.setString(1, roomId.trim());
            ps.setDate(2, Date.valueOf(date));
            ps.setTime(3, Time.valueOf(endTime));
            ps.setTime(4, Time.valueOf(startTime));
            if (excludeAllocationId != null) {
                ps.setInt(5, excludeAllocationId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapAllocation(rs);
                }
            }
        }
        return null;
    }

    /**
     * Supporting read method for TimetablePanel (no SQL in GUI). Not one of the 3 requested methods.
     */
    public List<RoomAllocation> listRoomAllocations() throws SQLException {
        // TO CONFIRM WITH DB TEAM: room_allocations columns.
        final String sql = "SELECT allocation_id, room_id, course_unit, date, start_time, end_time, assessment_type"
                + " FROM " + T_ROOM_ALLOCATIONS
                + " ORDER BY date, start_time, room_id";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<RoomAllocation> result = new ArrayList<>();
            while (rs.next()) {
                result.add(mapAllocation(rs));
            }
            return result;
        }
    }

    private RoomAllocation mapAllocation(ResultSet rs) throws SQLException {
        String typeText = rs.getString("assessment_type"); // TO CONFIRM WITH DB TEAM
        RoomAllocation.AssessmentType type = null;
        if (typeText != null && !typeText.trim().isEmpty()) {
            try {
                type = RoomAllocation.AssessmentType.valueOf(typeText.trim());
            } catch (IllegalArgumentException ex) {
                // Allow case-insensitive match for common stored values.
                for (RoomAllocation.AssessmentType t : RoomAllocation.AssessmentType.values()) {
                    if (t.name().equalsIgnoreCase(typeText.trim())) {
                        type = t;
                        break;
                    }
                }
            }
        }

        Date date = rs.getDate("date"); // TO CONFIRM WITH DB TEAM
        Time start = rs.getTime("start_time"); // TO CONFIRM WITH DB TEAM
        Time end = rs.getTime("end_time"); // TO CONFIRM WITH DB TEAM

        return new RoomAllocation(
                rs.getInt("allocation_id"),   // TO CONFIRM WITH DB TEAM
                rs.getString("room_id"),      // TO CONFIRM WITH DB TEAM
                rs.getString("course_unit"),  // TO CONFIRM WITH DB TEAM
                date == null ? null : date.toLocalDate(),
                start == null ? null : start.toLocalTime(),
                end == null ? null : end.toLocalTime(),
                type
        );
    }

    private void validateAllocation(RoomAllocation allocation) {
        if (allocation == null) {
            throw new IllegalArgumentException("Allocation details are required.");
        }
        requireText(allocation.getRoomId(), "Room");
        requireText(allocation.getCourseUnit(), "Course Unit");
        if (allocation.getDate() == null) {
            throw new IllegalArgumentException("Date is required.");
        }
        if (allocation.getStartTime() == null) {
            throw new IllegalArgumentException("Start time is required.");
        }
        if (allocation.getEndTime() == null) {
            throw new IllegalArgumentException("End time is required.");
        }
        if (allocation.getAssessmentType() == null) {
            throw new IllegalArgumentException("Assessment type is required.");
        }
        if (!allocation.getEndTime().isAfter(allocation.getStartTime())) {
            throw new IllegalArgumentException("End time must be after start time.");
        }
    }

    private void requirePositiveIdForUpdateNotNeeded(RoomAllocation allocation) {
        // createTimetable does not require an ID; DB may auto-generate allocation_id. // TO CONFIRM WITH DB TEAM
    }

    private void requireText(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " is required.");
        }
    }

    private String buildClashMessage(RoomAllocation conflict) {
        String type = conflict.getAssessmentType() == null ? "" : " (" + conflict.getAssessmentType().name() + ")";
        return "Room clash: " + conflict.getRoomId()
                + " is already allocated for " + conflict.getCourseUnit() + type
                + " on " + conflict.getDate()
                + " from " + conflict.getStartTime() + " to " + conflict.getEndTime()
                + " (allocation ID " + conflict.getAllocationId() + ").";
    }
}
