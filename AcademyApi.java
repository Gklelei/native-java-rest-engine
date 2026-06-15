import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

public class AcademyApi {
    public static void main(String[] args) {
        try {
            DatabaseManager.initializeDatabase();
            HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);

            server.createContext("/api/players", new PlayerHandler());

            server.setExecutor(null);
            server.start();
            System.out.println("Server running on http://localhost:8080");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    static class PlayerHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String method = exchange.getRequestMethod();

            if ("GET".equals(method)) {
                String jsonResponse = DatabaseManager.getAllPlayersAsJson();
                sendResponse(exchange, 200, jsonResponse);
            }

            else if ("POST".equals(method)) {
                InputStream is = exchange.getRequestBody();
                String body = new String(is.readAllBytes(), StandardCharsets.UTF_8);

                try {
                    String name = body.split("\"name\"\\s*:\\s*\"")[1].split("\"")[0];
                    String position = body.split("\"position\"\\s*:\\s*\"")[1].split("\"")[0];

                    boolean success = DatabaseManager.addPlayer(name, position);

                    if (success) {
                        sendResponse(exchange, 201, "{\"status\": \"Player added successfully!\"}");
                    } else {
                        sendResponse(exchange, 500, "{\"status\": \"Database error\"}");
                    }
                } catch (Exception e) {
                    sendResponse(exchange, 400,
                            "{\"error\": \"Invalid JSON format. Use {'name':'..', 'position':'..'}\"}");
                }
            }

            else {
                sendResponse(exchange, 405, "{\"error\": \"Method not allowed\"}");
            }
        }

        private void sendResponse(HttpExchange exchange, int statusCode, String response) throws IOException {
            exchange.getResponseHeaders().set("Content-Type", "application/json");
            exchange.sendResponseHeaders(statusCode, response.getBytes().length);
            OutputStream os = exchange.getResponseBody();
            os.write(response.getBytes());
            os.close();
        }
    }
}