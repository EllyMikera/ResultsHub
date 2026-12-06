package GUI.admin.preview;

import models.CourseUnit;
import models.Department;
import models.Room;
import models.RoomAllocation;
import models.SeatAllocationView;
import models.Staff;
import models.Student;
import models.StudentRegistration;
import models.UserAccount;
import services.AdminManagementService;
import services.SeatAllocationService;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * PREVIEW ONLY - DELETE BEFORE MERGING.
 * In-memory sample data for AdminDashboard preview (no database).
 */
public final class DemoData {

    private static final List<Department> DEPARTMENTS = new ArrayList<>();
    private static final List<Staff> STAFF = new ArrayList<>();
    private static final List<Student> STUDENTS = new ArrayList<>();
    private static final List<CourseUnit> COURSE_UNITS = new ArrayList<>();
    private static final List<StudentRegistration> REGISTRATIONS = new ArrayList<>();
    private static final List<Room> ROOMS = new ArrayList<>();
    private static final List<RoomAllocation> ALLOCATIONS = new ArrayList<>();
    private static final List<SeatAllocationView> SEAT_ALLOCATIONS = new ArrayList<>();
    private static final List<UserAccount> ACCOUNTS = new ArrayList<>();

    private static int nextRegistrationId = 100;
    private static int nextAllocationId = 100;
    private static int nextUserId = 100;

    static {
        reset();
    }

    private DemoData() {
    }

    public static synchronized void reset() {
        DEPARTMENTS.clear();
        STAFF.clear();
        STUDENTS.clear();
        COURSE_UNITS.clear();
        REGISTRATIONS.clear();
        ROOMS.clear();
        ALLOCATIONS.clear();
        SEAT_ALLOCATIONS.clear();
        ACCOUNTS.clear();

        DEPARTMENTS.add(new Department("DCS", "Computer Science", "STF-001"));
        DEPARTMENTS.add(new Department("DIT", "Information Technology", null));

        STAFF.add(new Staff("STF-001", "Alice Namara", "Lecturer", LocalDate.of(1985, 3, 12), "Female", "DCS"));
        STAFF.add(new Staff("STF-002", "Brian Okello", "Assistant Lecturer", LocalDate.of(1990, 7, 1), "Male", "DCS"));
        STAFF.add(new Staff("STF-003", "Carol Achieng", "Lecturer", LocalDate.of(1988, 11, 20), "Female", "DIT"));

        STUDENTS.add(new Student("STU-001", "REG-2024-001", "John Doe", LocalDate.of(2003, 1, 15), "Male", "Ugandan"));
        STUDENTS.add(new Student("STU-002", "REG-2024-002", "Mary Kintu", LocalDate.of(2004, 5, 9), "Female", "Ugandan"));
        STUDENTS.add(new Student("STU-003", "REG-2024-003", "Peter Sseba", LocalDate.of(2003, 8, 22), "Male", "Ugandan"));
        STUDENTS.add(new Student("STU-004", "REG-2024-004", "Grace Nambi", LocalDate.of(2004, 2, 2), "Female", "Kenyan"));
        STUDENTS.add(new Student("STU-005", "REG-2024-005", "David Ouma", LocalDate.of(2002, 12, 30), "Male", "Ugandan"));

        COURSE_UNITS.add(new CourseUnit("CSC1101", "Programming Fundamentals", 4, "DCS"));
        COURSE_UNITS.add(new CourseUnit("CSC2101", "Data Structures", 3, "DCS"));
        COURSE_UNITS.add(new CourseUnit("CSC2201", "Database Systems", 3, "DCS"));
        COURSE_UNITS.add(new CourseUnit("BIT1101", "IT Essentials", 3, "DIT"));

        REGISTRATIONS.add(new StudentRegistration(1, "STU-001", "CSC1101", "2025/2026", "Semester 1"));
        REGISTRATIONS.add(new StudentRegistration(2, "STU-002", "CSC1101", "2025/2026", "Semester 1"));
        REGISTRATIONS.add(new StudentRegistration(3, "STU-003", "CSC1101", "2025/2026", "Semester 1"));
        REGISTRATIONS.add(new StudentRegistration(4, "STU-004", "CSC1101", "2025/2026", "Semester 1"));
        REGISTRATIONS.add(new StudentRegistration(5, "STU-005", "CSC2101", "2025/2026", "Semester 1"));
        REGISTRATIONS.add(new StudentRegistration(6, "STU-001", "CSC2101", "2025/2026", "Semester 1"));

        ROOMS.add(new Room("RM-101", "Main Hall", 100));
        ROOMS.add(new Room("RM-102", "Lab 2", 40));
        ROOMS.add(new Room("RM-103", "Seminar Room", 30));

        ALLOCATIONS.add(new RoomAllocation(1, "RM-101", "CSC1101", LocalDate.of(2026, 6, 10), LocalTime.of(9, 0), LocalTime.of(11, 0), RoomAllocation.AssessmentType.Examination));
        ALLOCATIONS.add(new RoomAllocation(2, "RM-102", "CSC2101", LocalDate.of(2026, 6, 11), LocalTime.of(14, 0), LocalTime.of(16, 0), RoomAllocation.AssessmentType.Test));
        ALLOCATIONS.add(new RoomAllocation(3, "RM-103", "CSC2201", LocalDate.of(2026, 6, 12), LocalTime.of(9, 0), LocalTime.of(12, 0), RoomAllocation.AssessmentType.Examination));
        ALLOCATIONS.add(new RoomAllocation(4, "RM-101", "BIT1101", LocalDate.of(2026, 6, 13), LocalTime.of(8, 0), LocalTime.of(10, 0), RoomAllocation.AssessmentType.Test));
        ALLOCATIONS.add(new RoomAllocation(5, "RM-102", "BIT1101", LocalDate.of(2026, 6, 13), LocalTime.of(8, 0), LocalTime.of(10, 0), RoomAllocation.AssessmentType.Test));

        SEAT_ALLOCATIONS.add(new SeatAllocationView("STU-001", "John Doe", "RM-102", "Lab 2", "A1"));
        SEAT_ALLOCATIONS.add(new SeatAllocationView("STU-005", "David Ouma", "RM-102", "Lab 2", "A2"));

        ACCOUNTS.add(new UserAccount(1, "admin", "HASHED_PREVIEW", UserAccount.Role.Admin, null, null, false, true));
        ACCOUNTS.add(new UserAccount(2, "REG-2024-001", "HASHED_PREVIEW", UserAccount.Role.Student, "STU-001", null, true, true));
        ACCOUNTS.add(new UserAccount(3, "STF-001", "HASHED_PREVIEW", UserAccount.Role.HoD, null, "STF-001", false, true));
        ACCOUNTS.add(new UserAccount(4, "STF-003", "HASHED_PREVIEW", UserAccount.Role.Staff, null, "STF-003", false, false));
    }

