package com.appointmentbooking.ui.panels;

import com.appointmentbooking.model.Appointment;
import com.appointmentbooking.service.FirebaseService;
import com.appointmentbooking.ui.MainFrame;
import com.appointmentbooking.ui.UIConstants;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.text.*;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

public class AppointmentsPanel extends JPanel {

    private final MainFrame parent;

    private DefaultTableModel tableModel;
    private JTable            table;
    private List<Appointment> allAppointments = new ArrayList<>();

    // Filters
    private JTextField  searchField;
    private JComboBox<String> statusFilter, staffFilter;
    private JLabel      countLabel;

    public AppointmentsPanel(MainFrame parent) {
        this.parent = parent;
        buildUI();
    }

    // ── Build ─────────────────────────────────────────────────────────────────
    private void buildUI() {
        setLayout(new BorderLayout(0, 0));
        setBackground(UIConstants.BACKGROUND);

        add(buildHeader(),  BorderLayout.NORTH);
        add(buildTable(),   BorderLayout.CENTER);
        add(buildToolbar(), BorderLayout.SOUTH);
    }

    // ── Page header + filter bar ──────────────────────────────────────────────
    private JPanel buildHeader() {
        JPanel wrapper = new JPanel(new BorderLayout(0, 10));
        wrapper.setOpaque(false);
        wrapper.setBorder(new EmptyBorder(24, 28, 0, 28));

        // Title row
        JPanel titleRow = new JPanel(new BorderLayout());
        titleRow.setOpaque(false);
        JLabel title = new JLabel("All Appointments");
        title.setFont(UIConstants.FONT_TITLE);
        title.setForeground(UIConstants.PRIMARY);
        JLabel sub = new JLabel("View, search, filter, and manage every scheduled appointment.");
        sub.setFont(UIConstants.FONT_BODY);
        sub.setForeground(UIConstants.TEXT_SECONDARY);
        JPanel tc = new JPanel(new BorderLayout(0,3)); tc.setOpaque(false);
        tc.add(title, BorderLayout.NORTH); tc.add(sub, BorderLayout.CENTER);

        countLabel = new JLabel();
        countLabel.setFont(UIConstants.FONT_SMALL);
        countLabel.setForeground(UIConstants.TEXT_SECONDARY);

        JButton refreshBtn = smallAccentBtn("↻  Refresh");
        refreshBtn.addActionListener(e -> refresh());

        JPanel rightRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightRow.setOpaque(false);
        rightRow.add(countLabel);
        rightRow.add(refreshBtn);

        titleRow.add(tc, BorderLayout.WEST);
        titleRow.add(rightRow, BorderLayout.EAST);

        // Filter bar
        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        filterBar.setBackground(UIConstants.CARD_BG);
        filterBar.setBorder(new CompoundBorder(
            new UIConstants.RoundedBorder(10, UIConstants.BORDER),
            new EmptyBorder(4, 12, 4, 12)));

        JLabel searchIcon = new JLabel(UIConstants.iconSearch(UIConstants.TEXT_SECONDARY));
        searchField = new JTextField(18);
        searchField.setFont(UIConstants.FONT_INPUT);
        searchField.setToolTipText("Search by client name, staff or service");
        searchField.setBorder(new CompoundBorder(
            new LineBorder(UIConstants.BORDER, 1, true),
            new EmptyBorder(5, 8, 5, 8)));
        searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { applyFilters(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { applyFilters(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { applyFilters(); }
        });

        statusFilter = new JComboBox<>(new String[]{"All Statuses", "UPCOMING", "COMPLETED", "CANCELLED"});
        statusFilter.setFont(UIConstants.FONT_INPUT);
        statusFilter.setPreferredSize(new Dimension(140, 32));
        statusFilter.addActionListener(e -> applyFilters());

        staffFilter = new JComboBox<>(new String[]{"All Staff"});
        staffFilter.setFont(UIConstants.FONT_INPUT);
        staffFilter.setPreferredSize(new Dimension(160, 32));
        staffFilter.addActionListener(e -> applyFilters());

        JButton clearBtn = new JButton("Clear Filters");
        clearBtn.setFont(UIConstants.FONT_SMALL);
        clearBtn.setForeground(UIConstants.TEXT_SECONDARY);
        clearBtn.setBackground(Color.WHITE);
        clearBtn.setBorder(new CompoundBorder(
            new LineBorder(UIConstants.BORDER, 1, true),
            new EmptyBorder(5, 10, 5, 10)));
        clearBtn.setFocusPainted(false);
        clearBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        clearBtn.addActionListener(e -> {
            searchField.setText("");
            statusFilter.setSelectedIndex(0);
            staffFilter.setSelectedIndex(0);
            applyFilters();
        });

        filterBar.add(searchIcon);
        filterBar.add(searchField);
        filterBar.add(new JLabel(" Status:"));
        filterBar.add(statusFilter);
        filterBar.add(new JLabel(" Staff:"));
        filterBar.add(staffFilter);
        filterBar.add(clearBtn);

        wrapper.add(titleRow,  BorderLayout.NORTH);
        wrapper.add(filterBar, BorderLayout.SOUTH);
        return wrapper;
    }

    // ── Main table ────────────────────────────────────────────────────────────
    private JPanel buildTable() {
        String[] columns = {
            "#", "Date", "Time", "Client Name", "Phone",
            "Service", "Department", "Staff", "Status", "Reason"
        };
        tableModel = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        table = new JTable(tableModel) {
            @Override public Component prepareRenderer(TableCellRenderer r, int row, int col) {
                Component c = super.prepareRenderer(r, row, col);
                if (!isRowSelected(row)) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : UIConstants.TABLE_ALT_ROW);
                }
                c.setForeground(UIConstants.TEXT_PRIMARY);
                return c;
            }
        };
        table.setFont(UIConstants.FONT_BODY);
        table.setRowHeight(36);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setSelectionBackground(new Color(13, 27, 62, 22));
        table.setSelectionForeground(UIConstants.TEXT_PRIMARY);

        // Header
        JTableHeader hdr = table.getTableHeader();
        hdr.setFont(UIConstants.FONT_LABEL);
        hdr.setBackground(UIConstants.TABLE_HEADER);
        hdr.setForeground(Color.WHITE);
        hdr.setPreferredSize(new Dimension(0, 38));
        hdr.setReorderingAllowed(false);

        // Column widths
        int[] widths = {36, 95, 80, 140, 110, 110, 120, 125, 95, 200};
        for (int i = 0; i < widths.length; i++)
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);

