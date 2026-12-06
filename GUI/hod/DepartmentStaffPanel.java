package GUI.hod;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import javax.swing.RowFilter;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;

@SuppressWarnings("serial")
final class DepartmentStaffPanel extends HoDPage {
    private static final String SEARCH_PLACEHOLDER = "Search staff...";

    private final DefaultTableModel model;
    private final TableRowSorter<DefaultTableModel> sorter;
    private final JTextField query = new JTextField(24);

    DepartmentStaffPanel(HoDDashboard dashboard) {
        super(dashboard, "Department Staff");
        JPanel content = content();

        JPanel search = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        search.setOpaque(false);
        query.setText(SEARCH_PLACEHOLDER);
        query.setForeground(HoDTheme.TEXT_MUTED);
        query.setToolTipText(SEARCH_PLACEHOLDER);
        JButton searchButton = HoDTheme.button("Search", false);
        search.add(query);
        search.add(searchButton);
        content.add(search, BorderLayout.NORTH);

        model = new DefaultTableModel(new Object[0][0],
                new String[]{"Staff Id", "Name", "Rank", "Gender", "Units Taught", "Role"}) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable table = new JTable(model);
        HoDTheme.styleTable(table);
        sorter = new TableRowSorter<>(model);
        table.setRowSorter(sorter);
        refreshRows();
        JScrollPane tableScroll = HoDTheme.scroll(table);
        JPanel pageContent = new JPanel();
        pageContent.setOpaque(false);
        pageContent.setLayout(new BoxLayout(pageContent, BoxLayout.Y_AXIS));
        content.add(pageContent, BorderLayout.CENTER);
        Runnable applySearch = () -> {
            sorter.setRowFilter(staffSearchFilter(query.getText()));
            resizeTableScroll(tableScroll, table);
            pageContent.revalidate();
        };
        query.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent event) {
                if (SEARCH_PLACEHOLDER.equals(query.getText())) {
                    query.setText("");
                    query.setForeground(java.awt.Color.BLACK);
                }
            }

            @Override
            public void focusLost(FocusEvent event) {
                if (query.getText().trim().isEmpty()) {
                    query.setText(SEARCH_PLACEHOLDER);
                    query.setForeground(HoDTheme.TEXT_MUTED);
                    applySearch.run();
                }
            }
        });
        query.getDocument().addDocumentListener(new DocumentListener() {
            private void update() {
                if (!SEARCH_PLACEHOLDER.equals(query.getText())) applySearch.run();
            }

            @Override
            public void insertUpdate(DocumentEvent event) { update(); }

            @Override
            public void removeUpdate(DocumentEvent event) { update(); }

            @Override
            public void changedUpdate(DocumentEvent event) { update(); }
        });
        searchButton.addActionListener(event -> applySearch.run());
        query.addActionListener(event -> applySearch.run());

        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        JButton assign = HoDTheme.button("Assign Lecturers", true);
        assign.addActionListener(event -> dashboard.showPage("assignments"));
        footer.add(assign, BorderLayout.WEST);
        footer.add(HoDTheme.muted("Read only. Staff records are added and changed by the system administrator."),
                BorderLayout.SOUTH);
        tableScroll.setAlignmentX(Component.LEFT_ALIGNMENT);
        footer.setAlignmentX(Component.LEFT_ALIGNMENT);
        resizeTableScroll(tableScroll, table);
        pageContent.add(tableScroll);
        pageContent.add(Box.createVerticalStrut(18));
        pageContent.add(footer);
        footer.setMaximumSize(new Dimension(Integer.MAX_VALUE, footer.getPreferredSize().height));
    }

    private void resizeTableScroll(JScrollPane tableScroll, JTable table) {
        int visibleRows = Math.min(table.getRowCount(), 8);
        int height = table.getTableHeader().getPreferredSize().height
                + visibleRows * table.getRowHeight() + 2;
        Dimension preferredSize = tableScroll.getPreferredSize();
        tableScroll.setPreferredSize(new Dimension(preferredSize.width, height));
        tableScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, height));
    }

    static RowFilter<DefaultTableModel, Integer> staffSearchFilter(String input) {
        String text = input.trim();
        if (SEARCH_PLACEHOLDER.equals(text)) text = "";
        return text.isEmpty()
                ? null
                : RowFilter.regexFilter("(?i)" + java.util.regex.Pattern.quote(text));
    }

    private void refreshRows() {
        model.setRowCount(0);
        for (HoDMockData.StaffMember member : data.staff) {
            model.addRow(new Object[]{member.id, member.name, member.rank, member.gender,
                    data.unitsTaughtBy(member.name), member.role});
        }
    }

    @Override
    void onShown() {
        refreshRows();
    }
}