    // ---------- Students ----------
    public static synchronized List<Student> listStudents() {
        return new ArrayList<>(STUDENTS);
    }

    public static synchronized List<Student> searchStudents(String query) {
        String q = query == null ? "" : query.trim().toLowerCase();
        return STUDENTS.stream()
                .filter(s -> s.getStudentNo().toLowerCase().contains(q) || s.getName().toLowerCase().contains(q))
                .collect(Collectors.toList());
    }

    public static synchronized void addStudent(Student student) {
        if (STUDENTS.stream().anyMatch(s -> s.getStudentNo().equalsIgnoreCase(student.getStudentNo()))) {
            throw new IllegalArgumentException("A student with this Student No already exists.");
        }
        STUDENTS.add(copy(student));
    }

    public static synchronized void updateStudent(Student student) {
        for (int i = 0; i < STUDENTS.size(); i++) {
            if (STUDENTS.get(i).getStudentNo().equalsIgnoreCase(student.getStudentNo())) {
                STUDENTS.set(i, copy(student));
                return;
            }
        }
        throw new IllegalArgumentException("No student found with Student No: " + student.getStudentNo());
    }

    // ---------- Staff ----------
    public static synchronized List<Staff> listStaff() {
        return new ArrayList<>(STAFF);
    }

    public static synchronized List<Staff> listStaffByDepartment(String deptId) {
        return STAFF.stream().filter(s -> s.getDeptId() != null && s.getDeptId().equalsIgnoreCase(deptId)).collect(Collectors.toList());
    }

