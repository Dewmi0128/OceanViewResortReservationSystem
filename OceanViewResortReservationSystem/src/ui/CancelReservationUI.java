package ui;

import client.ApiClient;
import client.util.JsonMini;

import javax.swing.*;
import java.awt.*;

public class CancelReservationUI extends JFrame {

    private final JTextField txtResNo = new JTextField(18);
    private final JButton btnCancel = new JButton("Cancel Reservation");
    private final JButton btnClear = new JButton("Clear");
    private final JButton btnClose = new JButton("Close");

    private final ApiClient api = new ApiClient("http://localhost:8080");

    public CancelReservationUI() {

        setTitle("Cancel Reservation");
        setSize(480, 220);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JLabel title = new JLabel("Cancel Reservation", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 16));

        JPanel center = new JPanel();
        center.add(new JLabel("Reservation No:"));
        center.add(txtResNo);
        center.add(btnCancel);

        JPanel bottom = new JPanel();
        bottom.add(btnClear);
        bottom.add(btnClose);

        add(title, BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        btnCancel.addActionListener(e -> cancelReservation());
        btnClear.addActionListener(e -> txtResNo.setText(""));
        btnClose.addActionListener(e -> dispose());

        getRootPane().setDefaultButton(btnCancel);
    }

    private void cancelReservation() {

        String id = txtResNo.getText().trim();

        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter a Reservation Number.",
                    "Missing Input",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to cancel reservation " + id + " ?",
                "Confirm Cancel",
                JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION) return;

        try {

            ApiClient.ApiResponse res = api.delete("/api/reservations/" + id);

            boolean success = JsonMini.getBoolean(res.body, "success");
            String message = JsonMini.getString(res.body, "message");

            if (success && res.is2xx()) {

                JOptionPane.showMessageDialog(this,
                        message + " ✅",
                        "Reservation Cancelled",
                        JOptionPane.INFORMATION_MESSAGE);

                txtResNo.setText("");

            } else {

                if (message == null) message = "Reservation not found.";

                JOptionPane.showMessageDialog(this,
                        message + " ❌",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
            }

        } catch (Exception ex) {

            JOptionPane.showMessageDialog(this,
                    "Cannot connect to API Server ❌\n\n"
                            + "Make sure server is running: server.HotelApiServer\n\n"
                            + "Error: " + ex.getMessage(),
                    "Connection Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}