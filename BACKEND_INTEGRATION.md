# BACKEND_INTEGRATION.md

# ResultsHub – Backend Integration Contract

**Project:** Student Results Management System  
**Institution:** Kisii University  
**Technology:** Java, Java Swing, MySQL, JDBC  
**Purpose:** Shared backend development and integration reference  
**Developers:** Kevin, Maina and Caleb

---

## 1. Purpose of This Document

This document defines the common backend architecture and coding conventions for all three developers.

Every developer and their AI coding assistant must follow these specifications when implementing the assigned modules.

The objectives are to:

- Ensure all entity classes use consistent attributes and data types.
- Standardize constructors and method signatures.
- Prevent duplicate or incompatible implementations.
- Ensure all services use the same database connection.
- Standardize UUID conversion between Java and MySQL.
- Ensure all modules integrate without unnecessary modifications.
- Minimize integration errors and save development time.

**Important:** The existing `database/schema.sql` is the source of truth for database table names, column names, primary keys, foreign keys and constraints. Do not independently redesign the schema.

---

# 2. Project Architecture

The application follows this structure:

```text
ResultsHub/
│
├── config/
│   └── DBConnection.java
│
├── database/
│   └── schema.sql
│
├── entity/
│   ├── Student.java
│   ├── Staff.java
│   ├── Department.java
│   ├── CourseUnit.java
│   ├── StudentRegistration.java
│   ├── Results.java
│   ├── TeachingAssignment.java
│   ├── Complaint.java
│   ├── Room.java
│   ├── RoomAllocation.java
│   ├── SeatAllocation.java
│   └── UserAccount.java
│
├── services/
│   ├── AuthenticationService.java
│   ├── ResultService.java
│   ├── TeachingAssignmentService.java
│   ├── ComplaintService.java
│   ├── AdminManagementService.java
│   ├── TimetableService.java
│   └── SeatAllocationService.java
│
├── GUI/
│
├── tests/
│
└── BACKEND_INTEGRATION.md
```

The exact existing directory and filename conventions should be preserved. Correct existing spelling inconsistencies consistently rather than creating duplicate classes.

## 3. Common Coding Standards

All developers must follow these rules:

1. Use Java 8-compatible language features unless the team explicitly agrees otherwise.
2. Use the existing MySQL database and schema.
3. Use `config.DBConnection` for database connectivity.
4. Use `PreparedStatement` for database queries.
5. Use try-with-resources for JDBC resources.
6. Use `LocalDate` for dates, `LocalTime` for times and `LocalDateTime` for date-time values in Java entities.
7. Use `BigDecimal` for decimal marks and other precision-sensitive numeric values.
8. Use `String` for UUID identifiers in entity classes and service method parameters.
9. Convert UUID strings to `byte[]` only at the JDBC boundary.
10. Handle database exceptions appropriately.
11. Do not hardcode database credentials.
12. Do not create duplicate entity, service or database connection classes.
13. Do not introduce new tables without team approval.
14. Do not leave placeholder methods for required functionality.

Use standard Java naming conventions:

- Classes: `StudentRegistration`
- Methods: `registerStudent()`
- Variables: `studentId`
- Constants: `MAX_MARKS`

---

# 4. UUID CONVERSION STRATEGY

This is one of the most important integration decisions.

The database stores UUID primary keys using:

```sql
BINARY(16)
```

Java will represent UUIDs as:

```java
String
```

For example:

```java
String studentId = UUID.randomUUID().toString();
```

All entity classes and service method parameters must use String UUIDs.

Conversion must happen only when interacting with the database.

## 4.1 Standard UUID utility

Create one shared utility class:

`utils/UUIDUtils.java`

All developers must use this utility instead of implementing their own UUID conversion logic.

