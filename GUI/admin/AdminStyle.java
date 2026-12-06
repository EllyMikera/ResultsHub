package GUI.admin;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;

/**
 * Shared visual constants/helpers for the Admin GUI only.
 * Created because GUI/UITheme.java does not exist in the project.
 * (Do not move to other members' packages.)
 */
public final class AdminStyle {

    // 8px spacing scale
    public static final int SPACE_4 = 4;
    public static final int SPACE_8 = 8;
    public static final int SPACE_16 = 16;
    public static final int SPACE_24 = 24;
    public static final int SPACE_32 = 32;
    public static final int SPACE_48 = 48;

    public static final Color WINDOW_BG = new Color(0xF0, 0xF0, 0xF0);
    public static final Color TOP_BAR_BG = new Color(0x1F, 0x3A, 0x5F);
    public static final Color HEADER_BG = new Color(0xE3, 0xE8, 0xF0);
    public static final Color HEADER_BORDER = new Color(0xC9, 0xD1, 0xDC);
    public static final Color NAVY = new Color(0x1F, 0x3A, 0x5F);
    public static final Color NAVY_BORDER = new Color(0x3D, 0x5A, 0x80);
    public static final Color CARD_BG = Color.WHITE;
    public static final Color CARD_HOVER_BG = new Color(0x1F, 0x3A, 0x5F);
    public static final Color CARD_SHADOW = new Color(0x1F, 0x3A, 0x5F, 28);
    public static final Color SUBTITLE = new Color(0x4A, 0x55, 0x68);
    public static final Color SUBTITLE_HOVER = new Color(0xDD, 0xE3, 0xEC);
    public static final Color TEXT_MUTED = new Color(0x66, 0x72, 0x85);
    public static final Color PREVIEW_BG = new Color(0xFF, 0xF3, 0xCD);
    public static final Color PREVIEW_FG = new Color(0xB3, 0x2D, 0x2D);
    public static final Color TABLE_GRID = new Color(0xE6, 0xEA, 0xEF);
    public static final Color TABLE_ROW_ALT = new Color(0xF7, 0xF9, 0xFC);
    public static final Color SUCCESS = new Color(0x1F, 0x7A, 0x4D);
    public static final Color DANGER = new Color(0xB3, 0x2D, 0x2D);
    public static final Color FOCUS = new Color(0x5B, 0x8D, 0xC9);

    public static final String FONT_NAME = "Segoe UI";
    public static final String FONT_FALLBACK = "Dialog";

    private AdminStyle() {
    }

    public static Font font(int style, float size) {
        Font font = new Font(FONT_NAME, style, Math.round(size));
        if (!FONT_NAME.equalsIgnoreCase(font.getFamily())) {
            font = new Font(FONT_FALLBACK, style, Math.round(size));
        }
        return font.deriveFont(size);
    }

    public static Border outlineButtonBorder() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(NAVY, 1),
                BorderFactory.createEmptyBorder(8, 16, 8, 16)
        );
    }

    public static Border primaryButtonBorder() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(NAVY, 1),
                BorderFactory.createEmptyBorder(8, 16, 8, 16)
        );
    }

    public static Border dangerButtonBorder() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(DANGER, 1),
                BorderFactory.createEmptyBorder(8, 16, 8, 16)
        );
    }

    public static void stylePrimaryButton(JButton button) {
        styleButtonBase(button);
        button.setBackground(NAVY);
        button.setForeground(Color.WHITE);
        button.setBorder(primaryButtonBorder());
    }

    public static void styleSecondaryButton(JButton button) {
        styleButtonBase(button);
        button.setBackground(Color.WHITE);
        button.setForeground(NAVY);
        button.setBorder(outlineButtonBorder());
    }

    public static void styleDangerButton(JButton button) {
        styleButtonBase(button);
        button.setBackground(Color.WHITE);
        button.setForeground(DANGER);
        button.setBorder(dangerButtonBorder());
    }

    private static void styleButtonBase(JButton button) {
        button.setFont(font(Font.PLAIN, 13f));
        button.setOpaque(true);
        button.setFocusPainted(true);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setMargin(new Insets(8, 16, 8, 16));
    }

    /**
     * Applies a light modern table style to all tables inside the component.
     * Called from AdminDashboard only (no panel logic changes).
     */
    public static void styleTables(Component component) {
        if (component instanceof JTable) {
            styleTable((JTable) component);
        }
        if (component instanceof JScrollPane) {
            JScrollPane sp = (JScrollPane) component;
            sp.getViewport().setBackground(Color.WHITE);
            sp.setBorder(BorderFactory.createLineBorder(HEADER_BORDER));
            Component view = sp.getViewport().getView();
            if (view != null) {
                styleTables(view);
            }
        }
        if (component instanceof Container) {
            for (Component child : ((Container) component).getComponents()) {
                styleTables(child);
            }
        }
    }

    private static void styleTable(JTable table) {
        table.setFont(font(Font.PLAIN, 13f));
        table.setRowHeight(32);
        table.setGridColor(TABLE_GRID);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setSelectionBackground(new Color(0xD9, 0xE6, 0xF5));
        table.setSelectionForeground(NAVY);
        table.setFillsViewportHeight(true);
        table.setBackground(Color.WHITE);

        DefaultTableCellRenderer zebra = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : TABLE_ROW_ALT);
                    c.setForeground(new Color(0x22, 0x2B, 0x36));
                }
                setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                if (value instanceof Number) {
                    setHorizontalAlignment(SwingConstants.RIGHT);
                } else {
                    setHorizontalAlignment(SwingConstants.LEFT);
                }
                return c;
            }
        };
        table.setDefaultRenderer(Object.class, zebra);
        table.setDefaultRenderer(Number.class, zebra);
        table.setDefaultRenderer(Integer.class, zebra);

        JTableHeader header = table.getTableHeader();
        if (header != null) {
            header.setDefaultRenderer(new DefaultTableCellRenderer() {
                @Override
                public Component getTableCellRendererComponent(JTable t, Object value,
                                                               boolean isSelected, boolean hasFocus,
                                                               int row, int column) {
                    super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, column);
                    setBackground(NAVY);
                    setForeground(Color.WHITE);
                    setFont(font(Font.BOLD, 13f));
                    setBorder(BorderFactory.createCompoundBorder(
                            BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(0x16, 0x2C, 0x47)),
                            BorderFactory.createEmptyBorder(8, 10, 8, 10)));
                    return this;
                }
            });
            header.setReorderingAllowed(false);
            header.setPreferredSize(new Dimension(header.getPreferredSize().width, 36));
        }

        if (table.getParent() instanceof JComponent) {
            ((JComponent) table.getParent()).setBackground(Color.WHITE);
        }
    }
}
