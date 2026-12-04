package GUI.hod;

import javax.swing.DefaultComboBoxModel;
import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumnModel;
import java.awt.Dimension;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.MouseEvent;
import java.util.List;

@SuppressWarnings("serial")
final class AssignLecturersPanel extends HoDPage {
    private final DefaultTableModel model;
    private final JTable table;
    private final JComboBox<HoDMockData.CourseUnit> courseUnit;
    private final JComboBox<String> lecturer;
    private final JTextField academicYear = new JTextField("2026/2027", 18);
    private final JComboBox<Integer> semester = new JComboBox<>(new Integer[]{1, 2});
    private int selectedAssignmentId = -1;

    AssignLecturersPanel(HoDDashboard dashboard) {
        super(dashboard, "Assign Lecturers");
        JPanel content = content();

        model = new DefaultTableModel(new Object[]{"Assignment Id", "Course Unit", "Lecturer", "Academic Year", "Semester"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(model) {
            @Override
            public String getToolTipText(MouseEvent event) {
                int viewRow = rowAtPoint(event.getPoint());
                int viewColumn = columnAtPoint(event.getPoint());
                if (viewRow >= 0 && viewColumn == 1) {
                    return String.valueOf(getValueAt(viewRow, viewColumn));
                }
                return super.getToolTipText(event);
            }
        };
        table.setToolTipText("");
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        HoDTheme.styleTable(table);
        table.setPreferredScrollableViewportSize(new Dimension(900, 190));
        TableColumnModel assignmentColumns = table.getColumnModel();
        assignmentColumns.getColumn(0).setPreferredWidth(110);
        assignmentColumns.getColumn(1).setPreferredWidth(380);
        assignmentColumns.getColumn(1).setMinWidth(280);
        assignmentColumns.getColumn(2).setPreferredWidth(210);
        assignmentColumns.getColumn(2).setMinWidth(160);
        assignmentColumns.getColumn(3).setPreferredWidth(140);
        assignmentColumns.getColumn(3).setMinWidth(110);
        assignmentColumns.getColumn(4).setPreferredWidth(100);
        assignmentColumns.getColumn(4).setMinWidth(90);
        table.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                loadSelectedAssignment();
            }
        });
        JScrollPane tableScroll = HoDTheme.scroll(table);

        courseUnit = new JComboBox<>(new DefaultComboBoxModel<>(data.courseUnits.toArray(new HoDMockData.CourseUnit[0])));
        courseUnit.setSelectedItem(data.courseUnits.get(data.courseUnits.size() - 1));
        List<String> lecturers = data.lecturerNames();
        lecturer = new JComboBox<>(lecturers.toArray(new String[0]));

        JPanel form = HoDTheme.whitePanel();
        form.add(new javax.swing.JLabel("Assignment details"), BorderLayout.NORTH);
        JPanel fields = HoDTheme.fieldGrid();
        HoDTheme.addField(fields, "Course unit", courseUnit, 0, 0);
        HoDTheme.addField(fields, "Lecturer (department staff only)", lecturer, 1, 0);
        HoDTheme.addField(fields, "Academic year", academicYear, 0, 1);
        HoDTheme.addField(fields, "Semester", semester, 1, 1);
        form.add(fields, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        buttons.setOpaque(false);
        javax.swing.JButton assign = HoDTheme.button("Assign", true);
        javax.swing.JButton update = HoDTheme.button("Update", true);
        javax.swing.JButton remove = HoDTheme.button("Remove", false);
        javax.swing.JButton clear = HoDTheme.button("Clear", false);
        remove.setForeground(new java.awt.Color(190, 35, 35));
        assign.addActionListener(event -> assign());
        update.addActionListener(event -> update());
        remove.addActionListener(event -> remove());
        clear.addActionListener(event -> clearForm());
        buttons.add(assign);
        buttons.add(update);
        buttons.add(remove);
        buttons.add(clear);
        JPanel formContent = new JPanel(new BorderLayout(0, 12));
        formContent.setOpaque(false);
        formContent.add(form, BorderLayout.CENTER);
        formContent.add(buttons, BorderLayout.SOUTH);

        JPanel stacked = new JPanel(new BorderLayout(0, 18));
        stacked.setOpaque(false);
        stacked.add(tableScroll, BorderLayout.NORTH);
        stacked.add(formContent, BorderLayout.CENTER);
        JScrollPane assignmentScroll = new JScrollPane(stacked);
        assignmentScroll.setBorder(null);
        assignmentScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        assignmentScroll.getViewport().setBackground(HoDTheme.BG);
        content.add(assignmentScroll, BorderLayout.CENTER);
        refreshTable();
    }

