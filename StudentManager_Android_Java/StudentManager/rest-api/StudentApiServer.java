import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.*;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.regex.*;

/** Minimalny demonstracyjny mikroserwis REST, wykorzystujący wyłącznie JDK. */
public class StudentApiServer {
    private static final Map<Long, String> students = new ConcurrentHashMap<>();
    private static final AtomicLong ids = new AtomicLong(0);

    public static void main(String[] args) throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
        server.createContext("/students", StudentApiServer::handle);
        server.setExecutor(null);
        server.start();
        System.out.println("Student REST API działa: http://localhost:8080/students");
    }

    private static void handle(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();
        String path = exchange.getRequestURI().getPath();
        String response;
        int status = 200;
        try {
            if ("GET".equals(method) && "/students".equals(path)) {
                response = listJson();
            } else if ("POST".equals(method) && "/students".equals(path)) {
                String body = readBody(exchange);
                long id = ids.incrementAndGet();
                students.put(id, normalizeJson(id, body));
                response = students.get(id); status = 201;
            } else if (path.matches("/students/\\d+")) {
                long id = Long.parseLong(path.substring(path.lastIndexOf('/') + 1));
                if ("PUT".equals(method)) {
                    if (!students.containsKey(id)) { status = 404; response = error("Nie znaleziono studenta"); }
                    else { students.put(id, normalizeJson(id, readBody(exchange))); response = students.get(id); }
                } else if ("DELETE".equals(method)) {
                    response = students.remove(id) == null ? error("Nie znaleziono studenta") : "{\"message\":\"Usunięto\"}";
                    if (!students.containsKey(id) && response.startsWith("{\"error\"")) status = 404;
                } else { status = 405; response = error("Metoda niedozwolona"); }
            } else { status = 404; response = error("Nie znaleziono endpointu"); }
        } catch (Exception ex) { status = 400; response = error("Niepoprawne żądanie"); }
        byte[] bytes = response.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream out = exchange.getResponseBody()) { out.write(bytes); }
    }

    private static String readBody(HttpExchange e) throws IOException {
        try (InputStream in = e.getRequestBody(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[1024]; int n;
            while ((n = in.read(buffer)) != -1) out.write(buffer, 0, n);
            return out.toString(StandardCharsets.UTF_8);
        }
    }
    private static String normalizeJson(long id, String body) {
        String name = extract(body, "name"), email = extract(body, "email");
        if (name.isEmpty() || email.isEmpty()) throw new IllegalArgumentException();
        return "{\"id\":" + id + ",\"name\":\"" + escape(name) + "\",\"email\":\"" + escape(email) + "\"}";
    }
    private static String extract(String json, String key) {
        Matcher m = Pattern.compile("\"" + key + "\"\\s*:\\s*\"([^\"]*)\"").matcher(json);
        return m.find() ? m.group(1) : "";
    }
    private static String escape(String s) { return s.replace("\\", "\\\\").replace("\"", "\\\""); }
    private static String listJson() { return "[" + String.join(",", students.values()) + "]"; }
    private static String error(String message) { return "{\"error\":\"" + escape(message) + "\"}"; }
}
