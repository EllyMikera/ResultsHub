package GUI.hod;

import javax.swing.SwingUtilities;

public final class HodPreviewLauncher {
    private HodPreviewLauncher() { }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            HoDDashboard dashboard = new HoDDashboard("Prof. Grace Nyaboke", "Department of Computer Science");
            dashboard.setTitle("ResultHub - HoD Preview (Development)");
            dashboard.setVisible(true);
        });
    }
}
