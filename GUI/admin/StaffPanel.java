package GUI.admin;

import GUI.admin.preview.DemoData; // PREVIEW ONLY - remove before merging
import GUI.admin.preview.PreviewMode; // PREVIEW ONLY - remove before merging
import models.Department;
import models.Staff;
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
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

public class StaffPanel extends JPanel {

    private final AdminManagementService service = new AdminManagementService();

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"Staff ID", "Name", "Rank", "Date of Birth", "Gender", "Department ID"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);

    private final JTextField staffIdField = new JTextField(18);
    private final JTextField nameField = new JTextField(18);
    private final JTextField rankField = new JTextField(18);
    private final JTextField dobField = new JTextField(18); // yyyy-MM-dd
    private final JTextField genderField = new JTextField(18);
    private final JComboBox<Department> deptCombo = new JComboBox<>();

    private final JButton addButton = new JButton("Add");
    private final JButton updateButton = new JButton("Update");
    private final JButton clearButton = new JButton("Clear");
    private final JButton refreshButton = new JButton("Refresh");

    public StaffPanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        add(buildTopPanel(), BorderLayout.NORTH);
        add(buildTablePanel(), BorderLayout.CENTER);
        add(buildFormPanel(), BorderLayout.SOUTH);

        wireEvents();
        loadDepartmentsAndStaff();
    }

    private JPanel buildTopPanel() {
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        top.add(new JLabel("Manage staff records. Select a row to edit."));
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
        form.setBorder(BorderFactory.createTitledBorder("Staff Details"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        int row = 0;
        addField(form, gbc, row++, "Staff ID:", staffIdField);
        addField(form, gbc, row++, "Name:", nameField);
        addField(form, gbc, row++, "Rank:", rankField);
        addField(form, gbc, row++, "Date of Birth (yyyy-MM-dd):", dobField);
        addField(form, gbc, row++, "Gender:", genderField);

        gbc.gridwidth = 1;
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        form.add(new JLabel("Department:"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1;
        form.add(deptCombo, gbc);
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
        refreshButton.addActionListener(e -> loadDepartmentsAndStaff());
        clearButton.addActionListener(e -> clearForm());
        addButton.addActionListener(e -> addStaff());
        updateButton.addActionListener(e -> updateStaff());
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                loadSelectedRowIntoForm();
            }
        });
    }

    private void loadDepartmentsAndStaff() {
        setBusy(true);
        SwingWorker<DataBundle, Void> worker = new SwingWorker<DataBundle, Void>() {
            @Override
            protected DataBundle doInBackground() throws Exception {
                if (PreviewMode.isEnabled()) { return new DataBundle(DemoData.listDepartments(), DemoData.listStaff()); } // PREVIEW ONLY - remove before merging
                List<Department> departments = service.listDepartments();
                List<Staff> staff = service.listStaff();
                return new DataBundle(departments, staff);
            }

            @Override
            protected void done() {
                try {
                    DataBundle data = get();
                    deptCombo.removeAllItems();
                    for (Department d : data.departments) {
                        deptCombo.addItem(d);
                    }
                    setTableRows(data.staff);
                } catch (Exception ex) {
                    showError("Failed to load staff/departments.", ex);
                } finally {
                    setBusy(false);
                }
            }
        };
        worker.execute();
    }

    private void loadStaffOnly() {
        setBusy(true);
        SwingWorker<List<Staff>, Void> worker = new SwingWorker<List<Staff>, Void>() {
            @Override
            protected List<Staff> doInBackground() throws Exception {
                if (PreviewMode.isEnabled()) { return DemoData.listStaff(); } // PREVIEW ONLY - remove before merging
                return service.listStaff();
            }

            @Override
            protected void done() {
                try {
                    setTableRows(get());
                } catch (Exception ex) {
                    showError("Failed to load staff.", ex);
                } finally {
                    setBusy(false);
                }
            }
        };
        worker.execute();
    }

    private void addStaff() {
        Staff staff;
        try {
            staff = readForm();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (staffIdExists(staff.getStaffId())) {
            JOptionPane.showMessageDialog(this, "A staff member with this Staff ID already exists.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        setBusy(true);
        SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                if (PreviewMode.isEnabled()) { DemoData.addStaff(staff); return null; } // PREVIEW ONLY - remove before merging
                service.addStaff(staff);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    JOptionPane.showMessageDialog(StaffPanel.this, "Staff member added successfully.");
                    clearForm();
                    loadStaffOnly();
                } catch (Exception ex) {
                    showError("Failed to add staff member.", ex);
                } finally {
                    setBusy(false);
                }
            }
        };
        worker.execute();
    }

    private void updateStaff() {
        Staff staff;
        try {
            staff = readForm();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!staffIdExists(staff.getStaffId())) {
            JOptionPane.showMessageDialog(this, "Select an existing staff member to update.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        setBusy(true);
        SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                if (PreviewMode.isEnabled()) { DemoData.updateStaff(staff); return null; } // PREVIEW ONLY - remove before merging
                service.updateStaff(staff);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    JOptionPane.showMessageDialog(StaffPanel.this, "Staff member updated successfully.");
                    clearForm();
                    loadStaffOnly();
                } catch (Exception ex) {
                    showError("Failed to update staff member.", ex);
                } finally {
                    setBusy(false);
                }
            }
        };
        worker.execute();
    }

    private Staff readForm() {
        String staffId = requireField(staffIdField.getText(), "Staff ID");
        String name = requireField(nameField.getText(), "Name");
        String rank = requireField(rankField.getText(), "Rank");
        String dobText = requireField(dobField.getText(), "Date of Birth");
        String gender = requireField(genderField.getText(), "Gender");
        Department dept = (Department) deptCombo.getSelectedItem();
        if (dept == null || dept.getDeptId() == null || dept.getDeptId().trim().isEmpty()) {
            throw new IllegalArgumentException("Department is required. Create a department first if none exist.");
        }

        LocalDate dob;
        try {
            dob = LocalDate.parse(dobText);
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("Date of Birth must be a valid date in format yyyy-MM-dd.");
        }

        return new Staff(staffId, name, rank, dob, gender, dept.getDeptId());
    }

    private void loadSelectedRowIntoForm() {
        int row = table.getSelectedRow();
        if (row < 0) {
            return;
        }
        staffIdField.setText(valueAt(row, 0));
        nameField.setText(valueAt(row, 1));
        rankField.setText(valueAt(row, 2));
        dobField.setText(valueAt(row, 3));
        genderField.setText(valueAt(row, 4));
        selectDepartmentById(valueAt(row, 5));
        staffIdField.setEnabled(false);
    }

    private void selectDepartmentById(String deptId) {
        for (int i = 0; i < deptCombo.getItemCount(); i++) {
            Department d = deptCombo.getItemAt(i);
            if (d != null && d.getDeptId() != null && d.getDeptId().equalsIgnoreCase(deptId)) {
                deptCombo.setSelectedIndex(i);
                return;
            }
        }
    }

    private void clearForm() {
        staffIdField.setText("");
        nameField.setText("");
        rankField.setText("");
        dobField.setText("");
        genderField.setText("");
        if (deptCombo.getItemCount() > 0) {
            deptCombo.setSelectedIndex(0);
        }
        staffIdField.setEnabled(true);
        table.clearSelection();
    }

    private void setTableRows(List<Staff> staffList) {
        tableModel.setRowCount(0);
        for (Staff s : staffList) {
            tableModel.addRow(new Object[]{
                    s.getStaffId(),
                    s.getName(),
                    s.getRank(),
                    s.getDateOfBirth() == null ? "" : s.getDateOfBirth().toString(),
                    s.getGender(),
                    s.getDeptId()
            });
        }
    }

    private boolean staffIdExists(String staffId) {
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            String existing = String.valueOf(tableModel.getValueAt(i, 0));
            if (existing.equalsIgnoreCase(staffId)) {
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
            return "A record with the same ID already exists.";
        }
        if (msg.contains("foreign key") || msg.contains("cannot add or update a child row")) {
            return "The selected department does not exist or a related record is missing (foreign key constraint).";
        }
        return "Please check the data and try again. (" + ex.getMessage() + ")";
    }

    private static class DataBundle {
        final List<Department> departments;
        final List<Staff> staff;

        DataBundle(List<Department> departments, List<Staff> staff) {
            this.departments = departments;
            this.staff = staff;
        }
    }
}
