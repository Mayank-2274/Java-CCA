package com.appointmentbooking.ui.panels;

import com.appointmentbooking.model.Appointment;
import com.appointmentbooking.model.Staff;
import com.appointmentbooking.service.FirebaseService;
import com.appointmentbooking.ui.MainFrame;
import com.appointmentbooking.ui.UIConstants;
import com.appointmentbooking.ui.components.CustomCalendar;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.time.format.DateTimeFormatter;
import java.text.*;
import java.util.*;
import java.util.List;

public class DashboardPanel extends JPanel {

    private final MainFrame parent;

    // Stat card value labels
    private JLabel totalVal, todayVal, upcomingVal, completedVal;

    // Tables
    private DefaultTableModel todayModel, upcomingModel;

    private static final String[] AVAILABILITY_SLOTS = {
        "09:00 AM","09:30 AM","10:00 AM","10:30 AM",
        "11:00 AM","11:30 AM","12:00 PM","12:30 PM",
        "01:00 PM","01:30 PM","02:00 PM","02:30 PM",
        "03:00 PM","03:30 PM","04:00 PM","04:30 PM",
        "05:00 PM","05:30 PM","06:00 PM"
    };

    public DashboardPanel(MainFrame parent) {
        this.parent = parent;
        buildUI();
    }

    // ── Build ─────────────────────────────────────────────────────────────────
    private void buildUI() {
        setLayout(new BorderLayout(0, 0));
        setBackground(UIConstants.BACKGROUND);

        // Page header
        JPanel headerArea = new JPanel(new BorderLayout());
        headerArea.setOpaque(false);
        headerArea.setBorder(new EmptyBorder(24, 28, 12, 28));

        JLabel pageTitle = new JLabel("Dashboard");
        pageTitle.setFont(UIConstants.FONT_TITLE);
        pageTitle.setForeground(UIConstants.PRIMARY);

        JLabel pageSubtitle = new JLabel(parent.isAdmin()
            ? "Welcome back! Here's what's happening today."
            : "Welcome back! Set your availability and review your day.");
        pageSubtitle.setFont(UIConstants.FONT_BODY);
        pageSubtitle.setForeground(UIConstants.TEXT_SECONDARY);

        JPanel titleCol = new JPanel(new BorderLayout(0, 3));
        titleCol.setOpaque(false);
        titleCol.add(pageTitle,    BorderLayout.NORTH);
        titleCol.add(pageSubtitle, BorderLayout.CENTER);

        JButton refreshBtn = accentButton("\u21BB  Refresh");
        refreshBtn.addActionListener(e -> refresh());

        JPanel headerActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        headerActions.setOpaque(false);
        if (!parent.isAdmin()) {
            JButton availabilityBtn = accentButton("Set Availability");
            availabilityBtn.addActionListener(e -> openAvailabilityDialog());
            headerActions.add(availabilityBtn);
        }
        headerActions.add(refreshBtn);

        headerArea.add(titleCol,    BorderLayout.WEST);
        headerArea.add(headerActions, BorderLayout.EAST);

        // Stat cards row
        JPanel statsRow = new JPanel(new GridLayout(1, 4, 16, 0));
        statsRow.setOpaque(false);
        statsRow.setBorder(new EmptyBorder(0, 28, 18, 28));

        totalVal     = new JLabel("—");
        todayVal     = new JLabel("—");
        upcomingVal  = new JLabel("—");
        completedVal = new JLabel("—");

        statsRow.add(statCard("Total Appointments", totalVal,
            UIConstants.iconFolder(UIConstants.PRIMARY), UIConstants.PRIMARY, "All time"));
        statsRow.add(statCard("Today's Bookings", todayVal,
            UIConstants.iconCalendar(UIConstants.INFO), UIConstants.INFO, "Scheduled today"));
        statsRow.add(statCard("Upcoming", upcomingVal,
            UIConstants.iconClock(UIConstants.SUCCESS), UIConstants.SUCCESS, "Future bookings"));
        statsRow.add(statCard("Completed", completedVal,
            UIConstants.iconCheck(UIConstants.WARNING), UIConstants.WARNING, "Finished sessions"));

        // Main content: Today's schedule + Upcoming table
        JPanel contentRow = new JPanel(new GridLayout(1, 2, 16, 0));
        contentRow.setOpaque(false);
        contentRow.setBorder(new EmptyBorder(0, 28, 24, 28));

        contentRow.add(buildTodayPanel());
        contentRow.add(buildUpcomingPanel());

        // Wrap scrollable area
        JPanel body = new JPanel();
        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.add(statsRow);
        body.add(contentRow);

        JScrollPane scroll = new JScrollPane(body);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setOpaque(false);
        scroll.setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(14);

        add(headerArea, BorderLayout.NORTH);
        add(scroll,     BorderLayout.CENTER);
    }

