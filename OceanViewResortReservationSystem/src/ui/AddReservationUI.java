package ui;

import client.ApiClient;
import client.util.JsonMini;

import javax.swing.*;
import java.awt.*;

public class AddReservationUI extends JFrame {

    private final JTextField txtResNo = new JTextField(15);
    private final JTextField txtGuest = new JTextField(15);
    private final JTextArea txtAddress = new JTextArea(3, 15);
    private final JTextField txtContact = new JTextField(15);

    private final JComboBox<String> cmbRoomType = new JComboBox<>(new String[]{
            "STANDARD", "DELUXE", "FAMILY", "SUITE"
    });

    private final JTextField txtCheckIn = new JTextField(15);
    private final JTextField txtCheckOut = new JTextField(15);

    private final JButton btnSave = new JButton("Save Reservation");
    private final JButton btnClear = new JButton("Clear");
    private final JButton btnClose = new JButton("Close");

    // ✅ API Client
    private final ApiClient api = new ApiClient("http://localhost:8080");

    public AddReservationUI() {
        setTitle("Add New Reservation");
        setSize(560, 460);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JLabel title = new JLabel("Add New Reservation", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 16));

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        int row = 0;

        // Reservation No
        gbc.gridx = 0; gbc.gridy = row;
        form.add(new JLabel("Reservation No:"), gbc);
        gbc.gridx = 1;
        form.add(txtResNo, gbc);

        // Guest Name
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        form.add(new JLabel("Guest Name:"), gbc);
        gbc.gridx = 1;
        form.add(txtGuest, gbc);

        // Address
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        form.add(new JLabel("Address:"), gbc);
        gbc.gridx = 1;
        JScrollPane addrScroll = new JScrollPane(txtAddress);
        form.add(addrScroll, gbc);

        // Contact
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        form.add(new JLabel("Contact No:"), gbc);
        gbc.gridx = 1;
        form.add(txtContact, gbc);

        // Room Type
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        form.add(new JLabel("Room Type:"), gbc);
        gbc.gridx = 1;
        form.add(cmbRoomType, gbc);

        // Check-in
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        form.add(new JLabel("Check-in (YYYY-MM-DD):"), gbc);
        gbc.gridx = 1;
        form.add(txtCheckIn, gbc);

        // Check-out
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        form.add(new JLabel("Check-out (YYYY-MM-DD):"), gbc);
        gbc.gridx = 1;
        form.add(txtCheckOut, gbc);

        JPanel buttons = new JPanel();
        buttons.add(btnSave);
        buttons.add(btnClear);
        buttons.add(btnClose);

        add(title, BorderLayout.NORTH);
        add(form, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);

        btnSave.addActionListener(e -> doSave());
        btnClear.addActionListener(e -> clear());
        btnClose.addActionListener(e -> dispose());

        getRootPane().setDefaultButton(btnSave);
    }

    private void doSave() {
        String reservationNo = txtResNo.getText().trim();
        String guestName = txtGuest.getText().trim();
        String address = txtAddress.getText().trim();
        String contactNo = txtContact.getText().trim();
        String roomType = (String) cmbRoomType.getSelectedItem();
        String checkIn = txtCheckIn.getText().trim();
        String checkOut = txtCheckOut.getText().trim();

        // Quick UI validation
        if (reservationNo.isEmpty() || guestName.isEmpty() || address.isEmpty()
                || contactNo.isEmpty() || roomType == null
                || checkIn.isEmpty() || checkOut.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please fill all fields.",
                    "Missing Input",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        // ✅ Build JSON for API
        String json = "{"
                + "\"reservationNo\":\"" + JsonMini.esc(reservationNo) + "\","
                + "\"guestName\":\"" + JsonMini.esc(guestName) + "\","
                + "\"address\":\"" + JsonMini.esc(address) + "\","
                + "\"contactNo\":\"" + JsonMini.esc(contactNo) + "\","
                + "\"roomType\":\"" + JsonMini.esc(roomType) + "\","
                + "\"checkIn\":\"" + JsonMini.esc(checkIn) + "\","
                + "\"checkOut\":\"" + JsonMini.esc(checkOut) + "\""
                + "}";

        try {
            ApiClient.ApiResponse res = api.postJson("/api/reservations", json);

            boolean success = JsonMini.getBoolean(res.body, "success");
            String message = JsonMini.getString(res.body, "message");
            if (message == null) message = res.is2xx() ? "Reservation saved" : "Failed";

            if (success && res.is2xx()) {
                JOptionPane.showMessageDialog(this,
                        message + " ✅",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE);
                clear();
            } else {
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

    private void clear() {
        txtResNo.setText("");
        txtGuest.setText("");
        txtAddress.setText("");
        txtContact.setText("");
        cmbRoomType.setSelectedIndex(0);
        txtCheckIn.setText("");
        txtCheckOut.setText("");
        txtResNo.requestFocus();
    }
}