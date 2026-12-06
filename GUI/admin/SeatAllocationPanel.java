package GUI.admin;

import GUI.admin.preview.DemoData; // PREVIEW ONLY - remove before merging
import GUI.admin.preview.PreviewMode; // PREVIEW ONLY - remove before merging
import models.SeatAllocationView;
import services.SeatAllocationService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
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

public class SeatAllocationPanel extends JPanel {

    private final SeatAllocationService service = new SeatAllocationService();

    private final JComboBox<SeatAllocationService.AssessmentOption> assessmentCombo = new JComboBox<>();
    private final JTextField academicYearField = new JTextField(10);
    private final JComboBox<String> semesterCombo = new JComboBox<>(new String[]{"Semester 1", "Semester 2"});

    private final JButton refreshButton = new JButton("Refresh");
    private final JButton loadButton = new JButton("Load Allocation");
    private final JButton allocateButton = new JButton("Allocate Seats");

    private final JProgressBar progressBar = new JProgressBar();
    private final JLabel statusLabel = new JLabel("Select an assessment and click Allocate Seats.");

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"Student No", "Student Name", "Room", "Seat"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);

    private final JLabel summaryLabel = new JLabel("Students: 0 | Rooms used: 0 | Capacity: 0");

    public SeatAllocationPanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        semesterCombo.setEditable(true);
        progressBar.setIndeterminate(false);
        progressBar.setStringPainted(true);
        progressBar.setString("Idle");

        add(buildTopPanel(), BorderLayout.NORTH);
        add(buildTablePanel(), BorderLayout.CENTER);
        add(buildBottomPanel(), BorderLayout.SOUTH);

        wireEvents();
        loadAssessmentOptions();
    }

    private JPanel buildTopPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Assessment Selection"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        panel.add(new JLabel("Assessment (from Timetable):"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        panel.add(assessmentCombo, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        panel.add(new JLabel("Academic Year (e.g. 2025/2026):"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        panel.add(academicYearField, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
        panel.add(new JLabel("Semester:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        panel.add(semesterCombo, gbc);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        buttons.add(refreshButton);
        buttons.add(loadButton);
        buttons.add(allocateButton);

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        panel.add(buttons, gbc);

        return panel;
    }

    private JScrollPane buildTablePanel() {
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(24);
        return new JScrollPane(table);
    }

    private JPanel buildBottomPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;

        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(summaryLabel, gbc);

        gbc.gridy = 1;
        panel.add(statusLabel, gbc);

        gbc.gridy = 2;
        progressBar.setIndeterminate(false);
        panel.add(progressBar, gbc);
        return panel;
    }

    private void wireEvents() {
        refreshButton.addActionListener(e -> loadAssessmentOptions());
        loadButton.addActionListener(e -> loadExistingAllocation());
        allocateButton.addActionListener(e -> startAllocateFlow());
    }

    private void loadAssessmentOptions() {
        setBusy(true, "Loading assessments...");
        SwingWorker<List<SeatAllocationService.AssessmentOption>, Void> worker =
                new SwingWorker<List<SeatAllocationService.AssessmentOption>, Void>() {
            @Override
            protected List<SeatAllocationService.AssessmentOption> doInBackground() throws Exception {
                if (PreviewMode.isEnabled()) { return DemoData.listAssessmentOptions(); } // PREVIEW ONLY - remove before merging
                return service.listAssessmentOptions();
            }

            @Override
            protected void done() {
                try {
                    List<SeatAllocationService.AssessmentOption> options = get();
                    assessmentCombo.removeAllItems();
                    for (SeatAllocationService.AssessmentOption opt : options) {
                        assessmentCombo.addItem(opt);
                    }
                    statusLabel.setText(options.isEmpty()
                            ? "No assessments found. Create room allocations in the Timetable tab first."
                            : "Loaded " + options.size() + " assessment(s).");
                } catch (Exception ex) {
                    showError("Failed to load assessments.", ex);
                } finally {
                    setBusy(false, null);
                }
            }
        };
        worker.execute();
    }

    private void loadExistingAllocation() {
        SeatAllocationService.AssessmentOption option = getSelectedOption();
        if (option == null) {
            JOptionPane.showMessageDialog(this, "Select an assessment first.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        setBusy(true, "Loading existing seat allocation...");
        SwingWorker<List<SeatAllocationView>, Void> worker = new SwingWorker<List<SeatAllocationView>, Void>() {
            @Override
            protected List<SeatAllocationView> doInBackground() throws Exception {
                if (PreviewMode.isEnabled()) { // PREVIEW ONLY - remove before merging
                    return DemoData.viewSeatAllocation(option.getCourseCode(), option.getAssessmentType(), option.getDate(), option.getStartTime(), option.getEndTime()); // PREVIEW ONLY - remove before merging
                } // PREVIEW ONLY - remove before merging
                return service.viewSeatAllocation(
                        option.getCourseCode(), option.getAssessmentType(),
                        option.getDate(), option.getStartTime(), option.getEndTime());
            }

            @Override
            protected void done() {
                try {
                    List<SeatAllocationView> rows = get();
                    setTableRows(rows);
                    updateSummary(rows);
                    statusLabel.setText(rows.isEmpty()
                            ? "No seat allocation found for the selected assessment."
                            : "Loaded existing seat allocation.");
                } catch (Exception ex) {
                    showError("Failed to load seat allocation.", ex);
                } finally {
                    setBusy(false, null);
                }
            }
        };
        worker.execute();
    }

    private void startAllocateFlow() {
        SeatAllocationService.AssessmentOption option = getSelectedOption();
        if (option == null) {
            JOptionPane.showMessageDialog(this, "Select an assessment first.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String academicYear = academicYearField.getText().trim();
        Object semObj = semesterCombo.getSelectedItem();
        String semester = semObj == null ? "" : semObj.toString().trim();
        if (academicYear.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Academic Year is required.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (semester.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Semester is required.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Step 1: check if seats already exist (background), then ask user about replacement.
        setBusy(true, "Checking existing seat allocations...");
        SwingWorker<Boolean, Void> checkWorker = new SwingWorker<Boolean, Void>() {
            @Override
            protected Boolean doInBackground() throws Exception {
                // true = no existing allocation (available)
                if (PreviewMode.isEnabled()) { // PREVIEW ONLY - remove before merging
                    return DemoData.checkSeatAvailability(option.getCourseCode(), option.getAssessmentType(), option.getDate(), option.getStartTime(), option.getEndTime()); // PREVIEW ONLY - remove before merging
                } // PREVIEW ONLY - remove before merging
                return service.checkSeatAvailability(
                        option.getCourseCode(), option.getAssessmentType(),
                        option.getDate(), option.getStartTime(), option.getEndTime());
            }

            @Override
            protected void done() {
                try {
                    boolean available = get();
                    if (!available) {
                        int confirm = JOptionPane.showConfirmDialog(
                                SeatAllocationPanel.this,
                                "Seat allocations already exist for this assessment.\n"
                                        + "Do you want to replace the existing allocation?\n\n"
                                        + "This will delete and recreate the seat allocations in one transaction.",
                                "Replace Existing Allocation",
                                JOptionPane.YES_NO_OPTION,
                                JOptionPane.WARNING_MESSAGE
                        );
                        if (confirm != JOptionPane.YES_OPTION) {
                            statusLabel.setText("Allocation cancelled. Existing allocation was not changed.");
                            setBusy(false, null);
                            return;
                        }
                        runAllocation(option, academicYear, semester, true);
                    } else {
                        runAllocation(option, academicYear, semester, false);
                    }
                } catch (Exception ex) {
                    showError("Failed to check existing seat allocations.", ex);
                    setBusy(false, null);
                }
            }
        };
        checkWorker.execute();
    }

    private void runAllocation(SeatAllocationService.AssessmentOption option, String academicYear, String semester, boolean replaceExisting) {
        setBusy(true, replaceExisting ? "Replacing seat allocation (transaction)..." : "Allocating seats...");

        SwingWorker<AllocationResult, Integer> worker = new SwingWorker<AllocationResult, Integer>() {
            @Override
            protected AllocationResult doInBackground() throws Exception {
                publish(10);
                // Service performs capacity checks and the replace+insert in one DB transaction.
                if (PreviewMode.isEnabled()) { // PREVIEW ONLY - remove before merging
                    SeatAllocationService.AllocationSummary summary = DemoData.allocateSeats( // PREVIEW ONLY - remove before merging
                            option.getCourseCode(), option.getAssessmentType(), // PREVIEW ONLY - remove before merging
                            option.getDate(), option.getStartTime(), option.getEndTime(), // PREVIEW ONLY - remove before merging
                            academicYear, semester, replaceExisting); // PREVIEW ONLY - remove before merging
                    publish(80); // PREVIEW ONLY - remove before merging
                    List<SeatAllocationView> rows = DemoData.viewSeatAllocation( // PREVIEW ONLY - remove before merging
                            option.getCourseCode(), option.getAssessmentType(), // PREVIEW ONLY - remove before merging
                            option.getDate(), option.getStartTime(), option.getEndTime()); // PREVIEW ONLY - remove before merging
                    publish(100); // PREVIEW ONLY - remove before merging
                    return new AllocationResult(summary, rows); // PREVIEW ONLY - remove before merging
                } // PREVIEW ONLY - remove before merging
                SeatAllocationService.AllocationSummary summary = service.allocateSeats(
                        option.getCourseCode(), option.getAssessmentType(),
                        option.getDate(), option.getStartTime(), option.getEndTime(),
                        academicYear, semester, replaceExisting);
                publish(80);
                List<SeatAllocationView> rows = service.viewSeatAllocation(
                        option.getCourseCode(), option.getAssessmentType(),
                        option.getDate(), option.getStartTime(), option.getEndTime());
                publish(100);
                return new AllocationResult(summary, rows);
            }

            @Override
            protected void process(List<Integer> chunks) {
                int value = chunks.get(chunks.size() - 1);
                progressBar.setIndeterminate(false);
                progressBar.setValue(value);
                progressBar.setString(value + "%");
            }

            @Override
            protected void done() {
                try {
                    AllocationResult result = get();
                    setTableRows(result.rows);
                    updateSummary(result.rows);
                    SeatAllocationService.AllocationSummary s = result.summary;
                    summaryLabel.setText("Students: " + s.getStudentsAllocated()
                            + " | Rooms used: " + s.getRoomsUsed()
                            + " | Capacity: " + s.getTotalCapacity());
                    statusLabel.setText("Seat allocation completed successfully.");
                    JOptionPane.showMessageDialog(SeatAllocationPanel.this,
                            "Seat allocation completed.\n"
                                    + "Students allocated: " + s.getStudentsAllocated() + "\n"
                                    + "Rooms used: " + s.getRoomsUsed() + "\n"
                                    + "Total capacity: " + s.getTotalCapacity(),
                            "Allocation Complete",
                            JOptionPane.INFORMATION_MESSAGE);
                } catch (Exception ex) {
                    showError("Failed to allocate seats.", ex);
                } finally {
                    setBusy(false, null);
                }
            }
        };
        worker.execute();
    }

    private void setTableRows(List<SeatAllocationView> rows) {
        tableModel.setRowCount(0);
        for (SeatAllocationView v : rows) {
            String room = v.getRoomId();
            if (v.getRoomName() != null && !v.getRoomName().trim().isEmpty()) {
                room = v.getRoomId() + " - " + v.getRoomName();
            }
            tableModel.addRow(new Object[]{
                    v.getStudentNo(),
                    v.getStudentName(),
                    room,
                    v.getSeatNumber()
            });
        }
    }

    private void updateSummary(List<SeatAllocationView> rows) {
        int students = rows.size();
        long roomsUsed = rows.stream().map(SeatAllocationView::getRoomId).distinct().count();
        // Capacity is not derivable from view rows without another query; show rooms/students here.
        // The allocation result message shows exact capacity after allocation.
        summaryLabel.setText("Students: " + students + " | Rooms used: " + roomsUsed + " | Capacity: (see allocation result)");
    }

    private SeatAllocationService.AssessmentOption getSelectedOption() {
        Object selected = assessmentCombo.getSelectedItem();
        if (selected instanceof SeatAllocationService.AssessmentOption) {
            return (SeatAllocationService.AssessmentOption) selected;
        }
        return null;
    }

    private void setBusy(boolean busy, String message) {
        allocateButton.setEnabled(!busy);
        loadButton.setEnabled(!busy);
        refreshButton.setEnabled(!busy);
        assessmentCombo.setEnabled(!busy);
        progressBar.setIndeterminate(busy);
        if (busy) {
            progressBar.setString(message == null ? "Working..." : message);
            statusLabel.setText(message == null ? "Working..." : message);
        } else {
            progressBar.setIndeterminate(false);
            progressBar.setValue(0);
            progressBar.setString("Idle");
            if (message != null) {
                statusLabel.setText(message);
            }
        }
    }

    private void showError(String friendlyMessage, Exception ex) {
        Throwable cause = ex;
        if (ex instanceof java.util.concurrent.ExecutionException && ex.getCause() != null) {
            cause = ex.getCause();
        }
        if (cause instanceof IllegalArgumentException) {
            JOptionPane.showMessageDialog(this, cause.getMessage(), "Validation / Allocation Rule", JOptionPane.WARNING_MESSAGE);
            statusLabel.setText(cause.getMessage());
            return;
        }
        if (cause instanceof SQLException) {
            SQLException sqlEx = (SQLException) cause;
            String msg = friendlySqlMessage(sqlEx);
            JOptionPane.showMessageDialog(this, friendlyMessage + "\n" + msg, "Database Error", JOptionPane.ERROR_MESSAGE);
            statusLabel.setText(friendlyMessage);
            return;
        }
        JOptionPane.showMessageDialog(this,
                friendlyMessage + "\n" + (cause.getMessage() == null ? "Unexpected error." : cause.getMessage()),
                "Error", JOptionPane.ERROR_MESSAGE);
        statusLabel.setText(friendlyMessage);
    }

    private String friendlySqlMessage(SQLException ex) {
        String msg = ex.getMessage() == null ? "" : ex.getMessage().toLowerCase();
        if (msg.contains("duplicate") || msg.contains("unique")) {
            return "A seat allocation conflict was detected (duplicate/unique constraint). The allocation was not completed.";
        }
        if (msg.contains("foreign key") || msg.contains("cannot add or update a child row")) {
            return "A related record is missing (student/room/allocation). Check timetable and registrations.";
        }
        return "Please check the data and try again. (" + ex.getMessage() + ")";
    }

    private static class AllocationResult {
        final SeatAllocationService.AllocationSummary summary;
        final List<SeatAllocationView> rows;

        AllocationResult(SeatAllocationService.AllocationSummary summary, List<SeatAllocationView> rows) {
            this.summary = summary;
            this.rows = rows;
        }
    }
}
