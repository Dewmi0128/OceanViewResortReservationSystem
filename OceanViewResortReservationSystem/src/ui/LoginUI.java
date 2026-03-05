package ui;

import client.ApiClient;
import client.util.JsonMini;

import javax.swing.*;
import java.awt.*;

public class LoginUI extends JFrame {

    private final JTextField txtUsername = new JTextField(15);
    private final JPasswordField txtPassword = new JPasswordField(15);
    private final JButton btnLogin = new JButton("Login");
    private final JButton btnExit = new JButton("Exit");

    // ✅ API Client (Swing -> Web Service Server)
    private final ApiClient api = new ApiClient("http://localhost:8080");

    public LoginUI() {
        setTitle("Ocean View Resort - Login");
        setSize(420, 240);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JLabel title = new JLabel("Ocean View Resort Reservation System", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 15));

        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(new JLabel("Username:"), gbc);
        gbc.gridx = 1;
        formPanel.add(txtUsername, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        formPanel.add(new JLabel("Password:"), gbc);
        gbc.gridx = 1;
        formPanel.add(txtPassword, gbc);

        JPanel btnPanel = new JPanel();
        btnPanel.add(btnLogin);
        btnPanel.add(btnExit);

        add(title, BorderLayout.NORTH);
        add(formPanel, BorderLayout.CENTER);
        add(btnPanel, BorderLayout.SOUTH);

        // Actions
        btnLogin.addActionListener(e -> doLogin());
        btnExit.addActionListener(e -> exitApp());

        // Enter key triggers login
        getRootPane().setDefaultButton(btnLogin);
    }

    private void doLogin() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword()).trim();

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter username and password.",
                    "Missing Input",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        // ✅ Build JSON request body
        String json = "{"
                + "\"username\":\"" + JsonMini.esc(username) + "\","
                + "\"password\":\"" + JsonMini.esc(password) + "\""
                + "}";

        try {
            ApiClient.ApiResponse res = api.postJson("/api/auth/login", json);

            boolean success = JsonMini.getBoolean(res.body, "success");
            String message = JsonMini.getString(res.body, "message");
            if (message == null) message = res.is2xx() ? "Success" : "Failed";

            if (success && res.is2xx()) {
                JOptionPane.showMessageDialog(this,
                        message + " ✅\nWelcome, " + username + "!",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE);

                dispose();
                SwingUtilities.invokeLater(() -> new MainMenuUI(username).setVisible(true));

            } else {
                JOptionPane.showMessageDialog(this,
                        (message != null ? message : "Invalid username or password") + " ❌",
                        "Login Failed",
                        JOptionPane.ERROR_MESSAGE);
                txtPassword.setText("");
                txtPassword.requestFocus();
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Cannot connect to API Server ❌\n\n"
                            + "✅ Make sure your server is running:\n"
                            + "Run: server.HotelApiServer\n"
                            + "Then test: http://localhost:8080/api/health\n\n"
                            + "Error: " + ex.getMessage(),
                    "Connection Error",
                    JOptionPane.ERROR_MESSAGE);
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