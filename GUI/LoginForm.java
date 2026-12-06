package GUI;

//import GUI.hod.HoDDashboard;
import GUI.admin.AdminDashboard;
import GUI.staff.StaffDashboard;
import GUI.student.StudentDashboard;
import entity.UserAccount;
import services.AuthenticationException;
import services.AuthenticationService;
import GUI.ChangePasswordDialog;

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
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Frame;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.KeyboardFocusManager;
import java.awt.RenderingHints;
import java.awt.Window;
import java.util.concurrent.ExecutionException;

@SuppressWarnings("serial")
public class LoginForm extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;

    public LoginForm() {
        super("ResultHub - Login");
        Color navy = new Color(0x1F3A5F);
        Color muted = new Color(0x4A5260);
        Color fieldBorder = new Color(0x8A94A3);
        Color hintColor = new Color(0x757575);

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(900, 600);
        setMinimumSize(new Dimension(640, 500));
        setLocationRelativeTo(null);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(navy);
        header.setBorder(BorderFactory.createEmptyBorder(7, 12, 7, 12));
        JLabel brand = new JLabel("ResultHub");
        brand.setForeground(Color.WHITE);
        header.add(brand, BorderLayout.WEST);
        add(header, BorderLayout.NORTH);

        usernameField = new JTextField() {
            @Override
            protected void paintComponent(Graphics graphics) {
                super.paintComponent(graphics);
                if (getDocument().getLength() == 0) {
                    Graphics2D g2 = (Graphics2D) graphics.create();
                    g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                    g2.setColor(hintColor);
                    g2.setFont(getFont());
                    FontMetrics metrics = g2.getFontMetrics();
                    g2.drawString("Reg No. / Staff ID / admin", getInsets().left,
                            (getHeight() - metrics.getHeight()) / 2 + metrics.getAscent());
                    g2.dispose();
                }
            }
        };
        passwordField = new JPasswordField() {
            @Override
            protected void paintComponent(Graphics graphics) {
                super.paintComponent(graphics);
                if (getDocument().getLength() == 0) {
                    Graphics2D g2 = (Graphics2D) graphics.create();
                    g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                    g2.setColor(hintColor);
                    g2.setFont(getFont());
                    FontMetrics metrics = g2.getFontMetrics();
                    g2.drawString("Password", getInsets().left,
                            (getHeight() - metrics.getHeight()) / 2 + metrics.getAscent());
                    g2.dispose();
                }
            }
        };
        for (JTextField field : new JTextField[] {usernameField, passwordField}) {
            field.setPreferredSize(new Dimension(100, 34));
            field.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(fieldBorder),
                    BorderFactory.createEmptyBorder(0, 8, 0, 8)));
        }

        loginButton = new JButton("Login");
        loginButton.setUI(new BasicButtonUI());
        loginButton.setBackground(navy);
        loginButton.setForeground(Color.WHITE);
        loginButton.setFont(loginButton.getFont().deriveFont(Font.BOLD, 16f));
        loginButton.setOpaque(true);
        loginButton.setBorderPainted(false);
        loginButton.setFocusPainted(false);
        loginButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        loginButton.setPreferredSize(new Dimension(100, 40));
        loginButton.addActionListener(event -> handleLogin());

        JLabel title = new JLabel("ResultHub", SwingConstants.CENTER);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 26f));
        title.setForeground(navy);
        JLabel subtitle = new JLabel("Student Results Management System", SwingConstants.CENTER);
        subtitle.setFont(subtitle.getFont().deriveFont(14f));
        subtitle.setForeground(muted);
        JLabel usernameLabel = new JLabel("Username");
        usernameLabel.setFont(usernameLabel.getFont().deriveFont(Font.BOLD, 14f));
        JLabel passwordLabel = new JLabel("Password");
        passwordLabel.setFont(passwordLabel.getFont().deriveFont(Font.BOLD, 14f));
        JLabel note = new JLabel("<html><div style='text-align:center;width:290px'>You are taken to the "
                + "dashboard that matches your account role.</div></html>", SwingConstants.CENTER);
        note.setFont(note.getFont().deriveFont(13f));
        note.setForeground(muted);

        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xB8C0CC)),
                BorderFactory.createEmptyBorder(28, 29, 28, 29)));
        card.setPreferredSize(new Dimension(380, 375));
        Component[] rows = {title, subtitle, usernameLabel, usernameField, passwordLabel,
                passwordField, loginButton, note};
        int[] gaps = {0, 4, 22, 8, 14, 8, 20, 14};
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = 0;
        constraints.weightx = 1;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        for (int index = 0; index < rows.length; index++) {
            constraints.gridy = index;
            constraints.insets = new Insets(gaps[index], 0, 0, 0);
            card.add(rows[index], constraints);
        }

        JPanel background = new JPanel(new GridBagLayout());
        background.setBackground(new Color(0xF0F0F0));
        background.add(card);
        add(background, BorderLayout.CENTER);

        getRootPane().setDefaultButton(loginButton);
    }

    public void displayLoginForm() {
        usernameField.setText("");
        passwordField.setText("");
        setVisible(true);
        usernameField.requestFocusInWindow();
    }

    public String[] getLoginCredentials() {
        return new String[] {usernameField.getText().trim(), new String(passwordField.getPassword())};
    }

    public void handleLogin() {
        String[] credentials = getLoginCredentials();
        loginButton.setEnabled(false);

        new SwingWorker<UserAccount, Void>() {
            @Override
            protected UserAccount doInBackground() throws AuthenticationException {
                return new AuthenticationService().login(credentials[0], credentials[1]);
            }

            @Override
            protected void done() {
                loginButton.setEnabled(true);
                passwordField.setText("");
                try {
                    UserAccount account = get();
                    if (account.isMustChangePassword()) {
                        ChangePasswordDialog dialog =
                                new ChangePasswordDialog(LoginForm.this, new AuthenticationService(), account, true);
                        dialog.setVisible(true);
                        if (dialog.isPasswordChanged()) {
                            JOptionPane.showMessageDialog(LoginForm.this,
                                    "Password changed. Please log in with your new password.",
                                    "Password changed", JOptionPane.INFORMATION_MESSAGE);
                        }
                    } else {
                        openDashboard(account);
                    }
                } catch (ExecutionException e) {
                    Throwable cause = e.getCause();
                    showErrorMessage(cause instanceof AuthenticationException
                            ? cause.getMessage()
                            : "Something went wrong: " + cause.getMessage());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }.execute();
    }

    public void showErrorMessage(String message) {
        JOptionPane.showMessageDialog(this, message, "Login failed", JOptionPane.ERROR_MESSAGE);
        passwordField.requestFocusInWindow();
    }

    public void openDashboard(UserAccount account) {
        Runnable logout = () -> {
            for (Frame frame : Frame.getFrames()) {
                if (frame != this) {
                    frame.dispose();
                }
            }
            displayLoginForm();
        };

        setVisible(false);
        switch (account.getRole()) {
            case "ADMIN":
                new AdminDashboard(account).displayDashboard();
                break;
//            case "HOD":
//                new HoDDashboard(account).displayDashboard();
//                break;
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