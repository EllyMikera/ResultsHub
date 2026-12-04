package GUI.hod;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;

@SuppressWarnings("serial")
final class RoomAllocationsPanel extends HoDPage {
    private final JLabel room = new JLabel("-");
    private final JLabel date = new JLabel("-");
    private final JLabel startTime = new JLabel("-");
    private final JLabel capacity = new JLabel("-");
    private final JLabel studentsSeated = new JLabel("-");
    private final DefaultTableModel model;

    RoomAllocationsPanel(HoDDashboard dashboard) {
        super(dashboard, "Room Allocations");
        JPanel content = content();
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        controls.setOpaque(false);
        JComboBox<HoDMockData.CourseUnit> unit =
                new JComboBox<>(data.courseUnits.toArray(new HoDMockData.CourseUnit[0]));
        javax.swing.JButton show = HoDTheme.button("Show", true);
        controls.add(new JLabel("Course unit"));
        controls.add(unit);
        controls.add(show);
        content.add(controls, BorderLayout.NORTH);
        if (!data.roomAllocations.isEmpty()) {
            unit.setSelectedItem(data.roomAllocations.get(0).courseUnit);
        }

        JPanel details = new JPanel(new FlowLayout(FlowLayout.LEFT, 18, 10));
        details.setBackground(java.awt.Color.WHITE);
        details.setBorder(javax.swing.BorderFactory.createLineBorder(HoDTheme.BORDER));
        details.add(pair("Room:", room));
        details.add(pair("Date:", date));
        details.add(pair("Start time:", startTime));
        details.add(pair("Capacity:", capacity));
        details.add(pair("Students seated:", studentsSeated));

        model = new DefaultTableModel(new Object[]{"Student No", "Registration No", "Name", "Room", "Seat No"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable table = new JTable(model);
        HoDTheme.styleTable(table);
        JLabel seatsHeading = new JLabel("Students and their seats");
        seatsHeading.setFont(seatsHeading.getFont().deriveFont(Font.BOLD, 20f));
        seatsHeading.setForeground(HoDTheme.NAVY);
        JPanel seatSection = new JPanel(new BorderLayout(0, 8));
        seatSection.setOpaque(false);
        seatSection.add(seatsHeading, BorderLayout.NORTH);
        seatSection.add(HoDTheme.scroll(table), BorderLayout.CENTER);
        JPanel main = new JPanel(new BorderLayout(0, 14));
        main.setOpaque(false);
        main.add(details, BorderLayout.NORTH);
        main.add(seatSection, BorderLayout.CENTER);
        main.add(HoDTheme.muted("Read only. The department head cannot change allocations."), BorderLayout.SOUTH);
        content.add(main, BorderLayout.CENTER);
        show.addActionListener(event -> showAllocation((HoDMockData.CourseUnit) unit.getSelectedItem()));
        if (unit.getItemCount() > 0) showAllocation((HoDMockData.CourseUnit) unit.getSelectedItem());
    }

    private JPanel pair(String labelText, JLabel value) {
        JPanel pair = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        pair.setOpaque(false);
        JLabel label = new JLabel(labelText);
        label.setFont(label.getFont().deriveFont(java.awt.Font.BOLD));
        pair.add(label);
        pair.add(value);
        return pair;
    }

    private void showAllocation(HoDMockData.CourseUnit unit) {
        model.setRowCount(0);
        HoDMockData.RoomAllocation allocation = data.allocationFor(unit);
        if (allocation == null) {
            room.setText("No allocation");
            date.setText("-");
            startTime.setText("-");
            capacity.setText("-");
            studentsSeated.setText("0");
            return;
        }
        room.setText(allocation.room);
        date.setText(allocation.date);
        startTime.setText(allocation.startTime);
        capacity.setText(String.valueOf(allocation.capacity));
        studentsSeated.setText(String.valueOf(allocation.students.size()));
        for (HoDMockData.SeatAssignment student : allocation.students) {
            model.addRow(new Object[]{student.studentNumber, student.registrationNumber, student.name,
                    student.room, student.seatNumber});
        }
    }
}
