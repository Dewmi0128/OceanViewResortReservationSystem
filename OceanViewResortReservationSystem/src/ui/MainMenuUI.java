package ui;

import javax.swing.*;
import java.awt.*;

public class MainMenuUI extends JFrame {

    private final String loggedUser;

    public MainMenuUI(String loggedUser) {
        this.loggedUser = loggedUser;

        setTitle("Ocean View Resort - Dashboard");
        setSize(520, 360);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JLabel title = new JLabel("Ocean View Resort Reservation System", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 16));

        JLabel userLabel = new JLabel("Logged in as: " + loggedUser, SwingConstants.CENTER);
        userLabel.setFont(new Font("Arial", Font.PLAIN, 12));

        JPanel topPanel = new JPanel(new GridLayout(2, 1));
        topPanel.add(title);
        topPanel.add(userLabel);

        JButton btnAdd = new JButton("Add New Reservation");
        JButton btnView = new JButton("Display Reservation Details");
        JButton btnAll = new JButton("All Reservations");
        JButton btnUpdate = new JButton("Update Reservation");
        JButton btnBill = new JButton("Calculate & Print Bill");
        JButton btnHelp = new JButton("Help");
        JButton btnLogout = new JButton("Logout");
        JButton btnCancel = new JButton("Cancel Reservation");
        JButton btnExit = new JButton("Exit");


        JPanel buttonPanel = new JPanel(new GridLayout(3, 2, 10, 10));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        buttonPanel.add(btnAdd);
        buttonPanel.add(btnView);
        buttonPanel.add(btnAll);
        buttonPanel.add(btnUpdate);
        buttonPanel.add(btnBill);
        buttonPanel.add(btnHelp);
        buttonPanel.add(btnLogout);
        buttonPanel.add(btnCancel);
        buttonPanel.add(btnExit);

        add(topPanel, BorderLayout.NORTH);
        add(buttonPanel, BorderLayout.CENTER);

        // Actions (next steps will open real screens)
        btnAdd.addActionListener(e -> SwingUtilities.invokeLater(() -> new AddReservationUI().setVisible(true)));
        btnView.addActionListener(e -> SwingUtilities.invokeLater(() -> new ViewReservationUI().setVisible(true)));
        btnUpdate.addActionListener(e ->
                SwingUtilities.invokeLater(() -> new UpdateReservationUI().setVisible(true)));
        btnAll.addActionListener(e -> SwingUtilities.invokeLater(() -> new AllReservationsUI().setVisible(true)));
        btnBill.addActionListener(e -> SwingUtilities.invokeLater(() -> new BillUI().setVisible(true)));
        btnHelp.addActionListener(e -> showHelp());
        btnLogout.addActionListener(e -> logout());
        btnCancel.addActionListener(e -> SwingUtilities.invokeLater(() -> new CancelReservationUI().setVisible(true)));
        btnExit.addActionListener(e -> exitApp());
    }

    private void showComingSoon(String feature) {
        JOptionPane.showMessageDialog(this,
                feature + " screen will be implemented next ✅",
                "Coming Next",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void showHelp() {
        String msg = """
                Ocean View Resort Reservation System - Help

                1) Login using your assigned username and password.
                2) Use 'Add New Reservation' to register guest details and booking dates.
                   - Enter dates in format: YYYY-MM-DD (example: 2026-03-05)
                   - Check-out must be after check-in.
                3) Use 'Display Reservation Details' to search by Reservation Number.
                4) Use 'Calculate & Print Bill' to compute total cost (nights × room rate).
                5) Logout to return to Login screen. Exit to close the application safely.
                """;

        JOptionPane.showMessageDialog(this, msg, "Help", JOptionPane.INFORMATION_MESSAGE);
    }

    private void logout() {
        int choice = JOptionPane.showConfirmDialog(this,
                "Do you want to logout?",
                "Logout",
                JOptionPane.YES_NO_OPTION);

        if (choice == JOptionPane.YES_OPTION) {
            dispose();
            SwingUtilities.invokeLater(() -> new LoginUI().setVisible(true));
        }
    }

    private void exitApp() {
        int choice = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to exit?",
                "Exit",
                JOptionPane.YES_NO_OPTION);

        if (choice == JOptionPane.YES_OPTION) {
            System.exit(0);
        }
    }
}