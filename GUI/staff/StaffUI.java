package GUI.staff;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.border.MatteBorder;
import javax.swing.plaf.basic.BasicArrowButton;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

final class StaffUI {

    static final Color NAVY = new Color(0x1F3A5F);
    static final Color TITLE_BG = new Color(0xE4E9F1);
    static final Color GRID = new Color(0xB8C0CC);
    static final Color PAGE_BG = new Color(0xF0F0F0);
    static final Color TEXT = new Color(0x1A1A1A);
    static final Color MUTED = new Color(0x4A5260);
    static final Color INPUT_BORDER = new Color(0x8A94A3);
    static final Color HEAD_BG = new Color(0xD6DDE8);
    static final Color SEL = new Color(0xCFE0F7);
    static final Color MSG_BG = new Color(0xEBEEF3);
    private static final Font BASE = new JLabel().getFont();

    private StaffUI() {
    }

    static final class Store {
        final List<String> units = new ArrayList<>(Arrays.asList(
                "COMP 305 Object Oriented Programming II", "COMP 307 Software Engineering"));
        final Map<String, List<String[]>> results = new LinkedHashMap<>();
        final List<String[]> exams = new ArrayList<>();
        final List<String[]> complaints = new ArrayList<>();

        Store() {
            results.put("COMP 305", new ArrayList<>(Arrays.asList(
                    new String[]{"1001", "CS/2023/0456", "Jane Achieng", "24", "52"},
                    new String[]{"1002", "CS/2023/0457", "Brian Otieno", "19", "44"},
                    new String[]{"1003", "CS/2023/0458", "Mary Wanjiru", "28", "55"},
                    new String[]{"1004", "CS/2023/0459", "Kevin Mwangi", "22", "41"})));
            results.put("COMP 307", new ArrayList<>(Arrays.asList(
                    new String[]{"1001", "CS/2023/0456", "Jane Achieng", "26", "50"},
                    new String[]{"1005", "CS/2023/0461", "Faith Njeri", "20", "48"})));

            String cs = "Computer Science";
            exams.add(new String[]{"COMP 301", "Database Systems", "2026-12-12", "14:00", "Hall A", cs, "Exam"});
            exams.add(new String[]{"COMP 303", "Operating Systems", "2026-12-15", "09:00", "Hall A", cs, "Exam"});
            exams.add(new String[]{"COMP 305", "Object Oriented Programming II", "2026-12-10", "09:00", "Lab 1", cs, "Test"});
            exams.add(new String[]{"COMP 307", "Software Engineering", "2026-12-16", "14:00", "Lab 2", cs, "Exam"});

            complaints.add(new String[]{"Jane Achieng (CS/2023/0456)", "COMP 305", "2026-11-20", "Pending",
                    "Sample text: my course work mark looks lower than the marks I was given in class."});
            complaints.add(new String[]{"Kevin Mwangi (CS/2023/0459)", "COMP 305", "2026-11-18", "Pending",
                    "Sample text: my exam mark was not updated after the recheck."});
            complaints.add(new String[]{"Faith Njeri (CS/2023/0461)", "COMP 307", "2026-11-10", "Resolved",
                    "Sample text: my exam mark was missing from the results page."});
        }
    }