    public static synchronized void addStaff(Staff staff) {
        if (STAFF.stream().anyMatch(s -> s.getStaffId().equalsIgnoreCase(staff.getStaffId()))) {
            throw new IllegalArgumentException("A staff member with this Staff ID already exists.");
        }
        STAFF.add(copy(staff));
    }

    public static synchronized void updateStaff(Staff staff) {
        for (int i = 0; i < STAFF.size(); i++) {
            if (STAFF.get(i).getStaffId().equalsIgnoreCase(staff.getStaffId())) {
                STAFF.set(i, copy(staff));
                return;
            }
        }
        throw new IllegalArgumentException("No staff member found with Staff ID: " + staff.getStaffId());
    }

    // ---------- Departments ----------
    public static synchronized List<Department> listDepartments() {
        return new ArrayList<>(DEPARTMENTS);
    }

    public static synchronized void addDepartment(Department department) {
        if (DEPARTMENTS.stream().anyMatch(d -> d.getDeptId().equalsIgnoreCase(department.getDeptId()))) {
            throw new IllegalArgumentException("A department with this ID already exists.");
        }
        DEPARTMENTS.add(copy(department));
    }

    public static synchronized void updateDepartment(Department department) {
        for (int i = 0; i < DEPARTMENTS.size(); i++) {
            if (DEPARTMENTS.get(i).getDeptId().equalsIgnoreCase(department.getDeptId())) {
                Department existing = DEPARTMENTS.get(i);
                existing.setName(department.getName());
                existing.setHodStaffId(department.getHodStaffId());
                return;
            }
        }
        throw new IllegalArgumentException("No department found with Department ID: " + department.getDeptId());
    }

