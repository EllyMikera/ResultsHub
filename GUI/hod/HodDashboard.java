package GUI.hod;

import config.DBConnection;
import entity.UserAccount;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.plaf.basic.BasicButtonUI;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

@SuppressWarnings("serial")
public class HodDashboard extends JFrame {

    private String displayName = "Prof. Grace Nyaboke";
    private String departmentName = "Computer Science";

    public HodDashboard() {
        super("ResultHub - Head of Department");
    }

    public HodDashboard(UserAccount account) {
        this();
        displayName = account.getUsername();
        if (account.getStaffId() != null) {
            try (Connection connection = DBConnection.getConnection()) {
                try (PreparedStatement statement = connection.prepareStatement(
                        "SELECT name FROM Staff WHERE staffId = UUID_TO_BIN(?)")) {
                    statement.setString(1, account.getStaffId());
                    try (ResultSet rows = statement.executeQuery()) {
                        if (rows.next()) {
                            displayName = rows.getString("name");
                        }
                    }
                }
                try (PreparedStatement statement = connection.prepareStatement(
                        "SELECT name FROM Department WHERE hod = UUID_TO_BIN(?)")) {
                    statement.setString(1, account.getStaffId());
                    try (ResultSet rows = statement.executeQuery()) {
                        if (rows.next()) {
                            departmentName = rows.getString("name");
                        }
                    }
                }
            } catch (Exception e) {
                System.err.println("Could not load HoD details: " + e.getMessage());
            }
        }
    }

    public void displayDashboard() {
        Color navy = new Color(0x1F3A5F);
        Color muted = new Color(0x4A5260);
        Color line = new Color(0xB8C0CC);

        getContentPane().removeAll();
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(900, 600);
        setMinimumSize(new Dimension(760, 560));
        setLocationRelativeTo(null);

        JPanel brandBar = new JPanel(new BorderLayout());
        brandBar.setBackground(navy);
        brandBar.setBorder(BorderFactory.createEmptyBorder(7, 12, 7, 12));
        JLabel brand = new JLabel("ResultHub");
        brand.setForeground(Color.WHITE);
        brandBar.add(brand, BorderLayout.WEST);

        JPanel titleBar = new JPanel(new BorderLayout());
        titleBar.setBackground(new Color(0xE4E9F1));
        titleBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, line),
                BorderFactory.createEmptyBorder(9, 16, 9, 16)));
        JLabel title = new JLabel("Head of Department Dashboard");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 22f));
        title.setForeground(navy);
        titleBar.add(title, BorderLayout.WEST);

        JPanel headerActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        headerActions.setOpaque(false);
        JLabel who = new JLabel(displayName + " | HoD");
        who.setFont(who.getFont().deriveFont(15f));
        headerActions.add(who);
        headerActions.add(headerButton("Change Password", 144, navy, this::changePassword));
        headerActions.add(headerButton("Logout", 72, navy, this::logout));
        titleBar.add(headerActions, BorderLayout.EAST);

        JPanel top = new JPanel(new BorderLayout());
        top.add(brandBar, BorderLayout.NORTH);
        top.add(titleBar, BorderLayout.CENTER);
        add(top, BorderLayout.NORTH);

        String[] titles = {"Department Staff", "Department Course Units", "Assign Lecturers",
                "Department Results", "Department Timetable", "Room Allocations"};
        String[] descriptions = {"Lecturers in the department", "Units owned by the department",
                "Choose who teaches each unit", "Review marks for every unit",
                "Tests and exams for all units", "Rooms and seats for students"};
        Runnable[] actions = {this::viewDepartmentStaff, this::viewDepartmentCourseUnits,
                this::manageTeachingAssignments, this::viewDepartmentResults,
                this::viewDepartmentTimetable, this::viewRoomAllocations};

        JPanel grid = new JPanel(new GridLayout(2, 3, 20, 20));
        grid.setOpaque(false);
        grid.setPreferredSize(new Dimension(100, 260));
        for (int index = 0; index < titles.length; index++) {
            Runnable action = actions[index];
            JButton card = new JButton();
            card.setUI(new BasicButtonUI());
            card.setLayout(new GridBagLayout());
            card.setBackground(Color.WHITE);
            card.setOpaque(true);
            card.setFocusPainted(false);
            card.setBorder(BorderFactory.createLineBorder(navy));
            card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            JLabel cardTitle = new JLabel(titles[index]);
            cardTitle.setFont(cardTitle.getFont().deriveFont(Font.BOLD, 18f));
            cardTitle.setForeground(navy);
            JLabel cardText = new JLabel(descriptions[index]);
            cardText.setFont(cardText.getFont().deriveFont(14f));
            cardText.setForeground(muted);

            GridBagConstraints constraints = new GridBagConstraints();
            constraints.gridx = 0;
            constraints.gridy = 0;
            card.add(cardTitle, constraints);
            constraints.gridy = 1;
            constraints.insets = new Insets(8, 0, 0, 0);
            card.add(cardText, constraints);

            card.addActionListener(event -> action.run());
            grid.add(card);
        }

        JLabel heading = new JLabel("Department of " + departmentName);
        heading.setFont(heading.getFont().deriveFont(Font.BOLD, 24f));
        heading.setForeground(new Color(0x1A1A1A));
        heading.setBorder(BorderFactory.createEmptyBorder(0, 0, 22, 0));

        JPanel contentTop = new JPanel(new BorderLayout());
        contentTop.setOpaque(false);
        contentTop.add(heading, BorderLayout.NORTH);
        contentTop.add(grid, BorderLayout.CENTER);

        JPanel content = new JPanel(new BorderLayout());
        content.setBackground(new Color(0xF0F0F0));
        content.setBorder(BorderFactory.createEmptyBorder(30, 33, 33, 33));
        content.add(contentTop, BorderLayout.NORTH);
        add(content, BorderLayout.CENTER);

        revalidate();
        repaint();
        setVisible(true);
    }

    private JButton headerButton(String text, int width, Color navy, Runnable action) {
        JButton button = new JButton(text);
        button.setUI(new BasicButtonUI());
        button.setBackground(Color.WHITE);
        button.setForeground(navy);
        button.setFont(button.getFont().deriveFont(15f));
        button.setOpaque(true);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createLineBorder(navy));
        button.setPreferredSize(new Dimension(width, 34));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.addActionListener(event -> action.run());
        return button;
    }

    public void viewDepartmentStaff() {
        // to be implemented
    }

    public void viewDepartmentCourseUnits() {
        // to be implemented
    }

    public void manageTeachingAssignments() {
        // to be implemented
    }

    public void viewDepartmentResults() {
        // to be implemented
    }

    public void viewDepartmentTimetable() {
        // to be implemented
    }

    public void viewRoomAllocations() {
        // to be implemented
    }

    public void changePassword() {
        // to be implemented
    }

    public void logout() {
        // to be implemented
    }
}