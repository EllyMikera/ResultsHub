// NOTES
// The Purpose of Main.java is:
//  -> Acts as the single entry point (starting switch) for the ResultsHub Student Results Management System desktop application.
// It does three things in order
//  -> Sets the look and feel. UIManager.setLookAndFeel(...) makes the Swing windows use the native style of the operating system (Windows, macOS or GNOME) instead of the default Java style. If it fails, the app prints a message and carries on.
//  -> Checks the database before showing any screen. It opens a connection with DBConnection.getConnection() and closes it straight away through the try-with-resources block. If the connection is null or closed, or throws a SQLException, the user sees an error dialog and the app stops with return. The login form never opens against a dead database.
//  -> Opens the login screen on the Swing thread. SwingUtilities.invokeLater puts the GUI on the Event Dispatch Thread, which is the thread Swing requires for all UI work.

// What it implies about the project layout

// LoginForm is in the GUI package and has a method displayLoginForm(), so whoever writes it has to provide exactly that method.
// DBConnection is in the config package, so it needs package config; at the top. Your earlier test class would then need import config.DBConnection; too.
// Main has no package, so on the command line you run it as java -cp "out:lib/*" Main (Windows: out;lib/*).
// Every other screen is reached from the login form, so Main is the only class that starts the app.

//import config.DBConnection;
//import GUI.LoginForm;
//import javax.swing.JOptionPane;
//import javax.swing.SwingUtilities;
//import javax.swing.UIManager;
//import java.sql.Connection;
//import java.sql.SQLException;
//
//public class Main {
//    public static void main(String[] args) {
//        // 1. Set the native OS look and feel for Swing components
//        try {
//            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
//        } catch (Exception e) {
//            System.err.println("Could not set system look and feel: " + e.getMessage());
//        }
//
//        // 2. Verify database connectivity before launching the UI
//        try (Connection conn = DBConnection.getConnection()) {
//            if (conn == null || conn.isClosed()) {
//                JOptionPane.showMessageDialog(
//                    null,
//                    "Unable to connect to the database. Check DB_URL, DB_USER and DB_PASSWORD, and make sure MySQL is running.",
//                    "Database Connection Error",
//                    JOptionPane.ERROR_MESSAGE
//                );
//                System.exit(1);
//            }
//        } catch (SQLException | IllegalStateException e) {
//            JOptionPane.showMessageDialog(
//                null,
//                "Database connection failed: " + e.getMessage(),
//                "Startup Error",
//                JOptionPane.ERROR_MESSAGE
//            );
//            System.exit(1);
//        }
//
//        // 3. Launch LoginForm on the Swing Event Dispatch Thread (EDT)
//        SwingUtilities.invokeLater(() -> {
//            LoginForm loginForm = new LoginForm();
//            loginForm.displayLoginForm();
//        });
//    }
//};

//import GUI.admin.AdminDashboard;
//
//import javax.swing.SwingUtilities;
//import javax.swing.UIManager;
//
//public class Main {
//    public static void main(String[] args) {
//        try {
//            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
//        } catch (Exception e) {
//            System.err.println("Could not set system look and feel: " + e.getMessage());
//        }
//
//        SwingUtilities.invokeLater(() -> {
//            new AdminDashboard().displayDashboard();
//            new GUI.staff.StaffDashboard().displayDashboard();
//            new GUI.student.StudentDashboard().displayDashboard();
//        });
//    }
//}

import GUI.LoginForm;
//import GUI.staff.StaffDashboard;
import GUI.hod.HodDashboard;
//import GUI.student.StudentDashboard;
//import GUI.admin.AdminDashboard;
//import GUI.LoginForm;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            System.err.println("Could not set system look and feel: " + e.getMessage());
        }

        SwingUtilities.invokeLater(() -> {
            new LoginForm().displayLoginForm();
//            new LoginForm().displayLoginForm();
//            new StaffDashboard().displayDashboard();
//            new AdminDashboard().displayDashboard();
//            new StudentDashboard().displayDashboard();
            new HodDashboard().displayDashboard();
        });
    }
}