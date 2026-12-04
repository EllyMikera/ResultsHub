package GUI.hod;

import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableColumnModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;

@SuppressWarnings("serial")
final class DepartmentCourseUnitsPanel extends HoDPage {
    private final DefaultTableModel model;
    private final JTable table;

    DepartmentCourseUnitsPanel(HoDDashboard dashboard) {
        super(dashboard, "Department Course Units");
        JPanel content = content();
        model = new DefaultTableModel(new Object[0][0],
                new String[]{"Code", "Unit Name", "Credit Units", "Assigned Lecturer"}) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(model);
        HoDTheme.styleTable(table);
        TableColumnModel columns = table.getColumnModel();
        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable source, Object value, boolean selected,
                                                           boolean focused, int row, int column) {
                Component component = super.getTableCellRendererComponent(source, value, selected, focused, row, column);
                int modelRow = source.convertRowIndexToModel(row);
                boolean unassigned = "Not assigned".equals(source.getModel().getValueAt(modelRow, 3));
                component.setBackground(selected ? HoDTheme.SELECTED : (unassigned ? HoDTheme.UNASSIGNED : Color.WHITE));
                return component;
            }
        };
        for (int column = 0; column < columns.getColumnCount(); column++) {
            columns.getColumn(column).setCellRenderer(renderer);
        }
        content.add(HoDTheme.scroll(table), BorderLayout.CENTER);
        refreshRows();

        JPanel footer = new JPanel(new BorderLayout(0, 14));
        footer.setOpaque(false);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        actions.setOpaque(false);
        JButton assign = HoDTheme.button("Assign Lecturers", true);
        assign.addActionListener(event -> dashboard.showPage("assignments"));
        actions.add(assign);
        footer.add(actions, BorderLayout.NORTH);
        footer.add(HoDTheme.muted("Read only. Units shaded yellow have no lecturer yet. Course units are added by the system administrator."),
                BorderLayout.SOUTH);
        content.add(footer, BorderLayout.SOUTH);
    }

    private void refreshRows() {
        model.setRowCount(0);
        for (HoDMockData.CourseUnit unit : data.courseUnits) {
            model.addRow(new Object[]{unit.code, unit.name, unit.creditUnits, data.lecturerFor(unit)});
        }
    }

    @Override
    void onShown() {
        refreshRows();
    }
}
