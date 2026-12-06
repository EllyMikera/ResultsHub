package GUI.staff;

import GUI.LoginForm;
import entity.UserAccount;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

import static GUI.staff.StaffUI.*;

public class StaffDashboard extends JFrame {

    private UserAccount account;
    private String fullName = "Dr. Peter Ondieki";
    private String shortName = "Dr. Ondieki";
    private String roleText = "Lecturer";
    private final Store store = new Store();

    public StaffDashboard() {
        super("ResultHub - Staff Dashboard");
    }

    public StaffDashboard(UserAccount account) {
        this();
        this.account = account;
    }

    public void displayDashboard() {
        getContentPane().removeAll();
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(900, 600);
        setMinimumSize(new Dimension(760, 560));
        setLocationRelativeTo(null);
        getContentPane().setBackground(PAGE_BG);
        getContentPane().add(buildDashboardPage());
        revalidate();
        repaint();
        setVisible(true);
    }

    void showPage(JComponent page) {
        getContentPane().removeAll();
        getContentPane().add(page);
        revalidate();
        repaint();
    }

    void openDashboard() {
        showPage(buildDashboardPage());
    }

    void logout() {
        for (Frame f : Frame.getFrames()) {
            f.dispose();
        }
        new LoginForm().displayLoginForm();
    }

    String userText() {
        return fullName + " | " + roleText;
    }

    Store store() {
        return store;
    }

    private JPanel buildDashboardPage() {
        JPanel content = new JPanel(new BorderLayout());
        content.setBackground(PAGE_BG);
        content.setOpaque(true);
        content.setBorder(new EmptyBorder(30, 33, 33, 33));

        JPanel top = vbox(PAGE_BG);
        JLabel heading = lbl("Welcome, " + shortName, Font.BOLD, 24, TEXT, PAGE_BG);
        heading.setPreferredSize(new Dimension(heading.getPreferredSize().width, 36));
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);
        top.add(heading);
        top.add(Box.createVerticalStrut(22));

        JPanel grid = new JPanel(new GridLayout(1, 3, 20, 0));
        grid.setBackground(PAGE_BG);
        grid.setOpaque(true);
        grid.setPreferredSize(new Dimension(10, 120));
        grid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));
        grid.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton c1 = card("View and Edit Results");
        c1.addActionListener(e -> showPage(new ResultsPage(this, null, null)));
        JButton c2 = card("Test and Exam Timetable");
        c2.addActionListener(e -> showPage(new TimetablePage(this)));
        JButton c3 = card("Student Complaints");
        c3.addActionListener(e -> showPage(new ComplaintsPage(this)));
        grid.add(c1);
        grid.add(c2);
        grid.add(c3);
        top.add(grid);

        content.add(top, BorderLayout.NORTH);
        return shell(this, "Staff Dashboard", false, content);
    }
}