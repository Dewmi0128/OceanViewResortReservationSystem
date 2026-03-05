package server;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import server.model.Reservation;
import server.service.ReservationService;
import server.util.InputValidator;
import server.util.JsonUtil;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;

public class ReservationHandler implements HttpHandler {

    private final ReservationService reservationService = new ReservationService();

    @Override
    public void handle(HttpExchange exchange) throws IOException {

        // only allow POST
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendJson(exchange, 405, "{\"success\":false,\"message\":\"Method Not Allowed\"}");
            return;
        }

        String body = readBody(exchange.getRequestBody());

        // extract fields from JSON
        String reservationNo = JsonUtil.getString(body, "reservationNo");
        String guestName = JsonUtil.getString(body, "guestName");
        String address = JsonUtil.getString(body, "address");
        String contactNo = JsonUtil.getString(body, "contactNo");
        String roomType = JsonUtil.getString(body, "roomType");
        String checkInStr = JsonUtil.getString(body, "checkIn");
        String checkOutStr = JsonUtil.getString(body, "checkOut");

        LocalDate checkIn = InputValidator.parseDate(checkInStr);
        LocalDate checkOut = InputValidator.parseDate(checkOutStr);

        Reservation r = new Reservation();
        r.setReservationNo(reservationNo);
        r.setGuestName(guestName);
        r.setAddress(address);
        r.setContactNo(contactNo);
        r.setRoomType(roomType);
        r.setCheckIn(checkIn);
        r.setCheckOut(checkOut);

        String err = reservationService.addReservation(r);

        if (err == null) {
            sendJson(exchange, 201, "{\"success\":true,\"message\":\"Reservation saved\"}");
        } else {
            String safe = JsonUtil.escape(err);
            sendJson(exchange, 400, "{\"success\":false,\"message\":\"" + safe + "\"}");
        }
    }

    private String readBody(InputStream is) throws IOException {
        return new String(is.readAllBytes(), StandardCharsets.UTF_8);
    }

    private void sendJson(HttpExchange exchange, int status, String json) throws IOException {
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        exchange.sendResponseHeaders(status, bytes.length);

        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }
}