package GUI.staff;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

import static GUI.staff.StaffUI.*;

class TimetablePage extends JPanel {

    private final StaffDashboard owner;
    private final JComboBox<String> deptBox =
            combo(new String[]{"All departments", "Computer Science", "Information Technology"}, 153);
    private final JComboBox<String> showBox = combo(new String[]{"All papers", "Tests", "Exams"}, 110);
    private final DefaultTableModel model =
            noEdit(new String[]{"Code", "Unit Name", "Date", "Start Time", "Room"});
    private final JTable table = makeTable(model, 30, new int[]{139, 338, 143, 137, 93});
    private final JScrollPane scroll = scrollOf(table);

    TimetablePage(StaffDashboard owner) {
        super(new BorderLayout());
        this.owner = owner;
        setBackground(PAGE_BG);
        setOpaque(true);

        JPanel body = vbox(PAGE_BG);
        body.setBorder(new EmptyBorder(20, 24, 16, 24));
        JPanel g1 = rowBox(PAGE_BG, 10, lbl("Department", Font.BOLD, 15, TEXT, PAGE_BG), deptBox);
        JPanel g2 = rowBox(PAGE_BG, 10, lbl("Show", Font.BOLD, 15, TEXT, PAGE_BG), showBox);
        JPanel row = rowBox(PAGE_BG, 20, g1, g2);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        body.add(row);
        body.add(Box.createVerticalStrut(14));
        scroll.setAlignmentX(Component.LEFT_ALIGNMENT);
        body.add(scroll);
        body.add(Box.createVerticalStrut(12));
        JLabel note = lbl("Read only.", Font.PLAIN, 12, MUTED, PAGE_BG);
        note.setAlignmentX(Component.LEFT_ALIGNMENT);
        body.add(note);

        add(shell(owner, "Test and Exam Timetable (Faculty)", true, topAligned(body)), BorderLayout.CENTER);

        deptBox.addActionListener(e -> refresh());
        showBox.addActionListener(e -> refresh());
        refresh();
    }

    private void refresh() {
        String dept = (String) deptBox.getSelectedItem();
        String show = (String) showBox.getSelectedItem();
        model.setRowCount(0);
        for (String[] r : owner.store().exams) {
            boolean deptOk = "All departments".equals(dept) || r[5].equals(dept);
            boolean typeOk = "All papers".equals(show)
                    || ("Tests".equals(show) && r[6].equals("Test"))
                    || ("Exams".equals(show) && r[6].equals("Exam"));
            if (deptOk && typeOk) {
                model.addRow(new Object[]{r[0], r[1], r[2], r[3], r[4]});
            }
        }
        fit(scroll, table, 30);
        revalidate();
        repaint();
    }
}