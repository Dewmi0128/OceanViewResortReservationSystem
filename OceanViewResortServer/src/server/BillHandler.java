package server;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import server.model.Reservation;
import server.service.BillingService;
import server.service.ReservationService;
import server.util.JsonUtil;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

public class BillHandler implements HttpHandler {

    private final ReservationService reservationService = new ReservationService();
    private final BillingService billingService = new BillingService();

    @Override
    public void handle(HttpExchange exchange) throws IOException {

        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendJson(exchange, 405, "{\"success\":false,\"message\":\"Method Not Allowed\"}");
            return;
        }

        // /api/bills/R001
        String path = exchange.getRequestURI().getPath();
        String prefix = "/api/bills/";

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

        Double rate = billingService.getRatePerNight(r.getRoomType());
        if (rate == null) {
            sendJson(exchange, 500, "{\"success\":false,\"message\":\"Room rate not found\"}");
            return;
        }

        long nights = billingService.calculateNights(r);
        if (nights <= 0) {
            sendJson(exchange, 400, "{\"success\":false,\"message\":\"Invalid date range\"}");
            return;
        }

        double total = billingService.calculateTotal(nights, rate);

        String json = """
                {
                  "success": true,
                  "reservationNo": "%s",
                  "guestName": "%s",
                  "contactNo": "%s",
                  "roomType": "%s",
                  "checkIn": "%s",
                  "checkOut": "%s",
                  "ratePerNight": %.2f,
                  "nights": %d,
                  "totalAmount": %.2f,
                  "message": "Bill generated"
                }
                """.formatted(
                JsonUtil.escape(r.getReservationNo()),
                JsonUtil.escape(r.getGuestName()),
                JsonUtil.escape(r.getContactNo()),
                JsonUtil.escape(r.getRoomType()),
                r.getCheckIn(),
                r.getCheckOut(),
                rate,
                nights,
                total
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