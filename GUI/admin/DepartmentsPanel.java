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
import java.util.List;

public class DepartmentsPanel extends JPanel {

    private final AdminManagementService service = new AdminManagementService();

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"Department ID", "Name", "HoD Staff ID"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);

    private final JTextField deptIdField = new JTextField(18);
    private final JTextField nameField = new JTextField(18);

    private final JComboBox<Staff> hodCombo = new JComboBox<>();
    private final JButton assignHodButton = new JButton("Assign HoD");
    private final JButton clearHodButton = new JButton("Clear HoD");

    private final JButton addButton = new JButton("Add");
    private final JButton updateButton = new JButton("Update");
    private final JButton clearButton = new JButton("Clear");
    private final JButton refreshButton = new JButton("Refresh");

    public DepartmentsPanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        add(buildTopPanel(), BorderLayout.NORTH);
        add(buildTablePanel(), BorderLayout.CENTER);
        add(buildFormPanel(), BorderLayout.SOUTH);

        wireEvents();
        loadDepartments();
    }

    private JPanel buildTopPanel() {
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        top.add(new JLabel("Manage departments. Select a row to edit or assign a HoD."));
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
        form.setBorder(BorderFactory.createTitledBorder("Department Details"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        form.add(new JLabel("Department ID:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        form.add(deptIdField, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        form.add(new JLabel("Name:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        form.add(nameField, gbc);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        buttons.add(addButton);
        buttons.add(updateButton);
        buttons.add(clearButton);
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        form.add(buttons, gbc);

        JPanel hodPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        hodPanel.setBorder(BorderFactory.createTitledBorder("Assign HoD (must belong to the selected department)"));
        hodPanel.add(new JLabel("Department Staff:"));
        hodPanel.add(hodCombo);
        hodPanel.add(assignHodButton);
        hodPanel.add(clearHodButton);

        container.add(form, BorderLayout.CENTER);
        container.add(hodPanel, BorderLayout.SOUTH);
        return container;
    }

    private void wireEvents() {
        refreshButton.addActionListener(e -> loadDepartments());
        clearButton.addActionListener(e -> clearForm());
        addButton.addActionListener(e -> addDepartment());
        updateButton.addActionListener(e -> updateDepartment());
        assignHodButton.addActionListener(e -> assignHod());
        clearHodButton.addActionListener(e -> clearHod());

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                loadSelectedRowIntoForm();
                loadStaffForSelectedDepartment();
            }
        });
    }

    private void loadDepartments() {
        setBusy(true);
        SwingWorker<List<Department>, Void> worker = new SwingWorker<List<Department>, Void>() {
            @Override
            protected List<Department> doInBackground() throws Exception {
                if (PreviewMode.isEnabled()) { return DemoData.listDepartments(); } // PREVIEW ONLY - remove before merging
                return service.listDepartments();
            }

            @Override
            protected void done() {
                try {
                    setTableRows(get());
                } catch (Exception ex) {
                    showError("Failed to load departments.", ex);
                } finally {
                    setBusy(false);
                }
            }
        };
        worker.execute();
    }

    private void loadStaffForSelectedDepartment() {
        String deptId = deptIdField.getText().trim();
        hodCombo.removeAllItems();
        if (deptId.isEmpty()) {
            return;
        }
        setBusy(true);
        SwingWorker<List<Staff>, Void> worker = new SwingWorker<List<Staff>, Void>() {
            @Override
            protected List<Staff> doInBackground() throws Exception {
                if (PreviewMode.isEnabled()) { return DemoData.listStaffByDepartment(deptId); } // PREVIEW ONLY - remove before merging
                return service.listStaffByDepartment(deptId);
            }

            @Override
            protected void done() {
                try {
                    List<Staff> staffList = get();
                    hodCombo.removeAllItems();
                    for (Staff s : staffList) {
                        hodCombo.addItem(s);
                    }
                    // Preselect current HoD if present in table.
                    int row = table.getSelectedRow();
                    if (row >= 0) {
                        String currentHod = valueAt(row, 2);
                        selectHodByStaffId(currentHod);
                    }
                    if (staffList.isEmpty()) {
                        // No staff in this department; combo stays empty.
                    }
                } catch (Exception ex) {
                    showError("Failed to load staff for the selected department.", ex);
                } finally {
                    setBusy(false);
                }
            }
        };
        worker.execute();
    }

    private void addDepartment() {
        Department department;
        try {
            department = readForm();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (deptIdExists(department.getDeptId())) {
            JOptionPane.showMessageDialog(this, "A department with this ID already exists.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        setBusy(true);
        SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                if (PreviewMode.isEnabled()) { DemoData.addDepartment(department); return null; } // PREVIEW ONLY - remove before merging
                service.addDepartment(department);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    JOptionPane.showMessageDialog(DepartmentsPanel.this, "Department added successfully.");
                    clearForm();
                    loadDepartments();
                } catch (Exception ex) {
                    showError("Failed to add department.", ex);
                } finally {
                    setBusy(false);
                }
            }
        };
        worker.execute();
    }

    private void updateDepartment() {
        Department department;
        try {
            department = readFormForUpdate();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!deptIdExists(department.getDeptId())) {
            JOptionPane.showMessageDialog(this, "Select an existing department to update.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        setBusy(true);
        SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                if (PreviewMode.isEnabled()) { DemoData.updateDepartment(department); return null; } // PREVIEW ONLY - remove before merging
                service.updateDepartment(department);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    JOptionPane.showMessageDialog(DepartmentsPanel.this, "Department updated successfully.");
                    clearForm();
                    loadDepartments();
                } catch (Exception ex) {
                    showError("Failed to update department.", ex);
                } finally {
                    setBusy(false);
                }
            }
        };
        worker.execute();
    }

    private void assignHod() {
        String deptId = deptIdField.getText().trim();
        if (deptId.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Select a department first.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Staff selected = (Staff) hodCombo.getSelectedItem();
        if (selected == null) {
            JOptionPane.showMessageDialog(this,
                    "No staff member selected. Only staff belonging to this department can be assigned as HoD.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        setBusy(true);
        SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                if (PreviewMode.isEnabled()) { DemoData.setHoD(deptId, selected.getStaffId()); return null; } // PREVIEW ONLY - remove before merging
                service.setHoD(deptId, selected.getStaffId());
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    JOptionPane.showMessageDialog(DepartmentsPanel.this, "HoD assigned successfully.");
                    loadDepartments();
                } catch (Exception ex) {
                    showError("Failed to assign HoD.", ex);
                } finally {
                    setBusy(false);
                }
            }
        };
        worker.execute();
    }

    private void clearHod() {
        String deptId = deptIdField.getText().trim();
        if (deptId.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Select a department first.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Clear the HoD for department " + deptId + "?",
                "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        setBusy(true);
        SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                if (PreviewMode.isEnabled()) { DemoData.setHoD(deptId, null); return null; } // PREVIEW ONLY - remove before merging
                service.setHoD(deptId, null);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    JOptionPane.showMessageDialog(DepartmentsPanel.this, "HoD cleared.");
                    loadDepartments();
                } catch (Exception ex) {
                    showError("Failed to clear HoD.", ex);
                } finally {
                    setBusy(false);
                }
            }
        };
        worker.execute();
    }

    private Department readForm() {
        String deptId = requireField(deptIdField.getText(), "Department ID");
        String name = requireField(nameField.getText(), "Department Name");
        return new Department(deptId, name, null); // HoD assigned via Assign HoD action (BR-13 checked in service)
    }

    private Department readFormForUpdate() {
        String deptId = requireField(deptIdField.getText(), "Department ID");
        String name = requireField(nameField.getText(), "Department Name");
        // Preserve existing HoD (changes go through Assign HoD / Clear HoD).
        String existingHod = null;
        int row = table.getSelectedRow();
        if (row >= 0 && valueAt(row, 0).equalsIgnoreCase(deptId)) {
            existingHod = valueAt(row, 2);
            if (existingHod.isEmpty()) existingHod = null;
        }
        return new Department(deptId, name, existingHod);
    }

    private void loadSelectedRowIntoForm() {
        int row = table.getSelectedRow();
        if (row < 0) {
            return;
        }
        deptIdField.setText(valueAt(row, 0));
        nameField.setText(valueAt(row, 1));
        deptIdField.setEnabled(false);
    }

    private void selectHodByStaffId(String staffId) {
        if (staffId == null || staffId.isEmpty()) return;
        for (int i = 0; i < hodCombo.getItemCount(); i++) {
            Staff s = hodCombo.getItemAt(i);
            if (s != null && s.getStaffId() != null && s.getStaffId().equalsIgnoreCase(staffId)) {
                hodCombo.setSelectedIndex(i);
                return;
            }
        }
    }

    private void clearForm() {
        deptIdField.setText("");
        nameField.setText("");
        deptIdField.setEnabled(true);
        hodCombo.removeAllItems();
        table.clearSelection();
    }

    private void setTableRows(List<Department> departments) {
        String selectedDeptId = deptIdField.getText().trim();
        tableModel.setRowCount(0);
        for (Department d : departments) {
            tableModel.addRow(new Object[]{
                    d.getDeptId(),
                    d.getName(),
                    d.getHodStaffId() == null ? "" : d.getHodStaffId()
            });
        }
        // Reselect if still present
        if (!selectedDeptId.isEmpty()) {
            for (int i = 0; i < tableModel.getRowCount(); i++) {
                if (valueAt(i, 0).equalsIgnoreCase(selectedDeptId)) {
                    table.setRowSelectionInterval(i, i);
                    break;
                }
            }
        }
    }

    private boolean deptIdExists(String deptId) {
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            if (valueAt(i, 0).equalsIgnoreCase(deptId)) {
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
        assignHodButton.setEnabled(!busy);
        clearHodButton.setEnabled(!busy);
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
            return "The referenced staff/department does not exist or the relationship is invalid (foreign key constraint).";
        }
        return "Please check the data and try again. (" + ex.getMessage() + ")";
    }
}
