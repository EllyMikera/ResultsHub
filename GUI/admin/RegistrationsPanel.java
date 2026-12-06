package GUI.admin;

import GUI.admin.preview.DemoData; // PREVIEW ONLY - remove before merging
import GUI.admin.preview.PreviewMode; // PREVIEW ONLY - remove before merging
import models.CourseUnit;
import models.Student;
import models.StudentRegistration;
import services.AdminManagementService;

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
import java.util.List;

public class RegistrationsPanel extends JPanel {

    private final AdminManagementService service = new AdminManagementService();

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"Registration ID", "Student No", "Course Code", "Academic Year", "Semester"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);

    private final JComboBox<Student> studentCombo = new JComboBox<>();
    private final JComboBox<CourseUnit> courseCombo = new JComboBox<>();
    private final JTextField academicYearField = new JTextField(12);
    private final JComboBox<String> semesterCombo = new JComboBox<>(new String[]{"Semester 1", "Semester 2"});

    private final JComboBox<CourseUnit> filterCourseCombo = new JComboBox<>();
    private final JTextField filterYearField = new JTextField(10);
    private final JComboBox<String> filterSemesterCombo = new JComboBox<>(new String[]{"", "Semester 1", "Semester 2"});

    private final JButton registerButton = new JButton("Register");
    private final JButton clearButton = new JButton("Clear");
    private final JButton refreshButton = new JButton("Refresh");
    private final JButton filterButton = new JButton("Filter");
    private final JButton showAllButton = new JButton("Show All");

    public RegistrationsPanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        semesterCombo.setEditable(true);
        filterSemesterCombo.setEditable(true);

        add(buildTopPanel(), BorderLayout.NORTH);
        add(buildTablePanel(), BorderLayout.CENTER);
        add(buildFormPanel(), BorderLayout.SOUTH);

        wireEvents();
        loadReferenceDataAndRegistrations();
    }

    private JPanel buildTopPanel() {
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        top.add(new JLabel("Filter Course:"));
        top.add(filterCourseCombo);
        top.add(new JLabel("Academic Year:"));
        top.add(filterYearField);
        top.add(new JLabel("Semester:"));
        top.add(filterSemesterCombo);
        top.add(filterButton);
        top.add(showAllButton);
        top.add(refreshButton);
        return top;
    }

    private JScrollPane buildTablePanel() {
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(24);
        return new JScrollPane(table);
    }

    private JPanel buildFormPanel() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Register Student for Course Unit"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        int row = 0;
        addComboField(form, gbc, row++, "Student:", studentCombo);
        addComboField(form, gbc, row++, "Course Unit:", courseCombo);
        addTextField(form, gbc, row++, "Academic Year (e.g. 2025/2026):", academicYearField);
        addComboField(form, gbc, row++, "Semester:", semesterCombo);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        buttons.add(registerButton);
        buttons.add(clearButton);

        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 2;
        form.add(buttons, gbc);
        return form;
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
        refreshButton.addActionListener(e -> loadReferenceDataAndRegistrations());
        showAllButton.addActionListener(e -> loadRegistrations(null, null, null));
        filterButton.addActionListener(e -> applyFilter());
        registerButton.addActionListener(e -> registerStudent());
        clearButton.addActionListener(e -> clearForm());
    }

    private void loadReferenceDataAndRegistrations() {
        setBusy(true);
        SwingWorker<RefData, Void> worker = new SwingWorker<RefData, Void>() {
            @Override
            protected RefData doInBackground() throws Exception {
                if (PreviewMode.isEnabled()) { return new RefData(DemoData.listStudents(), DemoData.listCourseUnits(), DemoData.listRegistrations()); } // PREVIEW ONLY - remove before merging
                List<Student> students = service.listStudents();
                List<CourseUnit> courses = service.listCourseUnits();
                List<StudentRegistration> registrations = service.listRegistrations();
                return new RefData(students, courses, registrations);
            }

            @Override
            protected void done() {
                try {
                    RefData data = get();
                    populateStudentCombo(data.students);
                    populateCourseCombos(data.courses);
                    setTableRows(data.registrations);
                } catch (Exception ex) {
                    showError("Failed to load registration data.", ex);
                } finally {
                    setBusy(false);
                }
            }
        };
        worker.execute();
    }

    private void loadRegistrations(String courseCode, String academicYear, String semester) {
        setBusy(true);
        SwingWorker<List<StudentRegistration>, Void> worker = new SwingWorker<List<StudentRegistration>, Void>() {
            @Override
            protected List<StudentRegistration> doInBackground() throws Exception {
                if (PreviewMode.isEnabled()) { return DemoData.listRegistrations(courseCode, academicYear, semester); } // PREVIEW ONLY - remove before merging
                return service.listRegistrations(courseCode, academicYear, semester);
            }

            @Override
            protected void done() {
                try {
                    setTableRows(get());
                } catch (Exception ex) {
                    showError("Failed to load registrations.", ex);
                } finally {
                    setBusy(false);
                }
            }
        };
        worker.execute();
    }

    private void applyFilter() {
        CourseUnit selectedCourse = (CourseUnit) filterCourseCombo.getSelectedItem();
        String courseCode = (selectedCourse == null) ? null : selectedCourse.getCode();
        String year = filterYearField.getText().trim();
        Object semObj = filterSemesterCombo.getSelectedItem();
        String semester = semObj == null ? "" : semObj.toString().trim();
        loadRegistrations(courseCode, year, semester);
    }

    private void registerStudent() {
        Student student = (Student) studentCombo.getSelectedItem();
        CourseUnit course = (CourseUnit) courseCombo.getSelectedItem();
        String academicYear = academicYearField.getText().trim();
        Object semObj = semesterCombo.getSelectedItem();
        String semester = semObj == null ? "" : semObj.toString().trim();

        if (student == null) {
            JOptionPane.showMessageDialog(this, "Student is required.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (course == null) {
            JOptionPane.showMessageDialog(this, "Course Unit is required.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (academicYear.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Academic Year is required.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (semester.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Semester is required.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Friendly duplicate check against loaded table (final guard is in service/DB unique constraint).
        if (registrationExists(student.getStudentNo(), course.getCode(), academicYear, semester)) {
            JOptionPane.showMessageDialog(this,
                    "Duplicate registration: this student is already registered for this course unit in the selected academic year and semester.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        setBusy(true);
        SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                if (PreviewMode.isEnabled()) { DemoData.registerStudent(student.getStudentNo(), course.getCode(), academicYear, semester); return null; } // PREVIEW ONLY - remove before merging
                service.registerStudent(student.getStudentNo(), course.getCode(), academicYear, semester);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    JOptionPane.showMessageDialog(RegistrationsPanel.this, "Student registered successfully.");
                    clearForm();
                    loadRegistrations(null, null, null);
                } catch (Exception ex) {
                    showError("Failed to register student.", ex);
                } finally {
                    setBusy(false);
                }
            }
        };
        worker.execute();
    }

    private void clearForm() {
        if (studentCombo.getItemCount() > 0) studentCombo.setSelectedIndex(0);
        if (courseCombo.getItemCount() > 0) courseCombo.setSelectedIndex(0);
        academicYearField.setText("");
        if (semesterCombo.getItemCount() > 0) semesterCombo.setSelectedIndex(0);
    }

    private void populateStudentCombo(List<Student> students) {
        studentCombo.removeAllItems();
        for (Student s : students) {
            studentCombo.addItem(s);
        }
        // Render as "studentNo - name"
        studentCombo.setRenderer((list, value, index, isSelected, cellHasFocus) -> {
            JLabel label = new JLabel();
            if (value == null) {
                label.setText("");
            } else {
                label.setText(value.getStudentNo() + " - " + value.getName());
            }
            if (isSelected) {
                label.setOpaque(true);
                label.setBackground(list.getSelectionBackground());
                label.setForeground(list.getSelectionForeground());
            }
            return label;
        });
    }

    private void populateCourseCombos(List<CourseUnit> courses) {
        courseCombo.removeAllItems();
        filterCourseCombo.removeAllItems();
        filterCourseCombo.addItem(null); // "Any"
        for (CourseUnit c : courses) {
            courseCombo.addItem(c);
            filterCourseCombo.addItem(c);
        }

        courseCombo.setRenderer((list, value, index, isSelected, cellHasFocus) -> {
            JLabel label = new JLabel();
            if (value == null) {
                label.setText("");
            } else {
                label.setText(value.getCode() + " - " + value.getName());
            }
            if (isSelected) {
                label.setOpaque(true);
                label.setBackground(list.getSelectionBackground());
                label.setForeground(list.getSelectionForeground());
            }
            return label;
        });
        filterCourseCombo.setRenderer((list, value, index, isSelected, cellHasFocus) -> {
            JLabel label = new JLabel();
            if (value == null) {
                label.setText("(Any course)");
            } else {
                label.setText(value.getCode() + " - " + value.getName());
            }
            if (isSelected) {
                label.setOpaque(true);
                label.setBackground(list.getSelectionBackground());
                label.setForeground(list.getSelectionForeground());
            }
            return label;
        });
    }

    private void setTableRows(List<StudentRegistration> registrations) {
        tableModel.setRowCount(0);
        for (StudentRegistration r : registrations) {
            tableModel.addRow(new Object[]{
                    r.getRegistrationId(),
                    r.getStudentNo(),
                    r.getCourseCode(),
                    r.getAcademicYear(),
                    r.getSemester()
            });
        }
    }

    private boolean registrationExists(String studentNo, String courseCode, String academicYear, String semester) {
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            String s = String.valueOf(tableModel.getValueAt(i, 1));
            String c = String.valueOf(tableModel.getValueAt(i, 2));
            String y = String.valueOf(tableModel.getValueAt(i, 3));
            String sem = String.valueOf(tableModel.getValueAt(i, 4));
            if (s.equalsIgnoreCase(studentNo) && c.equalsIgnoreCase(courseCode)
                    && y.equalsIgnoreCase(academicYear) && sem.equalsIgnoreCase(semester)) {
                return true;
            }
        }
        return false;
    }

    private void setBusy(boolean busy) {
        registerButton.setEnabled(!busy);
        clearButton.setEnabled(!busy);
        refreshButton.setEnabled(!busy);
        filterButton.setEnabled(!busy);
        showAllButton.setEnabled(!busy);
        table.setEnabled(!busy);
    }

    private void showError(String friendlyMessage, Exception ex) {
        Throwable cause = ex;
        if (ex instanceof java.util.concurrent.ExecutionException && ex.getCause() != null) {
            cause = ex.getCause();
        }
        if (cause instanceof IllegalArgumentException) {
            JOptionPane.showMessageDialog(this, cause.getMessage(), "Validation Error", JOptionPane.WARNING_MESSAGE);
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
        if (msg.contains("duplicate") || msg.contains("unique")) {
            return "Duplicate registration: this student is already registered for this course unit in the selected academic year and semester.";
        }
        if (msg.contains("foreign key") || msg.contains("cannot add or update a child row")) {
            return "The selected student or course unit does not exist (foreign key constraint).";
        }
        return "Please check the data and try again. (" + ex.getMessage() + ")";
    }

    private static class RefData {
        final List<Student> students;
        final List<CourseUnit> courses;
        final List<StudentRegistration> registrations;

        RefData(List<Student> students, List<CourseUnit> courses, List<StudentRegistration> registrations) {
            this.students = students;
            this.courses = courses;
            this.registrations = registrations;
        }
    }
}
