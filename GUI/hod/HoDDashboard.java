package GUI.hod;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.HashMap;
import java.util.Map;

@SuppressWarnings("serial")
public final class HoDDashboard extends JFrame {
    private static final String DASHBOARD_CARD = "dashboard";

    private final HoDMockData data;
    private final Runnable changePasswordAction;
    private final Runnable logoutAction;
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cards = new JPanel(cardLayout);
    private final Map<String, HoDPage> pages = new HashMap<>();

    public HoDDashboard(String hodName, String departmentName) {
        this(hodName, departmentName, null, null);
    }

    public HoDDashboard(String hodName, String departmentName, Runnable changePasswordAction, Runnable logoutAction) {
        super("ResultHub - Head of Department");
        if (hodName == null || hodName.trim().isEmpty()) {
            throw new IllegalArgumentException("HoD name is required");
        }
        if (departmentName == null || departmentName.trim().isEmpty()) {
            throw new IllegalArgumentException("Department name is required");
        }
        this.data = new HoDMockData(hodName, departmentName);
        this.changePasswordAction = changePasswordAction;
        this.logoutAction = logoutAction;
        buildWindow();
    }

    private void buildWindow() {
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(900, 620));
        setSize(1152, 768);
        setLocationRelativeTo(null);

        JPanel appHeader = new JPanel(new BorderLayout());
        appHeader.setBackground(HoDTheme.NAVY);
        appHeader.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        JLabel brand = new JLabel("ResultHub");
        brand.setForeground(Color.WHITE);
        appHeader.add(brand, BorderLayout.WEST);
        JLabel demoNotice = new JLabel("DEMO DATA - not connected to authentication or database");
        demoNotice.setForeground(new Color(220, 228, 239));
        appHeader.add(demoNotice, BorderLayout.EAST);
        add(appHeader, BorderLayout.NORTH);

        cards.add(createDashboardPage(), DASHBOARD_CARD);
        addPage("staff", new DepartmentStaffPanel(this));
        addPage("courses", new DepartmentCourseUnitsPanel(this));
        addPage("assignments", new AssignLecturersPanel(this));
        addPage("results", new DepartmentResultsPanel(this));
        addPage("timetable", new DepartmentTimetablePanel(this));
        addPage("rooms", new RoomAllocationsPanel(this));
        add(cards, BorderLayout.CENTER);
    }

    private void addPage(String name, HoDPage page) {
        pages.put(name, page);
        cards.add(page, name);
    }

    private JPanel createDashboardPage() {
        JPanel page = new JPanel(new BorderLayout());
        page.setBackground(HoDTheme.BG);

        JPanel titleBar = new JPanel(new BorderLayout(16, 0));
        titleBar.setBackground(HoDTheme.BAR);
        titleBar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, HoDTheme.BORDER));
        JLabel title = new JLabel("Head of Department Dashboard");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 22f));
        title.setForeground(HoDTheme.NAVY);
        title.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 10));
        titleBar.add(title, BorderLayout.WEST);

        JPanel actions = new JPanel();
        actions.setOpaque(false);
        JLabel identity = new JLabel(data.hodName + " | HoD");
        identity.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 12));
        javax.swing.JButton changePassword = HoDTheme.button("Change Password", false);
        javax.swing.JButton logout = HoDTheme.button("Logout", false);
        changePassword.addActionListener(event -> {
            if (changePasswordAction == null) {
                JOptionPane.showMessageDialog(this, "Password change is not connected to the authentication module.",
                        "Not available", JOptionPane.INFORMATION_MESSAGE);
            } else {
                changePasswordAction.run();
            }
        });
        logout.addActionListener(event -> {
            if (logoutAction == null) {
                dispose();
            } else {
                logoutAction.run();
            }
        });
        actions.add(identity);
        actions.add(changePassword);
        actions.add(logout);
        titleBar.add(actions, BorderLayout.EAST);
        page.add(titleBar, BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 20));
        body.setBackground(HoDTheme.BG);
        body.setBorder(BorderFactory.createEmptyBorder(38, 40, 35, 40));
        JLabel department = new JLabel(data.departmentName);
        department.setFont(department.getFont().deriveFont(Font.BOLD, 29f));
        JPanel heading = new JPanel(new BorderLayout());
        heading.setOpaque(false);
        heading.add(department, BorderLayout.CENTER);
        body.add(heading, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(2, 3, 25, 25));
        grid.setOpaque(false);
        grid.setPreferredSize(new Dimension(0, 360));
        addCard(grid, "Department Staff", "Lecturers in the department", "staff");
        addCard(grid, "Department Course Units", "Units owned by the department", "courses");
        addCard(grid, "Assign Lecturers", "Choose who teaches each unit", "assignments");
        addCard(grid, "Department Results", "Review marks for every unit", "results");
        addCard(grid, "Department Timetable", "Tests and exams for all units", "timetable");
        addCard(grid, "Room Allocations", "Rooms and seats for students", "rooms");
        body.add(grid, BorderLayout.CENTER);
        JScrollPane bodyScroll = new JScrollPane(body);
        bodyScroll.setBorder(null);
        bodyScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        bodyScroll.getViewport().setBackground(HoDTheme.BG);
        page.add(bodyScroll, BorderLayout.CENTER);
        return page;
    }

    private void addCard(JPanel grid, String title, String description, String pageName) {
        javax.swing.JButton card = new javax.swing.JButton();
        card.setLayout(new BorderLayout(0, 8));
        card.setBackground(Color.WHITE);
        card.setOpaque(true);
        card.setContentAreaFilled(true);
        card.setFocusPainted(true);
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(HoDTheme.NAVY),
                BorderFactory.createEmptyBorder(20, 10, 20, 10)));
        card.getAccessibleContext().setAccessibleName(title);
        card.getAccessibleContext().setAccessibleDescription(description);
        String titleText = "Department Course Units".equals(title)
                ? "<html><center>Department Course<br>Units</center></html>" : title;
        String descriptionText = "Units owned by the department".equals(description)
                ? "<html><center>Units owned by the<br>department</center></html>" : description;
        JLabel titleLabel = new JLabel(titleText, JLabel.CENTER);
        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, 19f));
        titleLabel.setForeground(HoDTheme.NAVY);
        JLabel descriptionLabel = new JLabel(descriptionText, JLabel.CENTER);
        descriptionLabel.setForeground(HoDTheme.TEXT_MUTED);
        card.add(titleLabel, BorderLayout.CENTER);
        card.add(descriptionLabel, BorderLayout.SOUTH);
        card.addActionListener(event -> showPage(pageName));
        grid.add(card);
    }

    HoDMockData getData() {
        return data;
    }

    public void showDashboard() {
        cardLayout.show(cards, DASHBOARD_CARD);
    }

    void showPage(String pageName) {
        cardLayout.show(cards, pageName);
        HoDPage page = pages.get(pageName);
        if (page != null) page.onShown();
    }

    public static void open(String hodName, String departmentName) {
        SwingUtilities.invokeLater(() -> new HoDDashboard(hodName, departmentName).setVisible(true));
    }
}
