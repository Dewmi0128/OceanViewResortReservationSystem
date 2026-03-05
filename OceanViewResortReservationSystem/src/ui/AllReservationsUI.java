package ui;

import client.ApiClient;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class AllReservationsUI extends JFrame {

    private final ApiClient api = new ApiClient("http://localhost:8080");

    private final JTextField txtSearch = new JTextField(22);
    private final JButton btnRefresh = new JButton("Refresh");
    private final JButton btnClear = new JButton("Clear Search");
    private final JButton btnClose = new JButton("Close");

    private final DefaultTableModel tableModel;
    private final JTable table;
    private final TableRowSorter<DefaultTableModel> sorter;

    public AllReservationsUI() {
        setTitle("All Reservations");
        setSize(950, 520);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JLabel title = new JLabel("All Reservations", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 16));

        String[] cols = {
                "Reservation No", "Guest Name", "Contact No", "Room Type",
                "Check-in", "Check-out", "Address"
        };

        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        table.setRowHeight(22);
        table.getTableHeader().setReorderingAllowed(false);

        sorter = new TableRowSorter<>(tableModel);
        table.setRowSorter(sorter);

        JScrollPane scroll = new JScrollPane(table);

        JPanel searchPanel = new JPanel();
        searchPanel.add(new JLabel("Search:"));
        searchPanel.add(txtSearch);
        searchPanel.add(btnClear);
        searchPanel.add(btnRefresh);

        JPanel bottom = new JPanel();
        bottom.add(btnClose);

        add(title, BorderLayout.NORTH);

        JPanel centerWrap = new JPanel(new BorderLayout());
        centerWrap.add(searchPanel, BorderLayout.NORTH);
        centerWrap.add(scroll, BorderLayout.CENTER);
        add(centerWrap, BorderLayout.CENTER);

        add(bottom, BorderLayout.SOUTH);

        btnRefresh.addActionListener(e -> loadData());
        btnClear.addActionListener(e -> {
            txtSearch.setText("");
            applyFilter();
            txtSearch.requestFocus();
        });
        btnClose.addActionListener(e -> dispose());

        txtSearch.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { applyFilter(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { applyFilter(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { applyFilter(); }
        });

        loadData();
    }

    private void loadData() {
        tableModel.setRowCount(0);

        try {
            ApiClient.ApiResponse res = api.get("/api/reservations/all");

            if (!res.is2xx()) {
                JOptionPane.showMessageDialog(this,
                        "Failed to load reservations.\n" + res.body,
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Response is JSON array: [ { ... }, { ... } ]
            // We'll parse each object using a simple regex-based parser.
            String json = res.body;

            Pattern objectPattern = Pattern.compile("\\{(.*?)\\}", Pattern.DOTALL);
            Matcher m = objectPattern.matcher(json);

            while (m.find()) {
                String obj = "{" + m.group(1) + "}";

                String reservationNo = getString(obj, "reservationNo");
                String guestName = getString(obj, "guestName");
                String contactNo = getString(obj, "contactNo");
                String roomType = getString(obj, "roomType");
                String checkIn = getString(obj, "checkIn");
                String checkOut = getString(obj, "checkOut");
                String address = getString(obj, "address");

                tableModel.addRow(new Object[]{
                        safe(reservationNo),
                        safe(guestName),
                        safe(contactNo),
                        safe(roomType),
                        safe(checkIn),
                        safe(checkOut),
                        safe(address)
                });
            }

            applyFilter();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Cannot connect to API Server ❌\n\n"
                            + "Make sure server is running: server.HotelApiServer\n\n"
                            + "Error: " + ex.getMessage(),
                    "Connection Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void applyFilter() {
        String text = txtSearch.getText();
        if (text == null || text.trim().isEmpty()) {
            sorter.setRowFilter(null);
            return;
        }
        sorter.setRowFilter(RowFilter.regexFilter("(?i)" + Pattern.quote(text.trim())));
    }

    // Simple string field reader: "key":"value"
    private String getString(String json, String key) {
        Pattern p = Pattern.compile("\"" + Pattern.quote(key) + "\"\\s*:\\s*\"(.*?)\"");
        Matcher m = p.matcher(json);
        return m.find() ? m.group(1) : null;
    }

    private String safe(String s) {
        return (s == null || s.isBlank()) ? "-" : s;
    }
}