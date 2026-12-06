package GUI.staff;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static GUI.staff.StaffUI.*;

class ComplaintsPage extends JPanel {

    private final StaffDashboard owner;
    private final DefaultTableModel model = noEdit(new String[]{"Student", "Unit", "Date", "Status"});
    private final JTable table = makeTable(model, 30, new int[]{381, 162, 164, 143});
    private final JScrollPane scroll = scrollOf(table);
    private final JTextArea message = new JTextArea();

    ComplaintsPage(StaffDashboard owner) {
        super(new BorderLayout());
        this.owner = owner;
        setBackground(PAGE_BG);
        setOpaque(true);

        for (String[] c : owner.store().complaints) {
            model.addRow(new Object[]{c[0], c[1], c[2], c[3]});
        }
        fit(scroll, table, 30);

        message.setEditable(false);
        message.setLineWrap(true);
        message.setWrapStyleWord(true);
        message.setOpaque(true);
        message.setBackground(MSG_BG);
        message.setForeground(Color.BLACK);
        message.setCaretColor(Color.BLACK);
        message.setFont(font(Font.PLAIN, 15));
        message.setBorder(new CompoundBorder(new LineBorder(GRID, 1), new EmptyBorder(6, 8, 6, 8)));
        message.setPreferredSize(new Dimension(10, 68));
        message.setMaximumSize(new Dimension(Integer.MAX_VALUE, 68));
        message.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton open = button("Open in Results page", true, 176, 36);
        open.addActionListener(e -> openInResults());
        JButton resolve = button("Mark as resolved", false, 149, 36);
        resolve.addActionListener(e -> markResolved());

        JPanel rec = vbox(Color.WHITE);
        rec.setBorder(new CompoundBorder(new LineBorder(GRID, 1), new EmptyBorder(14, 14, 14, 14)));
        rec.setPreferredSize(new Dimension(10, 192));
        rec.setMaximumSize(new Dimension(Integer.MAX_VALUE, 192));
        rec.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel title = lbl("Selected complaint", Font.BOLD, 15, TEXT, Color.WHITE);
        JLabel sub = lbl("Message from student", Font.PLAIN, 15, TEXT, Color.WHITE);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);
        JPanel buttons = rowBox(Color.WHITE, 10, open, resolve);
        buttons.setAlignmentX(Component.LEFT_ALIGNMENT);
        rec.add(title);
        rec.add(Box.createVerticalStrut(6));
        rec.add(sub);
        rec.add(Box.createVerticalStrut(8));
        rec.add(message);
        rec.add(Box.createVerticalStrut(8));
        rec.add(buttons);

        JPanel body = vbox(PAGE_BG);
        body.setBorder(new EmptyBorder(16, 24, 16, 24));
        scroll.setAlignmentX(Component.LEFT_ALIGNMENT);
        body.add(scroll);
        body.add(Box.createVerticalStrut(12));
        body.add(rec);

        add(shell(owner, "Student Complaints", true, topAligned(body)), BorderLayout.CENTER);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int i = table.getSelectedRow();
                message.setText(i < 0 ? "" : owner.store().complaints.get(i)[4]);
            }
        });
        if (!owner.store().complaints.isEmpty()) {
            table.setRowSelectionInterval(0, 0);
        }
    }

    private void openInResults() {
        int i = table.getSelectedRow();
        if (i < 0) {
            JOptionPane.showMessageDialog(this, "Select a complaint first.");
            return;
        }
        String[] c = owner.store().complaints.get(i);
        Matcher m = Pattern.compile("\\(([^)]+)\\)").matcher(c[0]);
        String reg = m.find() ? m.group(1) : null;
        boolean known = false;
        for (String u : owner.store().units) {
            if (unitCode(u).equals(c[1])) {
                known = true;
                break;
            }
        }
        if (!known) {
            JOptionPane.showMessageDialog(this, "You do not teach " + c[1] + ".");
            return;
        }
        owner.showPage(new ResultsPage(owner, c[1], reg));
    }

    private void markResolved() {
        int i = table.getSelectedRow();
        if (i < 0) {
            JOptionPane.showMessageDialog(this, "Select a complaint first.");
            return;
        }
        String[] c = owner.store().complaints.get(i);
        if ("Resolved".equals(c[3])) {
            JOptionPane.showMessageDialog(this, "This complaint is already resolved.");
            return;
        }
        c[3] = "Resolved";
        model.setValueAt("Resolved", i, 3);
        JOptionPane.showMessageDialog(this, "Complaint marked as resolved.");
    }
}