    private void refreshTable() {
        model.setRowCount(0);
        for (HoDMockData.TeachingAssignment assignment : data.assignments) {
            model.addRow(new Object[]{assignment.id, assignment.courseUnit, assignment.lecturer,
                    assignment.academicYear, assignment.semester});
        }
    }

    private void loadSelectedAssignment() {
        int modelRow = table.convertRowIndexToModel(table.getSelectedRow());
        selectedAssignmentId = ((Number) model.getValueAt(modelRow, 0)).intValue();
        HoDMockData.TeachingAssignment assignment = data.findAssignment(selectedAssignmentId);
        if (assignment != null) {
            courseUnit.setSelectedItem(assignment.courseUnit);
            lecturer.setSelectedItem(assignment.lecturer);
            academicYear.setText(assignment.academicYear);
            semester.setSelectedItem(assignment.semester);
        }
    }

    private boolean validateForm(int excludedId) {
        HoDMockData.CourseUnit selectedUnit = (HoDMockData.CourseUnit) courseUnit.getSelectedItem();
        String year = academicYear.getText().trim();
        if (selectedUnit == null || lecturer.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "Select a course unit and a department lecturer.", "Invalid assignment",
                    JOptionPane.WARNING_MESSAGE);
            return false;
        }
        if (!year.matches("\\d{4}/\\d{4}")) {
            JOptionPane.showMessageDialog(this, "Enter the academic year in YYYY/YYYY format.", "Invalid academic year",
                    JOptionPane.WARNING_MESSAGE);
            return false;
        }
        int selectedSemester = (Integer) semester.getSelectedItem();
        if (data.hasAssignment(selectedUnit, year, selectedSemester, excludedId)) {
            JOptionPane.showMessageDialog(this, "This course unit already has an assignment for that year and semester.",
                    "Duplicate assignment", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        return true;
    }

    private void assign() {
        if (!validateForm(-1)) return;
        boolean assigned = data.addAssignment((HoDMockData.CourseUnit) courseUnit.getSelectedItem(),
                (String) lecturer.getSelectedItem(), academicYear.getText().trim(), (Integer) semester.getSelectedItem());
        if (!assigned) {
            JOptionPane.showMessageDialog(this, "This course unit already has an assignment for that year and semester.",
                    "Duplicate assignment", JOptionPane.WARNING_MESSAGE);
            return;
        }
        refreshTable();
        clearForm();
    }

    private void update() {
        if (selectedAssignmentId < 0) {
            JOptionPane.showMessageDialog(this, "Select an assignment to update.", "No assignment selected",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        if (!validateForm(selectedAssignmentId)) return;
        HoDMockData.TeachingAssignment assignment = data.findAssignment(selectedAssignmentId);
        if (assignment == null) {
            JOptionPane.showMessageDialog(this, "The selected assignment is no longer available.", "Assignment not found",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }
        boolean updated = data.updateAssignment(selectedAssignmentId, (HoDMockData.CourseUnit) courseUnit.getSelectedItem(),
                (String) lecturer.getSelectedItem(), academicYear.getText().trim(), (Integer) semester.getSelectedItem());
        if (!updated) {
            JOptionPane.showMessageDialog(this, "The assignment could not be updated. Check for a duplicate or removed assignment.",
                    "Update failed", JOptionPane.WARNING_MESSAGE);
            return;
        }
        refreshTable();
    }

    private void remove() {
        if (selectedAssignmentId < 0) {
            JOptionPane.showMessageDialog(this, "Select an assignment to remove.", "No assignment selected",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Remove the selected teaching assignment?",
                "Confirm removal", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            if (data.removeAssignment(selectedAssignmentId)) {
                refreshTable();
                clearForm();
            } else {
                JOptionPane.showMessageDialog(this, "The selected assignment is no longer available.",
                        "Removal failed", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void clearForm() {
        selectedAssignmentId = -1;
        table.clearSelection();
        if (courseUnit.getItemCount() > 0) courseUnit.setSelectedIndex(courseUnit.getItemCount() - 1);
        if (lecturer.getItemCount() > 0) lecturer.setSelectedIndex(0);
        academicYear.setText("2026/2027");
        semester.setSelectedIndex(0);
    }
}