```java
package utils;

import java.nio.ByteBuffer;
import java.util.UUID;

public final class UUIDUtils {

    private UUIDUtils() {
    }

    public static String generateUUID() {
        return UUID.randomUUID().toString();
    }

    public static byte[] toBytes(String uuidString) {
        UUID uuid = UUID.fromString(uuidString);

        ByteBuffer buffer = ByteBuffer.allocate(16);

        buffer.putLong(uuid.getMostSignificantBits());
        buffer.putLong(uuid.getLeastSignificantBits());

        return buffer.array();
    }

    public static String fromBytes(byte[] bytes) {

        if (bytes == null || bytes.length != 16) {
            throw new IllegalArgumentException(
                "UUID must contain exactly 16 bytes"
            );
        }

        ByteBuffer buffer = ByteBuffer.wrap(bytes);

        long mostSignificant = buffer.getLong();
        long leastSignificant = buffer.getLong();

        return new UUID(
            mostSignificant,
            leastSignificant
        ).toString();
    }
}
```

## 4.2 Using UUIDs in JDBC

When inserting:

```java
String studentId = UUIDUtils.generateUUID();

preparedStatement.setBytes(
    1,
    UUIDUtils.toBytes(studentId)
);
```

When retrieving:

```java
String studentId = UUIDUtils.fromBytes(
    resultSet.getBytes("studentNo")
);
```

When querying:

```java
preparedStatement.setBytes(
    1,
    UUIDUtils.toBytes(studentId)
);
```

**Important database compatibility rule:**

This conversion uses the standard UUID byte order and must correspond to MySQL:

```sql
UUID_TO_BIN(uuidString, 0)
BIN_TO_UUID(uuidColumn, 0)
```

Do not use the byte-swapped form with flag `1`.

Before integrating existing records, verify that the current project stores UUIDs using this same byte order. Do not silently change the representation of existing IDs.

---

# 5. ENTITY DEFINITIONS

All entity classes should have:

- A no-argument constructor.
- A full constructor.
- Getters and setters.
- Appropriate validation where applicable.
- Consistent String UUID identifiers.

The following fields define the shared Java entity contract.

## 5.1 Student.java

**Owner: Kevin**

Database table: `Student`

| Java field | Java type | Database column |
|---|---|---|
| studentNo | String | studentNo |
| registrationNo | String | registrationNo |
| name | String | name |
| dateOfBirth | LocalDate | dateOfBirth |
| gender | String | gender |
| nationality | String | nationality |

Required constructors:

```java
public Student();

public Student(
    String studentNo,
    String registrationNo,
    String name,
    LocalDate dateOfBirth,
    String gender,
    String nationality
);
```

## 5.2 CourseUnit.java

**Owner: Kevin**

Database table: `CourseUnit`

| Java field | Java type | Database column |
|---|---|---|
| code | String | code |
| unitCode | String | unitCode |
| name | String | name |
| creditUnits | int | creditUnits |
| homeDept | String | homeDept |

Required constructors:

```java
public CourseUnit();

public CourseUnit(
    String code,
    String unitCode,
    String name,
    int creditUnits,
    String homeDept
);
```

## 5.3 StudentRegistration.java

**Owner: Kevin**

Database table: `StudentRegistration`

| Java field | Java type | Database column |
|---|---|---|
| registrationId | String | registrationId |
| studentNo | String | studentNo |
| courseCode | String | courseCode |
| academicYear | String | academicYear |
| semester | int | semester |

Required constructors:

```java
public StudentRegistration();

public StudentRegistration(
    String registrationId,
    String studentNo,
    String courseCode,
    String academicYear,
    int semester
);
```

## 5.4 Results.java

**Owner: Kevin**

Database table: `Results`

| Java field | Java type | Database column |
|---|---|---|
| resultId | String | resultId |
| registrationId | String | registrationId |
| courseWork | BigDecimal | courseWork |
| exam | BigDecimal | exam |

Required constructors:

```java
public Results();

public Results(
    String resultId,
    String registrationId,
    BigDecimal courseWork,
    BigDecimal exam
);
```

The weighted total and grade should be calculated by the application. They are not separate stored columns in the current schema.

## 5.5 Staff.java

**Owner: Maina**

Database table: `Staff`

| Java field | Java type | Database column |
|---|---|---|
| staffId | String | staffId |
| staffNumber | String | staffNumber |
| name | String | name |
| rank | String | rank |
| dateOfBirth | LocalDate | dateofBirth |
| gender | String | gender |
| deptId | String | deptId |

