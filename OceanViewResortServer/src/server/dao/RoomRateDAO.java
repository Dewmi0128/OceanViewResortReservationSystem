package server.dao;

import server.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class RoomRateDAO {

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
            System.out.println("RoomRateDAO error: " + e.getMessage());
        }

        return null;
    }
}