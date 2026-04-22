package com.appointmentbooking.ui.panels;

import com.appointmentbooking.model.Staff;
import com.appointmentbooking.service.FirebaseService;
import com.appointmentbooking.ui.MainFrame;
import com.appointmentbooking.ui.UIConstants;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class AdminPanel extends JPanel {

    private final MainFrame parent;
    private final List<Staff> staffRows = new ArrayList<>();

    private DefaultTableModel tableModel;
    private JTable table;
    private JLabel countLabel;

    public AdminPanel(MainFrame parent) {
        this.parent = parent;
        buildUI();
    }

    private void buildUI() {
        setLayout(new BorderLayout(0, 0));
        setBackground(UIConstants.BACKGROUND);

        add(buildHeader(), BorderLayout.NORTH);
        add(buildTableArea(), BorderLayout.CENTER);
        add(buildActions(), BorderLayout.SOUTH);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(24, 28, 14, 28));

        JLabel title = new JLabel("Staff & Admin");
        title.setFont(UIConstants.FONT_TITLE);
        title.setForeground(UIConstants.PRIMARY);

        JLabel subtitle = new JLabel("Create, enable, disable, and remove staff records.");
        subtitle.setFont(UIConstants.FONT_BODY);
        subtitle.setForeground(UIConstants.TEXT_SECONDARY);

        JPanel left = new JPanel(new BorderLayout(0, 4));
        left.setOpaque(false);
        left.add(title, BorderLayout.NORTH);
        left.add(subtitle, BorderLayout.CENTER);

        countLabel = new JLabel(" ");
        countLabel.setFont(UIConstants.FONT_SMALL);
        countLabel.setForeground(UIConstants.TEXT_SECONDARY);

        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.setFont(UIConstants.FONT_BUTTON);
        refreshBtn.setFocusPainted(false);
        refreshBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        refreshBtn.addActionListener(e -> refresh());

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false);
        right.add(countLabel);
        right.add(refreshBtn);

        header.add(left, BorderLayout.WEST);
        header.add(right, BorderLayout.EAST);
        return header;
    }

    private JPanel buildTableArea() {
        tableModel = new DefaultTableModel(new String[]{
            "#", "Name", "Role", "Username", "Email", "Phone", "Availability", "Status"
        }, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };

        table = new JTable(tableModel);
        table.setRowHeight(34);
        table.setFont(UIConstants.FONT_BODY);
        table.getTableHeader().setFont(UIConstants.FONT_LABEL);
        table.getTableHeader().setBackground(UIConstants.TABLE_HEADER);
        table.getTableHeader().setForeground(Color.WHITE);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setSelectionBackground(new Color(13, 27, 62, 22));
        table.setSelectionForeground(UIConstants.TEXT_PRIMARY);

        int[] widths = {36, 120, 100, 120, 150, 115, 280, 90};
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(new CompoundBorder(
            new LineBorder(UIConstants.BORDER, 1, true),
            new EmptyBorder(2, 2, 2, 2)));

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.setBorder(new EmptyBorder(0, 28, 0, 28));
        wrapper.add(scrollPane, BorderLayout.CENTER);
        return wrapper;
    }

    private JPanel buildActions() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        bar.setBackground(UIConstants.CARD_BG);
        bar.setBorder(new CompoundBorder(
            new LineBorder(UIConstants.BORDER, 1, true),
            new EmptyBorder(4, 22, 4, 22)));

        JButton addBtn = actionBtn("+ Add Staff", UIConstants.SUCCESS);
        JButton toggleBtn = actionBtn("Toggle Active", UIConstants.INFO);
        JButton delBtn = actionBtn("Delete", UIConstants.DANGER);

        addBtn.addActionListener(e -> addStaffDialog());
        toggleBtn.addActionListener(e -> toggleActive());
        delBtn.addActionListener(e -> deleteSelected());

        bar.add(addBtn);
        bar.add(toggleBtn);
        bar.add(delBtn);
        return bar;
    }

    public void refresh() {
        countLabel.setText("Loading...");
        new SwingWorker<List<Staff>, Void>() {
            @Override protected List<Staff> doInBackground() throws Exception {
                return FirebaseService.getInstance().getAllStaff();
            }

            @Override protected void done() {
                try {
                    List<Staff> staff = get();
                    staffRows.clear();
                    staffRows.addAll(staff);
                    tableModel.setRowCount(0);
                    for (int i = 0; i < staffRows.size(); i++) {
                        Staff s = staffRows.get(i);
                        tableModel.addRow(new Object[]{
                            i + 1,
                            s.getName(),
                            s.getRole(),
                            s.getUsername() != null ? s.getUsername() : "-",
                            s.getEmail(),
                            s.getPhone(),
                            summarizeAvailability(s),
                            s.isActive() ? "ACTIVE" : "INACTIVE"
                        });
                    }
                    countLabel.setText(staffRows.size() + " staff member(s)");
                } catch (Exception ex) {
                    countLabel.setText("Load failed");
                    JOptionPane.showMessageDialog(AdminPanel.this,
                        "Failed to load staff:\n" + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private void addStaffDialog() {
        JTextField nameField = new JTextField();
        JTextField roleField = new JTextField();
        JTextField usernameField = new JTextField();
        JPasswordField passwordField = new JPasswordField();
        JTextField emailField = new JTextField();
        JTextField phoneField = new JTextField();

        JPanel panel = new JPanel(new GridLayout(0, 1, 0, 6));
        panel.add(new JLabel("Name *"));
        panel.add(nameField);
        panel.add(new JLabel("Role *"));
        panel.add(roleField);
        panel.add(new JLabel("Username *"));
        panel.add(usernameField);
        panel.add(new JLabel("Password *"));
        panel.add(passwordField);
        panel.add(new JLabel("Email"));
        panel.add(emailField);
        panel.add(new JLabel("Phone"));
        panel.add(phoneField);

        int choice = JOptionPane.showConfirmDialog(
            this,
            panel,
            "Add Staff Member",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE);

        if (choice != JOptionPane.OK_OPTION) {
            return;
        }

        String name = nameField.getText().trim();
        String role = roleField.getText().trim();
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        String email = emailField.getText().trim();
        if (name.isEmpty() || role.isEmpty() || username.isEmpty() || password.isEmpty() || email.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Name, role, username, password, and email are required.",
                "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Staff s = new Staff(name, role, email, phoneField.getText().trim(), username, "");
        new SwingWorker<Void, Void>() {
            @Override protected Void doInBackground() throws Exception {
                FirebaseService.getInstance().saveStaffWithAuth(s, password);
                return null;
            }

            @Override protected void done() {
                try {
                    get();
                    refresh();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(AdminPanel.this,
                        "Failed to save staff:\n" + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private String summarizeAvailability(Staff staff) {
        if (staff.getAvailability() == null || staff.getAvailability().isEmpty()) {
            return "-";
        }
        List<String> dates = new ArrayList<>(staff.getAvailability().keySet());
        dates.sort(String::compareTo);

        StringBuilder out = new StringBuilder();
        for (String date : dates) {
            if (out.length() > 0) {
                out.append(" | ");
            }
            List<String> slots = new ArrayList<>(staff.getSlotsForDate(date));
            slots.sort(String::compareTo);
            out.append(date).append(": ");
            out.append(String.join(", ", slots));
        }
        return out.toString();
    }

    private void toggleActive() {
        Staff selected = selectedStaff();
        if (selected == null) {
            return;
        }

        selected.setActive(!selected.isActive());
        new SwingWorker<Void, Void>() {
            @Override protected Void doInBackground() throws Exception {
                FirebaseService.getInstance().updateStaff(selected);
                return null;
            }

            @Override protected void done() {
                try {
                    get();
                    refresh();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(AdminPanel.this,
                        "Failed to update staff:\n" + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private void deleteSelected() {
        Staff selected = selectedStaff();
        if (selected == null) {
            return;
        }

        int res = JOptionPane.showConfirmDialog(this,
            "Delete staff member '" + selected.getName() + "'?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);
        if (res != JOptionPane.YES_OPTION) {
            return;
        }

        new SwingWorker<Void, Void>() {
            @Override protected Void doInBackground() throws Exception {
                FirebaseService.getInstance().deleteStaff(selected.getId());
                return null;
            }

            @Override protected void done() {
                try {
                    get();
                    refresh();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(AdminPanel.this,
                        "Failed to delete staff:\n" + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private Staff selectedStaff() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= staffRows.size()) {
            JOptionPane.showMessageDialog(this,
                "Please select a staff record first.",
                "No Selection", JOptionPane.INFORMATION_MESSAGE);
            return null;
        }
        return staffRows.get(row);
    }

    private JButton actionBtn(String text, Color color) {
        JButton b = new JButton(text);
        b.setFont(UIConstants.FONT_SMALL);
        b.setForeground(color);
        b.setBackground(Color.WHITE);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(new CompoundBorder(
            new LineBorder(color, 1, true),
            new EmptyBorder(5, 12, 5, 12)));
        return b;
    }
}