Required constructors:

```java
public Staff();

public Staff(
    String staffId,
    String staffNumber,
    String name,
    String rank,
    LocalDate dateOfBirth,
    String gender,
    String deptId
);
```

## 5.6 Department.java

**Owner: Maina**

Database table: `Department`

| Java field | Java type | Database column |
|---|---|---|
| deptId | String | DeptId |
| name | String | name |
| hod | String | hod |

Required constructors:

```java
public Department();

public Department(
    String deptId,
    String name,
    String hod
);
```

The HOD field is nullable because a department may initially have no assigned HOD.

## 5.7 TeachingAssignment.java

**Owner: Maina**

Database table: `TeachingAssignment`

| Java field | Java type | Database column |
|---|---|---|
| assignmentId | String | assignmentId |
| staffId | String | staffId |
| courseCode | String | courseCode |
| academicYear | String | academicYear |
| semester | int | semester |

Required constructors:

```java
public TeachingAssignment();

public TeachingAssignment(
    String assignmentId,
    String staffId,
    String courseCode,
    String academicYear,
    int semester
);
```

## 5.8 Complaint.java

**Owner: Maina**

Database table: `Complaint`

| Java field | Java type | Database column |
|---|---|---|
| complaintId | String | complaintId |
| registrationId | String | registrationId |
| complaintDescription | String | complaintDescription |
| response | String | response |
| status | String | status |
| dateSubmitted | LocalDateTime | dateSubmitted |

Required constructors:

```java
public Complaint();

public Complaint(
    String complaintId,
    String registrationId,
    String complaintDescription,
    String response,
    String status,
    LocalDateTime dateSubmitted
);
```

Use `PENDING` as the initial status, consistent with the database default.

## 5.9 Room.java

**Owner: Caleb**

Database table: `Room`

| Java field | Java type | Database column |
|---|---|---|
| roomId | String | roomId |
| roomName | String | roomName |
| capacity | int | capacity |

Required constructors:

```java
public Room();

public Room(
    String roomId,
    String roomName,
    int capacity
);
```

## 5.10 RoomAllocation.java

**Owner: Caleb**

Database table: `RoomAllocation`

| Java field | Java type | Database column |
|---|---|---|
| allocationId | String | allocationId |
| roomId | String | roomId |
| courseUnit | String | courseUnit |
| date | LocalDate | date |
| startTime | LocalTime | startTime |
| endTime | LocalTime | endTime |
| assessmentType | String | assessmentType |

Required constructors:

```java
public RoomAllocation();

public RoomAllocation(
    String allocationId,
    String roomId,
    String courseUnit,
    LocalDate date,
    LocalTime startTime,
    LocalTime endTime,
    String assessmentType
);
```

## 5.11 SeatAllocation.java

**Owner: Caleb**

Database table: `SeatAllocation`

| Java field | Java type | Database column |
|---|---|---|
| seatAllocationId | String | seatAllocationId |
| studentNo | String | studentNo |
| allocationId | String | allocationId |
| seatNumber | String | seatNumber |

Required constructors:

```java
public SeatAllocation();

public SeatAllocation(
    String seatAllocationId,
    String studentNo,
    String allocationId,
    String seatNumber
);
```

## 5.12 UserAccount.java

**Shared dependency – Existing implementation**

Database table: `UserAccount`

Do not create a duplicate UserAccount entity.

The existing class contains:

- userId
- username
- passwordHash
- role
- staffId
- studentNo
- mustChangePassword
- isActive

Continue using the existing implementation and coordinate changes with the project leader.

---

# 6. SERVICE METHOD CONTRACTS

The following public methods are the agreed starting interfaces.

Developers should implement these methods with actual MySQL operations.

Use `List` for multiple records and `Optional` for single records that may not exist.

Use the existing project conventions if an equivalent method already exists.

## 6.1 ResultService.java

**Owner: Kevin**

