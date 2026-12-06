package GUI.admin;

import GUI.admin.preview.PreviewMode; // PREVIEW ONLY - remove before merging
import models.UserAccount;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Admin Dashboard (Member 4).
 * Home grid navigation + CardLayout content area for admin panels.
 */
public class AdminDashboard extends JFrame {

    private static final String HOME_CARD = "HOME";

    private final UserAccount account;
    private final CardLayout contentLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(contentLayout);
    private final JLabel statusLabel = new JLabel("Ready.");

    public AdminDashboard(UserAccount account) {
        this.account = account;
        initializeUI();
    }

    private void initializeUI() {
        setTitle("Admin Dashboard");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(900, 600));
        setSize(1100, 700);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(AdminStyle.WINDOW_BG);
        root.add(buildTopBar(), BorderLayout.NORTH);
        root.add(buildMainArea(), BorderLayout.CENTER);
        root.add(buildStatusBar(), BorderLayout.SOUTH);
        setContentPane(root);
    }

    private JPanel buildTopBar() {
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(AdminStyle.TOP_BAR_BG);
        topBar.setPreferredSize(new Dimension(0, 48));
        topBar.setBorder(BorderFactory.createEmptyBorder(0, AdminStyle.SPACE_24, 0, AdminStyle.SPACE_24));

        JLabel appName = new JLabel("ResultHub");
        appName.setForeground(Color.WHITE);
        appName.setFont(AdminStyle.font(Font.PLAIN, 15f));
        topBar.add(appName, BorderLayout.WEST);
        return topBar;
    }

    private JPanel buildMainArea() {
        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(AdminStyle.WINDOW_BG);
        main.add(buildHeaderStrip(), BorderLayout.NORTH);

        contentPanel.setBackground(AdminStyle.WINDOW_BG);
        contentPanel.add(buildHomePanel(), HOME_CARD);

        addPanelCard("Students", "Students", new StudentsPanel());
        addPanelCard("Staff and HoDs", "Staff and HoDs", new StaffPanel());
        addPanelCard("Departments", "Departments", new DepartmentsPanel());
        addPanelCard("Course Units", "Course Units", new CourseUnitsPanel());
        addPanelCard("Registrations", "Registrations", new RegistrationsPanel());
        addPanelCard("Rooms", "Rooms", new RoomsPanel());
        addPanelCard("Exam Timetables", "Exam Timetables", new TimetablePanel());
        addPanelCard("Seat Allocation", "Seat Allocation", new SeatAllocationPanel());
        addPanelCard("User Accounts and Roles", "User Accounts and Roles", new UserAccountsPanel(account));

        main.add(contentPanel, BorderLayout.CENTER);
        showHome();
        return main;
    }

    private JPanel buildHeaderStrip() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(AdminStyle.HEADER_BG);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, AdminStyle.HEADER_BORDER),
                BorderFactory.createEmptyBorder(14, AdminStyle.SPACE_48, 14, AdminStyle.SPACE_48)
        ));
        header.setPreferredSize(new Dimension(0, 80));

        JLabel titleLabel = new JLabel("System Admin Dashboard");
        titleLabel.setForeground(AdminStyle.NAVY);
        titleLabel.setFont(AdminStyle.font(Font.BOLD, 22f));
        header.add(titleLabel, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        right.setOpaque(false);

        String username = (account == null || account.getUsername() == null) ? "Unknown" : account.getUsername();
        JLabel loggedInLabel = new JLabel("Logged in: " + username);
        loggedInLabel.setForeground(AdminStyle.NAVY);
        loggedInLabel.setFont(AdminStyle.font(Font.PLAIN, 13f));
        right.add(loggedInLabel);

        if (PreviewMode.isEnabled()) { // PREVIEW ONLY - remove before merging
            JLabel previewTag = new JLabel("PREVIEW MODE - no database"); // PREVIEW ONLY - remove before merging
            previewTag.setOpaque(true); // PREVIEW ONLY - remove before merging
            previewTag.setBackground(AdminStyle.PREVIEW_BG); // PREVIEW ONLY - remove before merging
            previewTag.setForeground(AdminStyle.PREVIEW_FG); // PREVIEW ONLY - remove before merging
            previewTag.setFont(AdminStyle.font(Font.BOLD, 11f)); // PREVIEW ONLY - remove before merging
            previewTag.setBorder(BorderFactory.createCompoundBorder( // PREVIEW ONLY - remove before merging
                    BorderFactory.createLineBorder(new Color(0xE6, 0xC8, 0x6A)), // PREVIEW ONLY - remove before merging
                    BorderFactory.createEmptyBorder(4, 8, 4, 8))); // PREVIEW ONLY - remove before merging
            right.add(previewTag); // PREVIEW ONLY - remove before merging
        } // PREVIEW ONLY - remove before merging

        JButton logoutButton = createOutlinedButton("Logout");
        logoutButton.addActionListener(e -> handleLogout());
        right.add(logoutButton);

        header.add(right, BorderLayout.EAST);
        return header;
    }

    private JPanel buildHomePanel() {
        JPanel home = new JPanel(new BorderLayout());
        home.setBackground(AdminStyle.WINDOW_BG);

        JPanel introWrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        introWrap.setBackground(AdminStyle.WINDOW_BG);
        introWrap.setBorder(BorderFactory.createEmptyBorder(AdminStyle.SPACE_16, AdminStyle.SPACE_48, AdminStyle.SPACE_8, AdminStyle.SPACE_48));
        JLabel intro = new JLabel("Enter and maintain the data the whole system depends on.");
        intro.setFont(AdminStyle.font(Font.PLAIN, 14f));
        intro.setForeground(AdminStyle.SUBTITLE);
        introWrap.add(intro);
        home.add(introWrap, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(3, 3, AdminStyle.SPACE_24, AdminStyle.SPACE_24));
        grid.setBackground(AdminStyle.WINDOW_BG);
        grid.setBorder(BorderFactory.createEmptyBorder(AdminStyle.SPACE_8, AdminStyle.SPACE_48, AdminStyle.SPACE_32, AdminStyle.SPACE_48));

        grid.add(createNavCard("Students", "Add and edit students", "Students")); // No delete in StudentsPanel (per design plan)
        grid.add(createNavCard("Staff and HoDs", "Manage staff and assign heads", "Staff and HoDs"));
        grid.add(createNavCard("Departments", "Create and edit departments", "Departments"));
        grid.add(createNavCard("Course Units", "Codes, names and credit units", "Course Units"));
        grid.add(createNavCard("Registrations", "Register students for units", "Registrations"));
        grid.add(createNavCard("Rooms", "Room names and capacity", "Rooms"));
        grid.add(createNavCard("Exam Timetables", "Schedule tests and exams", "Exam Timetables"));
        grid.add(createNavCard("Seat Allocation", "Assign exam seats automatically", "Seat Allocation"));
        grid.add(createNavCard("User Accounts and Roles", "Logins, roles and resets", "User Accounts and Roles"));

        home.add(grid, BorderLayout.CENTER);
        return home;
    }

    private JPanel createNavCard(String title, String subtitle, String cardName) {
        RoundedCardPanel card = new RoundedCardPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(AdminStyle.CARD_BG);
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        card.setFocusable(true);

        JLabel titleLabel = new JLabel(title, SwingConstants.CENTER);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        titleLabel.setFont(AdminStyle.font(Font.BOLD, 17f));
        titleLabel.setForeground(AdminStyle.NAVY);
        titleLabel.setOpaque(false);

        JLabel subtitleLabel = new JLabel(subtitle, SwingConstants.CENTER);
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        subtitleLabel.setFont(AdminStyle.font(Font.PLAIN, 13f));
        subtitleLabel.setForeground(AdminStyle.SUBTITLE);
        subtitleLabel.setOpaque(false);

        card.add(Box.createVerticalGlue());
        card.add(titleLabel);
        card.add(Box.createVerticalStrut(10));
        card.add(subtitleLabel);
        card.add(Box.createVerticalGlue());

        Runnable open = () -> {
            setCardHover(card, titleLabel, subtitleLabel, false);
            showPanel(cardName);
        };

        MouseAdapter mouseAdapter = new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                setCardHover(card, titleLabel, subtitleLabel, true);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                java.awt.Point p = SwingUtilities.convertPoint(e.getComponent(), e.getPoint(), card);
                if (!card.contains(p)) {
                    setCardHover(card, titleLabel, subtitleLabel, false);
                }
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                open.run();
            }
        };

        card.addMouseListener(mouseAdapter);
        titleLabel.addMouseListener(mouseAdapter);
        subtitleLabel.addMouseListener(mouseAdapter);

        card.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                card.setFocusRing(true);
                setCardHover(card, titleLabel, subtitleLabel, true);
            }

            @Override
            public void focusLost(FocusEvent e) {
                card.setFocusRing(false);
                setCardHover(card, titleLabel, subtitleLabel, false);
            }
        });
        card.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER || e.getKeyCode() == KeyEvent.VK_SPACE) {
                    open.run();
                }
            }
        });
        card.setToolTipText("Open " + title);
        return card;
    }

    private void setCardHover(RoundedCardPanel card, JLabel titleLabel, JLabel subtitleLabel, boolean hover) {
        card.setHover(hover);
        card.setBackground(hover ? AdminStyle.CARD_HOVER_BG : AdminStyle.CARD_BG);
        titleLabel.setForeground(hover ? Color.WHITE : AdminStyle.NAVY);
        subtitleLabel.setForeground(hover ? AdminStyle.SUBTITLE_HOVER : AdminStyle.SUBTITLE);
        card.repaint();
    }

    private void addPanelCard(String cardName, String displayName, JPanel panel) {
        AdminStyle.styleTables(panel); // style tables without editing panel logic

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(AdminStyle.WINDOW_BG);
        wrapper.add(buildPanelTopStrip(displayName), BorderLayout.NORTH);

        JPanel panelContainer = new JPanel(new BorderLayout());
        panelContainer.setBackground(AdminStyle.WINDOW_BG);
        panelContainer.setBorder(BorderFactory.createEmptyBorder(0, AdminStyle.SPACE_24, AdminStyle.SPACE_16, AdminStyle.SPACE_24));
        panel.setBackground(AdminStyle.WINDOW_BG);
        panelContainer.add(panel, BorderLayout.CENTER);
        wrapper.add(panelContainer, BorderLayout.CENTER);

        contentPanel.add(wrapper, cardName);
    }

    private JPanel buildPanelTopStrip(String panelName) {
        JPanel strip = new JPanel(new BorderLayout());
        strip.setBackground(AdminStyle.WINDOW_BG);
        strip.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, AdminStyle.HEADER_BORDER),
                BorderFactory.createEmptyBorder(10, AdminStyle.SPACE_24, 10, AdminStyle.SPACE_24)
        ));

        JButton backButton = createOutlinedButton("< Back to Dashboard");
        backButton.addActionListener(e -> showHome());

        JLabel nameLabel = new JLabel(panelName);
        nameLabel.setFont(AdminStyle.font(Font.BOLD, 16f));
        nameLabel.setForeground(AdminStyle.NAVY);
        nameLabel.setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 0));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        left.setOpaque(false);
        left.add(backButton);
        left.add(nameLabel);

        strip.add(left, BorderLayout.WEST);
        return strip;
    }

    private JPanel buildStatusBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(new Color(0xF7, 0xF8, 0xFA));
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, AdminStyle.HEADER_BORDER),
                BorderFactory.createEmptyBorder(6, AdminStyle.SPACE_24, 6, AdminStyle.SPACE_24)
        ));
        statusLabel.setFont(AdminStyle.font(Font.PLAIN, 12f));
        statusLabel.setForeground(AdminStyle.TEXT_MUTED);
        bar.add(statusLabel, BorderLayout.WEST);
        return bar;
    }

    private JButton createOutlinedButton(String text) {
        JButton button = new JButton(text);
        AdminStyle.styleSecondaryButton(button);
        button.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        return button;
    }

    private void showHome() {
        statusLabel.setText("Ready.");
        contentLayout.show(contentPanel, HOME_CARD);
    }

    private void showPanel(String cardName) {
        statusLabel.setText("Viewing: " + cardName);
        contentLayout.show(contentPanel, cardName);
    }

    private void handleLogout() {
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to logout?",
                "Confirm Logout",
                JOptionPane.YES_NO_OPTION
        );
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        dispose();

        // TODO (LEFT FOR LOGINFORM OWNER): Show the login screen the way the existing LoginForm expects.
        // LoginForm.java was not found in the project at the time this dashboard was created.
        // Once LoginForm is available, replace this TODO with the project's actual login launch code
        // (e.g., new LoginForm().setVisible(true);) after confirming its constructor/signature.
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            // Manual smoke-launch only. Real app should open this from LoginForm after authentication.
            UserAccount placeholderAdmin = new UserAccount(
                    1,
                    "admin",
                    "HASHED_PASSWORD_PLACEHOLDER",
                    UserAccount.Role.Admin,
                    null,
                    null,
                    false,
                    true
            );
            new AdminDashboard(placeholderAdmin).setVisible(true);
        });
    }

    /**
     * Rounded card panel used on the admin home screen.
     */
    private static class RoundedCardPanel extends JPanel {
        private boolean hover;
        private boolean focusRing;

        private RoundedCardPanel() {
            setOpaque(false);
        }

        void setHover(boolean hover) {
            this.hover = hover;
        }

        void setFocusRing(boolean focusRing) {
            this.focusRing = focusRing;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int arc = 12;
            int x = 2;
            int y = 2;
            int w = getWidth() - 5;
            int h = getHeight() - 5;

            // subtle shadow
            g2.setColor(AdminStyle.CARD_SHADOW);
            g2.fillRoundRect(x + 2, y + 2, w, h, arc, arc);

            g2.setColor(getBackground());
            g2.fillRoundRect(x, y, w, h, arc, arc);

            g2.setColor(hover ? AdminStyle.CARD_HOVER_BG : AdminStyle.NAVY_BORDER);
            g2.drawRoundRect(x, y, w, h, arc, arc);

            if (focusRing) {
                g2.setColor(AdminStyle.FOCUS);
                g2.drawRoundRect(x - 1, y - 1, w + 2, h + 2, arc + 2, arc + 2);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
