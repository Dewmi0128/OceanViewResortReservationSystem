package ui;

import util.DBInitializer;

import javax.swing.*;

public class AppLauncher {
    public static void main(String[] args) {
        // Ensure DB tables + default data exist
        DBInitializer.initialize();

        SwingUtilities.invokeLater(() -> {
            LoginUI loginUI = new LoginUI();
            loginUI.setVisible(true);
        });
    }
}