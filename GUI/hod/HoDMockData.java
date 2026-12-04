package GUI.hod;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

final class HoDMockData {
    final String hodName;
    final String departmentName;

    final List<StaffMember> staff = new ArrayList<>();
    final List<CourseUnit> courseUnits = new ArrayList<>();
    final List<TeachingAssignment> assignments = new ArrayList<>();
    final List<TimetableEntry> timetable = new ArrayList<>();
    final List<ResultRow> results = new ArrayList<>();
    final List<RoomAllocation> roomAllocations = new ArrayList<>();
    final String resultCourseCode = "COMP 301";

    HoDMockData(String hodName, String departmentName) {
        this.hodName = hodName;
        this.departmentName = departmentName;

        staff.add(new StaffMember("S004", "Prof. Grace Nyaboke", "Professor", "F", "Head of Department"));
        staff.add(new StaffMember("S001", "Dr. Peter Ondieki", "Senior Lecturer", "M", "Lecturer"));
        staff.add(new StaffMember("S002", "Dr. Alice Kemunto", "Lecturer", "F", "Lecturer"));
        staff.add(new StaffMember("S003", "Mr. John Omondi", "Assistant Lecturer", "M", "Lecturer"));

        courseUnits.add(new CourseUnit("COMP 301", "Database Systems", "3"));
        courseUnits.add(new CourseUnit("COMP 303", "Operating Systems", "3"));
        courseUnits.add(new CourseUnit("COMP 305", "Object Oriented Programming II", "3"));
        courseUnits.add(new CourseUnit("COMP 307", "Software Engineering", "3"));
        courseUnits.add(new CourseUnit("COMP 309", "Computer Networks", "3"));

        assignments.add(new TeachingAssignment(1, courseUnits.get(0), "Dr. Alice Kemunto", "2026/2027", 1));
        assignments.add(new TeachingAssignment(2, courseUnits.get(1), "Mr. John Omondi", "2026/2027", 1));
        assignments.add(new TeachingAssignment(3, courseUnits.get(2), "Dr. Peter Ondieki", "2026/2027", 1));
        assignments.add(new TeachingAssignment(4, courseUnits.get(3), "Dr. Peter Ondieki", "2026/2027", 1));

        timetable.add(new TimetableEntry(courseUnits.get(0), "Dr. Alice Kemunto", "2026-12-05", "10:00", "Hall B", "CAT"));
        timetable.add(new TimetableEntry(courseUnits.get(2), "Dr. Peter Ondieki", "2026-12-07", "11:00", "Lab 1", "CAT"));
        timetable.add(new TimetableEntry(courseUnits.get(0), "Dr. Alice Kemunto", "2026-12-12", "14:00", "Hall A", "Final Exam"));
        timetable.add(new TimetableEntry(courseUnits.get(1), "Mr. John Omondi", "2026-12-15", "09:00", "Hall A", "Final Exam"));
        timetable.add(new TimetableEntry(courseUnits.get(2), "Dr. Peter Ondieki", "2026-12-10", "09:00", "Lab 1", "Final Exam"));
        timetable.add(new TimetableEntry(courseUnits.get(3), "Dr. Peter Ondieki", "2026-12-16", "14:00", "Lab 2", "Final Exam"));

        results.add(new ResultRow("1001", "CS/2023/0456", "Jane Achieng", 24, 61));
        results.add(new ResultRow("1002", "CS/2023/0457", "Brian Otieno", 20, 54));
        results.add(new ResultRow("1003", "CS/2023/0458", "Mary Wanjiru", 27, 66));
        results.add(new ResultRow("1004", "CS/2023/0459", "Kevin Mwangi", 18, 49));

        roomAllocations.add(new RoomAllocation(courseUnits.get(2), "Lab 1", "2026-12-10", "09:00", 40,
                List.of(
                        new SeatAssignment("1001", "CS/2023/0456", "Jane Achieng", "Lab 1", "1"),
                        new SeatAssignment("1002", "CS/2023/0457", "Brian Otieno", "Lab 1", "2"),
                        new SeatAssignment("1003", "CS/2023/0458", "Mary Wanjiru", "Lab 1", "3"),
                        new SeatAssignment("1004", "CS/2023/0459", "Kevin Mwangi", "Lab 1", "4")
                )));
    }

    List<String> lecturerNames() {
        List<String> names = new ArrayList<>();
        for (StaffMember member : staff) {
            if (!"Head of Department".equals(member.role)) {
                names.add(member.name);
            }
        }
        return Collections.unmodifiableList(names);
    }

    String lecturerFor(CourseUnit unit) {
        for (TeachingAssignment assignment : assignments) {
            if (assignment.courseUnit.code.equals(unit.code)) {
                return assignment.lecturer;
            }
        }
        return "Not assigned";
    }

    int unitsTaughtBy(String lecturerName) {
        List<String> assignedCodes = new ArrayList<>();
        for (TeachingAssignment assignment : assignments) {
            if (assignment.lecturer.equals(lecturerName) && !assignedCodes.contains(assignment.courseUnit.code)) {
                assignedCodes.add(assignment.courseUnit.code);
            }
        }
        return assignedCodes.size();
    }

    TeachingAssignment findAssignment(int id) {
        for (TeachingAssignment assignment : assignments) {
            if (assignment.id == id) {
                return assignment;
            }
        }
        return null;
    }

