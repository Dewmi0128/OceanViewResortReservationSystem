package server;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import server.model.Reservation;
import server.service.ReservationService;
import server.util.JsonUtil;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

public class GetReservationByIdHandler implements HttpHandler {

    private final ReservationService reservationService = new ReservationService();

    @Override
    public void handle(HttpExchange exchange) throws IOException {

        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendJson(exchange, 405, "{\"success\":false,\"message\":\"Method Not Allowed\"}");
            return;
        }

        // Example path: /api/reservations/R001
        String path = exchange.getRequestURI().getPath();
        String prefix = "/api/reservations/";

        if (!path.startsWith(prefix) || path.length() <= prefix.length()) {
            sendJson(exchange, 400, "{\"success\":false,\"message\":\"Reservation ID missing\"}");
            return;
        }

        String id = path.substring(prefix.length()).trim();

        Reservation r = reservationService.getById(id);

        if (r == null) {
            sendJson(exchange, 404, "{\"success\":false,\"message\":\"Reservation not found\"}");
            return;
        }

        // Return reservation JSON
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