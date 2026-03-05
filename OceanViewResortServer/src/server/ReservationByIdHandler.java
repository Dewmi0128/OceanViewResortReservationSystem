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

public class ReservationByIdHandler implements HttpHandler {

    private final ReservationService reservationService = new ReservationService();

    @Override
    public void handle(HttpExchange exchange) throws IOException {

        String method = exchange.getRequestMethod().toUpperCase();

        // get ID from URL: /api/reservations/R001
        String path = exchange.getRequestURI().getPath();
        String prefix = "/api/reservations/";

        if (!path.startsWith(prefix) || path.length() <= prefix.length()) {
            sendJson(exchange, 400, "{\"success\":false,\"message\":\"Reservation ID missing\"}");
            return;
        }

        String id = path.substring(prefix.length()).trim();

        // ---------------- GET ----------------
        if ("GET".equals(method)) {
            // we can reuse your old handler idea by calling service.getById
            Reservation r = reservationService.getById(id);

            if (r == null) {
                sendJson(exchange, 404, "{\"success\":false,\"message\":\"Reservation not found\"}");
                return;
            }

            String json = """
                    {
                      "reservationNo":"%s",
                      "guestName":"%s",
                      "address":"%s",
                      "contactNo":"%s",
                      "roomType":"%s",
                      "checkIn":"%s",
                      "checkOut":"%s"
                    }
                    """.formatted(
                    JsonUtil.escape(r.getReservationNo()),
                    JsonUtil.escape(r.getGuestName()),
                    JsonUtil.escape(r.getAddress()),
                    JsonUtil.escape(r.getContactNo()),
                    JsonUtil.escape(r.getRoomType()),
                    r.getCheckIn(),
                    r.getCheckOut()
            );

            sendJson(exchange, 200, json);
            return;
        }

        // ---------------- PUT (UPDATE) ----------------
        if ("PUT".equals(method)) {
            String body = readBody(exchange.getRequestBody());

            String guestName = JsonUtil.getString(body, "guestName");
            String address = JsonUtil.getString(body, "address");
            String contactNo = JsonUtil.getString(body, "contactNo");
            String roomType = JsonUtil.getString(body, "roomType");
            String checkInStr = JsonUtil.getString(body, "checkIn");
            String checkOutStr = JsonUtil.getString(body, "checkOut");

            LocalDate checkIn = InputValidator.parseDate(checkInStr);
            LocalDate checkOut = InputValidator.parseDate(checkOutStr);

            Reservation updated = new Reservation();
            updated.setGuestName(guestName);
            updated.setAddress(address);
            updated.setContactNo(contactNo);
            updated.setRoomType(roomType);
            updated.setCheckIn(checkIn);
            updated.setCheckOut(checkOut);

            String err = reservationService.updateReservation(id, updated);

            if (err == null) {
                sendJson(exchange, 200, "{\"success\":true,\"message\":\"Reservation updated\"}");
            } else {
                sendJson(exchange, 400, "{\"success\":false,\"message\":\"" + JsonUtil.escape(err) + "\"}");
            }
            return;
        }

        // ---------------- DELETE (CANCEL) ----------------
        if ("DELETE".equals(method)) {
            String err = reservationService.deleteReservation(id);

            if (err == null) {
                sendJson(exchange, 200, "{\"success\":true,\"message\":\"Reservation cancelled\"}");
            } else {
                sendJson(exchange, 404, "{\"success\":false,\"message\":\"" + JsonUtil.escape(err) + "\"}");
            }
            return;
        }

        // Other methods not allowed
        sendJson(exchange, 405, "{\"success\":false,\"message\":\"Method Not Allowed\"}");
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