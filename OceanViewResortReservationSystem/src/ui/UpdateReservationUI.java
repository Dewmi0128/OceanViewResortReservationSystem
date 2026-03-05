package ui;

import client.ApiClient;
import client.util.JsonMini;

import javax.swing.*;
import java.awt.*;

public class UpdateReservationUI extends JFrame {

    private final JTextField txtResNo = new JTextField(15);

    private final JTextField txtGuest = new JTextField(15);
    private final JTextArea txtAddress = new JTextArea(3, 15);
    private final JTextField txtContact = new JTextField(15);

    private final JComboBox<String> cmbRoomType = new JComboBox<>(new String[]{
            "STANDARD", "DELUXE", "FAMILY", "SUITE"
    });

    private final JTextField txtCheckIn = new JTextField(15);
    private final JTextField txtCheckOut = new JTextField(15);

    private final JButton btnLoad = new JButton("Load");
    private final JButton btnUpdate = new JButton("Update");
    private final JButton btnClear = new JButton("Clear");
    private final JButton btnClose = new JButton("Close");

    private final ApiClient api = new ApiClient("http://localhost:8080");

    private boolean loaded = false;

    public UpdateReservationUI() {
        setTitle("Update Reservation");
        setSize(580, 470);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JLabel title = new JLabel("Update Reservation", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 16));

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        int row = 0;

        // Reservation No + Load
        gbc.gridx = 0; gbc.gridy = row;
        form.add(new JLabel("Reservation No:"), gbc);
        gbc.gridx = 1;
        form.add(txtResNo, gbc);
        gbc.gridx = 2;
        form.add(btnLoad, gbc);

        // Guest Name
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        form.add(new JLabel("Guest Name:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 2;
        form.add(txtGuest, gbc);
        gbc.gridwidth = 1;

        // Address
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        form.add(new JLabel("Address:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 2;
        form.add(new JScrollPane(txtAddress), gbc);
        gbc.gridwidth = 1;

        // Contact No
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        form.add(new JLabel("Contact No:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 2;
        form.add(txtContact, gbc);
        gbc.gridwidth = 1;

        // Room Type
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        form.add(new JLabel("Room Type:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 2;
        form.add(cmbRoomType, gbc);
        gbc.gridwidth = 1;

        // Check-in
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        form.add(new JLabel("Check-in (YYYY-MM-DD):"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 2;
        form.add(txtCheckIn, gbc);
        gbc.gridwidth = 1;

        // Check-out
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        form.add(new JLabel("Check-out (YYYY-MM-DD):"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 2;
        form.add(txtCheckOut, gbc);
        gbc.gridwidth = 1;

        JPanel buttons = new JPanel();
        buttons.add(btnUpdate);
        buttons.add(btnClear);
        buttons.add(btnClose);

        add(title, BorderLayout.NORTH);
        add(form, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);

        btnUpdate.setEnabled(false);

        btnLoad.addActionListener(e -> loadReservation());
        btnUpdate.addActionListener(e -> updateReservation());
        btnClear.addActionListener(e -> clear());
        btnClose.addActionListener(e -> dispose());
    }

    private void loadReservation() {
        String id = txtResNo.getText().trim();

        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter a Reservation Number.",
                    "Missing Input",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            ApiClient.ApiResponse res = api.get("/api/reservations/" + id);

            if (!res.is2xx()) {
                String msg = JsonMini.getString(res.body, "message");
                if (msg == null) msg = "Reservation not found.";
                JOptionPane.showMessageDialog(this, msg, "Not Found", JOptionPane.INFORMATION_MESSAGE);

                btnUpdate.setEnabled(false);
                loaded = false;
                return;
            }

            // Fill fields
            txtGuest.setText(JsonMini.getString(res.body, "guestName"));
            txtAddress.setText(JsonMini.getString(res.body, "address"));
            txtContact.setText(JsonMini.getString(res.body, "contactNo"));
            cmbRoomType.setSelectedItem(JsonMini.getString(res.body, "roomType"));
            txtCheckIn.setText(JsonMini.getString(res.body, "checkIn"));
            txtCheckOut.setText(JsonMini.getString(res.body, "checkOut"));

            loaded = true;
            btnUpdate.setEnabled(true);

            JOptionPane.showMessageDialog(this,
                    "Reservation loaded ✅ Now edit and click Update.",
                    "Loaded",
                    JOptionPane.INFORMATION_MESSAGE);

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Cannot connect to API Server ❌\n\n"
                            + "Make sure server is running: server.HotelApiServer\n\n"
                            + "Error: " + ex.getMessage(),
                    "Connection Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateReservation() {
        if (!loaded) {
            JOptionPane.showMessageDialog(this,
                    "Please load a reservation first.",
                    "Not Loaded",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        String id = txtResNo.getText().trim();
        String guestName = txtGuest.getText().trim();
        String address = txtAddress.getText().trim();
        String contactNo = txtContact.getText().trim();
        String roomType = (String) cmbRoomType.getSelectedItem();
        String checkIn = txtCheckIn.getText().trim();
        String checkOut = txtCheckOut.getText().trim();

        if (id.isEmpty() || guestName.isEmpty() || address.isEmpty()
                || contactNo.isEmpty() || roomType == null
                || checkIn.isEmpty() || checkOut.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please fill all fields before updating.",
                    "Missing Input",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        // JSON for PUT (server takes ID from URL)
        String json = "{"
                + "\"guestName\":\"" + JsonMini.esc(guestName) + "\","
                + "\"address\":\"" + JsonMini.esc(address) + "\","
                + "\"contactNo\":\"" + JsonMini.esc(contactNo) + "\","
                + "\"roomType\":\"" + JsonMini.esc(roomType) + "\","
                + "\"checkIn\":\"" + JsonMini.esc(checkIn) + "\","
                + "\"checkOut\":\"" + JsonMini.esc(checkOut) + "\""
                + "}";

        try {
            ApiClient.ApiResponse res = api.putJson("/api/reservations/" + id, json);

            boolean success = JsonMini.getBoolean(res.body, "success");
            String message = JsonMini.getString(res.body, "message");
            if (message == null) message = res.is2xx() ? "Reservation updated" : "Failed to update";

            if (success && res.is2xx()) {
                JOptionPane.showMessageDialog(this,
                        message + " ✅",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this,
                        message + " ❌",
                        "Update Failed",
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

    private void clear() {
        txtResNo.setText("");
        txtGuest.setText("");
        txtAddress.setText("");
        txtContact.setText("");
        cmbRoomType.setSelectedIndex(0);
        txtCheckIn.setText("");
        txtCheckOut.setText("");

        loaded = false;
        btnUpdate.setEnabled(false);
        txtResNo.requestFocus();
    }
}