        // Status badge renderer
        table.getColumnModel().getColumn(8).setCellRenderer(new StatusRenderer());

        // Double-click → detail dialog
        table.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) showDetailDialog();
            }
        });

        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(new MatteBorder(1, 0, 1, 0, UIConstants.BORDER));
        sp.getViewport().setBackground(Color.WHITE);
        sp.getVerticalScrollBar().setUnitIncrement(14);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.setBorder(new EmptyBorder(12, 28, 0, 28));
        wrapper.add(sp, BorderLayout.CENTER);
        return wrapper;
    }

    // ── Bottom action toolbar ─────────────────────────────────────────────────
    private JPanel buildToolbar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        bar.setBackground(UIConstants.CARD_BG);
        bar.setBorder(new CompoundBorder(
            new MatteBorder(1, 0, 0, 0, UIConstants.BORDER),
            new EmptyBorder(2, 22, 2, 22)));

        JButton viewBtn     = toolBtn("View Details",    UIConstants.INFO);
        JButton completeBtn = toolBtn("Mark Completed",  UIConstants.SUCCESS);
        JButton cancelBtn   = toolBtn("Cancel Appt",     UIConstants.DANGER);
        JButton newBtn      = toolBtn("+ New Appointment",  UIConstants.ACCENT);
        newBtn.setForeground(UIConstants.PRIMARY_DARK);

        viewBtn.addActionListener(e -> showDetailDialog());
        completeBtn.addActionListener(e -> updateStatus("COMPLETED"));
        cancelBtn.addActionListener(e -> {
            int r = JOptionPane.showConfirmDialog(this,
                "Cancel this appointment?", "Confirm", JOptionPane.YES_NO_OPTION);
            if (r == JOptionPane.YES_OPTION) updateStatus("CANCELLED");
        });
        newBtn.addActionListener(e -> parent.navigateTo("booking"));

        JLabel hint = new JLabel("  Double-click a row to view full details.");
        hint.setFont(UIConstants.FONT_SMALL);
        hint.setForeground(UIConstants.TEXT_SECONDARY);

        bar.add(viewBtn);
        bar.add(completeBtn);
        bar.add(cancelBtn);
        bar.add(Box.createHorizontalStrut(10));
        bar.add(newBtn);
        bar.add(Box.createHorizontalGlue());
        bar.add(hint);
        return bar;
    }

    // ── Refresh (async) ───────────────────────────────────────────────────────
    public void refresh() {
        countLabel.setText("Loading…");
        new SwingWorker<List<Appointment>, Void>() {
            @Override protected List<Appointment> doInBackground() throws Exception {
                return FirebaseService.getInstance().getAllAppointments();
            }
            @Override protected void done() {
                try {
                    allAppointments = get();
                    // Populate staff filter
                    Set<String> staffNames = new LinkedHashSet<>();
                    allAppointments.forEach(a -> staffNames.add(a.getStaffName()));
                    staffFilter.removeAllItems();
                    staffFilter.addItem("All Staff");
                    staffNames.forEach(staffFilter::addItem);
                    applyFilters();
                } catch (Exception ex) {
                    countLabel.setText("Error loading.");
                    JOptionPane.showMessageDialog(AppointmentsPanel.this,
                        "Failed to load appointments:\n" + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    // ── Filter logic ──────────────────────────────────────────────────────────
    private void applyFilters() {
        String search     = searchField.getText().trim().toLowerCase();
        String statusSel  = (String) statusFilter.getSelectedItem();
        String staffSel   = (String) staffFilter.getSelectedItem();

        List<Appointment> filtered = allAppointments.stream()
            .filter(a -> {
                boolean matchSearch = search.isEmpty()
                    || a.getClientName().toLowerCase().contains(search)
                    || a.getStaffName().toLowerCase().contains(search)
                    || a.getServiceType().toLowerCase().contains(search)
                    || a.getReason().toLowerCase().contains(search);

                boolean matchStatus = "All Statuses".equals(statusSel)
                    || a.getStatus().equals(statusSel);

                boolean matchStaff = "All Staff".equals(staffSel)
                    || a.getStaffName().equals(staffSel);

                return matchSearch && matchStatus && matchStaff;
            })
            .collect(Collectors.toList());

        tableModel.setRowCount(0);
        for (int i = 0; i < filtered.size(); i++) {
            Appointment a = filtered.get(i);
            tableModel.addRow(new Object[]{
                i + 1,
                formatDate(a.getDate()),
                a.getTimeSlot(),
                a.getClientName(),
                a.getClientPhone(),
                a.getServiceType(),
                a.getDepartment(),
                a.getStaffName(),
                a.getStatus(),
                truncate(a.getReason(), 50)
            });
        }
        countLabel.setText(filtered.size() + " of " + allAppointments.size() + " appointments");
    }

    // ── Status update ─────────────────────────────────────────────────────────
    private void updateStatus(String newStatus) {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select an appointment first.",
                "No Selection", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        // Find matching appointment by row position in filtered view
        String clientName = (String) tableModel.getValueAt(row, 3);
        String date       = (String) tableModel.getValueAt(row, 1);

        allAppointments.stream()
            .filter(a -> a.getClientName().equals(clientName) && formatDate(a.getDate()).equals(date))
            .findFirst()
            .ifPresent(a -> {
                String apptId = a.getId();
                new SwingWorker<Void, Void>() {
                    @Override protected Void doInBackground() throws Exception {
                        FirebaseService.getInstance().updateStatus(apptId, newStatus);
                        return null;
                    }
                    @Override protected void done() {
                        try {
                            get();
                            refresh();
                        } catch (Exception ex) {
                            JOptionPane.showMessageDialog(AppointmentsPanel.this,
                                "Failed to update: " + ex.getMessage(), "Error",
                                JOptionPane.ERROR_MESSAGE);
                        }
                    }
                }.execute();
            });
    }

    // ── Detail dialog ─────────────────────────────────────────────────────────
    private void showDetailDialog() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select an appointment first.",
                "No Selection", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String clientName = (String) tableModel.getValueAt(row, 3);
        String date       = (String) tableModel.getValueAt(row, 1);

        allAppointments.stream()
            .filter(a -> a.getClientName().equals(clientName) && formatDate(a.getDate()).equals(date))
            .findFirst()
            .ifPresent(this::openDetailDialog);
    }

    private void openDetailDialog(Appointment a) {
        JDialog dlg = new JDialog((JFrame) SwingUtilities.getWindowAncestor(this),
            "Appointment Details", true);
        dlg.setSize(480, 520);
        dlg.setLocationRelativeTo(this);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(UIConstants.CARD_BG);
        panel.setBorder(new EmptyBorder(24, 28, 24, 28));

        // Status badge
        JLabel statusBadge = new JLabel("  " + a.getStatus() + "  ");
        statusBadge.setFont(new Font("Segoe UI", Font.BOLD, 12));
        Color sc = "UPCOMING".equals(a.getStatus()) ? UIConstants.STATUS_UPCOMING
                 : "COMPLETED".equals(a.getStatus()) ? UIConstants.STATUS_COMPLETED
                 : UIConstants.STATUS_CANCELLED;
        statusBadge.setForeground(sc);
        statusBadge.setBackground(new Color(sc.getRed(), sc.getGreen(), sc.getBlue(), 30));
        statusBadge.setOpaque(true);
        statusBadge.setBorder(new EmptyBorder(4, 10, 4, 10));
        statusBadge.setAlignmentX(LEFT_ALIGNMENT);

        panel.add(statusBadge);
        panel.add(Box.createVerticalStrut(16));
        panel.add(detailRow("Client Name",  a.getClientName()));
        panel.add(detailRow("Phone",        a.getClientPhone()));
        panel.add(detailRow("Email",         a.getClientEmail().isEmpty() ? "—" : a.getClientEmail()));
        panel.add(Box.createVerticalStrut(10));
        panel.add(detailRow("Date",         formatDate(a.getDate())));
        panel.add(detailRow("Time Slot",    a.getTimeSlot()));
        panel.add(detailRow("Staff",        a.getStaffName()));
        panel.add(Box.createVerticalStrut(10));
        panel.add(detailRow("Service",      a.getServiceType()));
        panel.add(detailRow("Department",   a.getDepartment()));
        panel.add(Box.createVerticalStrut(10));

        JLabel reasonLbl = new JLabel("Reason:");
        reasonLbl.setFont(UIConstants.FONT_LABEL);
        reasonLbl.setForeground(UIConstants.TEXT_SECONDARY);
        reasonLbl.setAlignmentX(LEFT_ALIGNMENT);
        JTextArea reasonText = new JTextArea(a.getReason());
        reasonText.setFont(UIConstants.FONT_BODY);
        reasonText.setEditable(false);
        reasonText.setLineWrap(true);
        reasonText.setWrapStyleWord(true);
        reasonText.setBackground(UIConstants.BACKGROUND);
        reasonText.setBorder(new CompoundBorder(
            new LineBorder(UIConstants.BORDER, 1, true),
            new EmptyBorder(8, 10, 8, 10)));
        reasonText.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));

        panel.add(reasonLbl);
        panel.add(Box.createVerticalStrut(4));
        panel.add(reasonText);
        panel.add(Box.createVerticalStrut(20));

        if (!"COMPLETED".equals(a.getStatus()) && !"CANCELLED".equals(a.getStatus())) {
            JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
            btns.setOpaque(false);
            btns.setAlignmentX(LEFT_ALIGNMENT);
            JButton completeBtn = toolBtn("Mark Completed", UIConstants.SUCCESS);
            JButton cancelBtn   = toolBtn("Cancel Appt",   UIConstants.DANGER);
            completeBtn.addActionListener(e -> {
                new SwingWorker<Void,Void>() {
                    @Override protected Void doInBackground() throws Exception {
                        FirebaseService.getInstance().updateStatus(a.getId(), "COMPLETED");
                        return null;
                    }
                    @Override protected void done() { dlg.dispose(); refresh(); }
                }.execute();
            });
            cancelBtn.addActionListener(e -> {
                new SwingWorker<Void,Void>() {
                    @Override protected Void doInBackground() throws Exception {
                        FirebaseService.getInstance().updateStatus(a.getId(), "CANCELLED");
                        return null;
                    }
                    @Override protected void done() { dlg.dispose(); refresh(); }
                }.execute();
            });
            btns.add(completeBtn);
            btns.add(cancelBtn);
            panel.add(btns);
        }

        dlg.setContentPane(new JScrollPane(panel));
        dlg.setVisible(true);
    }

    private JPanel detailRow(String label, String value) {
        JPanel row = new JPanel(new BorderLayout(10, 0));
        row.setOpaque(false);
        row.setAlignmentX(LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
        row.setBorder(new EmptyBorder(2, 0, 2, 0));
        JLabel lbl = new JLabel(label + ":"); lbl.setFont(UIConstants.FONT_LABEL);
        lbl.setForeground(UIConstants.TEXT_SECONDARY);
        lbl.setPreferredSize(new Dimension(140, 22));
        JLabel val = new JLabel(value); val.setFont(UIConstants.FONT_BODY);
        val.setForeground(UIConstants.TEXT_PRIMARY);
        row.add(lbl, BorderLayout.WEST);
        row.add(val, BorderLayout.CENTER);
        return row;
    }

    // ── Helpers ───────────────────────────────────────────────────────────────
    private String formatDate(String raw) {
        try {
            Date d = new SimpleDateFormat("yyyy-MM-dd").parse(raw);
            return new SimpleDateFormat("dd MMM yyyy").format(d);
        } catch (Exception e) { return raw; }
    }

    private String truncate(String s, int max) {
        if (s == null) return "";
        return s.length() > max ? s.substring(0, max) + "…" : s;
    }

    private JButton toolBtn(String text, Color color) {
        JButton b = new JButton(text);
        b.setFont(UIConstants.FONT_SMALL);
        b.setForeground(color);
        b.setBackground(Color.WHITE);
        b.setBorder(new CompoundBorder(
            new LineBorder(color, 1, true),
            new EmptyBorder(5, 12, 5, 12)));
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private JButton smallAccentBtn(String text) {
        JButton b = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isRollover() ? UIConstants.ACCENT_HOVER : UIConstants.ACCENT);
                g2.fillRoundRect(0,0,getWidth(),getHeight(),8,8);
                g2.setColor(UIConstants.PRIMARY_DARK);
                g2.setFont(UIConstants.FONT_BUTTON);
                FontMetrics fm = g2.getFontMetrics();
                String t = getText();
                g2.drawString(t,(getWidth()-fm.stringWidth(t))/2,(getHeight()+fm.getAscent()-fm.getDescent())/2);
                g2.dispose();
            }
        };
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(120, 34));
        return b;
    }

    // ── Status renderer ───────────────────────────────────────────────────────
    static class StatusRenderer extends JLabel implements TableCellRenderer {
        StatusRenderer() { setOpaque(false); setHorizontalAlignment(CENTER); }
        @Override
        public Component getTableCellRendererComponent(JTable t, Object val,
                boolean sel, boolean foc, int row, int col) {
            setText(val == null ? "" : val.toString()); return this;
        }
        @Override protected void paintComponent(Graphics g) {
            String s = getText();
            Color bg = "UPCOMING".equals(s)  ? new Color(21,101,192,28)
                     : "COMPLETED".equals(s) ? new Color(39,130,67,28)
                     : "CANCELLED".equals(s) ? new Color(186,33,33,28)
                     : new Color(150,150,150,20);
            Color fg = "UPCOMING".equals(s)  ? UIConstants.STATUS_UPCOMING
                     : "COMPLETED".equals(s) ? UIConstants.STATUS_COMPLETED
                     : "CANCELLED".equals(s) ? UIConstants.STATUS_CANCELLED
                     : UIConstants.TEXT_SECONDARY;
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            int w = Math.min(getWidth()-8, 96), h = getHeight()-8;
            int x = (getWidth()-w)/2, y = (getHeight()-h)/2;
            g2.setColor(bg); g2.fillRoundRect(x,y,w,h,12,12);
            g2.setColor(fg); g2.setFont(new Font("Segoe UI",Font.BOLD,11));
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(s,(getWidth()-fm.stringWidth(s))/2,(getHeight()+fm.getAscent()-fm.getDescent())/2);
            g2.dispose();
        }
    }
}