    static JPanel shell(StaffDashboard owner, String title, boolean inner, JComponent content) {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(PAGE_BG);
        root.setOpaque(true);

        JPanel brand = new JPanel(new BorderLayout());
        brand.setBackground(NAVY);
        brand.setOpaque(true);
        brand.setPreferredSize(new Dimension(0, 30));
        brand.setBorder(new EmptyBorder(0, 12, 0, 12));
        brand.add(lbl("ResultHub", Font.PLAIN, 13, Color.WHITE, NAVY), BorderLayout.WEST);

        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(TITLE_BG);
        bar.setOpaque(true);
        bar.setPreferredSize(new Dimension(0, 52));
        bar.setBorder(new CompoundBorder(new MatteBorder(0, 0, 1, 0, GRID), new EmptyBorder(0, 16, 0, 16)));

        JLabel t = lbl(title, Font.BOLD, inner ? 18 : 22, NAVY, TITLE_BG);
        JLabel user = lbl(owner.userText(), Font.PLAIN, 15, TEXT, TITLE_BG);
        if (inner) {
            JButton back = button("Back", false, 61, 34);
            back.addActionListener(e -> owner.openDashboard());
            bar.add(rowBox(TITLE_BG, 12, back, t), BorderLayout.WEST);
            bar.add(rowBox(TITLE_BG, 0, user), BorderLayout.EAST);
        } else {
            JButton logout = button("Logout", false, 72, 34);
            logout.addActionListener(e -> owner.logout());
            bar.add(rowBox(TITLE_BG, 0, t), BorderLayout.WEST);
            bar.add(rowBox(TITLE_BG, 12, user, logout), BorderLayout.EAST);
        }

        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(PAGE_BG);
        top.setOpaque(true);
        top.add(brand, BorderLayout.NORTH);
        top.add(bar, BorderLayout.CENTER);

        root.add(top, BorderLayout.NORTH);
        root.add(content, BorderLayout.CENTER);
        return root;
    }

    static JPanel topAligned(JComponent body) {
        JPanel content = new JPanel(new BorderLayout());
        content.setBackground(PAGE_BG);
        content.setOpaque(true);
        content.add(body, BorderLayout.NORTH);
        return content;
    }

    static Font font(int style, int size) {
        return BASE.deriveFont(style, (float) size);
    }

    static String unitCode(String item) {
        String[] p = item.split(" ", 3);
        return p.length >= 2 ? p[0] + " " + p[1] : item;
    }

    static Integer parseMark(Component parent, String text, String name) {
        String s = text == null ? "" : text.trim();
        if (s.isEmpty()) {
            JOptionPane.showMessageDialog(parent, name + " is required.");
            return null;
        }
        int v;
        try {
            v = Integer.parseInt(s);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(parent, name + " must be a whole number.");
            return null;
        }
        if (v < 0 || v > 100) {
            JOptionPane.showMessageDialog(parent, name + " must be between 0 and 100.");
            return null;
        }
        return v;
    }

    static JLabel lbl(String text, int style, int size, Color fg, Color bg) {
        JLabel l = new JLabel(text);
        l.setFont(font(style, size));
        l.setForeground(fg);
        l.setBackground(bg);
        l.setOpaque(true);
        return l;
    }

