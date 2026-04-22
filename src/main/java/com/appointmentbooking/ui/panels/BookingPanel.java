package com.appointmentbooking.ui.panels;

import com.appointmentbooking.model.Appointment;
import com.appointmentbooking.model.Staff;
import com.appointmentbooking.service.FirebaseService;
import com.appointmentbooking.ui.MainFrame;
import com.appointmentbooking.ui.UIConstants;
import com.appointmentbooking.ui.components.CustomCalendar;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.time.*;
import java.time.format.*;
import java.util.*;
import java.util.List;

public class BookingPanel extends JPanel {

    private final MainFrame parent;

    // ── Form fields ───────────────────────────────────────────────────────────
    private JTextField  nameField, phoneField, emailField;
    private JComboBox<String> serviceCombo, deptCombo;
    private JTextArea   reasonArea;
    private JComboBox<Staff> staffCombo;
    private JLabel      staffStatusLabel;

    // ── Right panel ───────────────────────────────────────────────────────────
    private CustomCalendar calendar;
    private String         selectedTimeSlot = null;
    private JPanel         slotsPanel;
    private JLabel         selectedSlotLabel;
    private JLabel         noStaffLabel;

    // All available time slots
    private static final String[] ALL_SLOTS = {
        "09:00 AM","09:30 AM","10:00 AM","10:30 AM",
        "11:00 AM","11:30 AM","12:00 PM","12:30 PM",
        "01:00 PM","01:30 PM","02:00 PM","02:30 PM",
        "03:00 PM","03:30 PM","04:00 PM","04:30 PM",
        "05:00 PM","05:30 PM","06:00 PM"
    };

    public BookingPanel(MainFrame parent) {
        this.parent = parent;
        buildUI();
    }

    // ── Build ─────────────────────────────────────────────────────────────────
    private void buildUI() {
        setLayout(new BorderLayout());
        setBackground(UIConstants.BACKGROUND);

        // Page header
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(24, 28, 12, 28));
        JLabel title = new JLabel("New Appointment");
        title.setFont(UIConstants.FONT_TITLE);
        title.setForeground(UIConstants.PRIMARY);
        JLabel sub = new JLabel("Fill in client details, choose a date, time slot, and available staff.");
        sub.setFont(UIConstants.FONT_BODY);
        sub.setForeground(UIConstants.TEXT_SECONDARY);
        JPanel tc = new JPanel(new BorderLayout(0, 3)); tc.setOpaque(false);
        tc.add(title, BorderLayout.NORTH); tc.add(sub, BorderLayout.CENTER);
        header.add(tc, BorderLayout.WEST);

        // Split: left form | right calendar+slots+staff
        JPanel split = new JPanel(new GridLayout(1, 2, 18, 0));
        split.setOpaque(false);
        split.setBorder(new EmptyBorder(4, 28, 24, 28));
        split.add(buildFormCard());
        split.add(buildCalendarCard());

        JScrollPane scroll = new JScrollPane(split);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setOpaque(false);
        scroll.setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(14);

