package GUI;

import GUI.admin.AdminDashboard;
import GUI.hod.HodDashboard;
import GUI.staff.StaffDashboard;
import GUI.student.StudentDashboard;
import entity.UserAccount;
import services.AuthenticationException;
import services.AuthenticationService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;
import javax.swing.plaf.basic.BasicButtonUI;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.util.concurrent.ExecutionException;

@SuppressWarnings("serial")
public class LoginForm extends JFrame {

    private static final Color NAVY = new Color(0x1F3A5F);
    private static final Color TEXT = new Color(0x1A1A1A);
    private static final Color MUTED = new Color(0x4A5260);
    private static final Color LINE = new Color(0xB8C0CC);

    private final JTextField usernameField;
    private final JPasswordField passwordField;
    private final JButton loginButton;
    private final AuthenticationService authenticationService = new AuthenticationService();

    public LoginForm() {
        super("ResultHub - Login");

        usernameField = new JTextField() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getText().isEmpty()) {
                    paintHint(g, this, "Reg No. / Staff ID / admin");
                }
            }
        };

        passwordField = new JPasswordField() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getPassword().length == 0) {
                    paintHint(g, this, "Password");
                }
            }
        };

        loginButton = new JButton("Login");

        styleField(usernameField);
        styleField(passwordField);

        loginButton.setUI(new BasicButtonUI());
        loginButton.setBackground(NAVY);
        loginButton.setForeground(Color.WHITE);
        loginButton.setFont(loginButton.getFont().deriveFont(Font.BOLD, 14f));
        loginButton.setOpaque(true);
        loginButton.setFocusPainted(false);
        loginButton.setBorder(BorderFactory.createLineBorder(NAVY));
        loginButton.setPreferredSize(new Dimension(100, 40));
        loginButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        loginButton.addActionListener(event -> handleLogin());
    }

    private void styleField(JTextField field) {
        field.setOpaque(true);
        field.setBackground(Color.WHITE);
        field.setForeground(Color.BLACK);
        field.setCaretColor(Color.BLACK);
        field.setSelectionColor(new Color(0xCFE0F7));
        field.setSelectedTextColor(Color.BLACK);
        field.setFont(field.getFont().deriveFont(14f));
        field.setPreferredSize(new Dimension(100, 38));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0x8A94A3)),
                BorderFactory.createEmptyBorder(0, 8, 0, 8)));
    }

    private void paintHint(Graphics g, JTextField field, String hint) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setColor(Color.BLACK);
        g2.setFont(field.getFont());
        FontMetrics metrics = g2.getFontMetrics();
        Insets insets = field.getInsets();
        int y = (field.getHeight() - metrics.getHeight()) / 2 + metrics.getAscent();
        g2.drawString(hint, insets.left, y);
        g2.dispose();
    }

    public void displayLoginForm() {
        getContentPane().removeAll();
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(900, 600);
        setMinimumSize(new Dimension(520, 520));
        setLocationRelativeTo(null);

        usernameField.setText("");
        passwordField.setText("");
        loginButton.setEnabled(true);

        JPanel brandBar = new JPanel(new BorderLayout());
        brandBar.setBackground(NAVY);
        brandBar.setBorder(BorderFactory.createEmptyBorder(7, 12, 7, 12));
        JLabel brand = new JLabel("ResultHub");
        brand.setForeground(Color.WHITE);
        brandBar.add(brand, BorderLayout.WEST);
        add(brandBar, BorderLayout.NORTH);

        JLabel title = new JLabel("ResultHub", SwingConstants.CENTER);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 24f));
        title.setForeground(NAVY);

        JLabel subtitle = new JLabel("Student Results Management System", SwingConstants.CENTER);
        subtitle.setFont(subtitle.getFont().deriveFont(13f));
        subtitle.setForeground(MUTED);

        JLabel usernameLabel = new JLabel("Username");
        usernameLabel.setFont(usernameLabel.getFont().deriveFont(Font.PLAIN, 14f));
        usernameLabel.setForeground(TEXT);

        JLabel passwordLabel = new JLabel("Password");
        passwordLabel.setFont(passwordLabel.getFont().deriveFont(Font.PLAIN, 14f));
        passwordLabel.setForeground(TEXT);

        JLabel note = new JLabel("<html><div style='text-align:center;width:300px'>"
                + "You are taken to the dashboard that matches your account.</div></html>",
                SwingConstants.CENTER);
        note.setFont(note.getFont().deriveFont(12f));
        note.setForeground(MUTED);

        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(LINE),
                BorderFactory.createEmptyBorder(28, 32, 28, 32)));
        card.setPreferredSize(new Dimension(380, 380));

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;

        c.gridy = 0;
        c.insets = new Insets(0, 0, 4, 0);
        card.add(title, c);
        c.gridy = 1;
        c.insets = new Insets(0, 0, 24, 0);
        card.add(subtitle, c);
        c.gridy = 2;
        c.insets = new Insets(0, 0, 6, 0);
        card.add(usernameLabel, c);
        c.gridy = 3;
        c.insets = new Insets(0, 0, 14, 0);
        card.add(usernameField, c);
        c.gridy = 4;
        c.insets = new Insets(0, 0, 6, 0);
        card.add(passwordLabel, c);
        c.gridy = 5;
        c.insets = new Insets(0, 0, 20, 0);
        card.add(passwordField, c);
        c.gridy = 6;
        c.insets = new Insets(0, 0, 16, 0);
        card.add(loginButton, c);
        c.gridy = 7;
        c.insets = new Insets(0, 0, 0, 0);
        card.add(note, c);

        JPanel center = new JPanel(new GridBagLayout());
        center.setBackground(new Color(0xF0F0F0));
        center.add(card);
        add(center, BorderLayout.CENTER);

        getRootPane().setDefaultButton(loginButton);
        revalidate();
        repaint();
        setVisible(true);
        usernameField.requestFocusInWindow();
    }

    public String[] getLoginCredentials() {
        return new String[]{usernameField.getText().trim(), new String(passwordField.getPassword())};
    }

    public void handleLogin() {
        String[] credentials = getLoginCredentials();
        String username = credentials[0];
        String password = credentials[1];

        if (username.isEmpty() || password.isEmpty()) {
            showErrorMessage("Enter your username and password.");
            return;
        }

        loginButton.setEnabled(false);

        new SwingWorker<UserAccount, Void>() {
            @Override
            protected UserAccount doInBackground() throws Exception {
                return authenticationService.login(username, password);
            }

            @Override
            protected void done() {
                loginButton.setEnabled(true);
                try {
                    UserAccount account = get();
                    if (authenticationService.requirePasswordChange()) {
                        ChangePasswordDialog dialog =
                                new ChangePasswordDialog(LoginForm.this, authenticationService, account, true);
                        dialog.setVisible(true);
                        boolean changed = dialog.isPasswordChanged();
                        authenticationService.logout();
                        passwordField.setText("");
                        if (changed) {
                            JOptionPane.showMessageDialog(LoginForm.this,
                                    "Password changed. Please log in again with your new password.",
                                    "ResultHub", JOptionPane.INFORMATION_MESSAGE);
                        }
                    } else {
                        openDashboard(account);
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException e) {
                    Throwable cause = e.getCause();
                    if (cause instanceof AuthenticationException) {
                        showErrorMessage(cause.getMessage());
                    } else {
                        cause.printStackTrace();
                        showErrorMessage("Login failed: " + cause);
                    }
                    passwordField.setText("");
                }
            }
        }.execute();
    }

    public void showErrorMessage(String message) {
        JOptionPane.showMessageDialog(this, message, "Login failed", JOptionPane.ERROR_MESSAGE);
    }

    public void openDashboard(UserAccount account) {
        setVisible(false);
        switch (account.getRole()) {
            case "ADMIN":
                new AdminDashboard(account).displayDashboard();
                break;
            case "HOD":
                new HodDashboard(account).displayDashboard();
                break;
            case "STAFF":
                new StaffDashboard(account).displayDashboard();
                break;
            case "STUDENT":
                new StudentDashboard(account).displayDashboard();
                break;
            default:
                setVisible(true);
                showErrorMessage("This account has an unknown role. Contact the administrator.");
                break;
        }
    }
}