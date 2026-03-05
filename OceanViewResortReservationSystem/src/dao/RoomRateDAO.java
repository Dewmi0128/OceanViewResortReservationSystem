package dao;

import util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class RoomRateDAO {

    // Get all available room types (used in Add Reservation dropdown)
    public List<String> getAllRoomTypes() {
        List<String> types = new ArrayList<>();
        String sql = "SELECT room_type FROM room_rates ORDER BY room_type";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                types.add(rs.getString("room_type"));
            }

        } catch (SQLException e) {
            System.out.println("Room types load error: " + e.getMessage());
        }

        return types;
    }

    // Get rate per night for a specific room type (used in billing)
    public Double getRateByRoomType(String roomType) {
        String sql = "SELECT rate_per_night FROM room_rates WHERE room_type = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, roomType);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("rate_per_night");
                }
            }

        } catch (SQLException e) {
            System.out.println("Room rate fetch error: " + e.getMessage());
        }

        return null;
    }
}