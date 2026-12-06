package services;

import config.DBConnection;
import models.Room;
import models.RoomAllocation;
import models.SeatAllocationView;
import models.Student;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Seat allocation data access.
 * NOTE: database/schema.sql is empty, so table/column names below are ASSUMED and must be confirmed.
 * Marked with: // TO CONFIRM WITH DB TEAM
 */
public class SeatAllocationService {

    // TO CONFIRM WITH DB TEAM: table/column names (schema.sql is empty).
    private static final String T_ROOM_ALLOCATIONS = "room_allocations";
    private static final String T_SEAT_ALLOCATIONS = "seat_allocations";
    private static final String T_ROOMS = "rooms";
    private static final String T_STUDENTS = "students";
    private static final String T_REGISTRATIONS = "student_registrations";

    private static final int SEATS_PER_ROW = 10; // A1-A10, B1-B10, etc. (layout assumption)

    public static class CapacityCheckResult {
        private final int registeredStudents;
        private final int totalCapacity;
        private final int allocationCount;

        public CapacityCheckResult(int registeredStudents, int totalCapacity, int allocationCount) {
            this.registeredStudents = registeredStudents;
            this.totalCapacity = totalCapacity;
            this.allocationCount = allocationCount;
        }

        public int getRegisteredStudents() { return registeredStudents; }
        public int getTotalCapacity() { return totalCapacity; }
        public int getAllocationCount() { return allocationCount; }
        public boolean hasEnoughCapacity() { return totalCapacity >= registeredStudents; }
    }

    public static class AllocationSummary {
        private final int studentsAllocated;
        private final int roomsUsed;
        private final int totalCapacity;

        public AllocationSummary(int studentsAllocated, int roomsUsed, int totalCapacity) {
            this.studentsAllocated = studentsAllocated;
            this.roomsUsed = roomsUsed;
            this.totalCapacity = totalCapacity;
        }

        public int getStudentsAllocated() { return studentsAllocated; }
        public int getRoomsUsed() { return roomsUsed; }
        public int getTotalCapacity() { return totalCapacity; }
    }

    public static class AssessmentOption {
        private final String courseCode;
        private final RoomAllocation.AssessmentType assessmentType;
        private final LocalDate date;
        private final LocalTime startTime;
        private final LocalTime endTime;
        private final int roomCount;

        public AssessmentOption(String courseCode, RoomAllocation.AssessmentType assessmentType,
                                LocalDate date, LocalTime startTime, LocalTime endTime, int roomCount) {
            this.courseCode = courseCode;
            this.assessmentType = assessmentType;
            this.date = date;
            this.startTime = startTime;
            this.endTime = endTime;
            this.roomCount = roomCount;
        }

        public String getCourseCode() { return courseCode; }
        public RoomAllocation.AssessmentType getAssessmentType() { return assessmentType; }
        public LocalDate getDate() { return date; }
        public LocalTime getStartTime() { return startTime; }
        public LocalTime getEndTime() { return endTime; }
        public int getRoomCount() { return roomCount; }

        @Override
        public String toString() {
            return courseCode + " | " + assessmentType + " | " + date + " | " + startTime + "-" + endTime
                    + " (" + roomCount + " room(s))";
        }
    }

    /**
     * Checks total room capacity for an assessment against registered students.
     */
    public CapacityCheckResult checkRoomCapacity(String courseCode, RoomAllocation.AssessmentType assessmentType,
                                                 LocalDate date, LocalTime startTime, LocalTime endTime,
                                                 String academicYear, String semester) throws SQLException {
        validateAssessmentInput(courseCode, assessmentType, date, startTime, endTime);
        requireText(academicYear, "Academic Year");
        requireText(semester, "Semester");

        List<RoomAllocation> allocations = listAllocationsForAssessment(courseCode, assessmentType, date, startTime, endTime);
        int totalCapacity = 0;
        for (RoomAllocation allocation : allocations) {
            totalCapacity += getRoomCapacity(allocation.getRoomId());
        }
        int registeredStudents = countRegisteredStudents(courseCode, academicYear, semester);
        return new CapacityCheckResult(registeredStudents, totalCapacity, allocations.size());
    }

