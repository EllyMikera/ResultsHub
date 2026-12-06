package GUI.admin.preview;

import GUI.admin.AdminDashboard;
import models.UserAccount;

import javax.swing.SwingUtilities;

/**
 * PREVIEW ONLY - DELETE BEFORE MERGING.
 * Launches AdminDashboard with in-memory demo data (no database/JDBC required).
 */
public class AdminPreview {

    public static void main(String[] args) {
        System.setProperty("preview", "true"); // PREVIEW ONLY - remove before merging

        SwingUtilities.invokeLater(() -> {
            UserAccount dummyAdmin = new UserAccount(
                    1,
                    "admin",
                    "PREVIEW_NO_PASSWORD",
                    UserAccount.Role.Admin,
                    null,
                    null,
                    false,
                    true
            );
            new AdminDashboard(dummyAdmin).setVisible(true);
        });
    }
}