    boolean hasAssignment(CourseUnit unit, String year, int semester, int exceptId) {
        for (TeachingAssignment assignment : assignments) {
            if (assignment.id != exceptId
                    && assignment.courseUnit.code.equals(unit.code)
                    && assignment.academicYear.equals(year)
                    && assignment.semester == semester) {
                return true;
            }
        }
        return false;
    }

    boolean addAssignment(CourseUnit unit, String lecturer, String academicYear, int semester) {
        if (hasAssignment(unit, academicYear, semester, -1)) {
            return false;
        }
        assignments.add(new TeachingAssignment(nextAssignmentId(), unit, lecturer, academicYear, semester));
        return true;
    }

    boolean updateAssignment(int id, CourseUnit unit, String lecturer, String academicYear, int semester) {
        TeachingAssignment assignment = findAssignment(id);
        if (assignment == null || hasAssignment(unit, academicYear, semester, id)) {
            return false;
        }
        assignment.courseUnit = unit;
        assignment.lecturer = lecturer;
        assignment.academicYear = academicYear;
        assignment.semester = semester;
        return true;
    }

    boolean removeAssignment(int id) {
        return assignments.removeIf(assignment -> assignment.id == id);
    }

    RoomAllocation allocationFor(CourseUnit unit) {
        if (unit == null) return null;
        for (RoomAllocation allocation : roomAllocations) {
            if (allocation.courseUnit.code.equals(unit.code)) {
                return allocation;
            }
        }
        return null;
    }

    List<TimetableEntry> timetableFor(String category) {
        List<TimetableEntry> entries = new ArrayList<>();
        for (TimetableEntry entry : timetable) {
            if ("All papers".equals(category) || entry.category.equals(category)) {
                entries.add(entry);
            }
        }
        return Collections.unmodifiableList(entries);
    }

    List<ResultRow> resultsFor(CourseUnit unit) {
        if (unit == null || !unit.code.equals(resultCourseCode)) {
            return Collections.emptyList();
        }
        return Collections.unmodifiableList(results);
    }

    int nextAssignmentId() {
        int nextId = 1;
        for (TeachingAssignment assignment : assignments) {
            nextId = Math.max(nextId, assignment.id + 1);
        }
        return nextId;
    }

    static final class StaffMember {
        final String id;
        final String name;
        final String rank;
        final String gender;
        final String role;

        StaffMember(String id, String name, String rank, String gender, String role) {
            this.id = id;
            this.name = name;
            this.rank = rank;
            this.gender = gender;
            this.role = role;
        }
    }

    static final class CourseUnit {
        final String code;
        final String name;
        final String creditUnits;

        CourseUnit(String code, String name, String creditUnits) {
            this.code = code;
            this.name = name;
            this.creditUnits = creditUnits;
        }

        @Override
        public String toString() {
            return code + " " + name;
        }
    }

    static final class TeachingAssignment {
        final int id;
        CourseUnit courseUnit;
        String lecturer;
        String academicYear;
        int semester;

        TeachingAssignment(int id, CourseUnit courseUnit, String lecturer, String academicYear, int semester) {
            this.id = id;
            this.courseUnit = courseUnit;
            this.lecturer = lecturer;
            this.academicYear = academicYear;
            this.semester = semester;
        }
    }

    static final class TimetableEntry {
        final CourseUnit courseUnit;
        final String lecturer;
        final String date;
        final String startTime;
        final String room;
        final String category;

        TimetableEntry(CourseUnit courseUnit, String lecturer, String date, String startTime, String room,
                       String category) {
            this.courseUnit = courseUnit;
            this.lecturer = lecturer;
            this.date = date;
            this.startTime = startTime;
            this.room = room;
            this.category = category;
        }
    }

    static final class ResultRow {
        final String studentNumber;
        final String registrationNumber;
        final String name;
        final int courseWork;
        final int exam;

        ResultRow(String studentNumber, String registrationNumber, String name, int courseWork, int exam) {
            this.studentNumber = studentNumber;
            this.registrationNumber = registrationNumber;
            this.name = name;
            this.courseWork = courseWork;
            this.exam = exam;
        }

        int total() {
            return courseWork + exam;
        }

        String grade() {
            int total = total();
            if (total >= 70) return "A";
            if (total >= 60) return "B";
            if (total >= 50) return "C";
            if (total >= 40) return "D";
            return "E";
        }
    }

    static final class RoomAllocation {
        final CourseUnit courseUnit;
        final String room;
        final String date;
        final String startTime;
        final int capacity;
        final List<SeatAssignment> students;

        RoomAllocation(CourseUnit courseUnit, String room, String date, String startTime, int capacity,
                       List<SeatAssignment> students) {
            this.courseUnit = courseUnit;
            this.room = room;
            this.date = date;
            this.startTime = startTime;
            this.capacity = capacity;
            this.students = new ArrayList<>(students);
        }
    }

    static final class SeatAssignment {
        final String studentNumber;
        final String registrationNumber;
        final String name;
        final String room;
        final String seatNumber;

        SeatAssignment(String studentNumber, String registrationNumber, String name, String room, String seatNumber) {
            this.studentNumber = studentNumber;
            this.registrationNumber = registrationNumber;
            this.name = name;
            this.room = room;
            this.seatNumber = seatNumber;
        }
    }
}
