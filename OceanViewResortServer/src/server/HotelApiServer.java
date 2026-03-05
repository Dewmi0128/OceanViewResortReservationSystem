package server;

import com.sun.net.httpserver.HttpServer;
import server.util.DBInitializer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

public class HotelApiServer {

    public static void main(String[] args) throws IOException {

        // 1) Initialize DB (create tables if not exist)
        DBInitializer.initialize();

        // 2) Start HTTP server
        int port = 8080;
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);

        // 3) Health endpoint
        server.createContext("/api/health", exchange ->
        {
            String response = "{\"status\":\"OK\",\"message\":\"Ocean View Resort API running\"}";
            byte[] bytes = response.getBytes(StandardCharsets.UTF_8);

            exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
            exchange.sendResponseHeaders(200, bytes.length);

            try (OutputStream os = exchange.getResponseBody()) {
                os.write(bytes);
            }
        });

        server.createContext("/api/auth/login", new AuthHandler());
        server.createContext("/api/reservations", new ReservationHandler());
        server.createContext("/api/reservations/", new ReservationByIdHandler());
        server.createContext("/api/reservations/all", new GetAllReservationsHandler());
        server.createContext("/api/bills/", new BillHandler());

        server.setExecutor(null);
        server.start();

        System.out.println("✅ Ocean View Resort API Server started on http://localhost:" + port);
        System.out.println("Try: http://localhost:" + port + "/api/health");
    }
}