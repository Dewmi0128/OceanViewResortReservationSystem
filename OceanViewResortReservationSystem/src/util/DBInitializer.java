package util;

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
            System.out.println("✅ Database initialized successfully.");
        } catch (SQLException e) {
            System.out.println("❌ Database initialization failed: " + e.getMessage());
        }
    }

    private static void createTables(Connection conn) throws SQLException {
        String createUsers = """
                CREATE TABLE IF NOT EXISTS users (
                    username TEXT PRIMARY KEY,
                    password TEXT NOT NULL
                );
                """;

        String createRoomRates = """
                CREATE TABLE IF NOT EXISTS room_rates (
                    room_type TEXT PRIMARY KEY,
                    rate_per_night REAL NOT NULL CHECK(rate_per_night >= 0)
                );
                """;

        String createReservations = """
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
            st.execute(createUsers);
            st.execute(createRoomRates);
            st.execute(createReservations);
        }
    }

    private static void seedDefaultUsers(Connection conn) throws SQLException {
        // default user: admin / admin123
        String sql = "INSERT OR IGNORE INTO users(username, password) VALUES(?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "admin");
            ps.setString(2, "admin123");
            ps.executeUpdate();
        }
    }

    private static void seedRoomRates(Connection conn) throws SQLException {
        // You can adjust these rates later (LKR or USD — your choice)
        insertRate(conn, "STANDARD", 12000);
        insertRate(conn, "DELUXE", 18000);
        insertRate(conn, "FAMILY", 22000);
        insertRate(conn, "SUITE", 30000);
    }

    private static void insertRate(Connection conn, String roomType, double rate) throws SQLException {
        String sql = "INSERT OR IGNORE INTO room_rates(room_type, rate_per_night) VALUES(?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, roomType);
            ps.setDouble(2, rate);
            ps.executeUpdate();
        }
    }
}