        add(header, BorderLayout.NORTH);
        add(scroll,  BorderLayout.CENTER);
        add(buildFooter(), BorderLayout.SOUTH);
    }

    // ── Left: Client + Service form ───────────────────────────────────────────
    private JPanel buildFormCard() {
        JPanel card = card();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        card.add(sectionTitle("Client Information"));
        card.add(Box.createVerticalStrut(12));
        card.add(formRow("Full Name *",    nameField  = inputField()));
        card.add(Box.createVerticalStrut(10));
        card.add(formRow("Phone Number *", phoneField = inputField()));
        card.add(Box.createVerticalStrut(10));
        card.add(formRow("Email Address",  emailField = inputField()));

        card.add(Box.createVerticalStrut(20));
        card.add(divider());
        card.add(Box.createVerticalStrut(16));

        card.add(sectionTitle("Service Details"));
        card.add(Box.createVerticalStrut(12));

        String[] services = {"Consulting", "Legal Advisory", "Financial Planning",
                             "Tax Advisory", "Audit & Review", "Corporate Law",
                             "Investment Advisory", "Risk Management", "Other"};
        serviceCombo = new JComboBox<>(services);
        styleCombo(serviceCombo);
        card.add(formRow("Service Type *", serviceCombo));
        card.add(Box.createVerticalStrut(10));

        String[] depts = {"General Consulting", "Legal Department",
                          "Finance Department", "Corporate Affairs", "Advisory Division"};
        deptCombo = new JComboBox<>(depts);
        styleCombo(deptCombo);
        card.add(formRow("Department *", deptCombo));

        card.add(Box.createVerticalStrut(20));
        card.add(divider());
        card.add(Box.createVerticalStrut(16));

        card.add(sectionTitle("Reason for Appointment *"));
        card.add(Box.createVerticalStrut(8));
        reasonArea = new JTextArea(5, 10);
        reasonArea.setFont(UIConstants.FONT_INPUT);
        reasonArea.setLineWrap(true);
        reasonArea.setWrapStyleWord(true);
        reasonArea.setBorder(new CompoundBorder(
            new LineBorder(UIConstants.BORDER, 1, true),
            new EmptyBorder(8, 10, 8, 10)));
        JScrollPane reasonScroll = new JScrollPane(reasonArea);
        reasonScroll.setBorder(BorderFactory.createEmptyBorder());
        reasonScroll.setAlignmentX(LEFT_ALIGNMENT);
        reasonScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));
        card.add(reasonScroll);

        card.add(Box.createVerticalGlue());
        return card;
    }

    // ── Right: Calendar + Slots + Staff ───────────────────────────────────────
    private JPanel buildCalendarCard() {
        JPanel card = card();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        card.add(sectionTitle("Select Date"));
        card.add(Box.createVerticalStrut(8));

        calendar = new CustomCalendar();
        calendar.setAlignmentX(LEFT_ALIGNMENT);
        calendar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 270));
        calendar.setOnDateSelected(d -> onDateOrSlotChanged());
        card.add(calendar);

        card.add(Box.createVerticalStrut(16));
        card.add(divider());
        card.add(Box.createVerticalStrut(12));

        card.add(sectionTitle("Select Time Slot"));
        card.add(Box.createVerticalStrut(8));

        selectedSlotLabel = new JLabel("No slot selected");
        selectedSlotLabel.setFont(UIConstants.FONT_SMALL);
        selectedSlotLabel.setForeground(UIConstants.TEXT_SECONDARY);
        selectedSlotLabel.setAlignmentX(LEFT_ALIGNMENT);
        card.add(selectedSlotLabel);
        card.add(Box.createVerticalStrut(6));

        slotsPanel = new JPanel(new GridLayout(0, 4, 6, 6));
        slotsPanel.setOpaque(false);
        slotsPanel.setAlignmentX(LEFT_ALIGNMENT);
        for (String slot : ALL_SLOTS) slotsPanel.add(slotButton(slot));
        card.add(slotsPanel);

        card.add(Box.createVerticalStrut(16));
        card.add(divider());
        card.add(Box.createVerticalStrut(12));

        card.add(sectionTitle("Select Staff Member"));
        card.add(Box.createVerticalStrut(8));

        staffStatusLabel = new JLabel("Pick a date and time slot first");
        staffStatusLabel.setFont(UIConstants.FONT_SMALL);
        staffStatusLabel.setForeground(UIConstants.TEXT_SECONDARY);
        staffStatusLabel.setAlignmentX(LEFT_ALIGNMENT);
        card.add(staffStatusLabel);
        card.add(Box.createVerticalStrut(6));

        staffCombo = new JComboBox<>();
        staffCombo.setFont(UIConstants.FONT_INPUT);
        staffCombo.setEnabled(false);
        styleCombo(staffCombo);
        card.add(formRow("Who to Meet *", staffCombo));

        noStaffLabel = new JLabel("No staff available for this slot.");
        noStaffLabel.setFont(UIConstants.FONT_SMALL);
        noStaffLabel.setForeground(UIConstants.DANGER);
        noStaffLabel.setVisible(false);
        noStaffLabel.setAlignmentX(LEFT_ALIGNMENT);
        card.add(noStaffLabel);

        card.add(Box.createVerticalGlue());
        return card;
    }

    // ── Footer bar ────────────────────────────────────────────────────────────
    private JPanel buildFooter() {
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 10));
        footer.setBackground(UIConstants.CARD_BG);
        footer.setBorder(new CompoundBorder(
            new MatteBorder(1, 0, 0, 0, UIConstants.BORDER),
            new EmptyBorder(4, 28, 4, 28)));

        JButton clearBtn = ghostButton("Clear Form");
        clearBtn.addActionListener(e -> clearForm());

        JButton submitBtn = accentButton("Book Appointment");
        submitBtn.addActionListener(e -> submitBooking());

        footer.add(clearBtn);
        footer.add(submitBtn);
        return footer;
    }

    // ── Time-slot button ──────────────────────────────────────────────────────
    private JButton slotButton(String slot) {
        JButton b = new JButton(slot) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                boolean sel = slot.equals(selectedTimeSlot);
                g2.setColor(sel ? UIConstants.PRIMARY : (getModel().isRollover()
                    ? new Color(13,27,62,18) : Color.WHITE));
                g2.fillRoundRect(0,0,getWidth(),getHeight(),8,8);
                g2.setColor(sel ? UIConstants.ACCENT : UIConstants.BORDER);
                g2.setStroke(new BasicStroke(sel ? 2 : 1));
                g2.drawRoundRect(0,0,getWidth()-1,getHeight()-1,8,8);
                g2.setColor(sel ? Color.WHITE : UIConstants.TEXT_PRIMARY);
                g2.setFont(new Font("Segoe UI", sel ? Font.BOLD : Font.PLAIN, 11));
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(getText(),
                    (getWidth()-fm.stringWidth(getText()))/2,
                    (getHeight()+fm.getAscent()-fm.getDescent())/2);
                g2.dispose();
            }
        };
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(80, 32));
        b.addActionListener(e -> {
            selectedTimeSlot = slot;
            selectedSlotLabel.setText("Selected: " + slot);
            slotsPanel.repaint();
            onDateOrSlotChanged();
        });
        return b;
    }

    // ── When date or slot changes → load available staff ─────────────────────
    private void onDateOrSlotChanged() {
        if (selectedTimeSlot == null) return;
        String date = calendar.getSelectedDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));

        staffCombo.setEnabled(false);
        staffCombo.removeAllItems();
        staffStatusLabel.setText("Loading available staff…");
        noStaffLabel.setVisible(false);

        new SwingWorker<List<Staff>, Void>() {
            @Override protected List<Staff> doInBackground() throws Exception {
                return FirebaseService.getInstance().getAvailableStaff(date, selectedTimeSlot);
            }
            @Override protected void done() {
                try {
                    List<Staff> list = get();
                    staffCombo.removeAllItems();
                    if (list.isEmpty()) {
                        staffStatusLabel.setText("No staff available for this slot.");
                        noStaffLabel.setVisible(true);
                    } else {
                        staffStatusLabel.setText(list.size() + " staff member(s) available:");
                        list.forEach(staffCombo::addItem);
                        staffCombo.setEnabled(true);
                        noStaffLabel.setVisible(false);
                    }
                } catch (Exception ex) {
                    staffStatusLabel.setText("Error loading staff: " + ex.getMessage());
                }
            }
        }.execute();
    }

    // ── Submit ────────────────────────────────────────────────────────────────
    private void submitBooking() {
        if (!validateForm()) return;

        String date = calendar.getSelectedDate()
                              .format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        Staff  staff = (Staff) staffCombo.getSelectedItem();

        Appointment appt = new Appointment(
            nameField.getText().trim(),
            phoneField.getText().trim(),
            emailField.getText().trim(),
            (String) serviceCombo.getSelectedItem(),
            (String) deptCombo.getSelectedItem(),
            reasonArea.getText().trim(),
            staff.getId(),
            staff.getName(),
            date,
            selectedTimeSlot
        );

        JButton submitBtn = accentButton("Booking…");
        submitBtn.setEnabled(false);

        new SwingWorker<String, Void>() {
            @Override protected String doInBackground() throws Exception {
                return FirebaseService.getInstance().saveAppointment(appt);
            }
            @Override protected void done() {
                try {
                    String id = get();
                    JOptionPane.showMessageDialog(BookingPanel.this,
                        "Appointment booked successfully!\n\nID: " + id +
                        "\nClient: " + appt.getClientName() +
                        "\nDate: " + date + " at " + selectedTimeSlot +
                        "\nWith: " + staff.getName(),
                        "Appointment Confirmed",
                        JOptionPane.INFORMATION_MESSAGE);
                    clearForm();
                    parent.navigateTo("appointments");
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(BookingPanel.this,
                        "Failed to save appointment:\n" + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private boolean validateForm() {
        List<String> errors = new ArrayList<>();
        if (nameField.getText().trim().isEmpty())    errors.add("• Full name is required.");
        if (phoneField.getText().trim().isEmpty())   errors.add("• Phone number is required.");
        if (reasonArea.getText().trim().isEmpty())   errors.add("• Reason for appointment is required.");
        if (selectedTimeSlot == null)                errors.add("• Please select a time slot.");
        if (!staffCombo.isEnabled() || staffCombo.getSelectedItem() == null)
                                                     errors.add("• Please select an available staff member.");
        if (!errors.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Please fix the following:\n\n" + String.join("\n", errors),
                "Validation Error", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        return true;
    }

    private void clearForm() {
        nameField.setText("");
        phoneField.setText("");
        emailField.setText("");
        serviceCombo.setSelectedIndex(0);
        deptCombo.setSelectedIndex(0);
        reasonArea.setText("");
        selectedTimeSlot = null;
        selectedSlotLabel.setText("No slot selected");
        slotsPanel.repaint();
        staffCombo.removeAllItems();
        staffCombo.setEnabled(false);
        staffStatusLabel.setText("Pick a date and time slot first");
        noStaffLabel.setVisible(false);
        calendar.setSelectedDate(LocalDate.now());
    }

    // ── Reusable UI helpers ───────────────────────────────────────────────────
    private JPanel card() {
        JPanel p = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(UIConstants.CARD_BG);
                g2.fillRoundRect(0,0,getWidth(),getHeight(),UIConstants.RADIUS,UIConstants.RADIUS);
                g2.setColor(UIConstants.BORDER);
                g2.drawRoundRect(0,0,getWidth()-1,getHeight()-1,UIConstants.RADIUS,UIConstants.RADIUS);
                g2.dispose();
            }
        };
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(20, 22, 20, 22));
        return p;
    }

    private JLabel sectionTitle(String text) {
        JLabel l = new JLabel(text);
        l.setFont(UIConstants.FONT_SUBHEADING);
        l.setForeground(UIConstants.PRIMARY);
        l.setAlignmentX(LEFT_ALIGNMENT);
        return l;
    }

    private JSeparator divider() {
        JSeparator s = new JSeparator();
        s.setForeground(UIConstants.BORDER);
        s.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        s.setAlignmentX(LEFT_ALIGNMENT);
        return s;
    }

    private JTextField inputField() {
        JTextField f = new JTextField();
        f.setFont(UIConstants.FONT_INPUT);
        f.setBorder(new CompoundBorder(
            new LineBorder(UIConstants.BORDER, 1, true),
            new EmptyBorder(7, 10, 7, 10)));
        f.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) {
                f.setBorder(new CompoundBorder(
                    new LineBorder(UIConstants.PRIMARY, 2, true),
                    new EmptyBorder(6, 9, 6, 9)));
            }
            @Override public void focusLost(FocusEvent e) {
                f.setBorder(new CompoundBorder(
                    new LineBorder(UIConstants.BORDER, 1, true),
                    new EmptyBorder(7, 10, 7, 10)));
            }
        });
        return f;
    }

    private void styleCombo(JComboBox<?> c) {
        c.setFont(UIConstants.FONT_INPUT);
        c.setBackground(Color.WHITE);
        c.setBorder(new LineBorder(UIConstants.BORDER, 1, true));
    }

    /** A label+component row aligned left. */
    private JPanel formRow(String label, JComponent field) {
        JPanel row = new JPanel(new BorderLayout(0, 4));
        row.setOpaque(false);
        row.setAlignmentX(LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 66));
        JLabel lbl = new JLabel(label);
        lbl.setFont(UIConstants.FONT_LABEL);
        lbl.setForeground(UIConstants.TEXT_PRIMARY);
        row.add(lbl,   BorderLayout.NORTH);
        row.add(field, BorderLayout.CENTER);
        return row;
    }

    private JButton accentButton(String text) {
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
                g2.drawString(t,(getWidth()-fm.stringWidth(t))/2,
                    (getHeight()+fm.getAscent()-fm.getDescent())/2);
                g2.dispose();
            }
        };
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setPreferredSize(new Dimension(200, 40));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private JButton ghostButton(String text) {
        JButton b = new JButton(text);
        b.setFont(UIConstants.FONT_BUTTON);
        b.setForeground(UIConstants.TEXT_SECONDARY);
        b.setBackground(Color.WHITE);
        b.setBorder(new CompoundBorder(
            new LineBorder(UIConstants.BORDER, 1, true),
            new EmptyBorder(8, 18, 8, 18)));
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(130, 40));
        return b;
    }
}