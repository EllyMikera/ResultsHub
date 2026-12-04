package GUI.hod;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.JTableHeader;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

final class HoDTheme {
    static final Color NAVY = new Color(32, 59, 96);
    static final Color BG = new Color(241, 241, 241);
    static final Color BAR = new Color(229, 234, 242);
    static final Color BORDER = new Color(184, 194, 208);
    static final Color HEADER = new Color(215, 222, 232);
    static final Color TEXT_MUTED = new Color(83, 94, 111);
    static final Color UNASSIGNED = new Color(255, 244, 215);
    static final Color SELECTED = NAVY;

    private HoDTheme() { }

    static JButton button(String text, boolean primary) {
        JButton button = new JButton(text);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(NAVY),
                BorderFactory.createEmptyBorder(9, 17, 9, 17)));
        button.setBackground(primary ? NAVY : Color.WHITE);
        button.setForeground(primary ? Color.WHITE : NAVY);
        return button;
    }

    static JTable table(Object[][] rows, String[] columns) {
        javax.swing.table.DefaultTableModel model = new javax.swing.table.DefaultTableModel(rows, columns) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable table = new JTable(model);
        styleTable(table);
        return table;
    }

    static void styleTable(JTable table) {
        table.setFillsViewportHeight(true);
        table.setShowGrid(true);
        table.setGridColor(BORDER);
        table.setRowHeight(38);
        table.setSelectionBackground(SELECTED);
        table.setSelectionForeground(Color.WHITE);
        table.setAutoCreateRowSorter(true);
        JTableHeader header = table.getTableHeader();
        header.setBackground(HEADER);
        header.setForeground(Color.BLACK);
        header.setFont(header.getFont().deriveFont(Font.BOLD));
    }

    static JScrollPane scroll(JTable table) {
        JScrollPane pane = new JScrollPane(table);
        pane.setBorder(BorderFactory.createLineBorder(BORDER));
        return pane;
    }

    static JPanel whitePanel() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(18, 18, 18, 18)));
        return panel;
    }

    static JLabel muted(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(TEXT_MUTED);
        return label;
    }

    static JPanel fieldGrid() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);
        return panel;
    }

    static void addField(JPanel panel, String labelText, Component field, int x, int y) {
        GridBagConstraints label = new GridBagConstraints();
        label.gridx = x;
        label.gridy = y * 2;
        label.weightx = 1;
        label.fill = GridBagConstraints.HORIZONTAL;
        label.anchor = GridBagConstraints.WEST;
        label.insets = new Insets(3, 0, 5, 15);
        panel.add(new JLabel(labelText), label);

        GridBagConstraints input = new GridBagConstraints();
        input.gridx = x;
        input.gridy = y * 2 + 1;
        input.weightx = 1;
        input.fill = GridBagConstraints.HORIZONTAL;
        input.insets = new Insets(0, 0, 13, 15);
        panel.add(field, input);
    }

}
