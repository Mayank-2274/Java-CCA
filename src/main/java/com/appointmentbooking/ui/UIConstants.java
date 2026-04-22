package com.appointmentbooking.ui;

import java.awt.*;
import javax.swing.*;

/** Central design-token class.  All UI classes import constants from here. */
public final class UIConstants {

    private UIConstants() {}

    // ── Custom Icons (using Unicode for reliability) ────────────────────
    public static Icon createIcon(String symbol, Color color, int size) {
        return new Icon() {
            private final int s = size;
            @Override public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(color);
                g2.setFont(new Font("Segoe UI Symbol", Font.PLAIN, s));
                FontMetrics fm = g2.getFontMetrics();
                String txt = symbol;
                int tx = x + (s * 2 - fm.stringWidth(txt)) / 2;
                int ty = y + (s * 2 + fm.getAscent() - fm.getDescent()) / 2;
                g2.drawString(txt, tx, ty);
                g2.dispose();
            }
            @Override public int getIconWidth()  { return s * 2; }
            @Override public int getIconHeight() { return s * 2; }
        };
    }

    public static Icon iconDashboard(Color c) { return createIcon("\u2636", c, 14); }
    public static Icon iconCalendar(Color c)    { return createIcon("\u25A1", c, 14); }
    public static Icon iconBooking(Color c)      { return createIcon("\u271A", c, 14); }
    public static Icon iconList(Color c)       { return createIcon("\u2630", c, 14); }
    public static Icon iconUser(Color c)         { return createIcon("\u263A", c, 14); }
    public static Icon iconClock(Color c)        { return createIcon("\u23F0", c, 14); }
    public static Icon iconCheck(Color c)       { return createIcon("\u2713", c, 14); }
    public static Icon iconWarning(Color c)      { return createIcon("!", c, 16); }
    public static Icon iconSearch(Color c)      { return createIcon("\u2315", c, 14); }
    public static Icon iconFolder(Color c)      { return createIcon("\u25A0", c, 14); }
    public static Icon iconInfo(Color c)         { return createIcon("i", c, 16); }
    public static Icon iconRefresh(Color c)     { return createIcon("\u21BB", c, 14); }

    // ── Colours ──────────────────────────────────────────────────────────────
    public static final Color PRIMARY       = new Color(13,  27,  62);   // deep navy
    public static final Color PRIMARY_DARK  = new Color( 7,  14,  35);
    public static final Color PRIMARY_LIGHT = new Color(25,  55, 110);
    public static final Color ACCENT        = new Color(201, 162,  39);  // gold
    public static final Color ACCENT_HOVER  = new Color(220, 185,  60);

    public static final Color SIDEBAR_BG   = new Color(18, 36, 76);
    public static final Color SIDEBAR_ITEM = new Color(255,255,255, 12);
    public static final Color SIDEBAR_SEL  = new Color(201,162, 39, 40);

    public static final Color BACKGROUND   = new Color(242, 245, 252);
    public static final Color CARD_BG      = Color.WHITE;
    public static final Color BORDER       = new Color(218, 224, 237);

    public static final Color SUCCESS  = new Color(39, 130,  67);
    public static final Color WARNING  = new Color(212, 120,  18);
    public static final Color DANGER   = new Color(186,  33,  33);
    public static final Color INFO     = new Color(21,  101, 192);

    public static final Color TEXT_PRIMARY   = new Color( 28,  28,  35);
    public static final Color TEXT_SECONDARY = new Color(110, 115, 135);
    public static final Color TEXT_LIGHT     = Color.WHITE;

    public static final Color STATUS_UPCOMING   = new Color(21, 101, 192);
    public static final Color STATUS_COMPLETED  = new Color(39, 130,  67);
    public static final Color STATUS_CANCELLED  = new Color(186,  33,  33);

    public static final Color TABLE_HEADER  = new Color(13,  27,  62);
    public static final Color TABLE_ALT_ROW = new Color(247, 250, 255);

    // ── Fonts ────────────────────────────────────────────────────────────────
    public static final Font FONT_TITLE      = new Font("Segoe UI", Font.BOLD,  26);
    public static final Font FONT_HEADING    = new Font("Segoe UI", Font.BOLD,  18);
    public static final Font FONT_SUBHEADING = new Font("Segoe UI", Font.BOLD,  14);
    public static final Font FONT_BODY       = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_SMALL      = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font FONT_BUTTON     = new Font("Segoe UI", Font.BOLD,  13);
    public static final Font FONT_LABEL      = new Font("Segoe UI", Font.BOLD,  12);
    public static final Font FONT_INPUT      = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_NAV        = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_NAV_ACTIVE = new Font("Segoe UI", Font.BOLD,  13);
    public static final Font FONT_MONO       = new Font("Consolas",  Font.PLAIN, 12);

    // ── Dimensions ───────────────────────────────────────────────────────────
    public static final int SIDEBAR_W  = 230;
    public static final int NAVBAR_H   = 62;
    public static final int RADIUS     = 12;

    // ── Shared helper: rounded border ────────────────────────────────────────
    public static javax.swing.border.Border cardBorder() {
        return javax.swing.BorderFactory.createCompoundBorder(
            new RoundedBorder(RADIUS, BORDER),
            javax.swing.BorderFactory.createEmptyBorder(16, 18, 16, 18));
    }

    /** Simple rounded-rect border used by card panels. */
    public static class RoundedBorder implements javax.swing.border.Border {
        private final int   arc;
        private final Color colour;
        public RoundedBorder(int arc, Color colour) {
            this.arc = arc; this.colour = colour;
        }
        @Override public Insets getBorderInsets(Component c) { return new Insets(arc/2,arc/2,arc/2,arc/2); }
        @Override public boolean isBorderOpaque()             { return false; }
        @Override public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(colour);
            g2.drawRoundRect(x, y, w-1, h-1, arc, arc);
            g2.dispose();
        }
    }
}