package dao;

import model.Reservation;
import util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ReservationDAO {

    // Check if reservation number already exists
    public boolean existsById(String reservationNo) {
        String sql = "SELECT 1 FROM reservations WHERE reservation_no = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, reservationNo);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }

        } catch (SQLException e) {
            System.out.println("Reservation exists check error: " + e.getMessage());
            return false;
        }
    }

    // Insert new reservation
    public boolean insert(Reservation r) {
        String sql = """
                INSERT INTO reservations
                (reservation_no, guest_name, address, contact_no, room_type, check_in, check_out)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, r.getReservationNo());
            ps.setString(2, r.getGuestName());
            ps.setString(3, r.getAddress());
            ps.setString(4, r.getContactNo());
            ps.setString(5, r.getRoomType());
            ps.setString(6, r.getCheckIn().toString());   // YYYY-MM-DD
            ps.setString(7, r.getCheckOut().toString());  // YYYY-MM-DD

            return ps.executeUpdate() == 1;

        } catch (SQLException e) {
            System.out.println("Reservation insert error: " + e.getMessage());
            return false;
        }
    }

    // Find reservation by ID
    public Reservation findById(String reservationNo) {
        String sql = """
                SELECT reservation_no, guest_name, address, contact_no, room_type, check_in, check_out
                FROM reservations
                WHERE reservation_no = ?
                """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, reservationNo);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Reservation r = new Reservation();
                    r.setReservationNo(rs.getString("reservation_no"));
                    r.setGuestName(rs.getString("guest_name"));
                    r.setAddress(rs.getString("address"));
                    r.setContactNo(rs.getString("contact_no"));
                    r.setRoomType(rs.getString("room_type"));
                    r.setCheckIn(java.time.LocalDate.parse(rs.getString("check_in")));
                    r.setCheckOut(java.time.LocalDate.parse(rs.getString("check_out")));
                    return r;
                }
            }

        } catch (SQLException e) {
            System.out.println("Reservation find error: " + e.getMessage());
        }

        return null;
    }

    // Update existing reservation
    public boolean updateReservation(Reservation r) {
        String sql = """
                UPDATE reservations
                SET guest_name = ?, address = ?, contact_no = ?, room_type = ?, check_in = ?, check_out = ?
                WHERE reservation_no = ?
                """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, r.getGuestName());
            ps.setString(2, r.getAddress());
            ps.setString(3, r.getContactNo());
            ps.setString(4, r.getRoomType());
            ps.setString(5, r.getCheckIn().toString());
            ps.setString(6, r.getCheckOut().toString());
            ps.setString(7, r.getReservationNo());

            return ps.executeUpdate() == 1;

        } catch (SQLException e) {
            System.out.println("Reservation update error: " + e.getMessage());
            return false;
        }
    }

    // Delete (Cancel) reservation by ID
    public boolean deleteById(String reservationNo) {
        String sql = "DELETE FROM reservations WHERE reservation_no = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, reservationNo);
            return ps.executeUpdate() == 1;

        } catch (SQLException e) {
            System.out.println("Reservation delete error: " + e.getMessage());
            return false;
        }
    }

    // ✅ Get all reservations (for JTable screen)
    public List<Reservation> getAll() {
        List<Reservation> list = new ArrayList<>();

        String sql = """
                SELECT reservation_no, guest_name, address, contact_no, room_type, check_in, check_out
                FROM reservations
                ORDER BY check_in DESC
                """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Reservation r = new Reservation();
                r.setReservationNo(rs.getString("reservation_no"));
                r.setGuestName(rs.getString("guest_name"));
                r.setAddress(rs.getString("address"));
                r.setContactNo(rs.getString("contact_no"));
                r.setRoomType(rs.getString("room_type"));
                r.setCheckIn(java.time.LocalDate.parse(rs.getString("check_in")));
                r.setCheckOut(java.time.LocalDate.parse(rs.getString("check_out")));
                list.add(r);
            }

        } catch (SQLException e) {
            System.out.println("Get all reservations error: " + e.getMessage());
        }

        return list;
    }
}