```java
public class ResultService {

    public Optional<Student> getStudentById(String studentId);

    public Optional<Student> getStudentByRegistrationNo(
        String registrationNo
    );

    public List<CourseUnit> getAllCourseUnits();

    public Optional<CourseUnit> getCourseUnitById(
        String courseCode
    );

    public boolean registerStudent(
        String studentId,
        String courseCode,
        String academicYear,
        int semester
    );

    public List<StudentRegistration> getStudentRegistrations(
        String studentId
    );

    public List<StudentRegistration> getRegistrationsByCourse(
        String courseCode,
        String academicYear,
        int semester
    );

    public boolean recordResult(
        String registrationId,
        BigDecimal courseWork,
        BigDecimal exam
    );

    public boolean updateResult(
        String registrationId,
        BigDecimal courseWork,
        BigDecimal exam
    );

    public Optional<Results> getResultByRegistration(
        String registrationId
    );

    public List<Results> getResultsByStudent(
        String studentId
    );

    public BigDecimal calculateTotal(
        BigDecimal courseWork,
        BigDecimal exam
    );

    public String calculateGrade(BigDecimal total);

}
```

Additional requirements:

- Validate marks between 0 and 100.
- Prevent duplicate registrations.
- Prevent duplicate result records.
- Enforce student ownership when retrieving results.
- Verify lecturer teaching assignments before allowing result entry or updates.

The last authorization check must use Maina's TeachingAssignment functionality or an agreed shared authorization method.

## 6.2 TeachingAssignmentService.java

**Owner: Maina**

```java
public class TeachingAssignmentService {

    public boolean assignLecturer(
        String staffId,
        String courseCode,
        String academicYear,
        int semester
    );

    public boolean updateAssignment(
        String assignmentId,
        String staffId,
        String courseCode,
        String academicYear,
        int semester
    );

    public boolean deleteAssignment(String assignmentId);

    public List<TeachingAssignment> getAllAssignments();

    public List<TeachingAssignment> getAssignmentsByLecturer(
        String staffId
    );

    public List<TeachingAssignment> getAssignmentsByCourse(
        String courseCode
    );

    public List<TeachingAssignment> getAssignmentsByAcademicPeriod(
        String academicYear,
        int semester
    );

    public boolean isLecturerAssigned(
        String staffId,
        String courseCode,
        String academicYear,
        int semester
    );

}
```

Additional requirements:

- Validate staff and course unit existence.
- Prevent duplicate assignments.
- Verify lecturer permissions before sensitive operations.

## 6.3 ComplaintService.java

**Owner: Maina**

```java
public class ComplaintService {

    public boolean submitComplaint(
        String registrationId,
        String description
    );

    public List<Complaint> getComplaintsByStudent(
        String studentId
    );

    public List<Complaint> getComplaintsByLecturer(
        String staffId
    );

    public List<Complaint> getPendingComplaints();

    public Optional<Complaint> getComplaintById(
        String complaintId
    );

    public boolean respondToComplaint(
        String complaintId,
        String staffId,
        String response
    );

    public boolean updateComplaintStatus(
        String complaintId,
        String status
    );

}
```

Additional requirements:

- Verify that a complaint belongs to the relevant student.
- Verify that the lecturer is assigned to the relevant course unit.
- Do not allow unauthorized complaint responses.
- Use sensible complaint statuses consistent with the existing implementation.

## 6.4 AdminManagementService.java

**Owner: Maina**

```java
public class AdminManagementService {

    public boolean createStaff(Staff staff);

    public boolean updateStaff(Staff staff);

    public List<Staff> getAllStaff();

    public Optional<Staff> getStaffById(String staffId);

    public boolean createDepartment(Department department);

    public boolean updateDepartment(Department department);

    public List<Department> getAllDepartments();

    public boolean assignHOD(
        String departmentId,
        String staffId
    );

    public boolean createStaffAccount(
        String staffId,
        String username,
        String initialPassword
    );

}
```

Additional requirements:

- Reuse UserAccount and AuthenticationService.
- Store passwords using the existing BCrypt implementation.
- Enforce first-login password change.
- Do not implement self-registration.

## 6.5 TimetableService.java

**Owner: Caleb**

