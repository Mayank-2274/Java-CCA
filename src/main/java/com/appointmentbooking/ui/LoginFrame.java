package com.appointmentbooking.ui;

import com.appointmentbooking.model.Staff;
import com.appointmentbooking.service.FirebaseService;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;

public class LoginFrame extends JFrame {

    private JTextField    usernameField;
    private JPasswordField passwordField;
    private JButton       loginBtn;
    private JLabel        errorLabel;
    private JRadioButton  adminRadio, staffRadio;

    public LoginFrame() {
        setTitle("Apex Consult – Appointment Manager");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(900, 580);
        setMinimumSize(new Dimension(800, 520));
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout());
        root.add(buildBranding(), BorderLayout.WEST);
        root.add(buildLoginForm(), BorderLayout.CENTER);
        setContentPane(root);
    }

    // ── Left branding panel ───────────────────────────────────────────────────
    private JPanel buildBranding() {
        JPanel panel = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // gradient background
                g2.setPaint(new GradientPaint(0, 0, UIConstants.PRIMARY_DARK,
                                              0, getHeight(), UIConstants.PRIMARY_LIGHT));
                g2.fillRect(0, 0, getWidth(), getHeight());

                // subtle decorative circles
                g2.setColor(new Color(255, 255, 255, 14));
                g2.fillOval(-80, -80, 320, 320);
                g2.fillOval(getWidth() - 100, getHeight() - 200, 280, 280);

                // bottom gold accent line
                g2.setColor(UIConstants.ACCENT);
                g2.setStroke(new BasicStroke(3));
                g2.drawLine(40, getHeight() - 50, getWidth() - 40, getHeight() - 50);
            }
        };
        panel.setPreferredSize(new Dimension(360, 580));
        panel.setLayout(new GridBagLayout());

        JPanel inner = new JPanel();
        inner.setOpaque(false);
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));

        JLabel icon = new JLabel(UIConstants.iconInfo(Color.WHITE));
        icon.setAlignmentX(CENTER_ALIGNMENT);

        JLabel title = new JLabel("APEX CONSULT");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(Color.WHITE);
        title.setAlignmentX(CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("Appointment Management Suite");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitle.setForeground(new Color(180, 200, 240));
        subtitle.setAlignmentX(CENTER_ALIGNMENT);

        JSeparator sep = new JSeparator();
        sep.setMaximumSize(new Dimension(180, 1));
        sep.setForeground(new Color(201, 162, 39, 120));

        for (String line : new String[]{"Schedule Smarter.", "Serve Better.", "Stay Organised."}) {
            JLabel l = new JLabel(line);
            l.setFont(new Font("Segoe UI", Font.ITALIC, 13));
            l.setForeground(new Color(200, 218, 255));
            l.setAlignmentX(CENTER_ALIGNMENT);
            inner.add(l);
            inner.add(Box.createVerticalStrut(4));
        }

        inner.add(Box.createVerticalStrut(0));     // placeholder; we'll build list below
        inner.removeAll();
        inner.add(icon);
        inner.add(Box.createVerticalStrut(14));
        inner.add(title);
        inner.add(Box.createVerticalStrut(6));
        inner.add(subtitle);
        inner.add(Box.createVerticalStrut(28));
        inner.add(sep);
        inner.add(Box.createVerticalStrut(28));
        for (String line : new String[]{"Schedule Smarter.", "Serve Better.", "Stay Organised."}) {
            JLabel l = new JLabel(line);
            l.setFont(new Font("Segoe UI", Font.ITALIC, 14));
            l.setForeground(new Color(200, 218, 255));
            l.setAlignmentX(CENTER_ALIGNMENT);
            inner.add(l);
            inner.add(Box.createVerticalStrut(5));
        }

        panel.add(inner);
        return panel;
    }

    // ── Right login-form panel ────────────────────────────────────────────────
    private JPanel buildLoginForm() {
        JPanel outer = new JPanel(new GridBagLayout());
        outer.setBackground(UIConstants.BACKGROUND);

        JPanel card = new JPanel();
        card.setBackground(UIConstants.CARD_BG);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new CompoundBorder(
            new UIConstants.RoundedBorder(14, UIConstants.BORDER),
            new EmptyBorder(38, 42, 38, 42)));
        card.setMaximumSize(new Dimension(360, 600));
        card.setPreferredSize(new Dimension(340, 480));

        JLabel heading = new JLabel("Welcome Back");
        heading.setFont(UIConstants.FONT_HEADING);
        heading.setForeground(UIConstants.PRIMARY);
        heading.setAlignmentX(LEFT_ALIGNMENT);

        JLabel sub = new JLabel("Sign in to your account");
        sub.setFont(UIConstants.FONT_BODY);
        sub.setForeground(UIConstants.TEXT_SECONDARY);
        sub.setAlignmentX(LEFT_ALIGNMENT);

        // Role toggle
        JPanel roleRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        roleRow.setOpaque(false);
        roleRow.setAlignmentX(LEFT_ALIGNMENT);
        adminRadio = new JRadioButton("Admin");
        staffRadio = new JRadioButton("Staff");
        adminRadio.setSelected(true);
        for (JRadioButton r : new JRadioButton[]{adminRadio, staffRadio}) {
            r.setFont(UIConstants.FONT_BODY);
            r.setOpaque(false);
            r.setForeground(UIConstants.TEXT_PRIMARY);
        }
        ButtonGroup bg = new ButtonGroup();
        bg.add(adminRadio); bg.add(staffRadio);
        roleRow.add(adminRadio);
        roleRow.add(Box.createHorizontalStrut(20));
        roleRow.add(staffRadio);

        // Username
        JLabel uLabel = fieldLabel("Username");
        usernameField = styledField();
        usernameField.setAlignmentX(LEFT_ALIGNMENT);
        usernameField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));

        // Password
        JLabel pLabel = fieldLabel("Password");
        passwordField = new JPasswordField();
        applyFieldStyle(passwordField);
        passwordField.setAlignmentX(LEFT_ALIGNMENT);
        passwordField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));

        errorLabel = new JLabel(" ");
        errorLabel.setFont(UIConstants.FONT_SMALL);
        errorLabel.setForeground(UIConstants.DANGER);
        errorLabel.setAlignmentX(LEFT_ALIGNMENT);

        loginBtn = buildLoginButton();
        loginBtn.setAlignmentX(LEFT_ALIGNMENT);
        loginBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));

        JLabel version = new JLabel("v1.0  •  Apex Consult Suite  •  java-cca");
        version.setFont(UIConstants.FONT_SMALL);
        version.setForeground(UIConstants.TEXT_SECONDARY);
        version.setAlignmentX(LEFT_ALIGNMENT);

        // Assemble
        card.add(heading);
        card.add(Box.createVerticalStrut(4));
        card.add(sub);
        card.add(Box.createVerticalStrut(22));
        card.add(roleRow);
        card.add(Box.createVerticalStrut(18));
        card.add(uLabel);
        card.add(Box.createVerticalStrut(5));
        card.add(usernameField);
        card.add(Box.createVerticalStrut(14));
        card.add(pLabel);
        card.add(Box.createVerticalStrut(5));
        card.add(passwordField);
        card.add(Box.createVerticalStrut(6));
        card.add(errorLabel);
        card.add(Box.createVerticalStrut(18));
        card.add(loginBtn);
        card.add(Box.createVerticalStrut(22));
        card.add(version);

        // Enter key
        KeyAdapter enter = new KeyAdapter() {
            @Override public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) doLogin();
            }
        };
        usernameField.addKeyListener(enter);
        passwordField.addKeyListener(enter);
        loginBtn.addActionListener(e -> doLogin());

        outer.add(card);
        return outer;
    }

    // ── Helpers ───────────────────────────────────────────────────────────────
    private JLabel fieldLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(UIConstants.FONT_LABEL);
        l.setForeground(UIConstants.TEXT_PRIMARY);
        l.setAlignmentX(LEFT_ALIGNMENT);
        return l;
    }

    private JTextField styledField() {
        JTextField f = new JTextField();
        applyFieldStyle(f);
        return f;
    }

    private void applyFieldStyle(JTextField f) {
        f.setFont(UIConstants.FONT_INPUT);
        f.setBorder(new CompoundBorder(
            new LineBorder(UIConstants.BORDER, 1, true),
            new EmptyBorder(8, 12, 8, 12)));
        f.setBackground(UIConstants.CARD_BG);
        f.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) {
                f.setBorder(new CompoundBorder(
                    new LineBorder(UIConstants.PRIMARY, 2, true),
                    new EmptyBorder(7, 11, 7, 11)));
            }
            @Override public void focusLost(FocusEvent e) {
                f.setBorder(new CompoundBorder(
                    new LineBorder(UIConstants.BORDER, 1, true),
                    new EmptyBorder(8, 12, 8, 12)));
            }
        });
    }

    private JButton buildLoginButton() {
        JButton b = new JButton("Sign In") {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isPressed() ? UIConstants.PRIMARY_DARK
                            : getModel().isRollover() ? UIConstants.PRIMARY_LIGHT
                            : UIConstants.PRIMARY);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 9, 9);
                g2.setColor(Color.WHITE);
                g2.setFont(UIConstants.FONT_BUTTON);
                FontMetrics fm = g2.getFontMetrics();
                String t = getText();
                g2.drawString(t,
                    (getWidth()  - fm.stringWidth(t)) / 2,
                    (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
                g2.dispose();
            }
        };
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    // ── Login logic ───────────────────────────────────────────────────────────
    private void doLogin() {
        String user = usernameField.getText().trim();
        String pass = new String(passwordField.getPassword());

        if (user.isEmpty() || pass.isEmpty()) {
            errorLabel.setText("Please enter username and password.");
            return;
        }

        if (adminRadio.isSelected()) {
            if (user.equals(com.appointmentbooking.config.FirebaseConfig.ADMIN_USERNAME)
                    && pass.equals(com.appointmentbooking.config.FirebaseConfig.ADMIN_PASSWORD)) {
                launch(true, user, null);
            } else {
                errorLabel.setText("Invalid admin credentials. Try admin / admin123.");
                passwordField.setText("");
            }
        } else {
            // Staff login: resolve username from staff DB and verify via Firebase Auth.
            errorLabel.setText("Verifying…");
            loginBtn.setEnabled(false);
            String finalUser = user;
            String finalPass = pass;
            new SwingWorker<Staff, Void>() {
                @Override protected Staff doInBackground() throws Exception {
                    return FirebaseService.getInstance().authenticateStaff(finalUser, finalPass);
                }
                @Override protected void done() {
                    loginBtn.setEnabled(true);
                    try {
                        Staff staff = get();
                        if (staff != null) {
                            launch(false, staff.getUsername(), staff.getId());
                        } else {
                            errorLabel.setText("Invalid username or password.");
                        }
                    } catch (Exception ex) {
                        Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                        errorLabel.setText(cause.getMessage());
                    }
                }
            }.execute();
        }
    }

    private void launch(boolean admin, String user, String staffId) {
        new MainFrame(admin, user, staffId).setVisible(true);
        dispose();
    }
}