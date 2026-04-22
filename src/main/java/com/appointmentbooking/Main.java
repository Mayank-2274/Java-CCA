package com.appointmentbooking;

import com.appointmentbooking.ui.LoginFrame;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // Keep default look and feel if system LAF is unavailable.
            }
            new LoginFrame().setVisible(true);
        });
    }
}
