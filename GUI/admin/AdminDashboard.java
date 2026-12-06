package GUI.admin;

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

@SuppressWarnings("serial")
public class AdminDashboard extends JFrame {

    public AdminDashboard() {
        super("ResultHub - System Administrator");
    }

    public AdminDashboard(UserAccount account) {
        this();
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
        JLabel title = new JLabel("System Admin Dashboard");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 22f));
        title.setForeground(navy);
        titleBar.add(title, BorderLayout.WEST);

        JPanel headerActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        headerActions.setOpaque(false);
        JLabel loggedIn = new JLabel("Logged in: System Administrator");
        loggedIn.setFont(loggedIn.getFont().deriveFont(15f));
        JButton logoutButton = new JButton("Logout");
        logoutButton.setUI(new BasicButtonUI());
        logoutButton.setBackground(Color.WHITE);
        logoutButton.setForeground(navy);
        logoutButton.setFont(logoutButton.getFont().deriveFont(15f));
        logoutButton.setOpaque(true);
        logoutButton.setFocusPainted(false);
        logoutButton.setBorder(BorderFactory.createLineBorder(navy));
        logoutButton.setPreferredSize(new Dimension(72, 34));
        logoutButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        logoutButton.addActionListener(event -> logout());
        headerActions.add(loggedIn);
        headerActions.add(logoutButton);
        titleBar.add(headerActions, BorderLayout.EAST);

        JPanel top = new JPanel(new BorderLayout());
        top.add(brandBar, BorderLayout.NORTH);
        top.add(titleBar, BorderLayout.CENTER);
        add(top, BorderLayout.NORTH);

        String[] titles = {"Students", "Staff and HoDs", "Departments", "Course Units", "Registrations",
                "Rooms", "Exam Timetables", "Seat Allocation", "User Accounts and Roles"};
        String[] descriptions = {"Add, edit and delete students", "Manage staff and assign heads",
                "Create and edit departments", "Codes, names and credit units",
                "Register students for units", "Room names and capacity", "Schedule tests and exams",
                "Assign exam seats automatically", "Logins, roles and resets"};
        Runnable[] cardActions = {this::manageStudents, this::manageStaff, this::manageDepartments,
                this::manageCourseUnits, this::manageRegistrations, this::manageRooms,
                this::manageTimetable, null, this::manageUserAccounts};
        int highlighted = 7;

        JPanel grid = new JPanel(new GridLayout(3, 3, 18, 19));
        grid.setOpaque(false);
        grid.setPreferredSize(new Dimension(100, 326));
        for (int index = 0; index < titles.length; index++) {
            boolean dark = index == highlighted;
            Runnable action = cardActions[index];

            JButton card = new JButton();
            card.setUI(new BasicButtonUI());
            card.setLayout(new GridBagLayout());
            card.setBackground(dark ? navy : Color.WHITE);
            card.setOpaque(true);
            card.setFocusPainted(false);
            card.setBorder(BorderFactory.createLineBorder(navy));

            JLabel cardTitle = new JLabel(titles[index]);
            cardTitle.setFont(cardTitle.getFont().deriveFont(Font.BOLD, 17f));
            cardTitle.setForeground(dark ? Color.WHITE : navy);
            JLabel cardText = new JLabel(descriptions[index]);
            cardText.setFont(cardText.getFont().deriveFont(14f));
            cardText.setForeground(dark ? new Color(0xDCE4EF) : muted);

            GridBagConstraints constraints = new GridBagConstraints();
            constraints.gridx = 0;
            constraints.gridy = 0;
            card.add(cardTitle, constraints);
            constraints.gridy = 1;
            constraints.insets = new Insets(8, 0, 0, 0);
            card.add(cardText, constraints);

            if (action != null) {
                card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                card.addActionListener(event -> action.run());
            }
            grid.add(card);
        }

        JLabel intro = new JLabel("Enter and maintain the data the whole system depends on.");
        intro.setFont(intro.getFont().deriveFont(15f));
        intro.setForeground(muted);
        intro.setBorder(BorderFactory.createEmptyBorder(0, 0, 17, 0));

        JPanel contentTop = new JPanel(new BorderLayout());
        contentTop.setOpaque(false);
        contentTop.add(intro, BorderLayout.NORTH);
        contentTop.add(grid, BorderLayout.CENTER);

        JPanel content = new JPanel(new BorderLayout());
        content.setBackground(new Color(0xF0F0F0));
        content.setBorder(BorderFactory.createEmptyBorder(26, 33, 33, 33));
        content.add(contentTop, BorderLayout.NORTH);
        add(content, BorderLayout.CENTER);

        revalidate();
        repaint();
        setVisible(true);
    }

    public void manageStudents() {
        // to be implemented
    }

    public void manageStaff() {
        // to be implemented
    }

    public void manageDepartments() {
        // to be implemented
    }

    public void manageCourseUnits() {
        // to be implemented
    }

    public void manageRegistrations() {
        // to be implemented
    }

    public void manageRooms() {
        // to be implemented
    }

    public void manageTimetable() {
        // to be implemented
    }

    public void manageUserAccounts() {
        // to be implemented
    }

    public void logout() {
        // to be implemented
    }
}