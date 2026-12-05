package GUI.hod;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Font;

@SuppressWarnings("serial")
abstract class HoDPage extends JPanel {
    protected final HoDDashboard dashboard;
    protected final HoDMockData data;

    HoDPage(HoDDashboard dashboard, String title) {
        super(new BorderLayout());
        this.dashboard = dashboard;
        this.data = dashboard.getData();
        setBackground(HoDTheme.BG);

        JPanel header = new JPanel(new BorderLayout(16, 0));
        header.setBackground(HoDTheme.BAR);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, HoDTheme.BORDER));

        JButton back = HoDTheme.button("Back", false);
        back.addActionListener(event -> dashboard.showDashboard());
        JLabel heading = new JLabel(title);
        heading.setFont(heading.getFont().deriveFont(Font.BOLD, 22f));
        heading.setForeground(HoDTheme.NAVY);
        JLabel department = new JLabel(data.departmentName);
        department.setBorder(BorderFactory.createEmptyBorder(0, 18, 0, 24));

        JPanel left = new JPanel(new BorderLayout(16, 0));
        left.setOpaque(false);
        left.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 0));
        left.add(back, BorderLayout.WEST);
        left.add(heading, BorderLayout.CENTER);
        header.add(left, BorderLayout.CENTER);
        header.add(department, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);
    }

    protected JPanel content() {
        JPanel content = new JPanel(new BorderLayout(14, 14));
        content.setBackground(HoDTheme.BG);
        content.setBorder(BorderFactory.createEmptyBorder(24, 30, 24, 30));
        add(content, BorderLayout.CENTER);
        return content;
    }

    void onShown() { }
}
