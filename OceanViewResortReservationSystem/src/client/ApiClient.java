package client;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

public class ApiClient {

    private final String baseUrl;

    public ApiClient(String baseUrl) {
        // example: http://localhost:8080
        this.baseUrl = baseUrl;
    }

    public ApiResponse postJson(String path, String jsonBody) throws IOException {
        return request("POST", path, jsonBody);
    }

    public ApiResponse putJson(String path, String jsonBody) throws IOException {
        return request("PUT", path, jsonBody);
    }

    public ApiResponse get(String path) throws IOException {
        return request("GET", path, null);
    }

    public ApiResponse delete(String path) throws IOException {
        return request("DELETE", path, null);
    }

    private ApiResponse request(String method, String path, String jsonBody) throws IOException {
        URL url = new URL(baseUrl + path);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();

        conn.setRequestMethod(method);
        conn.setConnectTimeout(8000);
        conn.setReadTimeout(8000);
        conn.setRequestProperty("Accept", "application/json");

        if (jsonBody != null) {
            conn.setDoOutput(true);
            conn.setRequestProperty("Content-Type", "application/json; charset=utf-8");

            try (OutputStream os = conn.getOutputStream()) {
                os.write(jsonBody.getBytes(StandardCharsets.UTF_8));
            }
        }

        int status = conn.getResponseCode();
        String body = readResponseBody(conn, status);

        conn.disconnect();
        return new ApiResponse(status, body);
    }

    private String readResponseBody(HttpURLConnection conn, int status) throws IOException {
        InputStream is = (status >= 200 && status < 400)
                ? conn.getInputStream()
                : conn.getErrorStream();

        if (is == null) return "";

        try (BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) sb.append(line);
            return sb.toString();
        }
    }

    public static class ApiResponse {
        public final int statusCode;
        public final String body;

        public ApiResponse(int statusCode, String body) {
            this.statusCode = statusCode;
            this.body = body;
        }

        public boolean is2xx() {
            return statusCode >= 200 && statusCode < 300;
        }
    }
}