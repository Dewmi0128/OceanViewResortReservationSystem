package ui;

import client.ApiClient;
import client.util.JsonMini;

import javax.swing.*;
import java.awt.*;

public class ViewReservationUI extends JFrame {

    private final JTextField txtResNo = new JTextField(18);
    private final JButton btnSearch = new JButton("Search");
    private final JButton btnClear = new JButton("Clear");
    private final JButton btnClose = new JButton("Close");

    private final JTextArea txtOutput = new JTextArea(14, 45);

    // ✅ API client
    private final ApiClient api = new ApiClient("http://localhost:8080");

    public ViewReservationUI() {
        setTitle("Display Reservation Details");
        setSize(720, 480);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JLabel title = new JLabel("Display Reservation Details", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 16));

        JPanel searchPanel = new JPanel();
        searchPanel.add(new JLabel("Reservation No:"));
        searchPanel.add(txtResNo);
        searchPanel.add(btnSearch);
        searchPanel.add(btnClear);

        txtOutput.setEditable(false);
        txtOutput.setFont(new Font("Consolas", Font.PLAIN, 13));
        JScrollPane scroll = new JScrollPane(txtOutput);

        JPanel bottom = new JPanel();
        bottom.add(btnClose);

        add(title, BorderLayout.NORTH);

        JPanel centerWrap = new JPanel(new BorderLayout());
        centerWrap.add(searchPanel, BorderLayout.NORTH);
        centerWrap.add(scroll, BorderLayout.CENTER);
        add(centerWrap, BorderLayout.CENTER);

        add(bottom, BorderLayout.SOUTH);

        btnSearch.addActionListener(e -> doSearch());
        btnClear.addActionListener(e -> clear());
        btnClose.addActionListener(e -> dispose());

        getRootPane().setDefaultButton(btnSearch);
    }

    private void doSearch() {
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

            // If not found, API returns error JSON
            boolean success = JsonMini.getBoolean(res.body, "success");
            String message = JsonMini.getString(res.body, "message");

            if (!res.is2xx()) {
                txtOutput.setText("");
                JOptionPane.showMessageDialog(this,
                        (message != null ? message : "Reservation not found"),
                        "Not Found",
                        JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            // For success, API returns reservation fields
            String reservationNo = JsonMini.getString(res.body, "reservationNo");
            String guestName = JsonMini.getString(res.body, "guestName");
            String address = JsonMini.getString(res.body, "address");
            String contactNo = JsonMini.getString(res.body, "contactNo");
            String roomType = JsonMini.getString(res.body, "roomType");
            String checkIn = JsonMini.getString(res.body, "checkIn");
            String checkOut = JsonMini.getString(res.body, "checkOut");

            String card = """
                    ================== RESERVATION DETAILS ==================

                    Reservation No : %s
                    Guest Name     : %s
                    Address        : %s
                    Contact No     : %s
                    Room Type      : %s
                    Check-in Date  : %s
                    Check-out Date : %s

                    =========================================================
                    """.formatted(
                    safe(reservationNo),
                    safe(guestName),
                    safe(address),
                    safe(contactNo),
                    safe(roomType),
                    safe(checkIn),
                    safe(checkOut)
            );

            txtOutput.setText(card);
            txtOutput.setCaretPosition(0);

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Cannot connect to API Server ❌\n\n"
                            + "Make sure server is running: server.HotelApiServer\n\n"
                            + "Error: " + ex.getMessage(),
                    "Connection Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private String safe(String s) {
        return (s == null || s.isBlank()) ? "-" : s;
    }

    private void clear() {
        txtResNo.setText("");
        txtOutput.setText("");
        txtResNo.requestFocus();
    }
}