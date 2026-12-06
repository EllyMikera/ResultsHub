package GUI;

import entity.UserAccount;
import services.AuthenticationService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.SwingWorker;
import javax.swing.plaf.basic.BasicButtonUI;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import java.lang.reflect.Method;
import java.util.concurrent.ExecutionException;

@SuppressWarnings("serial")
public class ChangePasswordDialog extends JDialog {

    private final AuthenticationService authService;
    private final UserAccount account;
    private final boolean mustChangePassword;

    private JPasswordField currentPasswordField;
    private JPasswordField newPasswordField;
    private JPasswordField confirmPasswordField;
    private JButton saveButton;
    private JButton cancelButton;
    private boolean passwordChanged = false;

    public ChangePasswordDialog(Window owner, AuthenticationService authService,
                                UserAccount account, boolean mustChangePassword) {
        super(owner, "Change Password", ModalityType.APPLICATION_MODAL);
        this.authService = authService;
        this.account = account;
        this.mustChangePassword = mustChangePassword;

        initComponents();
    }

    private void initComponents() {
        Color navy = new Color(0x1F3A5F);
        Color textDark = new Color(0x1A1A1A);
        Color muted = new Color(0x4A5260);
        Color fieldBorder = new Color(0x8A94A3);
        Color bannerBg = new Color(0xF6EAC2);
        Color bannerBorder = new Color(0x9E7E24);
        Color bannerText = new Color(0x4A3B0C);
        Color pageBg = new Color(0xF0F0F0);

        setSize(540, mustChangePassword ? 455 : 405);
        setMinimumSize(new Dimension(460, 380));
        setLocationRelativeTo(getOwner());
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel content = new JPanel(new GridBagLayout());
        content.setBackground(pageBg);
        content.setBorder(BorderFactory.createEmptyBorder(20, 24, 22, 24));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        int row = 0;

        if (mustChangePassword) {
            JPanel noticeBanner = new JPanel(new BorderLayout());
            noticeBanner.setBackground(bannerBg);
            noticeBanner.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(bannerBorder),
                    BorderFactory.createEmptyBorder(11, 14, 11, 14)));

            JLabel noticeLabel = new JLabel("You must change your password before you can continue.");
            noticeLabel.setFont(noticeLabel.getFont().deriveFont(14f));
            noticeLabel.setForeground(bannerText);
            noticeBanner.add(noticeLabel, BorderLayout.WEST);

