package GUI.admin;

import GUI.admin.preview.DemoData; // PREVIEW ONLY - remove before merging
import GUI.admin.preview.PreviewMode; // PREVIEW ONLY - remove before merging
import models.Staff;
import models.Student;
import models.UserAccount;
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

public class UserAccountsPanel extends JPanel {

    private final AdminManagementService service = new AdminManagementService();
    private final UserAccount actingAdmin;

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"User ID", "Username", "Role", "Linked ID", "Active", "Must Change Password"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);

    private final JButton refreshButton = new JButton("Refresh");
    private final JButton createButton = new JButton("Create");
    private final JButton changeRoleButton = new JButton("Change Role");
    private final JButton deactivateButton = new JButton("Deactivate/Reactivate");
    private final JButton resetPasswordButton = new JButton("Reset Password");

    public UserAccountsPanel() {
        this(null);
    }

    public UserAccountsPanel(UserAccount actingAdmin) {
        this.actingAdmin = actingAdmin;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        add(buildTopPanel(), BorderLayout.NORTH);
        add(buildTablePanel(), BorderLayout.CENTER);
        add(buildBottomPanel(), BorderLayout.SOUTH);

        wireEvents();
        loadAccounts();
    }

    private JPanel buildTopPanel() {
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        top.add(new JLabel("Manage user accounts. Passwords are never shown after creation/reset."));
        top.add(refreshButton);
        return top;
    }

    private JScrollPane buildTablePanel() {
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(24);
        // Hide password hash column not present; nothing to hide. Keep IDs visible for actions.
        return new JScrollPane(table);
    }

    private JPanel buildBottomPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        panel.add(createButton);
        panel.add(changeRoleButton);
        panel.add(deactivateButton);
        panel.add(resetPasswordButton);
        return panel;
    }

    private void wireEvents() {
        refreshButton.addActionListener(e -> loadAccounts());
        createButton.addActionListener(e -> openCreateDialog());
        changeRoleButton.addActionListener(e -> changeRole());
        deactivateButton.addActionListener(e -> toggleActive());
        resetPasswordButton.addActionListener(e -> resetPassword());
    }

    private void loadAccounts() {
        setBusy(true);
        SwingWorker<List<UserAccount>, Void> worker = new SwingWorker<List<UserAccount>, Void>() {
            @Override
            protected List<UserAccount> doInBackground() throws Exception {
                if (PreviewMode.isEnabled()) { return DemoData.listAccounts(); } // PREVIEW ONLY - remove before merging
                return service.listAccounts();
            }

            @Override
            protected void done() {
                try {
                    setTableRows(get());
                } catch (Exception ex) {
                    showError("Failed to load user accounts.", ex);
                } finally {
                    setBusy(false);
                }
            }
        };
        worker.execute();
    }

    private void openCreateDialog() {
        // Load students/staff for linking in background first.
        setBusy(true);
        SwingWorker<CreateData, Void> worker = new SwingWorker<CreateData, Void>() {
            @Override
            protected CreateData doInBackground() throws Exception {
                if (PreviewMode.isEnabled()) { return new CreateData(DemoData.listStudents(), DemoData.listStaff()); } // PREVIEW ONLY - remove before merging
                return new CreateData(service.listStudents(), service.listStaff());
            }

            @Override
            protected void done() {
                try {
                    CreateData data = get();
                    showCreateDialog(data);
                } catch (Exception ex) {
                    showError("Failed to load students/staff for account creation.", ex);
                } finally {
                    setBusy(false);
                }
            }
        };
        worker.execute();
    }

    private void showCreateDialog(CreateData data) {
        JComboBox<UserAccount.Role> roleCombo = new JComboBox<>(UserAccount.Role.values());
        JComboBox<Student> studentCombo = new JComboBox<>();
        for (Student s : data.students) studentCombo.addItem(s);
        studentCombo.setRenderer((list, value, index, isSelected, cellHasFocus) -> {
            JLabel l = new JLabel(value == null ? "" : value.getStudentNo() + " - " + value.getName() + " (" + value.getRegistrationNo() + ")");
            if (isSelected) { l.setOpaque(true); l.setBackground(list.getSelectionBackground()); l.setForeground(list.getSelectionForeground()); }
            return l;
        });

        JComboBox<Staff> staffCombo = new JComboBox<>();
        for (Staff s : data.staff) staffCombo.addItem(s);
        staffCombo.setRenderer((list, value, index, isSelected, cellHasFocus) -> {
            JLabel l = new JLabel(value == null ? "" : value.getStaffId() + " - " + value.getName());
            if (isSelected) { l.setOpaque(true); l.setBackground(list.getSelectionBackground()); l.setForeground(list.getSelectionForeground()); }
            return l;
        });

        JTextField usernameField = new JTextField(20);
        JLabel hint = new JLabel("<html>Student: username/password default to registration number.<br/>"
                + "Staff/HoD: username defaults to Staff ID if blank; password defaults to Staff ID.<br/>"
                + "Admin: enter username; temporary password defaults to username. (TO CONFIRM WITH DESIGN PLAN SECTION 8)</html>");

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        int row = 0;
        addRow(form, gbc, row++, "Role:", roleCombo);
        addRow(form, gbc, row++, "Student (for Student role):", studentCombo);
        addRow(form, gbc, row++, "Staff (for Staff/HoD role):", staffCombo);
        addRow(form, gbc, row++, "Username (admin-chosen / optional for staff):", usernameField);
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 2; gbc.weightx = 1;
        form.add(hint, gbc);

        int result = JOptionPane.showConfirmDialog(this, form, "Create User Account",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        UserAccount.Role role = (UserAccount.Role) roleCombo.getSelectedItem();
        Student selectedStudent = (Student) studentCombo.getSelectedItem();
        Staff selectedStaff = (Staff) staffCombo.getSelectedItem();
        String username = usernameField.getText().trim();

        String studentNo = (role == UserAccount.Role.Student && selectedStudent != null) ? selectedStudent.getStudentNo() : null;
        String staffId = ((role == UserAccount.Role.Staff || role == UserAccount.Role.HoD) && selectedStaff != null) ? selectedStaff.getStaffId() : null;

        if (role == UserAccount.Role.Student && studentNo == null) {
            JOptionPane.showMessageDialog(this, "Select a student for the Student role.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if ((role == UserAccount.Role.Staff || role == UserAccount.Role.HoD) && staffId == null) {
            JOptionPane.showMessageDialog(this, "Select a staff member for Staff/HoD role.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (role == UserAccount.Role.Admin && username.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Username is required for an Admin account.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        setBusy(true);
        SwingWorker<AdminManagementService.CreateAccountResult, Void> createWorker =
                new SwingWorker<AdminManagementService.CreateAccountResult, Void>() {
            @Override
            protected AdminManagementService.CreateAccountResult doInBackground() throws Exception {
                if (PreviewMode.isEnabled()) { // PREVIEW ONLY - remove before merging
                    return DemoData.createAccount(role, studentNo, staffId, username.isEmpty() ? null : username); // PREVIEW ONLY - remove before merging
                } // PREVIEW ONLY - remove before merging
                return service.createAccount(role, studentNo, staffId, username.isEmpty() ? null : username);
            }

            @Override
            protected void done() {
                try {
                    AdminManagementService.CreateAccountResult created = get();
                    String shownUsername = created.getAccount() != null ? created.getAccount().getUsername() : "(created)";
                    JOptionPane.showMessageDialog(UserAccountsPanel.this,
                            "Account created successfully.\n\n"
                                    + "Username: " + shownUsername + "\n"
                                    + "Initial password (show once): " + created.getInitialPassword() + "\n\n"
                                    + "The user must change this password on first login.",
                            "Account Created (Show Once)",
                            JOptionPane.INFORMATION_MESSAGE);
                    loadAccounts();
                } catch (Exception ex) {
                    showError("Failed to create account.", ex);
                } finally {
                    setBusy(false);
                }
            }
        };
        createWorker.execute();
    }

    private void changeRole() {
        UserAccount selected = getSelectedAccount();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Select an account first.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JComboBox<UserAccount.Role> roleCombo = new JComboBox<>(UserAccount.Role.values());
        roleCombo.setSelectedItem(selected.getRole());
        int result = JOptionPane.showConfirmDialog(this, roleCombo, "Change Role for " + selected.getUsername(),
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) return;

        UserAccount.Role newRole = (UserAccount.Role) roleCombo.getSelectedItem();
        if (newRole == null) return;

        // For HoD we may need to warn that department HoD will be set (BR-13 checked in service).
        if (newRole == UserAccount.Role.HoD) {
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Assigning HoD role will also set this staff member as HoD for their department (BR-13 check applies). Continue?",
                    "Confirm HoD Assignment", JOptionPane.YES_NO_OPTION);
            if (confirm != JOptionPane.YES_OPTION) return;
        }

        setBusy(true);
        SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                if (PreviewMode.isEnabled()) { DemoData.assignRole(selected.getUserId(), newRole); return null; } // PREVIEW ONLY - remove before merging
                service.assignRole(selected.getUserId(), newRole);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    JOptionPane.showMessageDialog(UserAccountsPanel.this, "Role updated successfully.");
                    loadAccounts();
                } catch (Exception ex) {
                    showError("Failed to change role.", ex);
                } finally {
                    setBusy(false);
                }
            }
        };
        worker.execute();
    }

    private void toggleActive() {
        UserAccount selected = getSelectedAccount();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Select an account first.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        boolean makeActive = !selected.isActive();
        String action = makeActive ? "reactivate" : "deactivate";
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to " + action + " account '" + selected.getUsername() + "'?",
                "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        int actingAdminId = (actingAdmin == null) ? -1 : actingAdmin.getUserId();

        setBusy(true);
        SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                if (PreviewMode.isEnabled()) { // PREVIEW ONLY - remove before merging
                    if (makeActive) { DemoData.reactivateAccount(selected.getUserId()); } // PREVIEW ONLY - remove before merging
                    else { DemoData.deactivateAccount(selected.getUserId(), actingAdminId); } // PREVIEW ONLY - remove before merging
                    return null; // PREVIEW ONLY - remove before merging
                } // PREVIEW ONLY - remove before merging
                if (makeActive) {
                    service.reactivateAccount(selected.getUserId());
                } else {
                    service.deactivateAccount(selected.getUserId(), actingAdminId);
                }
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    JOptionPane.showMessageDialog(UserAccountsPanel.this, "Account " + (makeActive ? "reactivated" : "deactivated") + " successfully.");
                    loadAccounts();
                } catch (Exception ex) {
                    showError("Failed to " + action + " account.", ex);
                } finally {
                    setBusy(false);
                }
            }
        };
        worker.execute();
    }

    private void resetPassword() {
        UserAccount selected = getSelectedAccount();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Select an account first.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Reset password for '" + selected.getUsername() + "'?\nA new temporary password will be generated and must be changed on next login.",
                "Confirm Password Reset", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        setBusy(true);
        SwingWorker<String, Void> worker = new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() throws Exception {
                if (PreviewMode.isEnabled()) { return DemoData.resetPassword(selected.getUserId()); } // PREVIEW ONLY - remove before merging
                return service.resetPassword(selected.getUserId());
            }

            @Override
            protected void done() {
                try {
                    String newPassword = get();
                    JOptionPane.showMessageDialog(UserAccountsPanel.this,
                            "Password reset successfully.\n\n"
                                    + "Username: " + selected.getUsername() + "\n"
                                    + "Temporary password (show once): " + newPassword + "\n\n"
                                    + "The user must change this password on next login.",
                            "Password Reset (Show Once)",
                            JOptionPane.INFORMATION_MESSAGE);
                    loadAccounts();
                } catch (Exception ex) {
                    showError("Failed to reset password.", ex);
                } finally {
                    setBusy(false);
                }
            }
        };
        worker.execute();
    }

    private void loadSelectedRow() {
        // No form to load; actions use selected row.
    }

    private void setTableRows(List<UserAccount> accounts) {
        tableModel.setRowCount(0);
        for (UserAccount a : accounts) {
            String linkedId = "";
            if (a.getStudentNo() != null && !a.getStudentNo().trim().isEmpty()) {
                linkedId = a.getStudentNo();
            } else if (a.getStaffId() != null && !a.getStaffId().trim().isEmpty()) {
                linkedId = a.getStaffId();
            }
            tableModel.addRow(new Object[]{
                    a.getUserId(),
                    a.getUsername(),
                    a.getRole() == null ? "" : a.getRole().name(),
                    linkedId,
                    a.isActive() ? "Yes" : "No",
                    a.isMustChangePassword() ? "Yes" : "No"
            });
        }
    }

    private UserAccount getSelectedAccount() {
        int row = table.getSelectedRow();
        if (row < 0) return null;
        try {
            int userId = Integer.parseInt(String.valueOf(tableModel.getValueAt(row, 0)));
            String username = String.valueOf(tableModel.getValueAt(row, 1));
            String roleText = String.valueOf(tableModel.getValueAt(row, 2));
            String linkedId = String.valueOf(tableModel.getValueAt(row, 3));
            boolean active = "Yes".equalsIgnoreCase(String.valueOf(tableModel.getValueAt(row, 4)));
            boolean mustChange = "Yes".equalsIgnoreCase(String.valueOf(tableModel.getValueAt(row, 5)));

            UserAccount.Role role = null;
            for (UserAccount.Role r : UserAccount.Role.values()) {
                if (r.name().equalsIgnoreCase(roleText)) { role = r; break; }
            }
            String studentNo = (role == UserAccount.Role.Student) ? linkedId : null;
            String staffId = (role == UserAccount.Role.Staff || role == UserAccount.Role.HoD) ? linkedId : null;
            return new UserAccount(userId, username, null, role, studentNo, staffId, mustChange, active);
        } catch (Exception ex) {
            return null;
        }
    }

    private void addRow(JPanel panel, GridBagConstraints gbc, int row, String label, java.awt.Component field) {
        gbc.gridwidth = 1;
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        panel.add(new JLabel(label), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1;
        panel.add(field, gbc);
    }

    private void setBusy(boolean busy) {
        refreshButton.setEnabled(!busy);
        createButton.setEnabled(!busy);
        changeRoleButton.setEnabled(!busy);
        deactivateButton.setEnabled(!busy);
        resetPasswordButton.setEnabled(!busy);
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
            return "Username already exists or a unique constraint was violated.";
        }
        if (msg.contains("foreign key") || msg.contains("cannot add or update a child row")) {
            return "The linked student/staff record does not exist (foreign key constraint).";
        }
        return "Please check the data and try again. (" + ex.getMessage() + ")";
    }

    private static class CreateData {
        final List<Student> students;
        final List<Staff> staff;

        CreateData(List<Student> students, List<Staff> staff) {
            this.students = students;
            this.staff = staff;
        }
    }
}
