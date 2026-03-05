package server.service;

import server.dao.ReservationDAO;
import server.model.Reservation;
import server.util.InputValidator;

import java.time.LocalDate;

public class ReservationService {

    private final ReservationDAO reservationDAO = new ReservationDAO();

    // returns null if OK, else returns error message
    public String validateReservation(Reservation r) {
        if (r == null) return "Reservation cannot be null.";

        if (InputValidator.isBlank(r.getReservationNo())) return "Reservation Number is required.";
        if (InputValidator.isBlank(r.getGuestName())) return "Guest Name is required.";
        if (InputValidator.isBlank(r.getAddress())) return "Address is required.";

        if (!InputValidator.isValidContact(r.getContactNo()))
            return "Contact Number must be 9-10 digits (numbers only).";

        if (InputValidator.isBlank(r.getRoomType())) return "Room Type is required.";

        LocalDate in = r.getCheckIn();
        LocalDate out = r.getCheckOut();

        if (in == null) return "Check-in date is invalid. Use YYYY-MM-DD.";
        if (out == null) return "Check-out date is invalid. Use YYYY-MM-DD.";
        if (!out.isAfter(in)) return "Check-out date must be AFTER check-in date.";

        // duplicate reservation number check (for ADD)
        if (reservationDAO.existsById(r.getReservationNo().trim()))
            return "Reservation number already exists.";

        return null;
    }

    // ADD reservation
    public String addReservation(Reservation r) {
        String err = validateReservation(r);
        if (err != null) return err;

        boolean ok = reservationDAO.insert(r);
        if (ok) return null;

        return "Failed to save reservation.";
    }

    // ✅ NEW: GET reservation by ID
    public Reservation getById(String reservationNo) {
        if (reservationNo == null || reservationNo.trim().isEmpty()) return null;
        return reservationDAO.findById(reservationNo.trim());
    }

    public java.util.List<Reservation> getAllReservations() {
        return reservationDAO.getAll();
    }

    public String updateReservation(String idFromPath, Reservation updated) {

        if (idFromPath == null || idFromPath.trim().isEmpty()) {
            return "Reservation ID missing in URL.";
        }

        // force id from URL
        updated.setReservationNo(idFromPath.trim());

        // must exist
        Reservation existing = reservationDAO.findById(updated.getReservationNo());
        if (existing == null) return "Reservation not found.";

        // validate (but don't check duplicate here)
        String err = validateReservationForUpdate(updated);
        if (err != null) return err;

        boolean ok = reservationDAO.update(updated);
        return ok ? null : "Failed to update reservation.";
    }

    private String validateReservationForUpdate(Reservation r) {
        if (r == null) return "Reservation cannot be null.";
        if (InputValidator.isBlank(r.getReservationNo())) return "Reservation Number is required.";
        if (InputValidator.isBlank(r.getGuestName())) return "Guest Name is required.";
        if (InputValidator.isBlank(r.getAddress())) return "Address is required.";
        if (!InputValidator.isValidContact(r.getContactNo()))
            return "Contact Number must be 9-10 digits (numbers only).";
        if (InputValidator.isBlank(r.getRoomType())) return "Room Type is required.";

        LocalDate in = r.getCheckIn();
        LocalDate out = r.getCheckOut();
        if (in == null) return "Check-in date is invalid. Use YYYY-MM-DD.";
        if (out == null) return "Check-out date is invalid. Use YYYY-MM-DD.";
        if (!out.isAfter(in)) return "Check-out date must be AFTER check-in date.";

        return null;
    }

    public String deleteReservation(String id) {
        if (id == null || id.trim().isEmpty()) return "Reservation ID missing.";

        Reservation existing = reservationDAO.findById(id.trim());
        if (existing == null) return "Reservation not found.";

        boolean ok = reservationDAO.deleteById(id.trim());
        return ok ? null : "Failed to cancel reservation.";
    }
}