package com.example;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

/**
 * Minimal hello-world HTTP server.
 *
 * Endpoints:
 *   GET /        -> "Hello World from Java!"
 *   GET /health  -> "OK" (useful as a container health check)
 *   GET /db      -> connects to MariaDB and prints its version
 *
 * Configuration is read from environment variables so it works cleanly in a
 * docker-compose stack: PORT, DB_URL, DB_USER, DB_PASSWORD.
 */
public class Main {

    public static void main(String[] args) throws IOException {
        int port = Integer.parseInt(env("PORT", "8080"));

        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/", Main::handleHello);
        server.createContext("/health", Main::handleHealth);
        server.createContext("/db", Main::handleDb);
        server.start();

        System.out.println("Listening on http://0.0.0.0:" + port);
    }

    private static void handleHello(HttpExchange exchange) throws IOException {
        respond(exchange, 200, "Hello World from Java!\n");
    }

    private static void handleHealth(HttpExchange exchange) throws IOException {
        respond(exchange, 200, "OK\n");
    }

    private static void handleDb(HttpExchange exchange) throws IOException {
        try (Connection conn = DriverManager.getConnection(
                env("DB_URL", "jdbc:mariadb://localhost:3306/hello"),
                env("DB_USER", "hello"),
                env("DB_PASSWORD", "hello"))) {
            try (Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery("SELECT VERSION()")) {
                rs.next();
                respond(exchange, 200, "Connected to MariaDB. Version: " + rs.getString(1) + "\n");
            }
        } catch (Exception e) {
            respond(exchange, 500, "DB error: " + e.getMessage() + "\n");
        }
    }

    private static void respond(HttpExchange exchange, int status, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "text/plain; charset=utf-8");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream out = exchange.getResponseBody()) {
            out.write(bytes);
        }
    }

    private static String env(String key, String fallback) {
        String value = System.getenv(key);
        return value == null || value.isBlank() ? fallback : value;
    }
}
