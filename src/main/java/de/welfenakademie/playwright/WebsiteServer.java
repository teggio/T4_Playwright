package de.welfenakademie.playwright;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Einfacher HTTP-Server für die Lern-Website.
 * <ul>
 *   <li>Statische Dateien aus dem Ordner {@code website/}</li>
 *   <li>GET /api/status – Server-Status (JSON)</li>
 *   <li>GET /api/nachrichten – gespeicherte Nachrichten (JSON)</li>
 *   <li>POST /api/nachrichten – neue Nachricht hinzufügen (Body: Text)</li>
 * </ul>
 * Start z. B. mit: {@code java -cp ... de.welfenakademie.playwright.WebsiteServer}
 */
public class WebsiteServer {

    private static final String WEBSITE_DIR = "website";
    private static final List<String> nachrichten = new CopyOnWriteArrayList<>();

    private final HttpServer server;
    private final int requestedPort;
    private int boundPort = -1;

    public WebsiteServer(int port) throws IOException {
        this.requestedPort = port;
        server = HttpServer.create(new InetSocketAddress(port), 0);

        // Statische Dateien: alles unter /
        server.createContext("/", this::handleStaticOrApi);

        server.setExecutor(null);
    }

    public void start() {
        server.start();
        boundPort = ((InetSocketAddress) server.getAddress()).getPort();
    }

    public void stop() {
        server.stop(0);
    }

    public int getPort() {
        return boundPort >= 0 ? boundPort : requestedPort;
    }

    public String getBaseUrl() {
        return "http://localhost:" + getPort();
    }

    private void handleStaticOrApi(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();
        if (path.startsWith("/api/")) {
            handleApi(exchange, path);
        } else {
            handleStatic(exchange, path);
        }
    }

    private void handleApi(HttpExchange exchange, String path) throws IOException {
        String method = exchange.getRequestMethod();

        if ("/api/status".equals(path) && "GET".equals(method)) {
            sendJson(exchange, 200, "{\"status\":\"ok\",\"message\":\"Server läuft\"}");
            return;
        }

        if ("/api/nachrichten".equals(path)) {
            if ("GET".equals(method)) {
                // Einfache JSON-Liste: ["Nachricht1", "Nachricht2"]
                String json = "[\"" + String.join("\",\"", nachrichten) + "\"]";
                sendJson(exchange, 200, json);
            } else if ("POST".equals(method)) {
                String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
                if (body != null && !body.isBlank()) {
                    nachrichten.add(body.trim());
                }
                sendJson(exchange, 200, "{\"ok\":true}");
            } else {
                sendJson(exchange, 405, "{\"error\":\"Method not allowed\"}");
            }
            return;
        }

        sendJson(exchange, 404, "{\"error\":\"Not found\"}");
    }

    private void sendJson(HttpExchange exchange, int status, String json) throws IOException {
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream out = exchange.getResponseBody()) {
            out.write(bytes);
        }
    }

    private void handleStatic(HttpExchange exchange, String path) throws IOException {
        if ("/".equals(path)) path = "/index.html";
        Path base = Path.of(WEBSITE_DIR).toAbsolutePath().normalize();
        Path file = base.resolve(path.replaceFirst("^/", "")).normalize();
        if (!file.startsWith(base) || !Files.isRegularFile(file)) {
            path = "/index.html";
            file = base.resolve("index.html").normalize();
            if (!Files.isRegularFile(file)) {
                sendResponse(exchange, 404, "text/plain", "Not found");
                return;
            }
        }

        String contentType = contentType(file);
        byte[] body = Files.readAllBytes(file);
        exchange.getResponseHeaders().set("Content-Type", contentType);
        exchange.sendResponseHeaders(200, body.length);
        try (OutputStream out = exchange.getResponseBody()) {
            out.write(body);
        }
    }

    private static String contentType(Path file) {
        String name = file.getFileName().toString().toLowerCase();
        if (name.endsWith(".html")) return "text/html; charset=UTF-8";
        if (name.endsWith(".css")) return "text/css";
        if (name.endsWith(".js")) return "application/javascript";
        return "application/octet-stream";
    }

    private void sendResponse(HttpExchange exchange, int status, String contentType, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", contentType);
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream out = exchange.getResponseBody()) {
            out.write(bytes);
        }
    }

    public static void main(String[] args) throws IOException {
        int port = (args.length > 0 ? Integer.parseInt(args[0]) : 8765);
        WebsiteServer s = new WebsiteServer(port);
        s.start();
        System.out.println("Server läuft: " + s.getBaseUrl());
        System.out.println("Beenden mit Enter.");
        try {
            System.in.read();
        } catch (IOException e) {
            // ignore
        }
        s.stop();
    }
}
