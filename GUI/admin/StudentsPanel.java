package GUI.admin;

import GUI.admin.preview.DemoData; // PREVIEW ONLY - remove before merging
import GUI.admin.preview.PreviewMode; // PREVIEW ONLY - remove before merging
import models.Student;
import services.AdminManagementService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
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
import java.time.format.DateTimeParseException;
import java.util.List;

public class StudentsPanel extends JPanel {

    private final AdminManagementService service = new AdminManagementService();

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"Student No", "Registration No", "Name", "Date of Birth", "Gender", "Nationality"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);

    private final JTextField studentNoField = new JTextField(18);
    private final JTextField registrationNoField = new JTextField(18);
    private final JTextField nameField = new JTextField(18);
    private final JTextField dobField = new JTextField(18); // yyyy-MM-dd
    private final JTextField genderField = new JTextField(18);
    private final JTextField nationalityField = new JTextField(18);
    private final JTextField searchField = new JTextField(20);

    private final JButton addButton = new JButton("Add");
    private final JButton updateButton = new JButton("Update");
    private final JButton clearButton = new JButton("Clear");
    private final JButton refreshButton = new JButton("Refresh");
    private final JButton searchButton = new JButton("Search");

    public StudentsPanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        add(buildTopPanel(), BorderLayout.NORTH);
        add(buildTablePanel(), BorderLayout.CENTER);
        add(buildFormPanel(), BorderLayout.SOUTH);

        wireEvents();
        loadStudents();
    }

    private JPanel buildTopPanel() {
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        top.add(new JLabel("Search (Student No / Name):"));
        top.add(searchField);
        top.add(searchButton);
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
        form.setBorder(BorderFactory.createTitledBorder("Student Details"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        int row = 0;
        addField(form, gbc, row++, "Student No:", studentNoField);
        addField(form, gbc, row++, "Registration No:", registrationNoField);
        addField(form, gbc, row++, "Name:", nameField);
        addField(form, gbc, row++, "Date of Birth (yyyy-MM-dd):", dobField);
        addField(form, gbc, row++, "Gender:", genderField);
        addField(form, gbc, row++, "Nationality:", nationalityField);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        buttons.add(addButton);
        buttons.add(updateButton);
        buttons.add(clearButton);

        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 2;
        form.add(buttons, gbc);

        return form;
    }

    private void addField(JPanel panel, GridBagConstraints gbc, int row, String label, JTextField field) {
        gbc.gridwidth = 1;
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        panel.add(new JLabel(label), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        panel.add(field, gbc);
    }

    private void wireEvents() {
        refreshButton.addActionListener(e -> loadStudents());
        searchButton.addActionListener(e -> searchStudents());
        clearButton.addActionListener(e -> clearForm());
        addButton.addActionListener(e -> addStudent());
        updateButton.addActionListener(e -> updateStudent());

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                loadSelectedRowIntoForm();
            }
        });
    }

    private void loadStudents() {
        setBusy(true);
        SwingWorker<List<Student>, Void> worker = new SwingWorker<List<Student>, Void>() {
            @Override
            protected List<Student> doInBackground() throws Exception {
                if (PreviewMode.isEnabled()) { return DemoData.listStudents(); } // PREVIEW ONLY - remove before merging
                return service.listStudents();
            }

            @Override
            protected void done() {
                try {
                    setTableRows(get());
                } catch (Exception ex) {
                    showError("Failed to load students.", ex);
                } finally {
                    setBusy(false);
                }
            }
        };
        worker.execute();
    }

    private void searchStudents() {
        String query = searchField.getText().trim();
        if (query.isEmpty()) {
            loadStudents();
            return;
        }
        setBusy(true);
        SwingWorker<List<Student>, Void> worker = new SwingWorker<List<Student>, Void>() {
            @Override
            protected List<Student> doInBackground() throws Exception {
                if (PreviewMode.isEnabled()) { return DemoData.searchStudents(query); } // PREVIEW ONLY - remove before merging
                return service.searchStudents(query);
            }

            @Override
            protected void done() {
                try {
                    setTableRows(get());
                } catch (Exception ex) {
                    showError("Failed to search students.", ex);
                } finally {
                    setBusy(false);
                }
            }
        };
        worker.execute();
    }

    private void addStudent() {
        Student student;
        try {
            student = readForm(true);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Duplicate ID check (friendly) before hitting DB.
        if (studentNoExists(student.getStudentNo())) {
            JOptionPane.showMessageDialog(this, "A student with this Student No already exists.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        setBusy(true);
        SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                if (PreviewMode.isEnabled()) { DemoData.addStudent(student); return null; } // PREVIEW ONLY - remove before merging
                service.addStudent(student);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    JOptionPane.showMessageDialog(StudentsPanel.this, "Student added successfully.");
                    clearForm();
                    loadStudents();
                } catch (Exception ex) {
                    showError("Failed to add student.", ex);
                } finally {
                    setBusy(false);
                }
            }
        };
        worker.execute();
    }

    private void updateStudent() {
        Student student;
        try {
            student = readForm(false);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (!studentNoExists(student.getStudentNo())) {
            JOptionPane.showMessageDialog(this, "Select an existing student to update.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        setBusy(true);
        SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                if (PreviewMode.isEnabled()) { DemoData.updateStudent(student); return null; } // PREVIEW ONLY - remove before merging
                service.updateStudent(student);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    JOptionPane.showMessageDialog(StudentsPanel.this, "Student updated successfully.");
                    clearForm();
                    loadStudents();
                } catch (Exception ex) {
                    showError("Failed to update student.", ex);
                } finally {
                    setBusy(false);
                }
            }
        };
        worker.execute();
    }

    private Student readForm(boolean forAdd) {
        String studentNo = requireField(studentNoField.getText(), "Student No");
        String registrationNo = requireField(registrationNoField.getText(), "Registration No");
        String name = requireField(nameField.getText(), "Name");
        String dobText = requireField(dobField.getText(), "Date of Birth");
        String gender = requireField(genderField.getText(), "Gender");
        String nationality = requireField(nationalityField.getText(), "Nationality");

        LocalDate dob;
        try {
            dob = LocalDate.parse(dobText); // expects yyyy-MM-dd
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("Date of Birth must be a valid date in format yyyy-MM-dd.");
        }

        return new Student(studentNo, registrationNo, name, dob, gender, nationality);
    }

    private void loadSelectedRowIntoForm() {
        int row = table.getSelectedRow();
        if (row < 0) {
            return;
        }
        studentNoField.setText(valueAt(row, 0));
        registrationNoField.setText(valueAt(row, 1));
        nameField.setText(valueAt(row, 2));
        dobField.setText(valueAt(row, 3));
        genderField.setText(valueAt(row, 4));
        nationalityField.setText(valueAt(row, 5));
        studentNoField.setEnabled(false); // key field locked during edit
    }

    private void clearForm() {
        studentNoField.setText("");
        registrationNoField.setText("");
        nameField.setText("");
        dobField.setText("");
        genderField.setText("");
        nationalityField.setText("");
        studentNoField.setEnabled(true);
        table.clearSelection();
    }

    private void setTableRows(List<Student> students) {
        tableModel.setRowCount(0);
        for (Student s : students) {
            tableModel.addRow(new Object[]{
                    s.getStudentNo(),
                    s.getRegistrationNo(),
                    s.getName(),
                    s.getDateOfBirth() == null ? "" : s.getDateOfBirth().toString(),
                    s.getGender(),
                    s.getNationality()
            });
        }
    }

    private boolean studentNoExists(String studentNo) {
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            String existing = String.valueOf(tableModel.getValueAt(i, 0));
            if (existing.equalsIgnoreCase(studentNo)) {
                return true;
            }
        }
        return false;
    }

    private String valueAt(int row, int col) {
        Object v = tableModel.getValueAt(row, col);
        return v == null ? "" : v.toString();
    }

    private String requireField(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " is required.");
        }
        return value.trim();
    }

    private void setBusy(boolean busy) {
        addButton.setEnabled(!busy);
        updateButton.setEnabled(!busy);
        clearButton.setEnabled(!busy);
        refreshButton.setEnabled(!busy);
        searchButton.setEnabled(!busy);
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
            JOptionPane.showMessageDialog(this,
                    friendlyMessage + "\n" + friendlySqlMessage(sqlEx),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        JOptionPane.showMessageDialog(this,
                friendlyMessage + "\n" + (cause.getMessage() == null ? "Unexpected error." : cause.getMessage()),
                "Error",
                JOptionPane.ERROR_MESSAGE);
    }

    private String friendlySqlMessage(SQLException ex) {
        String msg = ex.getMessage() == null ? "" : ex.getMessage().toLowerCase();
        if (msg.contains("duplicate") || msg.contains("unique")) {
            return "A record with the same ID already exists.";
        }
        if (msg.contains("foreign key") || msg.contains("cannot add or update a child row")) {
            return "The operation failed because a related record does not exist (foreign key constraint).";
        }
        if (msg.contains("cannot delete or update a parent row")) {
            return "The operation failed because related records exist.";
        }
        return "Please check the data and try again. (" + ex.getMessage() + ")";
    }
}
