package GUI.hod;

import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@SuppressWarnings("serial")
final class DepartmentTimetablePanel extends HoDPage {
    private final DefaultTableModel model;
    private final JTable table;

    DepartmentTimetablePanel(HoDDashboard dashboard) {
        super(dashboard, "Department Timetable");
        JPanel content = content();

        JPanel filter = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        filter.setOpaque(false);
        filter.add(new javax.swing.JLabel("Show"));
        JComboBox<String> category = new JComboBox<>(new String[]{"All papers", "CAT", "Final Exam"});
        filter.add(category);
        content.add(filter, BorderLayout.NORTH);

        model = new DefaultTableModel(new Object[]{"Code", "Unit Name", "Lecturer", "Date", "Start Time", "Room"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(model);
        HoDTheme.styleTable(table);
        content.add(HoDTheme.scroll(table), BorderLayout.CENTER);
        content.add(HoDTheme.muted("Read only. Shows every course unit that belongs to the department."),
                BorderLayout.SOUTH);
        category.addActionListener(event -> filter((String) category.getSelectedItem()));
        filter("All papers");
    }

    private void filter(String category) {
        model.setRowCount(0);
        List<HoDMockData.TimetableEntry> entries = new ArrayList<>(data.timetableFor(category));
        entries.sort(Comparator
                .comparing((HoDMockData.TimetableEntry entry) -> LocalDate.parse(entry.date))
                .thenComparing(entry -> LocalTime.parse(entry.startTime)));
        for (HoDMockData.TimetableEntry entry : entries) {
            model.addRow(new Object[]{entry.courseUnit.code, entry.courseUnit.name, entry.lecturer,
                    entry.date, entry.startTime, entry.room});
        }
    }
}
