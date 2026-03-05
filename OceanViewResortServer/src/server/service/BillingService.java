package server.service;

import server.dao.RoomRateDAO;
import server.model.Reservation;

import java.time.temporal.ChronoUnit;

public class BillingService {

    private final RoomRateDAO roomRateDAO = new RoomRateDAO();

    public long calculateNights(Reservation r) {
        return ChronoUnit.DAYS.between(r.getCheckIn(), r.getCheckOut());
    }

    public Double getRatePerNight(String roomType) {
        return roomRateDAO.getRateByRoomType(roomType);
    }

    public double calculateTotal(long nights, double ratePerNight) {
        return nights * ratePerNight;
    }
}