package com.appointmentbooking.ui.components;

import com.appointmentbooking.ui.UIConstants;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;
import java.util.function.Consumer;

/**
 * A lightweight Swing calendar widget.
 * – Navigate months with ◀ / ▶ buttons.
 * – Click a day to select it.
 * – Marked dates show a gold dot (used to highlight days with appointments).
 * – Today is always outlined in gold.
 * – Selected day is filled navy.
 */
public class CustomCalendar extends JPanel {

    private YearMonth   currentMonth;
    private LocalDate   selectedDate;
    private Set<LocalDate> markedDates = new HashSet<>();
    private Consumer<LocalDate> onDateSelected;

    private JLabel    monthYearLabel;
    private JPanel    daysPanel;

    // ── Construction ──────────────────────────────────────────────────────────
    public CustomCalendar() {
        currentMonth = YearMonth.now();
        selectedDate  = LocalDate.now();
        buildUI();
        refresh();
    }

    private void buildUI() {
        setLayout(new BorderLayout(0, 6));
        setBackground(UIConstants.CARD_BG);
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        // ── header row ───────────────────────────────────────────────────────
        JPanel header = new JPanel(new BorderLayout(4, 0));
        header.setBackground(UIConstants.CARD_BG);

        JButton prev = navBtn("◀");
        JButton next = navBtn("▶");
        prev.addActionListener(e -> { currentMonth = currentMonth.minusMonths(1); refresh(); });
        next.addActionListener(e -> { currentMonth = currentMonth.plusMonths(1);  refresh(); });

        monthYearLabel = new JLabel("", SwingConstants.CENTER);
        monthYearLabel.setFont(UIConstants.FONT_SUBHEADING);
        monthYearLabel.setForeground(UIConstants.PRIMARY);

        header.add(prev,            BorderLayout.WEST);
        header.add(monthYearLabel,  BorderLayout.CENTER);
        header.add(next,            BorderLayout.EAST);

        // ── day-of-week headers ───────────────────────────────────────────────
        JPanel dayHeaders = new JPanel(new GridLayout(1, 7, 2, 0));
        dayHeaders.setBackground(UIConstants.CARD_BG);
        for (String d : new String[]{"Su","Mo","Tu","We","Th","Fr","Sa"}) {
            JLabel l = new JLabel(d, SwingConstants.CENTER);
            l.setFont(new Font("Segoe UI", Font.BOLD, 11));
            l.setForeground(UIConstants.TEXT_SECONDARY);
            dayHeaders.add(l);
        }

        JPanel top = new JPanel(new BorderLayout(0, 4));
        top.setBackground(UIConstants.CARD_BG);
        top.add(header,     BorderLayout.NORTH);
        top.add(dayHeaders, BorderLayout.CENTER);

        daysPanel = new JPanel(new GridLayout(6, 7, 3, 3));
        daysPanel.setBackground(UIConstants.CARD_BG);

        add(top,       BorderLayout.NORTH);
        add(daysPanel, BorderLayout.CENTER);
    }

    // ── Refresh ───────────────────────────────────────────────────────────────
    private void refresh() {
        monthYearLabel.setText(
            currentMonth.format(DateTimeFormatter.ofPattern("MMMM yyyy")));
        daysPanel.removeAll();

        LocalDate first    = currentMonth.atDay(1);
        int       startDOW = first.getDayOfWeek().getValue() % 7; // Sun=0

        // empty leading cells
        for (int i = 0; i < startDOW; i++) daysPanel.add(emptyCell());

        // day buttons
        for (int d = 1; d <= currentMonth.lengthOfMonth(); d++) {
            LocalDate date = currentMonth.atDay(d);
            daysPanel.add(dayBtn(date));
        }

        // trailing empty cells to fill 42-cell grid
        int filled = startDOW + currentMonth.lengthOfMonth();
        for (int i = filled; i < 42; i++) daysPanel.add(emptyCell());

        daysPanel.revalidate();
        daysPanel.repaint();
    }

    private JLabel emptyCell() {
        JLabel l = new JLabel();
        l.setBackground(UIConstants.CARD_BG);
        l.setOpaque(true);
        return l;
    }

    private JButton dayBtn(LocalDate date) {
        boolean isSelected = date.equals(selectedDate);
        boolean isToday    = date.equals(LocalDate.now());
        boolean isMarked   = markedDates.contains(date);

        JButton btn = new JButton(String.valueOf(date.getDayOfMonth())) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                    RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth(), h = getHeight();
                int d = Math.min(w, h) - 4;
                int ox = (w - d) / 2, oy = (h - d) / 2;

                if (isSelected) {
                    g2.setColor(UIConstants.PRIMARY);
                    g2.fillOval(ox, oy, d, d);
                    g2.setColor(Color.WHITE);
                } else if (getModel().isRollover()) {
                    g2.setColor(new Color(13, 27, 62, 22));
                    g2.fillOval(ox, oy, d, d);
                    g2.setColor(UIConstants.PRIMARY);
                } else if (isToday) {
                    g2.setColor(UIConstants.ACCENT);
                    g2.setStroke(new BasicStroke(2));
                    g2.drawOval(ox, oy, d-1, d-1);
                    g2.setColor(UIConstants.PRIMARY);
                } else {
                    g2.setColor(UIConstants.TEXT_PRIMARY);
                }

                // text
                FontMetrics fm = g2.getFontMetrics(getFont());
                String txt = getText();
                int tx = (w - fm.stringWidth(txt)) / 2;
                int ty = (h + fm.getAscent() - fm.getDescent()) / 2;
                g2.setFont(isToday || isSelected ? getFont().deriveFont(Font.BOLD) : getFont());
                g2.drawString(txt, tx, ty);

                // appointment marker dot
                if (isMarked && !isSelected) {
                    g2.setColor(UIConstants.ACCENT);
                    int dotR = 4;
                    g2.fillOval(w/2 - dotR/2, h - dotR - 2, dotR, dotR);
                }
                g2.dispose();
            }
        };

        btn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(36, 36));
        btn.addActionListener(e -> {
            selectedDate = date;
            refresh();
            if (onDateSelected != null) onDateSelected.accept(date);
        });

        return btn;
    }

    private JButton navBtn(String text) {
        JButton b = new JButton(text);
        b.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        b.setForeground(UIConstants.PRIMARY);
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(28, 28));
        return b;
    }

    // ── Public API ────────────────────────────────────────────────────────────
    public LocalDate getSelectedDate()           { return selectedDate; }
    public void setSelectedDate(LocalDate date)  {
        selectedDate  = date;
        currentMonth  = YearMonth.from(date);
        refresh();
    }
    public void setMarkedDates(Collection<LocalDate> dates) {
        markedDates.clear();
        markedDates.addAll(dates);
        refresh();
    }
    public void setOnDateSelected(Consumer<LocalDate> cb) { onDateSelected = cb; }
}