    public static synchronized void setHoD(String deptId, String staffId) {
        Department dept = DEPARTMENTS.stream().filter(d -> d.getDeptId().equalsIgnoreCase(deptId)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Department not found: " + deptId));
        if (staffId == null || staffId.trim().isEmpty()) {
            dept.setHodStaffId(null);
            return;
        }
        Staff staff = STAFF.stream().filter(s -> s.getStaffId().equalsIgnoreCase(staffId)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Selected staff member was not found."));
        if (staff.getDeptId() == null || !staff.getDeptId().equalsIgnoreCase(deptId)) {
            throw new IllegalArgumentException("Cannot assign HoD: the staff member must belong to the same department (BR-13).");
        }
        dept.setHodStaffId(staff.getStaffId());
    }

    // ---------- Course Units ----------
    public static synchronized List<CourseUnit> listCourseUnits() {
        return new ArrayList<>(COURSE_UNITS);
    }

    public static synchronized List<CourseUnit> listCourseUnitsByDepartment(String deptId) {
        return COURSE_UNITS.stream().filter(c -> c.getHomeDept() != null && c.getHomeDept().equalsIgnoreCase(deptId)).collect(Collectors.toList());
    }

    public static synchronized void addCourseUnit(CourseUnit courseUnit) {
        if (COURSE_UNITS.stream().anyMatch(c -> c.getCode().equalsIgnoreCase(courseUnit.getCode()))) {
            throw new IllegalArgumentException("A course unit with this code already exists. Course code must be unique.");
        }
        COURSE_UNITS.add(copy(courseUnit));
    }

    public static synchronized void updateCourseUnit(CourseUnit courseUnit) {
        for (int i = 0; i < COURSE_UNITS.size(); i++) {
            if (COURSE_UNITS.get(i).getCode().equalsIgnoreCase(courseUnit.getCode())) {
                COURSE_UNITS.set(i, copy(courseUnit));
                return;
            }
        }
        throw new IllegalArgumentException("No course unit found with code: " + courseUnit.getCode());
    }

    // ---------- Registrations ----------
    public static synchronized List<StudentRegistration> listRegistrations() {
        return new ArrayList<>(REGISTRATIONS);
    }

    public static synchronized List<StudentRegistration> listRegistrations(String courseCode, String academicYear, String semester) {
        return REGISTRATIONS.stream()
                .filter(r -> isBlank(courseCode) || r.getCourseCode().equalsIgnoreCase(courseCode.trim()))
                .filter(r -> isBlank(academicYear) || r.getAcademicYear().equalsIgnoreCase(academicYear.trim()))
                .filter(r -> isBlank(semester) || r.getSemester().equalsIgnoreCase(semester.trim()))
                .collect(Collectors.toList());
    }

    public static synchronized void registerStudent(String studentNo, String courseCode, String academicYear, String semester) {
        boolean exists = REGISTRATIONS.stream().anyMatch(r ->
                r.getStudentNo().equalsIgnoreCase(studentNo)
                        && r.getCourseCode().equalsIgnoreCase(courseCode)
                        && r.getAcademicYear().equalsIgnoreCase(academicYear)
                        && r.getSemester().equalsIgnoreCase(semester));
        if (exists) {
            throw new IllegalArgumentException("Duplicate registration: this student is already registered for this course unit in the selected academic year and semester.");
        }
        REGISTRATIONS.add(new StudentRegistration(nextRegistrationId++, studentNo, courseCode, academicYear, semester));
    }

    // ---------- Rooms ----------
    public static synchronized List<Room> listRooms() {
        return new ArrayList<>(ROOMS);
    }

    public static synchronized void addRoom(Room room) {
        if (ROOMS.stream().anyMatch(r -> r.getRoomId().equalsIgnoreCase(room.getRoomId()))) {
            throw new IllegalArgumentException("A room with this Room ID already exists.");
        }
        ROOMS.add(copy(room));
    }

    public static synchronized void updateRoom(Room room) {
        for (int i = 0; i < ROOMS.size(); i++) {
            if (ROOMS.get(i).getRoomId().equalsIgnoreCase(room.getRoomId())) {
                ROOMS.set(i, copy(room));
                return;
            }
        }
        throw new IllegalArgumentException("No room found with Room ID: " + room.getRoomId());
    }

    public static synchronized void deleteRoom(String roomId) {
        boolean hasAlloc = ALLOCATIONS.stream().anyMatch(a -> a.getRoomId().equalsIgnoreCase(roomId));
        if (hasAlloc) {
            throw new IllegalArgumentException("Cannot delete room '" + roomId + "' because room allocation records exist for it. Remove the allocations first or keep the room.");
        }
        boolean removed = ROOMS.removeIf(r -> r.getRoomId().equalsIgnoreCase(roomId));
        if (!removed) {
            throw new IllegalArgumentException("No room found with Room ID: " + roomId);
        }
    }

    // ---------- Timetable / Allocations ----------
    public static synchronized List<RoomAllocation> listRoomAllocations() {
        return new ArrayList<>(ALLOCATIONS);
    }

    public static synchronized void createTimetable(RoomAllocation allocation) {
        validateAllocation(allocation);
        RoomAllocation clash = findClash(allocation.getRoomId(), allocation.getDate(), allocation.getStartTime(), allocation.getEndTime(), null);
        if (clash != null) {
            throw new IllegalArgumentException(buildClashMessage(clash));
        }
        RoomAllocation toAdd = copy(allocation);
        toAdd.setAllocationId(nextAllocationId++);
        ALLOCATIONS.add(toAdd);
    }

    public static synchronized void updateTimetable(RoomAllocation allocation) {
        validateAllocation(allocation);
        if (allocation.getAllocationId() <= 0) {
            throw new IllegalArgumentException("Select an allocation to update.");
        }
        RoomAllocation clash = findClash(allocation.getRoomId(), allocation.getDate(), allocation.getStartTime(), allocation.getEndTime(), allocation.getAllocationId());
        if (clash != null) {
            throw new IllegalArgumentException(buildClashMessage(clash));
        }
        for (int i = 0; i < ALLOCATIONS.size(); i++) {
            if (ALLOCATIONS.get(i).getAllocationId() == allocation.getAllocationId()) {
                ALLOCATIONS.set(i, copy(allocation));
                return;
            }
        }
        throw new IllegalArgumentException("No room allocation found with ID: " + allocation.getAllocationId());
    }

    private static RoomAllocation findClash(String roomId, LocalDate date, LocalTime start, LocalTime end, Integer excludeId) {
        for (RoomAllocation a : ALLOCATIONS) {
            if (excludeId != null && a.getAllocationId() == excludeId) continue;
            if (!a.getRoomId().equalsIgnoreCase(roomId)) continue;
            if (!a.getDate().equals(date)) continue;
            if (a.getStartTime().isBefore(end) && start.isBefore(a.getEndTime())) {
                return a;
            }
        }
        return null;
    }

    private static void validateAllocation(RoomAllocation a) {
        if (a.getRoomId() == null || a.getRoomId().trim().isEmpty()) throw new IllegalArgumentException("Room is required.");
        if (a.getCourseUnit() == null || a.getCourseUnit().trim().isEmpty()) throw new IllegalArgumentException("Course Unit is required.");
        if (a.getDate() == null) throw new IllegalArgumentException("Date is required.");
        if (a.getStartTime() == null || a.getEndTime() == null) throw new IllegalArgumentException("Start and end time are required.");
        if (!a.getEndTime().isAfter(a.getStartTime())) throw new IllegalArgumentException("End time must be after start time.");
        if (a.getAssessmentType() == null) throw new IllegalArgumentException("Assessment type is required.");
    }

    private static String buildClashMessage(RoomAllocation conflict) {
        return "Room clash: " + conflict.getRoomId()
                + " is already allocated for " + conflict.getCourseUnit() + " (" + conflict.getAssessmentType() + ")"
                + " on " + conflict.getDate() + " from " + conflict.getStartTime() + " to " + conflict.getEndTime()
                + " (allocation ID " + conflict.getAllocationId() + ").";
    }

    // ---------- Seat allocation ----------
    public static synchronized List<SeatAllocationService.AssessmentOption> listAssessmentOptions() {
        List<SeatAllocationService.AssessmentOption> options = new ArrayList<>();
        // group by key
        List<String> keys = new ArrayList<>();
        for (RoomAllocation a : ALLOCATIONS) {
            String key = a.getCourseUnit() + "|" + a.getAssessmentType() + "|" + a.getDate() + "|" + a.getStartTime() + "|" + a.getEndTime();
            if (!keys.contains(key)) keys.add(key);
        }
        for (String key : keys) {
            String[] parts = key.split("\\|");
            RoomAllocation.AssessmentType type = RoomAllocation.AssessmentType.valueOf(parts[1]);
            LocalDate date = LocalDate.parse(parts[2]);
            LocalTime start = LocalTime.parse(parts[3]);
            LocalTime end = LocalTime.parse(parts[4]);
            int roomCount = (int) ALLOCATIONS.stream().filter(a -> sameAssessment(a, parts[0], type, date, start, end)).count();
            options.add(new SeatAllocationService.AssessmentOption(parts[0], type, date, start, end, roomCount));
        }
        return options;
    }

    public static synchronized List<SeatAllocationView> viewSeatAllocation(String courseCode, RoomAllocation.AssessmentType assessmentType,
                                                                          LocalDate date, LocalTime startTime, LocalTime endTime) {
        // Return stored preview rows for this assessment key.
        return generatedFromStore(courseCode, assessmentType, date, startTime, endTime);
    }

    private static final List<String> SEAT_STORE_KEYS = new ArrayList<>(); // parallel to SEAT_ALLOCATIONS
    static {
        // seed stored keys for sample
        SEAT_STORE_KEYS.add(key("CSC2101", RoomAllocation.AssessmentType.Test, LocalDate.of(2026, 6, 11), LocalTime.of(14, 0), LocalTime.of(16, 0)));
        SEAT_STORE_KEYS.add(key("CSC2101", RoomAllocation.AssessmentType.Test, LocalDate.of(2026, 6, 11), LocalTime.of(14, 0), LocalTime.of(16, 0)));
    }

    private static List<SeatAllocationView> generatedFromStore(String courseCode, RoomAllocation.AssessmentType type, LocalDate date, LocalTime start, LocalTime end) {
        String k = key(courseCode, type, date, start, end);
        List<SeatAllocationView> out = new ArrayList<>();
        for (int i = 0; i < SEAT_ALLOCATIONS.size() && i < SEAT_STORE_KEYS.size(); i++) {
            if (SEAT_STORE_KEYS.get(i).equals(k)) out.add(SEAT_ALLOCATIONS.get(i));
        }
        return out;
    }

    public static synchronized boolean checkSeatAvailability(String courseCode, RoomAllocation.AssessmentType assessmentType,
                                                            LocalDate date, LocalTime startTime, LocalTime endTime) {
        return generatedFromStore(courseCode, assessmentType, date, startTime, endTime).isEmpty();
    }

    public static synchronized SeatAllocationService.AllocationSummary allocateSeats(String courseCode, RoomAllocation.AssessmentType assessmentType,
                                                                                      LocalDate date, LocalTime startTime, LocalTime endTime,
                                                                                      String academicYear, String semester,
                                                                                      boolean replaceExisting) {
        List<RoomAllocation> allocs = ALLOCATIONS.stream()
                .filter(a -> sameAssessment(a, courseCode, assessmentType, date, startTime, endTime))
                .sorted(Comparator.comparing(RoomAllocation::getRoomId).thenComparingInt(RoomAllocation::getAllocationId))
                .collect(Collectors.toList());
        if (allocs.isEmpty()) {
            throw new IllegalArgumentException("No room allocations found for the selected assessment. Create the timetable/room allocation first.");
        }
        List<StudentRegistration> regs = listRegistrations(courseCode, academicYear, semester);
        int totalCapacity = 0;
        for (RoomAllocation a : allocs) {
            totalCapacity += roomCapacity(a.getRoomId());
        }
        if (totalCapacity < regs.size()) {
            throw new IllegalArgumentException("Registered students " + regs.size() + ", total capacity " + totalCapacity + ". Add another room in the Timetable tab.");
        }
        boolean available = checkSeatAvailability(courseCode, assessmentType, date, startTime, endTime);
        if (!available && !replaceExisting) {
            throw new IllegalArgumentException("Seat allocations already exist for this assessment. Confirm replacement before re-running.");
        }
        // remove existing
        String k = key(courseCode, assessmentType, date, startTime, endTime);
        if (!available && replaceExisting) {
            for (int i = SEAT_ALLOCATIONS.size() - 1; i >= 0; i--) {
                if (i < SEAT_STORE_KEYS.size() && SEAT_STORE_KEYS.get(i).equals(k)) {
                    SEAT_ALLOCATIONS.remove(i);
                    SEAT_STORE_KEYS.remove(i);
                }
            }
        }
        int studentIndex = 0;
        int roomsUsed = 0;
        for (RoomAllocation a : allocs) {
            int cap = roomCapacity(a.getRoomId());
            int used = 0;
            int seatNum = 1;
            boolean usedThisRoom = false;
            while (studentIndex < regs.size() && used < cap) {
                String studentNo = regs.get(studentIndex++).getStudentNo();
                String name = studentName(studentNo);
                String seat = toSeatLabel(seatNum++);
                String roomName = roomName(a.getRoomId());
                SEAT_ALLOCATIONS.add(new SeatAllocationView(studentNo, name, a.getRoomId(), roomName, seat));
                SEAT_STORE_KEYS.add(k);
                used++;
                usedThisRoom = true;
            }
            if (usedThisRoom) roomsUsed++;
            if (studentIndex >= regs.size()) break;
        }
        return new SeatAllocationService.AllocationSummary(regs.size(), roomsUsed, totalCapacity);
    }

    // ---------- User accounts ----------
    public static synchronized List<UserAccount> listAccounts() {
        return new ArrayList<>(ACCOUNTS);
    }

    public static synchronized AdminManagementService.CreateAccountResult createAccount(UserAccount.Role role, String studentNo, String staffId, String adminChosenUsername) {
        validateRoleLinks(role, studentNo, staffId);
        String username;
        String initialPassword;
        if (role == UserAccount.Role.Student) {
            Student s = STUDENTS.stream().filter(x -> x.getStudentNo().equalsIgnoreCase(studentNo)).findFirst()
                    .orElseThrow(() -> new IllegalArgumentException("Student not found: " + studentNo));
            username = s.getRegistrationNo();
            initialPassword = s.getRegistrationNo();
        } else if (role == UserAccount.Role.Staff || role == UserAccount.Role.HoD) {
            Staff st = STAFF.stream().filter(x -> x.getStaffId().equalsIgnoreCase(staffId)).findFirst()
                    .orElseThrow(() -> new IllegalArgumentException("Staff member not found: " + staffId));
            username = (adminChosenUsername != null && !adminChosenUsername.trim().isEmpty()) ? adminChosenUsername.trim() : st.getStaffId();
            initialPassword = st.getStaffId();
        } else {
            if (adminChosenUsername == null || adminChosenUsername.trim().isEmpty()) throw new IllegalArgumentException("Username is required.");
            username = adminChosenUsername.trim();
            initialPassword = username;
        }
        if (ACCOUNTS.stream().anyMatch(a -> a.getUsername().equalsIgnoreCase(username))) {
            throw new IllegalArgumentException("Username already exists. Choose a different username.");
        }
        UserAccount account = new UserAccount(nextUserId++, username, "HASHED_PREVIEW", role,
                role == UserAccount.Role.Student ? studentNo : null,
                (role == UserAccount.Role.Staff || role == UserAccount.Role.HoD) ? staffId : null,
                true, true);
        ACCOUNTS.add(account);
        if (role == UserAccount.Role.HoD) {
            Staff st = STAFF.stream().filter(x -> x.getStaffId().equalsIgnoreCase(staffId)).findFirst().orElse(null);
            if (st != null) setHoD(st.getDeptId(), st.getStaffId());
        }
        return new AdminManagementService.CreateAccountResult(account, initialPassword);
    }

    public static synchronized void updateAccount(int userId, String username, UserAccount.Role role, String studentNo, String staffId) {
        validateRoleLinks(role, studentNo, staffId);
        for (int i = 0; i < ACCOUNTS.size(); i++) {
            if (ACCOUNTS.get(i).getUserId() == userId) {
                ACCOUNTS.set(i, new UserAccount(userId, username, ACCOUNTS.get(i).getPasswordHash(), role, studentNo, staffId, ACCOUNTS.get(i).isMustChangePassword(), ACCOUNTS.get(i).isActive()));
                return;
            }
        }
        throw new IllegalArgumentException("Account not found.");
    }

    public static synchronized void assignRole(int userId, UserAccount.Role newRole) {
        for (int i = 0; i < ACCOUNTS.size(); i++) {
            UserAccount a = ACCOUNTS.get(i);
            if (a.getUserId() == userId) {
                String studentNo = a.getStudentNo();
                String staffId = a.getStaffId();
                if (newRole == UserAccount.Role.Admin) { studentNo = null; staffId = null; }
                else if (newRole == UserAccount.Role.Student) { if (studentNo == null) throw new IllegalArgumentException("Cannot assign Student role: no linked student number."); staffId = null; }
                else { if (staffId == null) throw new IllegalArgumentException("Cannot assign Staff/HoD role: no linked staff ID."); studentNo = null; }
                ACCOUNTS.set(i, new UserAccount(a.getUserId(), a.getUsername(), a.getPasswordHash(), newRole, studentNo, staffId, a.isMustChangePassword(), a.isActive()));
                if (newRole == UserAccount.Role.HoD) {
                    String finalStaffId = staffId;
                    Staff st = STAFF.stream().filter(x -> x.getStaffId().equalsIgnoreCase(finalStaffId)).findFirst().orElse(null);
                    if (st != null) setHoD(st.getDeptId(), st.getStaffId());
                }
                return;
            }
        }
        throw new IllegalArgumentException("Account not found.");
    }

    public static synchronized void deactivateAccount(int userId, int actingAdminUserId) {
        if (userId == actingAdminUserId) throw new IllegalArgumentException("You cannot deactivate your own admin account.");
        setActive(userId, false);
    }

    public static synchronized void reactivateAccount(int userId) {
        setActive(userId, true);
    }

    public static synchronized String resetPassword(int userId) {
        for (UserAccount a : ACCOUNTS) {
            if (a.getUserId() == userId) {
                String temp;
                if (a.getRole() == UserAccount.Role.Student) {
                    Student s = STUDENTS.stream().filter(x -> x.getStudentNo().equalsIgnoreCase(a.getStudentNo())).findFirst().orElse(null);
                    temp = s == null ? a.getUsername() : s.getRegistrationNo();
                } else if (a.getRole() == UserAccount.Role.Staff || a.getRole() == UserAccount.Role.HoD) {
                    temp = a.getStaffId() == null ? a.getUsername() : a.getStaffId();
                } else {
                    temp = a.getUsername();
                }
                // mark must change password
                ACCOUNTS.set(ACCOUNTS.indexOf(a), new UserAccount(a.getUserId(), a.getUsername(), "HASHED_PREVIEW", a.getRole(), a.getStudentNo(), a.getStaffId(), true, a.isActive()));
                return temp;
            }
        }
        throw new IllegalArgumentException("Account not found.");
    }

    private static void setActive(int userId, boolean active) {
        for (int i = 0; i < ACCOUNTS.size(); i++) {
            UserAccount a = ACCOUNTS.get(i);
            if (a.getUserId() == userId) {
                ACCOUNTS.set(i, new UserAccount(a.getUserId(), a.getUsername(), a.getPasswordHash(), a.getRole(), a.getStudentNo(), a.getStaffId(), a.isMustChangePassword(), active));
                return;
            }
        }
        throw new IllegalArgumentException("Account not found.");
    }

    // ---------- helpers ----------
    private static void validateRoleLinks(UserAccount.Role role, String studentNo, String staffId) {
        boolean hasStudent = studentNo != null && !studentNo.trim().isEmpty();
        boolean hasStaff = staffId != null && !staffId.trim().isEmpty();
        if (role == UserAccount.Role.Admin && (hasStudent || hasStaff)) throw new IllegalArgumentException("Admin account must not be linked to a student or staff member.");
        if (role == UserAccount.Role.Student && (!hasStudent || hasStaff)) throw new IllegalArgumentException("Student account must have a student number and no staff ID.");
        if ((role == UserAccount.Role.Staff || role == UserAccount.Role.HoD) && (!hasStaff || hasStudent)) throw new IllegalArgumentException("Staff/HoD account must have a staff ID and no student number.");
    }

    private static boolean sameAssessment(RoomAllocation a, String courseCode, RoomAllocation.AssessmentType type, LocalDate date, LocalTime start, LocalTime end) {
        return a.getCourseUnit().equalsIgnoreCase(courseCode) && a.getAssessmentType() == type && a.getDate().equals(date) && a.getStartTime().equals(start) && a.getEndTime().equals(end);
    }

    private static String key(String course, RoomAllocation.AssessmentType type, LocalDate date, LocalTime start, LocalTime end) {
        return course + "|" + type + "|" + date + "|" + start + "|" + end;
    }

    private static int roomCapacity(String roomId) {
        return ROOMS.stream().filter(r -> r.getRoomId().equalsIgnoreCase(roomId)).map(Room::getCapacity).findFirst().orElse(0);
    }

    private static String roomName(String roomId) {
        return ROOMS.stream().filter(r -> r.getRoomId().equalsIgnoreCase(roomId)).map(Room::getRoomName).findFirst().orElse(roomId);
    }

    private static String studentName(String studentNo) {
        return STUDENTS.stream().filter(s -> s.getStudentNo().equalsIgnoreCase(studentNo)).map(Student::getName).findFirst().orElse(studentNo);
    }

    private static String toSeatLabel(int n) {
        int zero = n - 1;
        char row = (char) ('A' + (zero / 10));
        int col = (zero % 10) + 1;
        return "" + row + col;
    }

    private static boolean isBlank(String s) { return s == null || s.trim().isEmpty(); }

    private static Student copy(Student s) { return new Student(s.getStudentNo(), s.getRegistrationNo(), s.getName(), s.getDateOfBirth(), s.getGender(), s.getNationality()); }
    private static Staff copy(Staff s) { return new Staff(s.getStaffId(), s.getName(), s.getRank(), s.getDateOfBirth(), s.getGender(), s.getDeptId()); }
    private static Department copy(Department d) { return new Department(d.getDeptId(), d.getName(), d.getHodStaffId()); }
    private static CourseUnit copy(CourseUnit c) { return new CourseUnit(c.getCode(), c.getName(), c.getCreditUnits(), c.getHomeDept()); }
    private static Room copy(Room r) { return new Room(r.getRoomId(), r.getRoomName(), r.getCapacity()); }
    private static RoomAllocation copy(RoomAllocation a) { return new RoomAllocation(a.getAllocationId(), a.getRoomId(), a.getCourseUnit(), a.getDate(), a.getStartTime(), a.getEndTime(), a.getAssessmentType()); }
}