```java
public class TimetableService {

    public boolean createRoom(Room room);

    public boolean updateRoom(Room room);

    public List<Room> getAllRooms();

    public Optional<Room> getRoomById(String roomId);

    public boolean createRoomAllocation(
        RoomAllocation allocation
    );

    public boolean updateRoomAllocation(
        RoomAllocation allocation
    );

    public boolean deleteRoomAllocation(
        String allocationId
    );

    public List<RoomAllocation> getAllAllocations();

    public List<RoomAllocation> getAllocationsByDate(
        LocalDate date
    );

    public List<RoomAllocation> getAllocationsByRoom(
        String roomId
    );

    public List<RoomAllocation> getAllocationsByCourse(
        String courseCode
    );

    public boolean hasRoomConflict(
        String roomId,
        LocalDate date,
        LocalTime startTime,
        LocalTime endTime
    );

}
```

Additional requirements:

- Start time must be before end time.
- Reject overlapping room allocations.
- Validate room and course unit existence.
- Validate room capacity.
- Discuss multi-room assessment grouping with Kevin before making schema changes.

## 6.6 SeatAllocationService.java

**Owner: Caleb**

```java
public class SeatAllocationService {

    public boolean allocateSeat(
        String studentId,
        String allocationId,
        String seatNumber
    );

    public boolean allocateSeats(
        List<SeatAllocation> allocations
    );

    public List<SeatAllocation> getAllocationsByRoom(
        String allocationId
    );

    public Optional<SeatAllocation> getStudentSeat(
        String studentId,
        String allocationId
    );

    public int getAvailableSeats(String allocationId);

    public boolean isStudentRegistered(
        String studentId,
        String courseCode
    );

}
```

Additional requirements:

- Verify student registration before seat allocation.
- Prevent duplicate seat numbers within one room allocation.
- Prevent duplicate student allocations within one room allocation.
- Do not exceed room capacity.
- Use transactions for bulk allocation.
- Roll back failed bulk operations.

---

# 7. MARK CALCULATION AND GRADING POLICY

The agreed assessment weighting is:

- Coursework: 30%
- Examination: 70%

Store the raw marks out of 100 in the existing `courseWork` and `exam` columns.

Calculate the weighted total as:

```java
total = (courseWork * 0.30) + (exam * 0.70);
```

Grade boundaries:

| Grade | Weighted total |
|---|---:|
| A | 70–100 |
| B | 60–69.99 |
| C | 50–59.99 |
| D | 40–49.99 |
| F | Below 40 |

Use `BigDecimal` and appropriate rounding for calculations.

The total and grade are calculated values; do not add database columns for them without approval.

---

# 8. DATABASE CONNECTION CONTRACT

All developers must use:

```java
import config.DBConnection;
```

Use the existing connection provider and its actual method signature.

Example JDBC pattern:

```java
try (Connection connection = DBConnection.getConnection()) {

    String sql = "SELECT * FROM Student WHERE studentNo = ?";

    try (PreparedStatement statement =
             connection.prepareStatement(sql)) {

        statement.setBytes(
            1,
            UUIDUtils.toBytes(studentId)
        );

        try (ResultSet resultSet = statement.executeQuery()) {

            if (resultSet.next()) {
                // Map database record to entity
            }
        }
    }

} catch (SQLException e) {
    throw new RuntimeException(
        "Database operation failed",
        e
    );
}
```

This is an illustration. Use the actual method name and exception conventions in the existing `DBConnection.java`.

Never create a second connection implementation.

---

# 9. AUTHORIZATION AND SECURITY

All services must enforce the following rules:

| Role | Permissions |
|---|---|
| ADMIN | Manage system accounts and administrative records |
| STUDENT | View own registrations, results and complaints; submit complaints |
| STAFF | Manage academic operations for assigned course units |
| HOD | Access authorized departmental academic operations |

Important security requirements:

- Never trust student or staff IDs supplied by the GUI without checking the authenticated account.
- A student must not access another student's results or complaints.
- A lecturer must not enter or update results for an unassigned course unit.
- A lecturer must not respond to complaints outside their assigned course units.
- Administrative operations must require appropriate authorization.
- Continue using the existing AuthenticationService.
- Do not create a second authentication implementation.

