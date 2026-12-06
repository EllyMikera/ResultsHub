package GUI.admin.preview;

/**
 * PREVIEW ONLY - DELETE BEFORE MERGING.
 * Enables in-memory demo data for AdminDashboard when -Dpreview=true.
 */
public final class PreviewMode {

    private PreviewMode() {
    }

    public static boolean isEnabled() {
        return "true".equalsIgnoreCase(System.getProperty("preview", "false"));
    }
}