    // ── Stat card ─────────────────────────────────────────────────────────────
    private JPanel statCard(String title, JLabel valueLabel, Icon icon,
                            Color accentColor, String subtitle) {
        JPanel card = new JPanel(new BorderLayout(0, 6)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(UIConstants.CARD_BG);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), UIConstants.RADIUS, UIConstants.RADIUS);
                // top color bar
                g2.setColor(accentColor);
                g2.fillRoundRect(0, 0, getWidth(), 6, UIConstants.RADIUS, UIConstants.RADIUS);
                g2.fillRect(0, 0, getWidth(), 6);
                // border
                g2.setColor(UIConstants.BORDER);
                g2.setStroke(new BasicStroke(1));
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, UIConstants.RADIUS, UIConstants.RADIUS);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(new EmptyBorder(18, 18, 16, 18));
        card.setPreferredSize(new Dimension(0, 120));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);

        JLabel iconLabel = new JLabel(icon);
        iconLabel.setHorizontalAlignment(SwingConstants.CENTER);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(UIConstants.FONT_LABEL);
        titleLabel.setForeground(UIConstants.TEXT_SECONDARY);

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
        valueLabel.setForeground(accentColor);

        JLabel subLabel = new JLabel(subtitle);
        subLabel.setFont(UIConstants.FONT_SMALL);
        subLabel.setForeground(UIConstants.TEXT_SECONDARY);

        top.add(titleLabel, BorderLayout.CENTER);
        top.add(iconLabel,  BorderLayout.EAST);

        card.add(top,       BorderLayout.NORTH);
        card.add(valueLabel,BorderLayout.CENTER);
        card.add(subLabel,  BorderLayout.SOUTH);
        return card;
    }

    // ── Today panel ───────────────────────────────────────────────────────────
    private JPanel buildTodayPanel() {
        JPanel wrapper = cardWrapper("Today's Schedule",
            UIConstants.iconCalendar(UIConstants.PRIMARY));

        String[] cols = {"Time", "Client", "Service", "Staff", "Status"};
        todayModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = buildTable(todayModel);
        // column widths
        setColWidths(table, new int[]{85, 140, 110, 120, 90});

        JScrollPane sp = new JScrollPane(table);
        styleScrollPane(sp);

        wrapper.add(sp, BorderLayout.CENTER);
        return wrapper;
    }

    // ── Upcoming panel ────────────────────────────────────────────────────────
    private JPanel buildUpcomingPanel() {
        JPanel wrapper = cardWrapper("Upcoming Appointments",
            UIConstants.iconList(UIConstants.PRIMARY));

        JButton newBtn = accentButton("+ New Appointment");
        newBtn.addActionListener(e -> parent.navigateTo("booking"));

        String[] cols = {"Date", "Time", "Client", "Staff", "Service", "Status"};
        upcomingModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = buildTable(upcomingModel);
        setColWidths(table, new int[]{90, 80, 130, 120, 110, 90});

        JScrollPane sp = new JScrollPane(table);
        styleScrollPane(sp);

        // Replace the title action on the wrapper header row
        wrapper.add(newBtn,  BorderLayout.NORTH);
        wrapper.add(sp,      BorderLayout.CENTER);
        return wrapper;
    }

    private JPanel cardWrapper(String title, Icon titleIcon) {
        JPanel panel = new JPanel(new BorderLayout(0, 10)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(UIConstants.CARD_BG);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), UIConstants.RADIUS, UIConstants.RADIUS);
                g2.setColor(UIConstants.BORDER);
                g2.setStroke(new BasicStroke(1));
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, UIConstants.RADIUS, UIConstants.RADIUS);
                g2.dispose();
            }
        };
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(16, 16, 16, 16));
        panel.setPreferredSize(new Dimension(0, 360));

        JLabel titleLbl = new JLabel(title, titleIcon, JLabel.LEFT);
        titleLbl.setFont(UIConstants.FONT_SUBHEADING);
        titleLbl.setForeground(UIConstants.PRIMARY);
        titleLbl.setBorder(new EmptyBorder(0, 0, 8, 0));
        panel.add(titleLbl, BorderLayout.NORTH);
        return panel;
    }

    // ── Table factory ─────────────────────────────────────────────────────────
    private JTable buildTable(DefaultTableModel model) {
        JTable table = new JTable(model) {
            @Override public Component prepareRenderer(TableCellRenderer r, int row, int col) {
                Component c = super.prepareRenderer(r, row, col);
                if (!isRowSelected(row)) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : UIConstants.TABLE_ALT_ROW);
                }
                return c;
            }
        };
        table.setFont(UIConstants.FONT_BODY);
        table.setRowHeight(34);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.getTableHeader().setFont(UIConstants.FONT_LABEL);
        table.getTableHeader().setBackground(UIConstants.TABLE_HEADER);
        table.getTableHeader().setForeground(Color.WHITE);
        table.getTableHeader().setPreferredSize(new Dimension(0, 34));
        table.setSelectionBackground(new Color(13, 27, 62, 25));
        table.setSelectionForeground(UIConstants.TEXT_PRIMARY);

        // Status column renderer (last column)
        table.getColumnModel().getColumn(model.getColumnCount() - 1)
            .setCellRenderer(new StatusBadgeRenderer());

        return table;
    }

    private void setColWidths(JTable t, int[] widths) {
        for (int i = 0; i < widths.length && i < t.getColumnCount(); i++) {
            t.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
    }

    private void styleScrollPane(JScrollPane sp) {
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.getViewport().setBackground(Color.WHITE);
    }

    // ── Refresh (async) ───────────────────────────────────────────────────────
    public void refresh() {
        totalVal.setText("…");
        todayVal.setText("…");
        upcomingVal.setText("…");
        completedVal.setText("…");

        new SwingWorker<List<Appointment>, Void>() {
            @Override protected List<Appointment> doInBackground() throws Exception {
                return FirebaseService.getInstance().getAllAppointments();
            }
            @Override protected void done() {
                try {
                    List<Appointment> all = get();
                    populateStats(all);
                    populateTodayTable(all);
                    populateUpcomingTable(all);
                } catch (Exception ex) {
                    totalVal.setText("!");
                    JOptionPane.showMessageDialog(DashboardPanel.this,
                        "Could not load appointments:\n" + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private void populateStats(List<Appointment> all) {
        String today = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
        long todayCount    = all.stream().filter(a -> a.getDate().equals(today)).count();
        long upcomingCount = all.stream().filter(a -> "UPCOMING".equals(a.getStatus())
                                    && a.getDate().compareTo(today) >= 0).count();
        long completedCount= all.stream().filter(a -> "COMPLETED".equals(a.getStatus())).count();

        totalVal.setText(String.valueOf(all.size()));
        todayVal.setText(String.valueOf(todayCount));
        upcomingVal.setText(String.valueOf(upcomingCount));
        completedVal.setText(String.valueOf(completedCount));
    }

    private void populateTodayTable(List<Appointment> all) {
        String today = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
        todayModel.setRowCount(0);
        all.stream()
           .filter(a -> a.getDate().equals(today))
           .forEach(a -> todayModel.addRow(new Object[]{
               a.getTimeSlot(), a.getClientName(), a.getServiceType(),
               a.getStaffName(), a.getStatus()
           }));
        if (todayModel.getRowCount() == 0) {
            todayModel.addRow(new Object[]{"—", "No appointments today", "", "", ""});
        }
    }

    private void populateUpcomingTable(List<Appointment> all) {
        String today = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
        upcomingModel.setRowCount(0);
        all.stream()
           .filter(a -> "UPCOMING".equals(a.getStatus()) && a.getDate().compareTo(today) >= 0)
           .limit(30)
           .forEach(a -> upcomingModel.addRow(new Object[]{
               formatDate(a.getDate()), a.getTimeSlot(), a.getClientName(),
               a.getStaffName(), a.getServiceType(), a.getStatus()
           }));
        if (upcomingModel.getRowCount() == 0) {
            upcomingModel.addRow(new Object[]{"—", "—", "No upcoming appointments", "", "", ""});
        }
    }

    private void openAvailabilityDialog() {
        String staffId = parent.getStaffId();
        if (staffId == null || staffId.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Staff ID is missing. Please log in again.",
                "Availability", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JDialog dlg = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Set Availability", true);
        dlg.setSize(760, 560);
        dlg.setLocationRelativeTo(this);

        JPanel root = new JPanel(new BorderLayout(0, 12));
        root.setBorder(new EmptyBorder(16, 16, 16, 16));
        root.setBackground(UIConstants.CARD_BG);

        JLabel help = new JLabel("Pick a date and select all time slots you are available for.");
        help.setFont(UIConstants.FONT_BODY);
        help.setForeground(UIConstants.TEXT_SECONDARY);

        CustomCalendar calendar = new CustomCalendar();
        calendar.setPreferredSize(new Dimension(300, 260));

        Set<String> selectedSlots = new LinkedHashSet<>();
        JLabel status = new JLabel("Loading saved slots...");
        status.setFont(UIConstants.FONT_SMALL);
        status.setForeground(UIConstants.TEXT_SECONDARY);

        JPanel slotsPanel = new JPanel(new GridLayout(0, 4, 6, 6));
        slotsPanel.setOpaque(false);
        for (String slot : AVAILABILITY_SLOTS) {
            slotsPanel.add(availabilitySlotButton(slot, selectedSlots, slotsPanel));
        }

        Runnable loadSlotsForDate = () -> {
            String date = calendar.getSelectedDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            status.setText("Loading saved slots for " + date + "...");

            new SwingWorker<Staff, Void>() {
                @Override protected Staff doInBackground() throws Exception {
                    return FirebaseService.getInstance().getStaffById(staffId);
                }

                @Override protected void done() {
                    try {
                        Staff staff = get();
                        selectedSlots.clear();
                        if (staff != null) {
                            selectedSlots.addAll(staff.getSlotsForDate(date));
                        }
                        status.setText(selectedSlots.isEmpty()
                            ? "No saved slots for " + date
                            : "Loaded " + selectedSlots.size() + " slot(s) for " + date);
                        slotsPanel.repaint();
                    } catch (Exception ex) {
                        status.setText("Failed to load saved slots: " + ex.getMessage());
                    }
                }
            }.execute();
        };

        calendar.setOnDateSelected(d -> loadSlotsForDate.run());

        JButton saveBtn = accentButton("Save Availability");
        saveBtn.addActionListener(e -> {
            String date = calendar.getSelectedDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            Set<String> payload = new LinkedHashSet<>(selectedSlots);
            status.setText("Saving availability...");
            saveBtn.setEnabled(false);

            new SwingWorker<Void, Void>() {
                @Override protected Void doInBackground() throws Exception {
                    FirebaseService.getInstance().saveAvailability(staffId, date, payload);
                    return null;
                }

                @Override protected void done() {
                    saveBtn.setEnabled(true);
                    try {
                        get();
                        status.setText("Availability saved for " + date + ".");
                    } catch (Exception ex) {
                        status.setText("Failed to save availability: " + ex.getMessage());
                    }
                }
            }.execute();
        });

        JPanel top = new JPanel(new BorderLayout(0, 8));
        top.setOpaque(false);
        top.add(help, BorderLayout.NORTH);
        top.add(calendar, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout(0, 8));
        bottom.setOpaque(false);
        bottom.add(status, BorderLayout.NORTH);
        bottom.add(slotsPanel, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        JButton closeBtn = new JButton("Close");
        closeBtn.addActionListener(e -> dlg.dispose());
        actions.add(closeBtn);
        actions.add(saveBtn);

        root.add(top, BorderLayout.NORTH);
        root.add(bottom, BorderLayout.CENTER);
        root.add(actions, BorderLayout.SOUTH);
        dlg.setContentPane(root);

        loadSlotsForDate.run();
        dlg.setVisible(true);
    }

    private JButton availabilitySlotButton(String slot, Set<String> selectedSlots, JPanel owner) {
        JButton b = new JButton(slot) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                boolean sel = selectedSlots.contains(slot);
                g2.setColor(sel ? UIConstants.PRIMARY : (getModel().isRollover()
                    ? new Color(13, 27, 62, 18) : Color.WHITE));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.setColor(sel ? UIConstants.ACCENT : UIConstants.BORDER);
                g2.setStroke(new BasicStroke(sel ? 2 : 1));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
                g2.setColor(sel ? Color.WHITE : UIConstants.TEXT_PRIMARY);
                g2.setFont(new Font("Segoe UI", sel ? Font.BOLD : Font.PLAIN, 11));
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(getText(),
                    (getWidth() - fm.stringWidth(getText())) / 2,
                    (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
                g2.dispose();
            }
        };
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(96, 34));
        b.addActionListener(e -> {
            if (selectedSlots.contains(slot)) {
                selectedSlots.remove(slot);
            } else {
                selectedSlots.add(slot);
            }
            owner.repaint();
        });
        return b;
    }

    // ── Helpers ───────────────────────────────────────────────────────────────
    private String formatDate(String raw) {
        try {
            Date d = new SimpleDateFormat("yyyy-MM-dd").parse(raw);
            return new SimpleDateFormat("dd MMM yyyy").format(d);
        } catch (Exception e) { return raw; }
    }

    private JButton accentButton(String text) {
        JButton b = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isRollover() ? UIConstants.ACCENT_HOVER : UIConstants.ACCENT);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.setColor(UIConstants.PRIMARY_DARK);
                g2.setFont(UIConstants.FONT_BUTTON);
                FontMetrics fm = g2.getFontMetrics();
                String t = getText();
                g2.drawString(t, (getWidth()-fm.stringWidth(t))/2,
                    (getHeight()+fm.getAscent()-fm.getDescent())/2);
                g2.dispose();
            }
        };
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(160, 36));
        return b;
    }

    // ── Status badge renderer ─────────────────────────────────────────────────
    static class StatusBadgeRenderer extends JLabel implements TableCellRenderer {
        StatusBadgeRenderer() {
            setOpaque(false);
            setHorizontalAlignment(CENTER);
        }
        @Override
        public Component getTableCellRendererComponent(JTable t, Object val,
                boolean sel, boolean foc, int row, int col) {
            String status = val == null ? "" : val.toString();
            setText(status);
            setFont(new Font("Segoe UI", Font.BOLD, 11));
            return this;
        }
        @Override protected void paintComponent(Graphics g) {
            String status = getText();
            Color bg;
            Color fg;
            if ("UPCOMING".equals(status)) {
                bg = new Color(21, 101, 192, 25);
                fg = UIConstants.STATUS_UPCOMING;
            } else if ("COMPLETED".equals(status)) {
                bg = new Color(39, 130, 67, 25);
                fg = UIConstants.STATUS_COMPLETED;
            } else if ("CANCELLED".equals(status)) {
                bg = new Color(186, 33, 33, 25);
                fg = UIConstants.STATUS_CANCELLED;
            } else {
                bg = new Color(150, 150, 150, 20);
                fg = UIConstants.TEXT_SECONDARY;
            }
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int h = getHeight() - 8, w = Math.min(getWidth() - 4, 100);
            int x = (getWidth() - w) / 2, y = (getHeight() - h) / 2;
            g2.setColor(bg);
            g2.fillRoundRect(x, y, w, h, 12, 12);
            g2.setColor(fg);
            g2.setFont(getFont());
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(getText(),
                (getWidth() - fm.stringWidth(getText())) / 2,
                (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
            g2.dispose();
        }
    }
}