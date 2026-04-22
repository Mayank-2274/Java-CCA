package com.appointmentbooking.ui;

import com.appointmentbooking.ui.panels.*;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.util.LinkedHashMap;
import java.util.Map;

public class MainFrame extends JFrame {

    private final boolean isAdmin;
    private final String  username;
    private final String  staffId;

    private CardLayout    cardLayout;
    private JPanel        contentPanel;
    private JPanel        sidebarPanel;

    // Panels
    private DashboardPanel     dashboardPanel;
    private BookingPanel       bookingPanel;
    private AppointmentsPanel  appointmentsPanel;
    private AdminPanel         adminPanel;

    // Sidebar button tracking
    private final Map<String, JButton> navButtons = new LinkedHashMap<>();
    private String activePanel = "dashboard";

    public MainFrame(boolean isAdmin, String username) {
        this(isAdmin, username, null);
    }

    public MainFrame(boolean isAdmin, String username, String staffId) {
        this.isAdmin  = isAdmin;
        this.username = username;
        this.staffId  = staffId;

        setTitle("Apex Consult – Appointment Manager");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1280, 800);
        setMinimumSize(new Dimension(1100, 680));
        setLocationRelativeTo(null);

        buildUI();
        showPanel("dashboard");
    }

    // ── Layout ────────────────────────────────────────────────────────────────
    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.add(buildNavBar(),   BorderLayout.NORTH);
        root.add(buildSidebar(),  BorderLayout.WEST);
        root.add(buildContent(),  BorderLayout.CENTER);
        setContentPane(root);
    }

    // ── Top navbar ────────────────────────────────────────────────────────────
    private JPanel buildNavBar() {
        JPanel bar = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setColor(UIConstants.PRIMARY);
                g2.fillRect(0, 0, getWidth(), getHeight());
                // bottom accent line
                g2.setColor(UIConstants.ACCENT);
                g2.fillRect(0, getHeight() - 2, getWidth(), 2);
            }
        };
        bar.setPreferredSize(new Dimension(0, UIConstants.NAVBAR_H));
        bar.setBorder(new EmptyBorder(0, 20, 0, 20));
        bar.setOpaque(false);

        // Left: logo + app name
        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        left.setOpaque(false);
        JLabel logo = new JLabel(UIConstants.iconDashboard(Color.WHITE));
        logo.setBorder(new EmptyBorder(0, 0, 0, 2));
        JLabel appName = new JLabel("APEX CONSULT");
        appName.setFont(new Font("Segoe UI", Font.BOLD, 18));
        appName.setForeground(Color.WHITE);
        JLabel divider = new JLabel("|");
        divider.setForeground(new Color(255,255,255,60));
        JLabel subName = new JLabel("Appointment Manager");
        subName.setFont(UIConstants.FONT_BODY);
        subName.setForeground(new Color(180, 200, 240));
        left.add(logo); left.add(appName); left.add(divider); left.add(subName);

        // Right: user badge + logout
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setOpaque(false);

        JLabel roleTag = new JLabel(isAdmin ? "  ADMIN  " : "  STAFF  ");
        roleTag.setFont(new Font("Segoe UI", Font.BOLD, 11));
        roleTag.setForeground(UIConstants.PRIMARY);
        roleTag.setBackground(UIConstants.ACCENT);
        roleTag.setOpaque(true);
        roleTag.setBorder(new EmptyBorder(3, 8, 3, 8));

        JLabel userLabel = new JLabel(" " + username,
            UIConstants.iconUser(Color.WHITE), JLabel.LEFT);
        userLabel.setFont(UIConstants.FONT_BODY);
        userLabel.setForeground(Color.WHITE);

        JButton logoutBtn = new JButton("Logout") {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isRollover()
                    ? new Color(255,255,255,50)
                    : new Color(255,255,255,25));
                g2.fillRoundRect(0,0,getWidth(),getHeight(),8,8);
                g2.setColor(Color.WHITE);
                g2.setFont(UIConstants.FONT_SMALL);
                FontMetrics fm = g2.getFontMetrics();
                String t = getText();
                g2.drawString(t,
                    (getWidth()-fm.stringWidth(t))/2,
                    (getHeight()+fm.getAscent()-fm.getDescent())/2);
                g2.dispose();
            }
        };
        logoutBtn.setContentAreaFilled(false);
        logoutBtn.setBorderPainted(false);
        logoutBtn.setFocusPainted(false);
        logoutBtn.setFont(UIConstants.FONT_SMALL);
        logoutBtn.setPreferredSize(new Dimension(70, 28));
        logoutBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        logoutBtn.addActionListener(e -> doLogout());

        right.add(roleTag); right.add(userLabel); right.add(logoutBtn);

        bar.add(left,  BorderLayout.WEST);
        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    // ── Sidebar ───────────────────────────────────────────────────────────────
    private JPanel buildSidebar() {
        sidebarPanel = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setColor(UIConstants.SIDEBAR_BG);
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        sidebarPanel.setPreferredSize(new Dimension(UIConstants.SIDEBAR_W, 0));
        sidebarPanel.setLayout(new BoxLayout(sidebarPanel, BoxLayout.Y_AXIS));
        sidebarPanel.setBorder(new EmptyBorder(16, 0, 16, 0));
        sidebarPanel.setOpaque(false);

        sidebarPanel.add(sectionLabel("MAIN"));
        sidebarPanel.add(Box.createVerticalStrut(4));
        sidebarPanel.add(navBtn("dashboard", UIConstants.iconDashboard(Color.WHITE), "Dashboard"));
        sidebarPanel.add(navBtn("booking", UIConstants.iconBooking(Color.WHITE), "New Appointment"));
        sidebarPanel.add(navBtn("appointments", UIConstants.iconList(Color.WHITE), "All Appointments"));

        if (isAdmin) {
            sidebarPanel.add(Box.createVerticalStrut(12));
            sidebarPanel.add(sectionLabel("ADMINISTRATION"));
            sidebarPanel.add(Box.createVerticalStrut(4));
            sidebarPanel.add(navBtn("admin", UIConstants.iconUser(Color.WHITE), "Staff & Admin"));
        }

        sidebarPanel.add(Box.createVerticalGlue());

        // Version info at bottom
        JLabel ver = new JLabel("  Apex Suite  v1.0");
        ver.setFont(UIConstants.FONT_SMALL);
        ver.setForeground(new Color(120, 145, 185));
        ver.setAlignmentX(LEFT_ALIGNMENT);
        ver.setBorder(new EmptyBorder(0, 18, 0, 0));
        sidebarPanel.add(ver);

        return sidebarPanel;
    }

    private JLabel sectionLabel(String text) {
        JLabel l = new JLabel("  " + text);
        l.setFont(new Font("Segoe UI", Font.BOLD, 10));
        l.setForeground(new Color(100, 130, 175));
        l.setAlignmentX(LEFT_ALIGNMENT);
        l.setBorder(new EmptyBorder(6, 10, 2, 0));
        return l;
    }

    private JButton navBtn(String panelKey, Icon icon, String label) {
        JButton btn = new JButton(label) {
            boolean selected = false;
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                selected = panelKey.equals(activePanel);

                if (selected) {
                    g2.setColor(new Color(201, 162, 39, 50));
                    g2.fillRoundRect(8, 2, getWidth()-16, getHeight()-4, 8, 8);
                    // left accent bar
                    g2.setColor(UIConstants.ACCENT);
                    g2.fillRoundRect(0, 6, 4, getHeight()-12, 3, 3);
                } else if (getModel().isRollover()) {
                    g2.setColor(new Color(255,255,255,14));
                    g2.fillRoundRect(8, 2, getWidth()-16, getHeight()-4, 8, 8);
                }

                g2.setFont(selected ? UIConstants.FONT_NAV_ACTIVE : UIConstants.FONT_NAV);
                g2.setColor(selected ? UIConstants.ACCENT : new Color(190, 210, 245));
                FontMetrics fm = g2.getFontMetrics();

                int iconX = 14;
                if (icon != null) {
                    int iconY = (getHeight() - icon.getIconHeight()) / 2;
                    icon.paintIcon(this, g2, iconX, iconY);
                }

                int textX = icon != null ? iconX + icon.getIconWidth() + 8 : 22;
                g2.drawString(getText(), textX, (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
                g2.dispose();
            }
        };
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btn.setAlignmentX(LEFT_ALIGNMENT);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addActionListener(e -> showPanel(panelKey));
        navButtons.put(panelKey, btn);
        return btn;
    }

    // ── Content area ──────────────────────────────────────────────────────────
    private JPanel buildContent() {
        cardLayout   = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(UIConstants.BACKGROUND);

        dashboardPanel    = new DashboardPanel(this);
        bookingPanel      = new BookingPanel(this);
        appointmentsPanel = new AppointmentsPanel(this);

        contentPanel.add(dashboardPanel,    "dashboard");
        contentPanel.add(bookingPanel,      "booking");
        contentPanel.add(appointmentsPanel, "appointments");

        if (isAdmin) {
            adminPanel = new AdminPanel(this);
            contentPanel.add(adminPanel, "admin");
        }

        return contentPanel;
    }

    // ── Navigation ────────────────────────────────────────────────────────────
    public void showPanel(String key) {
        activePanel = key;
        cardLayout.show(contentPanel, key);
        // refresh whichever panel just became visible
        if ("dashboard".equals(key)) {
            dashboardPanel.refresh();
        } else if ("appointments".equals(key)) {
            appointmentsPanel.refresh();
        } else if ("admin".equals(key) && adminPanel != null) {
            adminPanel.refresh();
        }
        sidebarPanel.repaint();
        navButtons.values().forEach(JButton::repaint);
    }

    /** Called by child panels to switch to the booking screen. */
    public void navigateTo(String panel) { showPanel(panel); }

    private void doLogout() {
        int res = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to log out?", "Logout",
            JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (res == JOptionPane.YES_OPTION) {
            new LoginFrame().setVisible(true);
            dispose();
        }
    }

    public boolean isAdmin() { return isAdmin; }
    public String getStaffId() { return staffId; }
}