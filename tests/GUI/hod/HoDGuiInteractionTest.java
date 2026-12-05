package GUI.hod;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.table.TableModel;
import java.awt.Component;
import java.awt.Container;
import java.awt.Window;
import java.lang.reflect.Field;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public final class HoDGuiInteractionTest {
    private HoDGuiInteractionTest() { }

    public static void main(String[] args) throws Exception {
        SwingUtilities.invokeAndWait(HoDGuiInteractionTest::run);
        System.out.println("HoD GUI interaction checks passed.");
    }

    private static void run() {
        HoDDashboard dashboard = new HoDDashboard("QA HoD", "QA Department");
        try {
            verifyNavigationAndBack(dashboard);
            verifyStaffSearch(dashboard);
            verifyUnassignedCourseUnit(dashboard);
            verifyAssignmentActions(dashboard);
            verifyTimetableFilter(dashboard);
            verifyResultsLoading(dashboard);
            verifyRoomAllocationLoading(dashboard);
        } finally {
            dashboard.dispose();
        }
    }

    private static void verifyNavigationAndBack(HoDDashboard dashboard) {
        String[] cards = {"Department Staff", "Department Course Units", "Assign Lecturers",
                "Department Results", "Department Timetable", "Room Allocations"};
        List<Class<? extends HoDPage>> pageTypes = List.of(DepartmentStaffPanel.class,
                DepartmentCourseUnitsPanel.class, AssignLecturersPanel.class,
                DepartmentResultsPanel.class, DepartmentTimetablePanel.class, RoomAllocationsPanel.class);
        String[] headings = {"Department Staff", "Department Course Units", "Assign Lecturers",
                "Department Results", "Department Timetable", "Room Allocations"};

        for (int i = 0; i < cards.length; i++) {
            JButton card = findDashboardCard(dashboard, cards[i]);
            check(card.isFocusable() && card.isFocusPainted(), cards[i] + " keyboard focus");
            card.doClick();

            HoDPage page = find(dashboard, pageTypes.get(i));
            check(page.isVisible(), cards[i] + " navigation");
            check(hasLabel(page, headings[i]), cards[i] + " page title");
            for (JTable table : findAll(page, JTable.class)) {
                checkReadOnly(table);
            }

            JButton back = findButton(page, "Back");
            back.doClick();
            for (HoDPage pageCard : findAll(dashboard, HoDPage.class)) {
                check(!pageCard.isVisible(), cards[i] + " Back navigation");
            }
        }
    }

    private static void verifyStaffSearch(HoDDashboard dashboard) {
        DepartmentStaffPanel page = showPage(dashboard, "Department Staff", DepartmentStaffPanel.class);
        JTextField query = find(page, JTextField.class);
        JTable table = find(page, JTable.class);
        JScrollPane tableScroll = find(page, JScrollPane.class);
        JButton search = findButton(page, "Search");
        int allRowsHeight = tableScroll.getPreferredSize().height;
        check(allRowsHeight < 260, "staff table viewport avoids excessive empty space");

        query.setText("no matching staff member");
        search.doClick();
        check(table.getRowCount() == 0, "staff search no-result state");
        check(tableScroll.getPreferredSize().height < allRowsHeight,
                "staff table viewport contracts for no-result search");
        query.setText("alice");
        check(table.getRowCount() == 1, "case-insensitive staff search");
        query.setText("");
        check(table.getRowCount() == 4, "clearing staff search restores all rows");
        checkReadOnly(table);
        backToDashboard(page);
    }

    private static void verifyUnassignedCourseUnit(HoDDashboard dashboard) {
        DepartmentCourseUnitsPanel page =
                showPage(dashboard, "Department Course Units", DepartmentCourseUnitsPanel.class);
        JTable table = find(page, JTable.class);
        int unassignedRow = -1;
        for (int row = 0; row < table.getRowCount(); row++) {
            if ("Not assigned".equals(table.getValueAt(row, 3))) {
                unassignedRow = row;
                break;
            }
        }
        check(unassignedRow >= 0, "an unassigned course unit is identified");
        Component rendered = table.prepareRenderer(table.getCellRenderer(unassignedRow, 3), unassignedRow, 3);
        check(HoDTheme.UNASSIGNED.equals(rendered.getBackground()), "unassigned course unit highlight");
        checkReadOnly(table);
        backToDashboard(page);
    }

    private static void verifyAssignmentActions(HoDDashboard dashboard) {
        AssignLecturersPanel page = showPage(dashboard, "Assign Lecturers", AssignLecturersPanel.class);
        HoDMockData data = dashboard.getData();
        JTable table = find(page, JTable.class);
        JComboBox<?> unit = findCombo(page, HoDMockData.CourseUnit.class);
        JComboBox<?> lecturer = findCombo(page, String.class);
        JComboBox<?> semester = findCombo(page, Integer.class);
        JTextField year = find(page, JTextField.class);
        JButton assign = findButton(page, "Assign");
        JButton update = findButton(page, "Update");
        JButton remove = findButton(page, "Remove");
        JButton clear = findButton(page, "Clear");
        check(table.getRowCount() == 4, "initial teaching assignments");
        checkReadOnly(table);

        unit.setSelectedItem(course(data, "COMP 309"));
        year.setText("2026/2027");
        semester.setSelectedItem(1);
        assign.doClick();
        check(table.getRowCount() == 5 && data.findAssignment(5) != null, "assignment creation");

        unit.setSelectedItem(course(data, "COMP 309"));
        year.setText("2026/2027");
        semester.setSelectedItem(1);
        clickAndDismiss(assign, "Duplicate assignment", "OK");
        check(table.getRowCount() == 5, "duplicate assignment rejected");

        year.setText("2026-27");
        clickAndDismiss(assign, "Invalid academic year", "OK");
        check(table.getRowCount() == 5, "invalid academic year rejected");

        lecturer.setSelectedItem(null);
        clickAndDismiss(assign, "Invalid assignment", "OK");
        check(table.getRowCount() == 5, "missing lecturer rejected");
        lecturer.setSelectedIndex(0);

        selectAssignment(table, 1);
        unit.setSelectedItem(course(data, "COMP 301"));
        year.setText("2027/2028");
        semester.setSelectedItem(2);
        update.doClick();
        check("2027/2028".equals(data.findAssignment(1).academicYear)
                && data.findAssignment(1).semester == 2, "assignment update");

        selectAssignment(table, 1);
        unit.setSelectedItem(course(data, "COMP 303"));
        year.setText("2026/2027");
        semester.setSelectedItem(1);
        clickAndDismiss(update, "Duplicate assignment", "OK");
        check("COMP 301".equals(data.findAssignment(1).courseUnit.code), "duplicate update rejected");

        year.setText("not a year");
        semester.setSelectedIndex(1);
        clear.doClick();
        check(table.getSelectedRow() == -1, "Clear removes assignment selection");
        check("2026/2027".equals(year.getText()) && Integer.valueOf(1).equals(semester.getSelectedItem()),
                "Clear restores assignment defaults");
        check("COMP 309".equals(((HoDMockData.CourseUnit) unit.getSelectedItem()).code),
                "Clear selects the available course unit");

        selectAssignment(table, 5);
        clickAndDismiss(remove, "Confirm removal", "Yes");
        check(data.findAssignment(5) == null && table.getRowCount() == 4, "assignment removal");
        backToDashboard(page);
    }

    private static void verifyTimetableFilter(HoDDashboard dashboard) {
        HoDMockData data = dashboard.getData();
        HoDMockData.TimetableEntry lateSameDay = new HoDMockData.TimetableEntry(
                course(data, "COMP 305"), "Dr. Peter Ondieki", "2026-12-10", "14:00", "Lab 1", "Final Exam");
        HoDMockData.TimetableEntry earlySameDay = new HoDMockData.TimetableEntry(
                course(data, "COMP 305"), "Dr. Peter Ondieki", "2026-12-10", "08:00", "Lab 1", "Final Exam");
        data.timetable.add(lateSameDay);
        data.timetable.add(earlySameDay);
        DepartmentTimetablePanel page =
                showPage(dashboard, "Department Timetable", DepartmentTimetablePanel.class);
        try {
            JComboBox<?> category = findCombo(page, String.class);
            JTable table = find(page, JTable.class);
            check(table.getRowCount() == 6, "all timetable entries");
            checkChronological(table);
            category.setSelectedItem("CAT");
            check(table.getRowCount() == 2, "CAT timetable filter");
            checkChronological(table);
            category.setSelectedItem("Final Exam");
            check(table.getRowCount() == 6, "final exam timetable filter");
            checkChronological(table);
            category.setSelectedItem("All papers");
            check(table.getRowCount() == 8, "all papers timetable filter");
            checkChronological(table);
            checkReadOnly(table);
            backToDashboard(page);
        } finally {
            data.timetable.remove(lateSameDay);
            data.timetable.remove(earlySameDay);
        }
    }

    private static void checkChronological(JTable table) {
        for (int row = 1; row < table.getRowCount(); row++) {
            LocalDate previousDate = LocalDate.parse((String) table.getValueAt(row - 1, 3));
            LocalDate currentDate = LocalDate.parse((String) table.getValueAt(row, 3));
            LocalTime previousTime = LocalTime.parse((String) table.getValueAt(row - 1, 4));
            LocalTime currentTime = LocalTime.parse((String) table.getValueAt(row, 4));
            check(previousDate.isBefore(currentDate)
                            || (previousDate.equals(currentDate) && !previousTime.isAfter(currentTime)),
                    "timetable entries ordered by date and start time");
        }
    }

    private static void verifyResultsLoading(HoDDashboard dashboard) {
        DepartmentResultsPanel page =
                showPage(dashboard, "Department Results", DepartmentResultsPanel.class);
        JComboBox<?> unit = findCombo(page, HoDMockData.CourseUnit.class);
        JTable table = find(page, JTable.class);
        JButton load = findButton(page, "Load Results");
        check(table.getRowCount() == 4, "initial course results");

        unit.setSelectedItem(course(dashboard.getData(), "COMP 309"));
        load.doClick();
        check(table.getRowCount() == 0 && labelValue(page, "studentCount").equals("0"),
                "loading a course without results");

        unit.setSelectedItem(course(dashboard.getData(), "COMP 301"));
        load.doClick();
        check(table.getRowCount() == 4 && labelValue(page, "studentCount").equals("4"),
                "loading results after changing course unit");
        check(labelValue(page, "average").equals("79.8")
                && labelValue(page, "highest").equals("93")
                && labelValue(page, "lowest").equals("67"), "result summary refresh");
        checkReadOnly(table);
        backToDashboard(page);
    }

    private static void verifyRoomAllocationLoading(HoDDashboard dashboard) {
        RoomAllocationsPanel page = showPage(dashboard, "Room Allocations", RoomAllocationsPanel.class);
        JComboBox<?> unit = findCombo(page, HoDMockData.CourseUnit.class);
        JTable table = find(page, JTable.class);
        JButton show = findButton(page, "Show");
        check(hasLabel(page, "Students and their seats"), "room allocation seating section heading");
        check(table.getRowCount() == 4 && labelValue(page, "room").equals("Lab 1"),
                "initial allocated course unit");

        unit.setSelectedItem(course(dashboard.getData(), "COMP 301"));
        show.doClick();
        check(table.getRowCount() == 0 && labelValue(page, "room").equals("No allocation"),
                "course unit without room allocation");

        unit.setSelectedItem(course(dashboard.getData(), "COMP 305"));
        show.doClick();
        check(table.getRowCount() == 4 && labelValue(page, "studentsSeated").equals("4"),
                "room allocation refresh after changing course unit");
        checkReadOnly(table);
        backToDashboard(page);
    }

    private static <T extends HoDPage> T showPage(HoDDashboard dashboard, String card, Class<T> pageType) {
        findDashboardCard(dashboard, card).doClick();
        return find(dashboard, pageType);
    }

    private static void backToDashboard(HoDPage page) {
        findButton(page, "Back").doClick();
        for (HoDPage pageCard : findAll(page.dashboard, HoDPage.class)) {
            check(!pageCard.isVisible(), "Back navigation from " + page.getClass().getSimpleName());
        }
    }

    private static JButton findDashboardCard(HoDDashboard dashboard, String accessibleName) {
        for (JButton button : findAll(dashboard, JButton.class)) {
            if (button.getText().isEmpty()
                    && accessibleName.equals(button.getAccessibleContext().getAccessibleName())) {
                return button;
            }
        }
        throw new AssertionError("Missing dashboard card " + accessibleName);
    }

    private static JButton findButton(Container root, String text) {
        for (JButton button : findAll(root, JButton.class)) {
            if (text.equals(button.getText())) return button;
        }
        throw new AssertionError("Missing button " + text);
    }

    private static <T extends Component> T find(Container root, Class<T> type) {
        List<T> matches = findAll(root, type);
        if (matches.size() != 1) {
            throw new AssertionError("Expected one " + type.getSimpleName() + ", found " + matches.size());
        }
        return matches.get(0);
    }

    private static <T extends Component> List<T> findAll(Container root, Class<T> type) {
        List<T> matches = new ArrayList<>();
        collect(root, type, matches);
        return matches;
    }

    private static <T extends Component> void collect(Container root, Class<T> type, List<T> matches) {
        for (Component component : root.getComponents()) {
            if (type.isInstance(component)) matches.add(type.cast(component));
            if (component instanceof Container) collect((Container) component, type, matches);
        }
    }

    private static boolean hasLabel(Container root, String text) {
        for (JLabel label : findAll(root, JLabel.class)) {
            if (text.equals(label.getText())) return true;
        }
        return false;
    }

    private static String labelValue(Container root, String fieldName) {
        JLabel label = field(root, fieldName, JLabel.class);
        return label.getText();
    }

    private static <T> T field(Object target, String name, Class<T> type) {
        try {
            Field field = target.getClass().getDeclaredField(name);
            field.setAccessible(true);
            return type.cast(field.get(target));
        } catch (ReflectiveOperationException exception) {
            throw new AssertionError("Cannot read " + name, exception);
        }
    }

    private static JComboBox<?> findCombo(Container root, Class<?> itemType) {
        for (JComboBox<?> combo : findAll(root, JComboBox.class)) {
            if (combo.getItemCount() > 0 && itemType.isInstance(combo.getItemAt(0))) return combo;
        }
        throw new AssertionError("Missing combo box for " + itemType.getSimpleName());
    }

    private static void selectAssignment(JTable table, int id) {
        for (int viewRow = 0; viewRow < table.getRowCount(); viewRow++) {
            if (((Number) table.getValueAt(viewRow, 0)).intValue() == id) {
                table.setRowSelectionInterval(viewRow, viewRow);
                return;
            }
        }
        throw new AssertionError("Missing assignment " + id);
    }

    private static void clickAndDismiss(JButton action, String dialogTitle, String dialogButton) {
        boolean[] dismissed = {false};
        Timer timer = new Timer(50, event -> {
            for (Window window : Window.getWindows()) {
                if (window instanceof JDialog && window.isShowing()
                        && dialogTitle.equals(((JDialog) window).getTitle())) {
                    JButton close = findButton((JDialog) window, dialogButton);
                    dismissed[0] = true;
                    ((Timer) event.getSource()).stop();
                    close.doClick();
                    return;
                }
            }
        });
        timer.start();
        action.doClick();
        timer.stop();
        check(dismissed[0], "expected dialog " + dialogTitle);
    }

    private static HoDMockData.CourseUnit course(HoDMockData data, String code) {
        for (HoDMockData.CourseUnit unit : data.courseUnits) {
            if (code.equals(unit.code)) return unit;
        }
        throw new AssertionError("Missing course unit " + code);
    }

    private static void checkReadOnly(JTable table) {
        TableModel model = table.getModel();
        for (int column = 0; column < model.getColumnCount(); column++) {
            check(!model.isCellEditable(0, column), "table is read-only: " + model.getColumnName(column));
        }
        check(HoDTheme.NAVY.equals(table.getSelectionBackground())
                && java.awt.Color.WHITE.equals(table.getSelectionForeground()), "selected-row contrast");
    }

    private static void check(boolean condition, String description) {
        if (!condition) throw new AssertionError(description);
    }
}