Authorization must be enforced in backend services, not just by hiding GUI buttons.

---

# 10. MODULE OWNERSHIP

| Developer | Assigned module | Main files |
|---|---|---|
| Kevin | Student Registration and Results | Student, CourseUnit, StudentRegistration, Results, ResultService |
| Maina | Staff, Departments, Teaching Assignments and Complaints | Staff, Department, TeachingAssignment, Complaint and three services |
| Caleb | Rooms, Timetable and Seat Allocation | Room, RoomAllocation, SeatAllocation and two services |

Shared responsibilities:

- UUIDUtils: agree on and use one shared implementation.
- DBConnection: use existing implementation.
- UserAccount: reuse existing implementation.
- AuthenticationService: maintain and integrate existing implementation.
- Authorization: enforce permissions in all modules.
- Integration testing: all three developers.

---

# 11. IMPORTANT INTEGRATION DEPENDENCIES

Some modules depend on classes implemented by other developers.

| Dependency | Developer responsible |
|---|---|
| Student and StudentRegistration | Kevin |
| CourseUnit | Kevin |
| Staff and Department | Maina |
| TeachingAssignment | Maina |
| RoomAllocation | Caleb |
| SeatAllocation | Caleb |
| UserAccount and AuthenticationService | Existing shared implementation |

Before integration:

1. Agree on the public constructors and method signatures in this document.
2. Do not create duplicate copies of entities just because another module is incomplete.
3. If a dependency is not yet available, implement against the agreed interface and coordinate integration.
4. Avoid modifying another developer's files without communicating.
5. Report any required changes to this contract to the group.

---

# 12. TESTING REQUIREMENTS

Each developer must test their own module.

### Kevin
- Student retrieval.
- Course unit retrieval.
- Successful registration.
- Duplicate registration rejection.
- Valid and invalid marks.
- Result creation and updating.
- Correct weighted total and grade.
- Student-specific result retrieval.
- Unauthorized result access rejection.

### Maina
- Staff creation and retrieval.
- Department creation and retrieval.
- HOD assignment.
- Teaching assignment creation.
- Duplicate assignment rejection.
- Complaint submission.
- Complaint retrieval by student.
- Complaint retrieval by lecturer.
- Authorized complaint response.
- Unauthorized complaint response rejection.
- Staff account creation.

### Caleb
- Room creation and retrieval.
- Capacity validation.
- Room allocation.
- Overlapping schedule rejection.
- Valid non-overlapping schedule.
- Student registration eligibility.
- Successful seat allocation.
- Duplicate seat rejection.
- Capacity exceeded rejection.
- Bulk allocation transaction rollback.

### All developers
- Compile the application source.
- Verify database connectivity.
- Verify UUID insertion and retrieval.
- Test foreign key relationships.
- Verify that existing authentication still works.
- Report all remaining errors.

---

# 13. FINAL IMPLEMENTATION RULES

Since development time is limited:

1. Implement the assigned functionality directly.
2. Avoid unnecessary architectural redesign.
3. Avoid lengthy reports that delay implementation.
4. Do not wait for another developer to finish before implementing independent functionality.
5. Communicate genuine blockers immediately.
6. Commit changes in separate, clearly named commits.
7. Do not commit private database credentials.
8. Do not claim functionality is complete until it has been tested.
9. Preserve existing working functionality.
10. Prioritize integration and a working end-to-end demonstration.

## Final objective

Deliver one integrated ResultsHub backend in which:

- Students can be registered for course units.
- Lecturers can be assigned to course units.
- Results can be recorded, calculated and viewed securely.
- Students can submit complaints and lecturers can respond.
- Examination rooms can be allocated.
- Timetables can be managed without room conflicts.
- Students can receive examination seats.
- Administrators can manage the necessary staff and system accounts.
- All modules operate using the same MySQL database and consistent UUID handling.

**This document is the shared backend integration contract for Kevin, Maina and Caleb. All three developers and their AI coding assistants must follow it.**