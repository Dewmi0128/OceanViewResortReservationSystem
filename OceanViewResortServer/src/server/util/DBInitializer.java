package server.util;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;

public class DBInitializer {

    public static void initialize() {
        try (Connection conn = DBConnection.getConnection()) {
            createTables(conn);
            seedDefaultUsers(conn);
            seedRoomRates(conn);
            System.out.println("✅ Server DB initialized successfully.");
        } catch (SQLException e) {
            System.out.println("❌ Server DB initialization failed: " + e.getMessage());
        }
    }

    private static void createTables(Connection conn) throws SQLException {
        String users = """
                CREATE TABLE IF NOT EXISTS users (
                    username TEXT PRIMARY KEY,
                    password TEXT NOT NULL
                );
                """;

        String roomRates = """
                CREATE TABLE IF NOT EXISTS room_rates (
                    room_type TEXT PRIMARY KEY,
                    rate_per_night REAL NOT NULL CHECK(rate_per_night >= 0)
                );
                """;

        String reservations = """
                CREATE TABLE IF NOT EXISTS reservations (
                    reservation_no TEXT PRIMARY KEY,
                    guest_name TEXT NOT NULL,
                    address TEXT NOT NULL,
                    contact_no TEXT NOT NULL,
                    room_type TEXT NOT NULL,
                    check_in TEXT NOT NULL,
                    check_out TEXT NOT NULL,
                    FOREIGN KEY (room_type) REFERENCES room_rates(room_type)
                );
                """;

        try (Statement st = conn.createStatement()) {
            st.execute(users);
            st.execute(roomRates);
            st.execute(reservations);
        }
    }

    private static void seedDefaultUsers(Connection conn) throws SQLException {
        String sql = "INSERT OR IGNORE INTO users(username, password) VALUES(?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "admin");
            ps.setString(2, "admin123");
            ps.executeUpdate();
        }
    }

    private static void seedRoomRates(Connection conn) throws SQLException {
        insertRate(conn, "STANDARD", 12000);
        insertRate(conn, "DELUXE", 18000);
        insertRate(conn, "FAMILY", 22000);
        insertRate(conn, "SUITE", 30000);
    }

    private static void insertRate(Connection conn, String type, double rate) throws SQLException {
        String sql = "INSERT OR IGNORE INTO room_rates(room_type, rate_per_night) VALUES(?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, type);
            ps.setDouble(2, rate);
            ps.executeUpdate();
        }
    }
}