            gbc.gridy = row++;
            gbc.insets = new Insets(0, 0, 16, 0);
            content.add(noticeBanner, gbc);
        }

        currentPasswordField = createPasswordField(fieldBorder);
        newPasswordField = createPasswordField(fieldBorder);
        confirmPasswordField = createPasswordField(fieldBorder);

        row = addFieldGroup(content, gbc, row, "Current password", currentPasswordField, textDark,
                mustChangePassword ? 0 : 2);
        row = addFieldGroup(content, gbc, row, "New password", newPasswordField, textDark, 14);
        row = addFieldGroup(content, gbc, row, "Confirm new password", confirmPasswordField, textDark, 14);

        JLabel requirementHint = new JLabel("Use at least 8 characters, with letters and numbers.");
        requirementHint.setFont(requirementHint.getFont().deriveFont(13f));
        requirementHint.setForeground(muted);
        gbc.gridy = row++;
        gbc.insets = new Insets(8, 0, 18, 0);
        content.add(requirementHint, gbc);

        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        buttonRow.setOpaque(false);

        saveButton = new JButton("Save and log in again");
        saveButton.setUI(new BasicButtonUI());
        saveButton.setBackground(navy);
        saveButton.setForeground(Color.WHITE);
        saveButton.setFont(saveButton.getFont().deriveFont(Font.BOLD, 14f));
        saveButton.setOpaque(true);
        saveButton.setBorderPainted(false);
        saveButton.setFocusPainted(false);
        saveButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        saveButton.setPreferredSize(new Dimension(190, 40));
        saveButton.addActionListener(e -> handleSave());

        cancelButton = new JButton("Cancel");
        cancelButton.setUI(new BasicButtonUI());
        cancelButton.setBackground(Color.WHITE);
        cancelButton.setForeground(navy);
        cancelButton.setFont(cancelButton.getFont().deriveFont(14f));
        cancelButton.setOpaque(true);
        cancelButton.setFocusPainted(false);
        cancelButton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(navy),
                BorderFactory.createEmptyBorder(0, 18, 0, 18)));
        cancelButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        cancelButton.setPreferredSize(new Dimension(112, 40));
        cancelButton.addActionListener(e -> dispose());

        buttonRow.add(saveButton);
        buttonRow.add(cancelButton);

        gbc.gridy = row;
        gbc.insets = new Insets(0, 0, 0, 0);
        content.add(buttonRow, gbc);

        setContentPane(content);
        getRootPane().setDefaultButton(saveButton);
    }

    private int addFieldGroup(JPanel target, GridBagConstraints gbc, int startRow,
                              String labelText, JPasswordField field, Color labelColor, int topGap) {
        JLabel label = new JLabel(labelText);
        label.setFont(label.getFont().deriveFont(Font.BOLD, 14f));
        label.setForeground(labelColor);

        gbc.gridy = startRow++;
        gbc.insets = new Insets(topGap, 0, 7, 0);
        target.add(label, gbc);

        gbc.gridy = startRow++;
        gbc.insets = new Insets(0, 0, 0, 0);
        target.add(field, gbc);

        return startRow;
    }

    private JPasswordField createPasswordField(Color borderColor) {
        JPasswordField field = new JPasswordField();
        field.setFont(field.getFont().deriveFont(14f));
        field.setPreferredSize(new Dimension(200, 38));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borderColor),
                BorderFactory.createEmptyBorder(0, 10, 0, 10)));
        return field;
    }

    private void handleSave() {
        String currentPassword = new String(currentPasswordField.getPassword());
        String newPassword = new String(newPasswordField.getPassword());
        String confirmPassword = new String(confirmPasswordField.getPassword());

        if (currentPassword.isEmpty() || newPassword.isEmpty() || confirmPassword.isEmpty()) {
            showError("Please fill in all password fields.");
            return;
        }
        if (!newPassword.equals(confirmPassword)) {
            showError("New password and confirmation do not match.");
            confirmPasswordField.requestFocusInWindow();
            return;
        }
        if (!isValidPassword(newPassword)) {
            showError("Password must be at least 8 characters and include both letters and numbers.");
            newPasswordField.requestFocusInWindow();
            return;
        }

        setControlsEnabled(false);

        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                invokePasswordChange(currentPassword, newPassword);
                return null;
            }

            @Override
            protected void done() {
                setControlsEnabled(true);
                clearFields();
                try {
                    get();
                    passwordChanged = true;
                    dispose();
                } catch (ExecutionException ex) {
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                    showError(cause.getMessage() != null ? cause.getMessage() : "Could not change password.");
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                }
            }
        }.execute();
    }

    private void invokePasswordChange(String currentPassword, String newPassword) throws Exception {
        if (authService == null) {
            throw new IllegalStateException("AuthenticationService is not available.");
        }
        // Matches common service method signatures without breaking compilation if named differently.
        for (Method method : authService.getClass().getMethods()) {
            if (method.getName().equals("changePassword")) {
                Class<?>[] params = method.getParameterTypes();
                if (params.length == 3 && params[0].isAssignableFrom(UserAccount.class)
                        && params[1] == String.class && params[2] == String.class) {
                    method.invoke(authService, account, currentPassword, newPassword);
                    return;
                }
                if (params.length == 3 && params[0] == String.class
                        && params[1] == String.class && params[2] == String.class) {
                    String identifier = account != null ? account.getUsername() : null;
                    method.invoke(authService, identifier, currentPassword, newPassword);
                    return;
                }
            }
        }
        throw new UnsupportedOperationException(
                "Implement AuthenticationService.changePassword(...) to persist the new password.");
    }

    private boolean isValidPassword(String password) {
        if (password.length() < 8) {
            return false;
        }
        boolean hasLetter = false;
        boolean hasDigit = false;
        for (int i = 0; i < password.length(); i++) {
            char ch = password.charAt(i);
            if (Character.isLetter(ch)) {
                hasLetter = true;
            } else if (Character.isDigit(ch)) {
                hasDigit = true;
            }
        }
        return hasLetter && hasDigit;
    }

    private void setControlsEnabled(boolean enabled) {
        currentPasswordField.setEnabled(enabled);
        newPasswordField.setEnabled(enabled);
        confirmPasswordField.setEnabled(enabled);
        saveButton.setEnabled(enabled);
        cancelButton.setEnabled(enabled);
    }

    private void clearFields() {
        currentPasswordField.setText("");
        newPasswordField.setText("");
        confirmPasswordField.setText("");
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Change Password", JOptionPane.ERROR_MESSAGE);
    }

    public boolean isPasswordChanged() {
        return passwordChanged;
    }
}