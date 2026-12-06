package GUI.hod;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import java.awt.BorderLayout;
import java.awt.FlowLayout;

@SuppressWarnings("serial")
final class DepartmentResultsPanel extends HoDPage {
    private final JLabel lecturer = new JLabel("-");
    private final JLabel studentCount = new JLabel("0");
    private final JLabel average = new JLabel("-");
    private final JLabel highest = new JLabel("-");
    private final JLabel lowest = new JLabel("-");
    private final JTable table;
    private final JComboBox<HoDMockData.CourseUnit> units;

    DepartmentResultsPanel(HoDDashboard dashboard) {
        super(dashboard, "Department Results");
        JPanel content = content();

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        controls.setOpaque(false);
        units = new JComboBox<>(data.courseUnits.toArray(new HoDMockData.CourseUnit[0]));
        javax.swing.JButton load = HoDTheme.button("Load Results", true);
        controls.add(new JLabel("Course unit"));
        controls.add(units);
        controls.add(load);
        content.add(controls, BorderLayout.NORTH);

        JPanel summary = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 12));
        summary.setBackground(java.awt.Color.WHITE);
        summary.setBorder(javax.swing.BorderFactory.createLineBorder(HoDTheme.BORDER));
        summary.add(labelPair("Lecturer:", lecturer));
        summary.add(labelPair("Students:", studentCount));
        summary.add(labelPair("Average total:", average));
        summary.add(labelPair("Highest:", highest));
        summary.add(labelPair("Lowest:", lowest));

        table = HoDTheme.table(new Object[0][0],
                new String[]{"Student Number", "Registration Number", "Name", "Course Work", "Exam", "Total", "Grade"});
        JPanel main = new JPanel(new BorderLayout(0, 12));
        main.setOpaque(false);
        main.add(summary, BorderLayout.NORTH);
        main.add(HoDTheme.scroll(table), BorderLayout.CENTER);
        content.add(main, BorderLayout.CENTER);
        load.addActionListener(event -> loadResults((HoDMockData.CourseUnit) units.getSelectedItem()));
        if (units.getItemCount() > 0) loadResults((HoDMockData.CourseUnit) units.getSelectedItem());
    }

    @Override
    void onShown() {
        loadResults((HoDMockData.CourseUnit) units.getSelectedItem());
    }

    private JPanel labelPair(String name, JLabel value) {
        JPanel pair = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        pair.setOpaque(false);
        JLabel label = new JLabel(name);
        label.setFont(label.getFont().deriveFont(java.awt.Font.BOLD));
        pair.add(label);
        pair.add(value);
        return pair;
    }

    private void loadResults(HoDMockData.CourseUnit unit) {
        DefaultTableModelSupport.replace(table, new Object[0][0]);
        java.util.List<HoDMockData.ResultRow> rows = data.resultsFor(unit);
        if (unit == null || rows.isEmpty()) {
            lecturer.setText(unit == null ? "-" : data.lecturerFor(unit));
            studentCount.setText("0");
            average.setText("-");
            highest.setText("-");
            lowest.setText("-");
            return;
        }

        Object[][] values = new Object[rows.size()][7];
        int sum = 0;
        int max = Integer.MIN_VALUE;
        int min = Integer.MAX_VALUE;
        for (int i = 0; i < rows.size(); i++) {
            HoDMockData.ResultRow row = rows.get(i);
            int total = row.total();
            sum += total;
            max = Math.max(max, total);
            min = Math.min(min, total);
            values[i] = new Object[]{row.studentNumber, row.registrationNumber, row.name,
                    row.courseWork, row.exam, total, row.grade()};
        }
        DefaultTableModelSupport.replace(table, values);
        lecturer.setText(data.lecturerFor(unit));
        studentCount.setText(String.valueOf(rows.size()));
        average.setText(String.format(java.util.Locale.ROOT, "%.1f", (double) sum / rows.size()));
        highest.setText(String.valueOf(max));
        lowest.setText(String.valueOf(min));
    }

    private static final class DefaultTableModelSupport {
        static void replace(JTable table, Object[][] rows) {
            javax.swing.table.DefaultTableModel model = (javax.swing.table.DefaultTableModel) table.getModel();
            model.setRowCount(0);
            for (Object[] row : rows) model.addRow(row);
        }
    }
}