    /**
     * Returns true when there is NO existing seat allocation for the assessment (seats are available to allocate).
     * Returns false when at least one seat allocation already exists for the assessment.
     */
    public boolean checkSeatAvailability(String courseCode, RoomAllocation.AssessmentType assessmentType,
                                         LocalDate date, LocalTime startTime, LocalTime endTime) throws SQLException {
        validateAssessmentInput(courseCode, assessmentType, date, startTime, endTime);
        List<RoomAllocation> allocations = listAllocationsForAssessment(courseCode, assessmentType, date, startTime, endTime);
        if (allocations.isEmpty()) {
            return true;
        }
        // TO CONFIRM WITH DB TEAM: seat_allocations columns.
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM " + T_SEAT_ALLOCATIONS + " WHERE allocation_id IN (");
        for (int i = 0; i < allocations.size(); i++) {
            if (i > 0) sql.append(", ");
            sql.append("?");
        }
        sql.append(")");
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < allocations.size(); i++) {
                ps.setInt(i + 1, allocations.get(i).getAllocationId());
            }
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) == 0;
                }
            }
        }
        return true;
    }

    /**
     * Allocates seats for an assessment across its room allocations.
     * If seats already exist, replaceExisting must be true (GUI should ask user first).
     * Replacement is performed inside one DB transaction (commit/rollback as a whole).
     */
    public AllocationSummary allocateSeats(String courseCode, RoomAllocation.AssessmentType assessmentType,
                                           LocalDate date, LocalTime startTime, LocalTime endTime,
                                           String academicYear, String semester,
                                           boolean replaceExisting) throws SQLException {
        validateAssessmentInput(courseCode, assessmentType, date, startTime, endTime);
        requireText(academicYear, "Academic Year");
        requireText(semester, "Semester");

        List<RoomAllocation> allocations = listAllocationsForAssessment(courseCode, assessmentType, date, startTime, endTime);
        if (allocations.isEmpty()) {
            throw new IllegalArgumentException("No room allocations found for the selected assessment. Create the timetable/room allocation first.");
        }
        allocations.sort(Comparator
                .comparing((RoomAllocation a) -> a.getRoomId() == null ? "" : a.getRoomId().trim(), String.CASE_INSENSITIVE_ORDER)
                .thenComparingInt(RoomAllocation::getAllocationId));

        List<Student> students = listRegisteredStudents(courseCode, academicYear, semester);
        int totalCapacity = 0;
        for (RoomAllocation allocation : allocations) {
            totalCapacity += getRoomCapacity(allocation.getRoomId());
        }

        if (totalCapacity < students.size()) {
            throw new IllegalArgumentException("Registered students " + students.size()
                    + ", total capacity " + totalCapacity
                    + ". Add another room in the Timetable tab.");
        }

        boolean available = checkSeatAvailability(courseCode, assessmentType, date, startTime, endTime);
        if (!available && !replaceExisting) {
            throw new IllegalArgumentException("Seat allocations already exist for this assessment. Confirm replacement before re-running.");
        }

        // Build seat assignments in memory first (deterministic, one seat per student).
        List<SeatAssignment> assignments = buildAssignments(students, allocations);

        try (Connection conn = DBConnection.getConnection()) {
            boolean originalAutoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try {
                if (!available && replaceExisting) {
                    deleteExistingAllocations(conn, allocations);
                }

                // TO CONFIRM WITH DB TEAM: seat_allocations columns.
                final String insertSql = "INSERT INTO " + T_SEAT_ALLOCATIONS
                        + " (student_no, allocation_id, seat_number) VALUES (?, ?, ?)";
                try (PreparedStatement insertPs = conn.prepareStatement(insertSql)) {
                    for (SeatAssignment assignment : assignments) {
                        insertPs.setString(1, assignment.studentNo);
                        insertPs.setInt(2, assignment.allocationId);
                        insertPs.setString(3, assignment.seatNumber);
                        insertPs.addBatch();
                    }
                    insertPs.executeBatch();
                }

                conn.commit();
                return new AllocationSummary(assignments.size(), countRoomsUsed(assignments), totalCapacity);
            } catch (Exception ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(originalAutoCommit);
            }
        }
    }

    /**
     * Returns seat allocation rows for an assessment (student no, name, room, seat).
     */
    public List<SeatAllocationView> viewSeatAllocation(String courseCode, RoomAllocation.AssessmentType assessmentType,
                                                       LocalDate date, LocalTime startTime, LocalTime endTime) throws SQLException {
        validateAssessmentInput(courseCode, assessmentType, date, startTime, endTime);
        List<RoomAllocation> allocations = listAllocationsForAssessment(courseCode, assessmentType, date, startTime, endTime);
        if (allocations.isEmpty()) {
            return new ArrayList<>();
        }

        // TO CONFIRM WITH DB TEAM: table/column names and join columns.
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT sa.student_no, s.name AS student_name, ra.room_id, r.room_name, sa.seat_number ");
        sql.append("FROM ").append(T_SEAT_ALLOCATIONS).append(" sa ");
        sql.append("JOIN ").append(T_ROOM_ALLOCATIONS).append(" ra ON sa.allocation_id = ra.allocation_id ");
        sql.append("JOIN ").append(T_STUDENTS).append(" s ON sa.student_no = s.student_no ");
        sql.append("JOIN ").append(T_ROOMS).append(" r ON ra.room_id = r.room_id ");
        sql.append("WHERE ra.course_unit = ? AND ra.assessment_type = ? AND ra.date = ? AND ra.start_time = ? AND ra.end_time = ? ");
        sql.append("ORDER BY ra.room_id, sa.seat_number, sa.student_no");

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            ps.setString(1, courseCode.trim());
            ps.setString(2, assessmentType.name());
            ps.setDate(3, Date.valueOf(date));
            ps.setTime(4, Time.valueOf(startTime));
            ps.setTime(5, Time.valueOf(endTime));
            try (ResultSet rs = ps.executeQuery()) {
                List<SeatAllocationView> result = new ArrayList<>();
                while (rs.next()) {
                    result.add(new SeatAllocationView(
                            rs.getString("student_no"),   // TO CONFIRM WITH DB TEAM
                            rs.getString("student_name"), // TO CONFIRM WITH DB TEAM
                            rs.getString("room_id"),      // TO CONFIRM WITH DB TEAM
                            rs.getString("room_name"),    // TO CONFIRM WITH DB TEAM
                            rs.getString("seat_number")   // TO CONFIRM WITH DB TEAM
                    ));
                }
                return result;
            }
        }
    }

    /**
     * Supporting read method for SeatAllocationPanel (no SQL in GUI). Not one of the 4 requested methods.
     * Lists distinct assessments that have room allocations.
     */
    public List<AssessmentOption> listAssessmentOptions() throws SQLException {
        // TO CONFIRM WITH DB TEAM: room_allocations columns.
        final String sql = "SELECT course_unit, assessment_type, date, start_time, end_time, COUNT(*) AS room_count"
                + " FROM " + T_ROOM_ALLOCATIONS
                + " GROUP BY course_unit, assessment_type, date, start_time, end_time"
                + " ORDER BY date DESC, start_time DESC, course_unit";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<AssessmentOption> result = new ArrayList<>();
            while (rs.next()) {
                String typeText = rs.getString("assessment_type");
                RoomAllocation.AssessmentType type = null;
                if (typeText != null) {
                    for (RoomAllocation.AssessmentType t : RoomAllocation.AssessmentType.values()) {
                        if (t.name().equalsIgnoreCase(typeText.trim())) {
                            type = t;
                            break;
                        }
                    }
                }
                Date date = rs.getDate("date");
                Time start = rs.getTime("start_time");
                Time end = rs.getTime("end_time");
                if (type != null && date != null && start != null && end != null) {
                    result.add(new AssessmentOption(
                            rs.getString("course_unit"),
                            type,
                            date.toLocalDate(),
                            start.toLocalTime(),
                            end.toLocalTime(),
                            rs.getInt("room_count")
                    ));
                }
            }
            return result;
        }
    }

    // ---------- Helpers ----------

    private List<SeatAssignment> buildAssignments(List<Student> students, List<RoomAllocation> allocations) throws SQLException {
        List<SeatAssignment> assignments = new ArrayList<>();
        int studentIndex = 0;

        for (RoomAllocation allocation : allocations) {
            int capacity = getRoomCapacity(allocation.getRoomId());
            int seatsUsedInRoom = 0;
            int seatCounter = 1;

            while (studentIndex < students.size() && seatsUsedInRoom < capacity) {
                Student student = students.get(studentIndex++);
                String seatNumber = toSeatLabel(seatCounter++); // A1..A10, B1...
                assignments.add(new SeatAssignment(student.getStudentNo(), allocation.getAllocationId(), allocation.getRoomId(), seatNumber));
                seatsUsedInRoom++;
            }

            if (studentIndex >= students.size()) {
                break; // all students assigned (one seat per student per assessment)
            }
        }

        // Should not happen because caller checks total capacity, but keep safe.
        if (studentIndex < students.size()) {
            throw new IllegalArgumentException("Registered students " + students.size()
                    + ", but only " + studentIndex + " seats could be assigned. Add another room in the Timetable tab.");
        }

        return assignments;
    }

    private String toSeatLabel(int seatIndexOneBased) {
        // 1..10 => A1..A10, 11 => B1 etc.
        int zeroBased = seatIndexOneBased - 1;
        int row = zeroBased / SEATS_PER_ROW;
        int col = (zeroBased % SEATS_PER_ROW) + 1;
        char rowLetter = (char) ('A' + row);
        return String.valueOf(rowLetter) + col;
    }

    private void deleteExistingAllocations(Connection conn, List<RoomAllocation> allocations) throws SQLException {
        // TO CONFIRM WITH DB TEAM: seat_allocations columns.
        StringBuilder sql = new StringBuilder("DELETE FROM " + T_SEAT_ALLOCATIONS + " WHERE allocation_id IN (");
        for (int i = 0; i < allocations.size(); i++) {
            if (i > 0) sql.append(", ");
            sql.append("?");
        }
        sql.append(")");
        try (PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < allocations.size(); i++) {
                ps.setInt(i + 1, allocations.get(i).getAllocationId());
            }
            ps.executeUpdate();
        }
    }

    private int countRoomsUsed(List<SeatAssignment> assignments) {
        return (int) assignments.stream().map(a -> a.roomId).distinct().count();
    }

    private List<RoomAllocation> listAllocationsForAssessment(String courseCode, RoomAllocation.AssessmentType assessmentType,
                                                              LocalDate date, LocalTime startTime, LocalTime endTime) throws SQLException {
        // TO CONFIRM WITH DB TEAM: room_allocations columns.
        final String sql = "SELECT allocation_id, room_id, course_unit, date, start_time, end_time, assessment_type"
                + " FROM " + T_ROOM_ALLOCATIONS
                + " WHERE course_unit = ? AND assessment_type = ? AND date = ? AND start_time = ? AND end_time = ?"
                + " ORDER BY room_id, allocation_id";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, courseCode.trim());
            ps.setString(2, assessmentType.name()); // TO CONFIRM WITH DB TEAM
            ps.setDate(3, Date.valueOf(date));
            ps.setTime(4, Time.valueOf(startTime));
            ps.setTime(5, Time.valueOf(endTime));
            try (ResultSet rs = ps.executeQuery()) {
                List<RoomAllocation> result = new ArrayList<>();
                while (rs.next()) {
                    result.add(mapAllocation(rs));
                }
                return result;
            }
        }
    }

    private int getRoomCapacity(String roomId) throws SQLException {
        // TO CONFIRM WITH DB TEAM: rooms columns.
        final String sql = "SELECT capacity FROM " + T_ROOMS + " WHERE room_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, roomId == null ? "" : roomId.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("capacity"); // TO CONFIRM WITH DB TEAM
                }
            }
        }
        throw new SQLException("Room not found for capacity check: " + roomId);
    }

    private int countRegisteredStudents(String courseCode, String academicYear, String semester) throws SQLException {
        // TO CONFIRM WITH DB TEAM: student_registrations columns.
        final String sql = "SELECT COUNT(*) FROM " + T_REGISTRATIONS
                + " WHERE course_code = ? AND academic_year = ? AND semester = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, courseCode.trim());
            ps.setString(2, academicYear.trim());
            ps.setString(3, semester.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return 0;
    }

    private List<Student> listRegisteredStudents(String courseCode, String academicYear, String semester) throws SQLException {
        // TO CONFIRM WITH DB TEAM: student_registrations/students columns and join.
        final String sql = "SELECT s.student_no, s.registration_no, s.name, s.date_of_birth, s.gender, s.nationality "
                + "FROM " + T_REGISTRATIONS + " sr "
                + "JOIN " + T_STUDENTS + " s ON sr.student_no = s.student_no "
                + "WHERE sr.course_code = ? AND sr.academic_year = ? AND sr.semester = ? "
                + "ORDER BY s.student_no";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, courseCode.trim());
            ps.setString(2, academicYear.trim());
            ps.setString(3, semester.trim());
            try (ResultSet rs = ps.executeQuery()) {
                List<Student> result = new ArrayList<>();
                while (rs.next()) {
                    Date dob = rs.getDate("date_of_birth"); // TO CONFIRM WITH DB TEAM
                    result.add(new Student(
                            rs.getString("student_no"),
                            rs.getString("registration_no"),
                            rs.getString("name"),
                            dob == null ? null : dob.toLocalDate(),
                            rs.getString("gender"),
                            rs.getString("nationality")
                    ));
                }
                return result;
            }
        }
    }

    private RoomAllocation mapAllocation(ResultSet rs) throws SQLException {
        String typeText = rs.getString("assessment_type"); // TO CONFIRM WITH DB TEAM
        RoomAllocation.AssessmentType type = null;
        if (typeText != null && !typeText.trim().isEmpty()) {
            for (RoomAllocation.AssessmentType t : RoomAllocation.AssessmentType.values()) {
                if (t.name().equalsIgnoreCase(typeText.trim())) {
                    type = t;
                    break;
                }
            }
        }
        Date date = rs.getDate("date");
        Time start = rs.getTime("start_time");
        Time end = rs.getTime("end_time");
        return new RoomAllocation(
                rs.getInt("allocation_id"),
                rs.getString("room_id"),
                rs.getString("course_unit"),
                date == null ? null : date.toLocalDate(),
                start == null ? null : start.toLocalTime(),
                end == null ? null : end.toLocalTime(),
                type
        );
    }

    private void validateAssessmentInput(String courseCode, RoomAllocation.AssessmentType assessmentType,
                                         LocalDate date, LocalTime startTime, LocalTime endTime) {
        requireText(courseCode, "Course Unit");
        if (assessmentType == null) throw new IllegalArgumentException("Assessment type is required.");
        if (date == null) throw new IllegalArgumentException("Date is required.");
        if (startTime == null) throw new IllegalArgumentException("Start time is required.");
        if (endTime == null) throw new IllegalArgumentException("End time is required.");
        if (!endTime.isAfter(startTime)) throw new IllegalArgumentException("End time must be after start time.");
    }

    private void requireText(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " is required.");
        }
    }

    private static class SeatAssignment {
        final String studentNo;
        final int allocationId;
        final String roomId;
        final String seatNumber;

        SeatAssignment(String studentNo, int allocationId, String roomId, String seatNumber) {
            this.studentNo = studentNo;
            this.allocationId = allocationId;
            this.roomId = roomId;
            this.seatNumber = seatNumber;
        }
    }
}
