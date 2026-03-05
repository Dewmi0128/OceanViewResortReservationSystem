package server;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import server.model.Reservation;
import server.service.ReservationService;
import server.util.JsonUtil;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class GetAllReservationsHandler implements HttpHandler {

    private final ReservationService reservationService = new ReservationService();

    @Override
    public void handle(HttpExchange exchange) throws IOException {

        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendJson(exchange, 405, "{\"success\":false,\"message\":\"Method Not Allowed\"}");
            return;
        }

        List<Reservation> list = reservationService.getAllReservations();

        StringBuilder json = new StringBuilder();
        json.append("[");

        for (int i = 0; i < list.size(); i++) {

            Reservation r = list.get(i);

            json.append("""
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
            ));

            if (i < list.size() - 1) {
                json.append(",");
            }
        }

        json.append("]");

        sendJson(exchange, 200, json.toString());
    }

    private void sendJson(HttpExchange exchange, int status, String json) throws IOException {

        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set("Content-Type", "application/json");

        exchange.sendResponseHeaders(status, bytes.length);

        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }
}