    static JPanel vbox(Color bg) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(bg);
        p.setOpaque(true);
        return p;
    }

    static JPanel rowBox(Color bg, int gap, JComponent... items) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.X_AXIS));
        p.setBackground(bg);
        p.setOpaque(true);
        for (int i = 0; i < items.length; i++) {
            if (i > 0 && gap > 0) {
                p.add(Box.createHorizontalStrut(gap));
            }
            items[i].setAlignmentY(Component.CENTER_ALIGNMENT);
            p.add(items[i]);
        }
        return p;
    }

    static JButton button(String text, boolean primary, int w, int h) {
        JButton b = new JButton(text);
        b.setUI(new BasicButtonUI());
        b.setOpaque(true);
        b.setContentAreaFilled(true);
        b.setFocusPainted(false);
        b.setBackground(primary ? NAVY : Color.WHITE);
        b.setForeground(primary ? Color.WHITE : NAVY);
        b.setBorder(new LineBorder(NAVY, 1));
        b.setFont(font(Font.PLAIN, 15));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        Dimension d = new Dimension(w, h);
        b.setPreferredSize(d);
        b.setMinimumSize(d);
        b.setMaximumSize(d);
        return b;
    }

    static JButton card(String title) {
        JButton b = new JButton(title);
        b.setUI(new BasicButtonUI());
        b.setOpaque(true);
        b.setContentAreaFilled(true);
        b.setFocusPainted(false);
        b.setBackground(Color.WHITE);
        b.setForeground(NAVY);
        b.setFont(font(Font.BOLD, 18));
        b.setBorder(new LineBorder(NAVY, 1));
        b.setHorizontalAlignment(SwingConstants.CENTER);
        b.setVerticalAlignment(SwingConstants.CENTER);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    static JTextField field(int w) {
        JTextField f = new JTextField();
        f.setOpaque(true);
        f.setBackground(Color.WHITE);
        f.setForeground(Color.BLACK);
        f.setCaretColor(Color.BLACK);
        f.setFont(font(Font.PLAIN, 15));
        f.setBorder(new CompoundBorder(new LineBorder(INPUT_BORDER, 1), new EmptyBorder(0, 8, 0, 8)));
        Dimension d = new Dimension(w, 32);
        f.setPreferredSize(d);
        f.setMinimumSize(d);
        f.setMaximumSize(d);
        return f;
    }

    static JComboBox<String> combo(String[] items, int w) {
        JComboBox<String> c = new JComboBox<>(items);
        c.setUI(new BasicComboBoxUI() {
            @Override
            protected JButton createArrowButton() {
                BasicArrowButton b = new BasicArrowButton(SwingConstants.SOUTH, Color.WHITE, Color.WHITE, MUTED, Color.WHITE);
                b.setBorder(new EmptyBorder(0, 0, 0, 0));
                b.setOpaque(true);
                return b;
            }
        });
        c.setOpaque(true);
        c.setBackground(Color.WHITE);
        c.setForeground(TEXT);
        c.setFont(font(Font.PLAIN, 15));
        c.setBorder(new LineBorder(INPUT_BORDER, 1));
        c.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                setOpaque(true);
                setBackground(isSelected ? SEL : Color.WHITE);
                setForeground(TEXT);
                setFont(font(Font.PLAIN, 15));
                setBorder(new EmptyBorder(0, 8, 0, 4));
                return this;
            }
        });
        Dimension d = new Dimension(w, 34);
        c.setPreferredSize(d);
        c.setMinimumSize(d);
        c.setMaximumSize(d);
        return c;
    }

    static DefaultTableModel noEdit(String[] cols) {
        return new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
    }

    static JTable makeTable(DefaultTableModel m, int rowH, int[] widths) {
        JTable t = new JTable(m);
        t.setOpaque(true);
        t.setBackground(Color.WHITE);
        t.setForeground(TEXT);
        t.setSelectionBackground(SEL);
        t.setSelectionForeground(TEXT);
        t.setGridColor(GRID);
        t.setShowGrid(true);
        t.setIntercellSpacing(new Dimension(1, 1));
        t.setRowHeight(rowH);
        t.setFont(font(Font.PLAIN, 13));
        t.setFillsViewportHeight(true);
        t.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        for (int i = 0; i < widths.length; i++) {
            t.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
        t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                super.getTableCellRendererComponent(table, value, isSelected, false, row, column);
                setOpaque(true);
                setBackground(isSelected ? SEL : Color.WHITE);
                setForeground(TEXT);
                setFont(font(Font.PLAIN, 13));
                setBorder(new EmptyBorder(6, 8, 6, 8));
                setHorizontalAlignment(SwingConstants.LEFT);
                return this;
            }
        });
        t.getTableHeader().setReorderingAllowed(false);
        t.getTableHeader().setPreferredSize(new Dimension(10, rowH));
        t.getTableHeader().setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                super.getTableCellRendererComponent(table, value, false, false, row, column);
                setOpaque(true);
                setBackground(HEAD_BG);
                setForeground(TEXT);
                setFont(font(Font.BOLD, 13));
                setBorder(new CompoundBorder(new MatteBorder(0, 0, 1, 1, GRID), new EmptyBorder(6, 8, 6, 8)));
                setHorizontalAlignment(SwingConstants.LEFT);
                return this;
            }
        });
        return t;
    }

    static JScrollPane scrollOf(JTable t) {
        JScrollPane s = new JScrollPane(t);
        s.setBorder(new LineBorder(GRID, 1));
        s.setOpaque(true);
        s.setBackground(Color.WHITE);
        s.getViewport().setOpaque(true);
        s.getViewport().setBackground(Color.WHITE);
        s.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        return s;
    }

    static void fit(JScrollPane s, JTable t, int rowH) {
        int rows = Math.min(Math.max(t.getRowCount(), 1), 9);
        int h = rowH * (rows + 1) + 2;
        s.setPreferredSize(new Dimension(10, h));
        s.setMinimumSize(new Dimension(10, h));
        s.setMaximumSize(new Dimension(Integer.MAX_VALUE, h));
    }
}