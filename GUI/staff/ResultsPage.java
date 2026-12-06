package GUI.staff;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

import static GUI.staff.StaffUI.*;

class ResultsPage extends JPanel {

    private final StaffDashboard owner;
    private final JComboBox<String> unitBox;
    private final DefaultTableModel model =
            noEdit(new String[]{"Student No", "Registration No", "Name", "Course Work", "Exam", "Total"});
    private final JTable table = makeTable(model, 28, new int[]{148, 196, 168, 168, 88, 81});
    private final JScrollPane scroll = scrollOf(table);
    private final JLabel editing = lbl("Select a student", Font.PLAIN, 15, TEXT, Color.WHITE);
    private final JTextField cwField = field(90);
    private final JTextField examField = field(90);
    private List<String[]> current = new ArrayList<>();

    ResultsPage(StaffDashboard owner, String preUnitCode, String preRegNo) {
        super(new BorderLayout());
        this.owner = owner;
        setBackground(PAGE_BG);
        setOpaque(true);

        unitBox = combo(owner.store().units.toArray(new String[0]), 309);

        JButton load = button("Load", true, 60, 34);
        load.addActionListener(e -> loadUnit(null));
        JButton save = button("Save changes", true, 139, 36);
        save.addActionListener(e -> saveChanges());
        JButton cancel = button("Cancel", false, 85, 36);
        cancel.addActionListener(e -> fillForm());

        JPanel body = vbox(PAGE_BG);
        body.setBorder(new EmptyBorder(16, 24, 16, 24));
        JPanel row = rowBox(PAGE_BG, 10,
                lbl("Course unit (only units you teach)", Font.BOLD, 15, TEXT, PAGE_BG), unitBox, load);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        body.add(row);
        body.add(Box.createVerticalStrut(12));
        scroll.setAlignmentX(Component.LEFT_ALIGNMENT);
        body.add(scroll);
        body.add(Box.createVerticalStrut(12));
        JPanel rec = buildRecord(save, cancel);
        rec.setAlignmentX(Component.LEFT_ALIGNMENT);
        body.add(rec);

        add(shell(owner, "View and Edit Results", true, topAligned(body)), BorderLayout.CENTER);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                fillForm();
            }
        });

        if (preUnitCode != null) {
            for (int i = 0; i < unitBox.getItemCount(); i++) {
                if (unitCode(unitBox.getItemAt(i)).equals(preUnitCode)) {
                    unitBox.setSelectedIndex(i);
                    break;
                }
            }
        }
        loadUnit(preRegNo);
    }

    private JPanel buildRecord(JButton save, JButton cancel) {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(Color.WHITE);
        p.setOpaque(true);
        p.setBorder(new CompoundBorder(new LineBorder(GRID, 1), new EmptyBorder(12, 12, 12, 12)));
        p.setPreferredSize(new Dimension(10, 80));
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));

        GridBagConstraints g = new GridBagConstraints();
        g.gridy = 0;
        g.anchor = GridBagConstraints.SOUTHWEST;

        JPanel ed = vbox(Color.WHITE);
        JLabel edTitle = lbl("Editing", Font.BOLD, 15, TEXT, Color.WHITE);
        edTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        editing.setAlignmentX(Component.LEFT_ALIGNMENT);
        ed.add(edTitle);
        ed.add(editing);
        g.gridx = 0;
        g.insets = new Insets(0, 0, 4, 14);
        p.add(ed, g);

        g.gridx = 1;
        g.insets = new Insets(0, 0, 0, 14);
        p.add(labelled("Course Work", cwField), g);
        g.gridx = 2;
        p.add(labelled("Exam", examField), g);
        g.gridx = 3;
        p.add(save, g);
        g.gridx = 4;
        p.add(cancel, g);

        JPanel filler = new JPanel();
        filler.setBackground(Color.WHITE);
        filler.setOpaque(true);
        g.gridx = 5;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        p.add(filler, g);
        return p;
    }

    private JPanel labelled(String text, JComponent input) {
        JPanel col = vbox(Color.WHITE);
        JLabel l = lbl(text, Font.PLAIN, 15, TEXT, Color.WHITE);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        input.setAlignmentX(Component.LEFT_ALIGNMENT);
        col.add(l);
        col.add(Box.createVerticalStrut(3));
        col.add(input);
        return col;
    }

    private void loadUnit(String regNo) {
        String item = (String) unitBox.getSelectedItem();
        current = item == null ? new ArrayList<>()
                : owner.store().results.getOrDefault(unitCode(item), new ArrayList<>());
        model.setRowCount(0);
        for (String[] r : current) {
            int total = Integer.parseInt(r[3]) + Integer.parseInt(r[4]);
            model.addRow(new Object[]{r[0], r[1], r[2], r[3], r[4], String.valueOf(total)});
        }
        fit(scroll, table, 28);
        int idx = current.isEmpty() ? -1 : 0;
        if (regNo != null) {
            for (int i = 0; i < current.size(); i++) {
                if (current.get(i)[1].equals(regNo)) {
                    idx = i;
                    break;
                }
            }
        }
        if (idx >= 0) {
            table.setRowSelectionInterval(idx, idx);
        } else {
            table.clearSelection();
            fillForm();
        }
        revalidate();
        repaint();
    }

    private void fillForm() {
        int i = table.getSelectedRow();
        if (i < 0 || i >= current.size()) {
            editing.setText("Select a student");
            cwField.setText("");
            examField.setText("");
            return;
        }
        String[] r = current.get(i);
        editing.setText(r[0] + " " + r[2]);
        cwField.setText(r[3]);
        examField.setText(r[4]);
    }

    private void saveChanges() {
        int i = table.getSelectedRow();
        if (i < 0) {
            JOptionPane.showMessageDialog(this, "Select a student first.");
            return;
        }
        Integer cw = parseMark(this, cwField.getText(), "Course Work");
        if (cw == null) {
            return;
        }
        Integer ex = parseMark(this, examField.getText(), "Exam");
        if (ex == null) {
            return;
        }
        if (cw + ex > 100) {
            JOptionPane.showMessageDialog(this, "Course Work and Exam together cannot exceed 100.");
            return;
        }
        String[] r = current.get(i);
        r[3] = String.valueOf(cw);
        r[4] = String.valueOf(ex);
        model.setValueAt(r[3], i, 3);
        model.setValueAt(r[4], i, 4);
        model.setValueAt(String.valueOf(cw + ex), i, 5);
        JOptionPane.showMessageDialog(this, "Marks saved.");
    }
}