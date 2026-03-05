package ui;

import client.ApiClient;
import client.util.JsonMini;

import javax.swing.*;
import java.awt.*;

public class BillUI extends JFrame {

    private final JTextField txtResNo = new JTextField(18);
    private final JButton btnGenerate = new JButton("Generate Bill");
    private final JButton btnClear = new JButton("Clear");
    private final JButton btnClose = new JButton("Close");

    private final JTextArea txtOutput = new JTextArea(16, 50);

    private final ApiClient api = new ApiClient("http://localhost:8080");

    public BillUI() {
        setTitle("Calculate & Print Bill");
        setSize(760, 520);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JLabel title = new JLabel("Calculate & Print Bill", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 16));

        JPanel top = new JPanel();
        top.add(new JLabel("Reservation No:"));
        top.add(txtResNo);
        top.add(btnGenerate);
        top.add(btnClear);

        txtOutput.setEditable(false);
        txtOutput.setFont(new Font("Consolas", Font.PLAIN, 13));
        JScrollPane scroll = new JScrollPane(txtOutput);

        JPanel bottom = new JPanel();
        bottom.add(btnClose);

        add(title, BorderLayout.NORTH);

        JPanel centerWrap = new JPanel(new BorderLayout());
        centerWrap.add(top, BorderLayout.NORTH);
        centerWrap.add(scroll, BorderLayout.CENTER);
        add(centerWrap, BorderLayout.CENTER);

        add(bottom, BorderLayout.SOUTH);

        btnGenerate.addActionListener(e -> generateBill());
        btnClear.addActionListener(e -> clear());
        btnClose.addActionListener(e -> dispose());

        getRootPane().setDefaultButton(btnGenerate);
    }

    private void generateBill() {
        String id = txtResNo.getText().trim();

        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter a Reservation Number.",
                    "Missing Input",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            ApiClient.ApiResponse res = api.get("/api/bills/" + id);

            if (!res.is2xx()) {
                String msg = JsonMini.getString(res.body, "message");
                if (msg == null) msg = "Bill cannot be generated (Reservation not found / invalid).";
                JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
                txtOutput.setText("");
                return;
            }

            // Extract bill fields from JSON
            String reservationNo = JsonMini.getString(res.body, "reservationNo");
            String guestName = JsonMini.getString(res.body, "guestName");
            String contactNo = JsonMini.getString(res.body, "contactNo");
            String roomType = JsonMini.getString(res.body, "roomType");
            String checkIn = JsonMini.getString(res.body, "checkIn");
            String checkOut = JsonMini.getString(res.body, "checkOut");

            String rateStr = getNumberAsString(res.body, "ratePerNight");
            String nightsStr = getIntAsString(res.body, "nights");
            String totalStr = getNumberAsString(res.body, "totalAmount");

            String bill = """
                    =================== OCEAN VIEW RESORT ===================
                                 OFFICIAL BILL / RECEIPT
                    =========================================================

                    Reservation No : %s
                    Guest Name     : %s
                    Contact No     : %s
                    Room Type      : %s
                    Check-in       : %s
                    Check-out      : %s

                    ---------------------------------------------------------
                    Rate per Night : %s
                    No. of Nights  : %s
                    TOTAL AMOUNT   : %s
                    ---------------------------------------------------------

                    Thank you for choosing Ocean View Resort!
                    =========================================================
                    """.formatted(
                    safe(reservationNo),
                    safe(guestName),
                    safe(contactNo),
                    safe(roomType),
                    safe(checkIn),
                    safe(checkOut),
                    safe(rateStr),
                    safe(nightsStr),
                    safe(totalStr)
            );

            txtOutput.setText(bill);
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

    // For double fields like 18000.00
    private String getNumberAsString(String json, String key) {
        java.util.regex.Pattern p = java.util.regex.Pattern.compile("\"" + java.util.regex.Pattern.quote(key) + "\"\\s*:\\s*([0-9]+(\\.[0-9]+)?)");
        java.util.regex.Matcher m = p.matcher(json);
        return m.find() ? m.group(1) : null;
    }

    // For int fields like nights: 2
    private String getIntAsString(String json, String key) {
        java.util.regex.Pattern p = java.util.regex.Pattern.compile("\"" + java.util.regex.Pattern.quote(key) + "\"\\s*:\\s*(\\d+)");
        java.util.regex.Matcher m = p.matcher(json);
        return m.find() ? m.group(1) : null;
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