package GUI.admin;

import GUI.admin.preview.DemoData; // PREVIEW ONLY - remove before merging
import GUI.admin.preview.PreviewMode; // PREVIEW ONLY - remove before merging
import models.CourseUnit;
import models.Department;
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

public class CourseUnitsPanel extends JPanel {

    private final AdminManagementService service = new AdminManagementService();

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"Code", "Name", "Credit Units", "Home Department"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);

    private final JTextField codeField = new JTextField(18);
    private final JTextField nameField = new JTextField(18);
    private final JTextField creditUnitsField = new JTextField(18);
    private final JComboBox<Department> homeDeptCombo = new JComboBox<>();

    private final JComboBox<Department> filterDeptCombo = new JComboBox<>();
    private final JButton filterButton = new JButton("Filter");
    private final JButton showAllButton = new JButton("Show All");

    private final JButton addButton = new JButton("Add");
    private final JButton updateButton = new JButton("Update");
    private final JButton clearButton = new JButton("Clear");
    private final JButton refreshButton = new JButton("Refresh");

    public CourseUnitsPanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        add(buildTopPanel(), BorderLayout.NORTH);
        add(buildTablePanel(), BorderLayout.CENTER);
        add(buildFormPanel(), BorderLayout.SOUTH);

        wireEvents();
        loadDepartmentsAndCourseUnits();
    }

    private JPanel buildTopPanel() {
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        top.add(new JLabel("Filter by Department:"));
        top.add(filterDeptCombo);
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
        form.setBorder(BorderFactory.createTitledBorder("Course Unit Details"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        int row = 0;
        addField(form, gbc, row++, "Code:", codeField);
        addField(form, gbc, row++, "Name:", nameField);
        addField(form, gbc, row++, "Credit Units (positive integer):", creditUnitsField);

        gbc.gridwidth = 1;
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        form.add(new JLabel("Home Department:"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1;
        form.add(homeDeptCombo, gbc);
        row++;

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
        refreshButton.addActionListener(e -> loadDepartmentsAndCourseUnits());
        showAllButton.addActionListener(e -> loadCourseUnits());
        filterButton.addActionListener(e -> filterByDepartment());
        clearButton.addActionListener(e -> clearForm());
        addButton.addActionListener(e -> addCourseUnit());
        updateButton.addActionListener(e -> updateCourseUnit());

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                loadSelectedRowIntoForm();
            }
        });
    }

    private void loadDepartmentsAndCourseUnits() {
        setBusy(true);
        SwingWorker<DataBundle, Void> worker = new SwingWorker<DataBundle, Void>() {
            @Override
            protected DataBundle doInBackground() throws Exception {
                if (PreviewMode.isEnabled()) { return new DataBundle(DemoData.listDepartments(), DemoData.listCourseUnits()); } // PREVIEW ONLY - remove before merging
                List<Department> departments = service.listDepartments();
                List<CourseUnit> courseUnits = service.listCourseUnits();
                return new DataBundle(departments, courseUnits);
            }

            @Override
            protected void done() {
                try {
                    DataBundle data = get();
                    populateDepartmentCombos(data.departments);
                    setTableRows(data.courseUnits);
                } catch (Exception ex) {
                    showError("Failed to load course units/departments.", ex);
                } finally {
                    setBusy(false);
                }
            }
        };
        worker.execute();
    }

    private void loadCourseUnits() {
        setBusy(true);
        SwingWorker<List<CourseUnit>, Void> worker = new SwingWorker<List<CourseUnit>, Void>() {
            @Override
            protected List<CourseUnit> doInBackground() throws Exception {
                if (PreviewMode.isEnabled()) { return DemoData.listCourseUnits(); } // PREVIEW ONLY - remove before merging
                return service.listCourseUnits();
            }

            @Override
            protected void done() {
                try {
                    setTableRows(get());
                } catch (Exception ex) {
                    showError("Failed to load course units.", ex);
                } finally {
                    setBusy(false);
                }
            }
        };
        worker.execute();
    }

    private void filterByDepartment() {
        Department selected = (Department) filterDeptCombo.getSelectedItem();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Select a department to filter by.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        setBusy(true);
        SwingWorker<List<CourseUnit>, Void> worker = new SwingWorker<List<CourseUnit>, Void>() {
            @Override
            protected List<CourseUnit> doInBackground() throws Exception {
                if (PreviewMode.isEnabled()) { return DemoData.listCourseUnitsByDepartment(selected.getDeptId()); } // PREVIEW ONLY - remove before merging
                return service.listCourseUnitsByDepartment(selected.getDeptId());
            }

            @Override
            protected void done() {
                try {
                    setTableRows(get());
                } catch (Exception ex) {
                    showError("Failed to filter course units.", ex);
                } finally {
                    setBusy(false);
                }
            }
        };
        worker.execute();
    }

    private void addCourseUnit() {
        CourseUnit courseUnit;
        try {
            courseUnit = readForm();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (codeExists(courseUnit.getCode())) {
            JOptionPane.showMessageDialog(this, "A course unit with this code already exists. Course code must be unique.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        setBusy(true);
        SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                if (PreviewMode.isEnabled()) { DemoData.addCourseUnit(courseUnit); return null; } // PREVIEW ONLY - remove before merging
                service.addCourseUnit(courseUnit);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    JOptionPane.showMessageDialog(CourseUnitsPanel.this, "Course unit added successfully.");
                    clearForm();
                    loadCourseUnits();
                } catch (Exception ex) {
                    showError("Failed to add course unit.", ex);
                } finally {
                    setBusy(false);
                }
            }
        };
        worker.execute();
    }

    private void updateCourseUnit() {
        CourseUnit courseUnit;
        try {
            courseUnit = readForm();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!codeExists(courseUnit.getCode())) {
            JOptionPane.showMessageDialog(this, "Select an existing course unit to update.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        setBusy(true);
        SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                if (PreviewMode.isEnabled()) { DemoData.updateCourseUnit(courseUnit); return null; } // PREVIEW ONLY - remove before merging
                service.updateCourseUnit(courseUnit);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    JOptionPane.showMessageDialog(CourseUnitsPanel.this, "Course unit updated successfully.");
                    clearForm();
                    loadCourseUnits();
                } catch (Exception ex) {
                    showError("Failed to update course unit.", ex);
                } finally {
                    setBusy(false);
                }
            }
        };
        worker.execute();
    }

    private CourseUnit readForm() {
        String code = requireField(codeField.getText(), "Course Code");
        String name = requireField(nameField.getText(), "Course Name");
        String creditText = requireField(creditUnitsField.getText(), "Credit Units");

        int creditUnits;
        try {
            creditUnits = Integer.parseInt(creditText);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Credit Units must be a positive integer.");
        }
        if (creditUnits <= 0) {
            throw new IllegalArgumentException("Credit Units must be a positive integer.");
        }

        Department dept = (Department) homeDeptCombo.getSelectedItem();
        if (dept == null || dept.getDeptId() == null || dept.getDeptId().trim().isEmpty()) {
            throw new IllegalArgumentException("Home Department is required. Create a department first if none exist.");
        }

        return new CourseUnit(code, name, creditUnits, dept.getDeptId());
    }

    private void loadSelectedRowIntoForm() {
        int row = table.getSelectedRow();
        if (row < 0) {
            return;
        }
        codeField.setText(valueAt(row, 0));
        nameField.setText(valueAt(row, 1));
        creditUnitsField.setText(valueAt(row, 2));
        selectHomeDeptById(valueAt(row, 3));
        codeField.setEnabled(false);
    }

    private void selectHomeDeptById(String deptId) {
        for (int i = 0; i < homeDeptCombo.getItemCount(); i++) {
            Department d = homeDeptCombo.getItemAt(i);
            if (d != null && d.getDeptId() != null && d.getDeptId().equalsIgnoreCase(deptId)) {
                homeDeptCombo.setSelectedIndex(i);
                return;
            }
        }
    }

    private void clearForm() {
        codeField.setText("");
        nameField.setText("");
        creditUnitsField.setText("");
        if (homeDeptCombo.getItemCount() > 0) {
            homeDeptCombo.setSelectedIndex(0);
        }
        codeField.setEnabled(true);
        table.clearSelection();
    }

    private void populateDepartmentCombos(List<Department> departments) {
        Department selectedHome = (Department) homeDeptCombo.getSelectedItem();
        Department selectedFilter = (Department) filterDeptCombo.getSelectedItem();
        String selectedHomeId = selectedHome == null ? null : selectedHome.getDeptId();
        String selectedFilterId = selectedFilter == null ? null : selectedFilter.getDeptId();

        homeDeptCombo.removeAllItems();
        filterDeptCombo.removeAllItems();
        for (Department d : departments) {
            homeDeptCombo.addItem(d);
            filterDeptCombo.addItem(d);
        }

        if (selectedHomeId != null) {
            selectComboByDeptId(homeDeptCombo, selectedHomeId);
        }
        if (selectedFilterId != null) {
            selectComboByDeptId(filterDeptCombo, selectedFilterId);
        }
    }

    private void selectComboByDeptId(JComboBox<Department> combo, String deptId) {
        for (int i = 0; i < combo.getItemCount(); i++) {
            Department d = combo.getItemAt(i);
            if (d != null && d.getDeptId() != null && d.getDeptId().equalsIgnoreCase(deptId)) {
                combo.setSelectedIndex(i);
                return;
            }
        }
    }

    private void setTableRows(List<CourseUnit> courseUnits) {
        tableModel.setRowCount(0);
        for (CourseUnit c : courseUnits) {
            tableModel.addRow(new Object[]{
                    c.getCode(),
                    c.getName(),
                    c.getCreditUnits(),
                    c.getHomeDept()
            });
        }
    }

    private boolean codeExists(String code) {
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            String existing = String.valueOf(tableModel.getValueAt(i, 0));
            if (existing.equalsIgnoreCase(code)) {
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
            return "A course unit with the same code already exists. Course code must be unique.";
        }
        if (msg.contains("foreign key") || msg.contains("cannot add or update a child row")) {
            return "The selected Home Department does not exist (foreign key constraint).";
        }
        return "Please check the data and try again. (" + ex.getMessage() + ")";
    }

    private static class DataBundle {
        final List<Department> departments;
        final List<CourseUnit> courseUnits;

        DataBundle(List<Department> departments, List<CourseUnit> courseUnits) {
            this.departments = departments;
            this.courseUnits = courseUnits;
        }
    }
}
