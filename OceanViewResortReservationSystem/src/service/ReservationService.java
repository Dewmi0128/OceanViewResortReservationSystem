package service;

import dao.ReservationDAO;
import model.Reservation;
import util.InputValidator;

import java.time.LocalDate;
import java.util.List;

public class ReservationService {

    private final ReservationDAO reservationDAO = new ReservationDAO();

    // returns null if OK, otherwise returns an error message
    public String validateReservation(Reservation r) {
        if (r == null) return "Reservation cannot be null.";

        if (InputValidator.isBlank(r.getReservationNo()))
            return "Reservation Number is required.";

        if (InputValidator.isBlank(r.getGuestName()))
            return "Guest Name is required.";

        if (InputValidator.isBlank(r.getAddress()))
            return "Address is required.";

        if (!InputValidator.isValidContact(r.getContactNo()))
            return "Contact Number must be 9-10 digits (numbers only).";

        if (InputValidator.isBlank(r.getRoomType()))
            return "Room Type is required.";

        LocalDate in = r.getCheckIn();
        LocalDate out = r.getCheckOut();

        if (in == null)
            return "Check-in date is invalid. Use YYYY-MM-DD (e.g., 2026-03-05).";

        if (out == null)
            return "Check-out date is invalid. Use YYYY-MM-DD (e.g., 2026-03-06).";

        if (!out.isAfter(in))
            return "Check-out date must be AFTER check-in date.";

        return null; // OK
    }

    // Add reservation
    public boolean addReservation(Reservation r) {

        // validate input fields first
        String validationError = validateReservation(r);
        if (validationError != null) {
            return false;
        }

        // duplicate check only when adding
        if (reservationDAO.existsById(r.getReservationNo().trim())) {
            return false;
        }

        return reservationDAO.insert(r);
    }

    // retrieve reservation by reservation number
    public Reservation getReservationById(String reservationNo) {
        if (reservationNo == null || reservationNo.trim().isEmpty()) return null;
        return reservationDAO.findById(reservationNo.trim());
    }

    // ✅ NEW: retrieve ALL reservations
    public List<Reservation> getAllReservations() {
        return reservationDAO.getAll();
    }

    // Cancel reservation
    public String cancelReservation(String reservationNo) {

        if (reservationNo == null || reservationNo.trim().isEmpty()) {
            return "Please enter a Reservation Number.";
        }

        String id = reservationNo.trim();

        Reservation r = reservationDAO.findById(id);

        if (r == null) {
            return "No reservation found for: " + id;
        }

        boolean deleted = reservationDAO.deleteById(id);

        if (deleted) {
            return null;
        }

        return "Failed to cancel reservation. Please try again.";
    }

    // ✅ UPDATE RESERVATION
    public String updateReservation(Reservation r) {

        // validate input fields
        String validationError = validateReservation(r);
        if (validationError != null) {
            return validationError;
        }

        // check reservation exists
        Reservation existing = reservationDAO.findById(r.getReservationNo());

        if (existing == null) {
            return "Reservation not found.";
        }

        boolean updated = reservationDAO.updateReservation(r);

        if (updated) {
            return null; // success
        }

        return "Failed to update reservation.";
    }
}