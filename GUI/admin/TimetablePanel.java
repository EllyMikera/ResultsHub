package GUI.admin;

import GUI.admin.preview.DemoData; // PREVIEW ONLY - remove before merging
import GUI.admin.preview.PreviewMode; // PREVIEW ONLY - remove before merging
import models.CourseUnit;
import models.Room;
import models.RoomAllocation;
import models.StudentRegistration;
import services.AdminManagementService;
import services.TimetableService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class TimetablePanel extends JPanel {

    private final TimetableService timetableService = new TimetableService();
    private final AdminManagementService adminService = new AdminManagementService();

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"Allocation ID", "Room", "Course Unit", "Type", "Date", "Start", "End"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);

    private final JComboBox<CourseUnit> courseCombo = new JComboBox<>();
    private final JComboBox<Room> roomCombo = new JComboBox<>();
    private final JComboBox<RoomAllocation.AssessmentType> typeCombo = new JComboBox<>(RoomAllocation.AssessmentType.values());
    private final JTextField dateField = new JTextField(12);      // yyyy-MM-dd
    private final JTextField startField = new JTextField(8);      // HH:mm
    private final JTextField endField = new JTextField(8);        // HH:mm

    private final JTextField academicYearField = new JTextField(10); // for registration count context
    private final JComboBox<String> semesterCombo = new JComboBox<>(new String[]{"Semester 1", "Semester 2"});

    private final JLabel registeredCountLabel = new JLabel("Registered students: -");
    private final JLabel totalCapacityLabel = new JLabel("Total capacity (same assessment): -");
    private final JLabel hintLabel = new JLabel("Tip: To allocate multiple rooms for the same assessment, add another row with the same course/type/date/start/end and a different room.");

    private final JButton addButton = new JButton("Add");
    private final JButton updateButton = new JButton("Update");
    private final JButton clearButton = new JButton("Clear");
    private final JButton refreshButton = new JButton("Refresh");
    private final JButton calcButton = new JButton("Refresh Counts");

    private List<RoomAllocation> currentAllocations = new ArrayList<>();
    private List<Room> currentRooms = new ArrayList<>();

    public TimetablePanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        semesterCombo.setEditable(true);

        add(buildTopPanel(), BorderLayout.NORTH);
        add(buildTablePanel(), BorderLayout.CENTER);
        add(buildFormPanel(), BorderLayout.SOUTH);

        wireEvents();
        loadReferenceDataAndAllocations();
    }

    private JPanel buildTopPanel() {
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        top.add(new JLabel("Room allocations / timetable. Select a row to edit."));
        top.add(refreshButton);
        return top;
    }

    private JScrollPane buildTablePanel() {
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(24);
        return new JScrollPane(table);
    }

    private JPanel buildFormPanel() {
        JPanel container = new JPanel(new BorderLayout(8, 8));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Allocation Details"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        int row = 0;
        addComboField(form, gbc, row++, "Course Unit:", courseCombo);
        addComboField(form, gbc, row++, "Room:", roomCombo);
        addComboField(form, gbc, row++, "Assessment Type:", typeCombo);
        addTextField(form, gbc, row++, "Date (yyyy-MM-dd):", dateField);
        addTextField(form, gbc, row++, "Start Time (HH:mm):", startField);
        addTextField(form, gbc, row++, "End Time (HH:mm):", endField);
        addTextField(form, gbc, row++, "Academic Year (for student count):", academicYearField);
        addComboField(form, gbc, row++, "Semester (for student count):", semesterCombo);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        buttons.add(addButton);
        buttons.add(updateButton);
        buttons.add(clearButton);
        buttons.add(calcButton);
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 2;
        form.add(buttons, gbc);

        JPanel info = new JPanel(new GridBagLayout());
        info.setBorder(BorderFactory.createTitledBorder("Capacity / Registration Info"));
        GridBagConstraints ig = new GridBagConstraints();
        ig.insets = new Insets(3, 4, 3, 4);
        ig.anchor = GridBagConstraints.WEST;
        ig.gridx = 0; ig.gridy = 0; ig.weightx = 1; ig.fill = GridBagConstraints.HORIZONTAL;
        info.add(registeredCountLabel, ig);
        ig.gridy = 1;
        info.add(totalCapacityLabel, ig);
        ig.gridy = 2;
        info.add(hintLabel, ig);

        container.add(form, BorderLayout.CENTER);
        container.add(info, BorderLayout.SOUTH);
        return container;
    }

    private void addTextField(JPanel panel, GridBagConstraints gbc, int row, String label, JTextField field) {
        gbc.gridwidth = 1;
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        panel.add(new JLabel(label), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1;
        panel.add(field, gbc);
    }

    private void addComboField(JPanel panel, GridBagConstraints gbc, int row, String label, JComboBox<?> combo) {
        gbc.gridwidth = 1;
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        panel.add(new JLabel(label), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1;
        panel.add(combo, gbc);
    }

    private void wireEvents() {
        refreshButton.addActionListener(e -> loadReferenceDataAndAllocations());
        clearButton.addActionListener(e -> clearForm());
        addButton.addActionListener(e -> addAllocation());
        updateButton.addActionListener(e -> updateAllocation());
        calcButton.addActionListener(e -> refreshCounts());

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                loadSelectedRowIntoForm();
                refreshCounts();
            }
        });
    }

    private void loadReferenceDataAndAllocations() {
        setBusy(true);
        SwingWorker<RefData, Void> worker = new SwingWorker<RefData, Void>() {
            @Override
            protected RefData doInBackground() throws Exception {
                if (PreviewMode.isEnabled()) { // PREVIEW ONLY - remove before merging
                    return new RefData(DemoData.listCourseUnits(), DemoData.listRooms(), DemoData.listRoomAllocations()); // PREVIEW ONLY - remove before merging
                } // PREVIEW ONLY - remove before merging
                List<CourseUnit> courses = adminService.listCourseUnits();
                List<Room> rooms = adminService.listRooms();
                List<RoomAllocation> allocations = timetableService.listRoomAllocations();
                return new RefData(courses, rooms, allocations);
            }

            @Override
            protected void done() {
                try {
                    RefData data = get();
                    currentRooms = data.rooms;
                    currentAllocations = data.allocations;
                    populateCourseCombo(data.courses);
                    populateRoomCombo(data.rooms);
                    setTableRows(data.allocations);
                    refreshCounts();
                } catch (Exception ex) {
                    showError("Failed to load timetable data.", ex);
                } finally {
                    setBusy(false);
                }
            }
        };
        worker.execute();
    }

    private void loadAllocationsOnly() {
        setBusy(true);
        SwingWorker<List<RoomAllocation>, Void> worker = new SwingWorker<List<RoomAllocation>, Void>() {
            @Override
            protected List<RoomAllocation> doInBackground() throws Exception {
                if (PreviewMode.isEnabled()) { return DemoData.listRoomAllocations(); } // PREVIEW ONLY - remove before merging
                return timetableService.listRoomAllocations();
            }

            @Override
            protected void done() {
                try {
                    currentAllocations = get();
                    setTableRows(currentAllocations);
                    refreshCounts();
                } catch (Exception ex) {
                    showError("Failed to load allocations.", ex);
                } finally {
                    setBusy(false);
                }
            }
        };
        worker.execute();
    }

    private void addAllocation() {
        RoomAllocation allocation;
        try {
            allocation = readForm(0);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        setBusy(true);
        SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                if (PreviewMode.isEnabled()) { DemoData.createTimetable(allocation); return null; } // PREVIEW ONLY - remove before merging
                timetableService.createTimetable(allocation);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    JOptionPane.showMessageDialog(TimetablePanel.this, "Room allocation added successfully.");
                    clearFormKeepAssessmentContext(allocation);
                    loadAllocationsOnly();
                } catch (Exception ex) {
                    showError("Failed to add room allocation.", ex);
                } finally {
                    setBusy(false);
                }
            }
        };
        worker.execute();
    }

    private void updateAllocation() {
        int selectedId = getSelectedAllocationId();
        if (selectedId <= 0) {
            JOptionPane.showMessageDialog(this, "Select an allocation to update.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        RoomAllocation allocation;
        try {
            allocation = readForm(selectedId);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        setBusy(true);
        SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                if (PreviewMode.isEnabled()) { DemoData.updateTimetable(allocation); return null; } // PREVIEW ONLY - remove before merging
                timetableService.updateTimetable(allocation);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    JOptionPane.showMessageDialog(TimetablePanel.this, "Room allocation updated successfully.");
                    clearForm();
                    loadAllocationsOnly();
                } catch (Exception ex) {
                    showError("Failed to update room allocation.", ex);
                } finally {
                    setBusy(false);
                }
            }
        };
        worker.execute();
    }

    private void refreshCounts() {
        // Registered students count (uses AdminManagementService; no SQL in GUI).
        CourseUnit course = (CourseUnit) courseCombo.getSelectedItem();
        String year = academicYearField.getText().trim();
        Object semObj = semesterCombo.getSelectedItem();
        String semester = semObj == null ? "" : semObj.toString().trim();

        if (course == null || year.isEmpty() || semester.isEmpty()) {
            registeredCountLabel.setText("Registered students: enter/select course, academic year, and semester to calculate.");
        } else {
            // Count from existing service method (no new service method added).
            String courseCode = course.getCode();
            setBusy(true);
            SwingWorker<Integer, Void> worker = new SwingWorker<Integer, Void>() {
                @Override
                protected Integer doInBackground() throws Exception {
                    if (PreviewMode.isEnabled()) { return DemoData.listRegistrations(courseCode, year, semester).size(); } // PREVIEW ONLY - remove before merging
                    List<StudentRegistration> regs = adminService.listRegistrations(courseCode, year, semester);
                    return regs.size();
                }

                @Override
                protected void done() {
                    try {
                        int count = get();
                        registeredCountLabel.setText("Registered students for " + courseCode
                                + " (" + year + ", " + semester + "): " + count);
                    } catch (Exception ex) {
                        registeredCountLabel.setText("Registered students: could not load (" + friendlyCause(ex) + ")");
                    } finally {
                        setBusy(false);
                        updateCapacityLabel();
                    }
                }
            };
            worker.execute();
            // updateCapacityLabel will also be called in done; avoid double-call confusion.
            return;
        }

        updateCapacityLabel();
    }

    private void updateCapacityLabel() {
        CourseUnit course = (CourseUnit) courseCombo.getSelectedItem();
        RoomAllocation.AssessmentType type = (RoomAllocation.AssessmentType) typeCombo.getSelectedItem();
        LocalDate date = parseDateOrNull(dateField.getText().trim());
        LocalTime start = parseTimeOrNull(startField.getText().trim());
        LocalTime end = parseTimeOrNull(endField.getText().trim());

        if (course == null || type == null || date == null || start == null || end == null) {
            totalCapacityLabel.setText("Total capacity (same assessment): enter course/type/date/start/end to calculate.");
            return;
        }

        // Total capacity of rooms chosen for the same assessment (same course/type/date/start/end).
        Set<String> roomIds = new HashSet<>();
        for (RoomAllocation a : currentAllocations) {
            if (sameAssessment(a, course.getCode(), type, date, start, end)) {
                if (a.getRoomId() != null) {
                    roomIds.add(a.getRoomId().trim());
                }
            }
        }

        if (roomIds.isEmpty()) {
            totalCapacityLabel.setText("Total capacity (same assessment): no rooms allocated yet for this assessment.");
            return;
        }

        int total = 0;
        List<String> counted = new ArrayList<>();
        for (Room r : currentRooms) {
            if (r.getRoomId() != null && roomIds.contains(r.getRoomId().trim())) {
                total += r.getCapacity();
                counted.add(r.getRoomId() + " (" + r.getCapacity() + ")");
            }
        }
        totalCapacityLabel.setText("Total capacity (same assessment, " + roomIds.size() + " room(s)): " + total
                + " [" + String.join(", ", counted) + "]");
    }

    private boolean sameAssessment(RoomAllocation a, String courseCode, RoomAllocation.AssessmentType type,
                                   LocalDate date, LocalTime start, LocalTime end) {
        return a.getCourseUnit() != null && a.getCourseUnit().equalsIgnoreCase(courseCode)
                && a.getAssessmentType() == type
                && date.equals(a.getDate())
                && start.equals(a.getStartTime())
                && end.equals(a.getEndTime());
    }

    private RoomAllocation readForm(int allocationId) {
        CourseUnit course = (CourseUnit) courseCombo.getSelectedItem();
        Room room = (Room) roomCombo.getSelectedItem();
        RoomAllocation.AssessmentType type = (RoomAllocation.AssessmentType) typeCombo.getSelectedItem();
        String dateText = dateField.getText().trim();
        String startText = startField.getText().trim();
        String endText = endField.getText().trim();

        if (course == null) throw new IllegalArgumentException("Course Unit is required.");
        if (room == null) throw new IllegalArgumentException("Room is required.");
        if (type == null) throw new IllegalArgumentException("Assessment type is required.");
        if (dateText.isEmpty()) throw new IllegalArgumentException("Date is required (yyyy-MM-dd).");
        if (startText.isEmpty()) throw new IllegalArgumentException("Start time is required (HH:mm).");
        if (endText.isEmpty()) throw new IllegalArgumentException("End time is required (HH:mm).");

        LocalDate date;
        try {
            date = LocalDate.parse(dateText);
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("Date must be a valid date in format yyyy-MM-dd.");
        }
        LocalTime start = parseTimeOrThrow(startText, "Start time");
        LocalTime end = parseTimeOrThrow(endText, "End time");

        if (!end.isAfter(start)) {
            throw new IllegalArgumentException("End time must be after start time.");
        }

        return new RoomAllocation(allocationId, room.getRoomId(), course.getCode(), date, start, end, type);
    }

    private LocalTime parseTimeOrThrow(String value, String fieldName) {
        try {
            return LocalTime.parse(value);
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException(fieldName + " must be a valid time in format HH:mm (e.g. 09:00).");
        }
    }

    private LocalDate parseDateOrNull(String value) {
        try {
            return (value == null || value.isEmpty()) ? null : LocalDate.parse(value);
        } catch (DateTimeParseException ex) {
            return null;
        }
    }

    private LocalTime parseTimeOrNull(String value) {
        try {
            return (value == null || value.isEmpty()) ? null : LocalTime.parse(value);
        } catch (DateTimeParseException ex) {
            return null;
        }
    }

    private void loadSelectedRowIntoForm() {
        int row = table.getSelectedRow();
        if (row < 0) {
            return;
        }
        String allocId = valueAt(row, 0);
        selectRoomById(valueAt(row, 1));
        selectCourseByCode(valueAt(row, 2));
        selectType(valueAt(row, 3));
        dateField.setText(valueAt(row, 4));
        startField.setText(valueAt(row, 5));
        endField.setText(valueAt(row, 6));
        table.putClientProperty("selectedAllocationId", allocId);
    }

    private int getSelectedAllocationId() {
        Object prop = table.getClientProperty("selectedAllocationId");
        if (prop == null) return -1;
        try {
            return Integer.parseInt(prop.toString());
        } catch (NumberFormatException ex) {
            return -1;
        }
    }

    private void clearForm() {
        if (courseCombo.getItemCount() > 0) courseCombo.setSelectedIndex(0);
        if (roomCombo.getItemCount() > 0) roomCombo.setSelectedIndex(0);
        if (typeCombo.getItemCount() > 0) typeCombo.setSelectedIndex(0);
        dateField.setText("");
        startField.setText("");
        endField.setText("");
        table.clearSelection();
        table.putClientProperty("selectedAllocationId", null);
        updateCapacityLabel();
    }

    private void clearFormKeepAssessmentContext(RoomAllocation added) {
        // Keep same assessment details to make adding another room for the same assessment easy.
        selectCourseByCode(added.getCourseUnit());
        selectType(added.getAssessmentType() == null ? "" : added.getAssessmentType().name());
        dateField.setText(added.getDate() == null ? "" : added.getDate().toString());
        startField.setText(added.getStartTime() == null ? "" : added.getStartTime().toString());
        endField.setText(added.getEndTime() == null ? "" : added.getEndTime().toString());
        // Move room selection forward if possible to encourage different room selection.
        if (roomCombo.getItemCount() > 0) {
            int next = (roomCombo.getSelectedIndex() + 1) % roomCombo.getItemCount();
            roomCombo.setSelectedIndex(next);
        }
        table.clearSelection();
        table.putClientProperty("selectedAllocationId", null);
    }

    private void populateCourseCombo(List<CourseUnit> courses) {
        courseCombo.removeAllItems();
        for (CourseUnit c : courses) {
            courseCombo.addItem(c);
        }
        courseCombo.setRenderer((list, value, index, isSelected, cellHasFocus) -> {
            JLabel label = new JLabel();
            label.setText(value == null ? "" : value.getCode() + " - " + value.getName());
            if (isSelected) {
                label.setOpaque(true);
                label.setBackground(list.getSelectionBackground());
                label.setForeground(list.getSelectionForeground());
            }
            return label;
        });
    }

    private void populateRoomCombo(List<Room> rooms) {
        roomCombo.removeAllItems();
        for (Room r : rooms) {
            roomCombo.addItem(r);
        }
        roomCombo.setRenderer((list, value, index, isSelected, cellHasFocus) -> {
            JLabel label = new JLabel();
            label.setText(value == null ? "" : value.getRoomId() + " - " + value.getRoomName() + " (cap " + value.getCapacity() + ")");
            if (isSelected) {
                label.setOpaque(true);
                label.setBackground(list.getSelectionBackground());
                label.setForeground(list.getSelectionForeground());
            }
            return label;
        });
    }

    private void setTableRows(List<RoomAllocation> allocations) {
        tableModel.setRowCount(0);
        for (RoomAllocation a : allocations) {
            tableModel.addRow(new Object[]{
                    a.getAllocationId(),
                    a.getRoomId(),
                    a.getCourseUnit(),
                    a.getAssessmentType() == null ? "" : a.getAssessmentType().name(),
                    a.getDate() == null ? "" : a.getDate().toString(),
                    a.getStartTime() == null ? "" : a.getStartTime().toString(),
                    a.getEndTime() == null ? "" : a.getEndTime().toString()
            });
        }
    }

    private void selectCourseByCode(String code) {
        if (code == null) return;
        for (int i = 0; i < courseCombo.getItemCount(); i++) {
            CourseUnit c = courseCombo.getItemAt(i);
            if (c != null && c.getCode() != null && c.getCode().equalsIgnoreCase(code)) {
                courseCombo.setSelectedIndex(i);
                return;
            }
        }
    }

    private void selectRoomById(String roomId) {
        if (roomId == null) return;
        for (int i = 0; i < roomCombo.getItemCount(); i++) {
            Room r = roomCombo.getItemAt(i);
            if (r != null && r.getRoomId() != null && r.getRoomId().equalsIgnoreCase(roomId)) {
                roomCombo.setSelectedIndex(i);
                return;
            }
        }
    }

    private void selectType(String typeName) {
        if (typeName == null) return;
        for (int i = 0; i < typeCombo.getItemCount(); i++) {
            RoomAllocation.AssessmentType t = typeCombo.getItemAt(i);
            if (t != null && t.name().equalsIgnoreCase(typeName)) {
                typeCombo.setSelectedIndex(i);
                return;
            }
        }
    }

    private String valueAt(int row, int col) {
        Object v = tableModel.getValueAt(row, col);
        return v == null ? "" : v.toString();
    }

    private void setBusy(boolean busy) {
        addButton.setEnabled(!busy);
        updateButton.setEnabled(!busy);
        clearButton.setEnabled(!busy);
        refreshButton.setEnabled(!busy);
        calcButton.setEnabled(!busy);
        table.setEnabled(!busy);
    }

    private void showError(String friendlyMessage, Exception ex) {
        Throwable cause = ex;
        if (ex instanceof java.util.concurrent.ExecutionException && ex.getCause() != null) {
            cause = ex.getCause();
        }
        if (cause instanceof IllegalArgumentException) {
            // Includes clash messages with conflicting allocation details from the service.
            JOptionPane.showMessageDialog(this, cause.getMessage(), "Validation / Clash", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (cause instanceof SQLException) {
            SQLException sqlEx = (SQLException) cause;
            JOptionPane.showMessageDialog(this, friendlyMessage + "\n" + friendlySqlMessage(sqlEx),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        JOptionPane.showMessageDialog(this,
                friendlyMessage + "\n" + (cause.getMessage() == null ? "Unexpected error." : cause.getMessage()),
                "Error", JOptionPane.ERROR_MESSAGE);
    }

    private String friendlySqlMessage(SQLException ex) {
        String msg = ex.getMessage() == null ? "" : ex.getMessage().toLowerCase();
        if (msg.contains("foreign key") || msg.contains("cannot add or update a child row")) {
            return "The selected room or course unit does not exist (foreign key constraint).";
        }
        if (msg.contains("duplicate") || msg.contains("unique")) {
            return "This allocation conflicts with an existing record (duplicate/unique constraint).";
        }
        return "Please check the data and try again. (" + ex.getMessage() + ")";
    }

    private String friendlyCause(Exception ex) {
        Throwable cause = ex;
        if (ex instanceof java.util.concurrent.ExecutionException && ex.getCause() != null) {
            cause = ex.getCause();
        }
        return cause.getMessage() == null ? "unexpected error" : cause.getMessage();
    }

    private static class RefData {
        final List<CourseUnit> courses;
        final List<Room> rooms;
        final List<RoomAllocation> allocations;

        RefData(List<CourseUnit> courses, List<Room> rooms, List<RoomAllocation> allocations) {
            this.courses = courses;
            this.rooms = rooms;
            this.allocations = allocations;
        }
    }
}
