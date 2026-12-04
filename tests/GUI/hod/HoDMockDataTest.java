package GUI.hod;

import javax.swing.RowFilter;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.util.List;

public final class HoDMockDataTest {
    private HoDMockDataTest() { }

    public static void main(String[] args) {
        HoDMockData data = new HoDMockData("Demo HoD", "Demo Department");
        verifyStaffSearch();
        verifyAssignmentActions(data);
        verifyTimetable(data);
        verifyResults(data);
        verifyRoomAllocations(data);
        System.out.println("HoD mock-data checks passed.");
    }

    private static void verifyStaffSearch() {
        DefaultTableModel model = new DefaultTableModel(
                new Object[][]{{"S001", "Dr. Peter Ondieki"}, {"S002", "Dr. Alice Kemunto"}},
                new Object[]{"Staff Id", "Name"});
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
        sorter.setRowFilter(DepartmentStaffPanel.staffSearchFilter("  alice "));
        check(sorter.getViewRowCount() == 1, "staff search should match case-insensitively");
        sorter.setRowFilter(DepartmentStaffPanel.staffSearchFilter("Search staff..."));
        check(sorter.getViewRowCount() == 2, "placeholder should not filter staff");
    }

    private static void verifyAssignmentActions(HoDMockData data) {
        HoDMockData.CourseUnit unassigned = unit(data, "COMP 309");
        check(data.addAssignment(unassigned, "Dr. Alice Kemunto", "2026/2027", 1), "assignment add");
        check(!data.addAssignment(unassigned, "Mr. John Omondi", "2026/2027", 1), "duplicate assignment rejection");
        check(data.updateAssignment(5, unassigned, "Mr. John Omondi", "2026/2027", 2), "assignment update");
        check(data.findAssignment(5).semester == 2, "updated assignment values");
        check(data.removeAssignment(5), "assignment removal");
        check(!data.removeAssignment(5), "removing a missing assignment");
    }

    private static void verifyTimetable(HoDMockData data) {
        List<HoDMockData.TimetableEntry> cats = data.timetableFor("CAT");
        check(cats.size() == 2, "CAT filter");
        check("2026-12-05".equals(cats.get(0).date) && "2026-12-07".equals(cats.get(1).date),
                "CAT dates should follow the current date and precede final exams");
        check(data.timetableFor("Final Exam").size() == 4, "final exam filter");
        check(data.timetableFor("All papers").size() == 6, "all papers filter");
    }

    private static void verifyResults(HoDMockData data) {
        List<HoDMockData.ResultRow> rows = data.resultsFor(unit(data, "COMP 301"));
        int total = 0;
        int highest = Integer.MIN_VALUE;
        int lowest = Integer.MAX_VALUE;
        for (HoDMockData.ResultRow row : rows) {
            total += row.total();
            highest = Math.max(highest, row.total());
            lowest = Math.min(lowest, row.total());
        }
        check(rows.size() == 4, "result row count");
        check(Math.abs((double) total / rows.size() - 79.75) < 0.001, "average total");
        check(highest == 93 && lowest == 67, "highest and lowest totals");
        check(data.resultsFor(unit(data, "COMP 309")).isEmpty(), "course without sample results");
    }

    private static void verifyRoomAllocations(HoDMockData data) {
        HoDMockData.RoomAllocation allocation = data.allocationFor(unit(data, "COMP 305"));
        check(allocation != null, "allocated course should be available");
        check(allocation.capacity == 40 && allocation.students.size() == 4, "seat list and room capacity");
        check(data.allocationFor(unit(data, "COMP 301")) == null, "course without an allocation");
        check(data.allocationFor(null) == null, "missing course selection");
    }

    private static HoDMockData.CourseUnit unit(HoDMockData data, String code) {
        for (HoDMockData.CourseUnit unit : data.courseUnits) {
            if (unit.code.equals(code)) return unit;
        }
        throw new AssertionError("Missing course unit " + code);
    }

    private static void check(boolean condition, String description) {
        if (!condition) throw new AssertionError(description);
    }
}
