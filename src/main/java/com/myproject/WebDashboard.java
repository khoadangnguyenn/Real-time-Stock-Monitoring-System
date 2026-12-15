package com.myproject;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;
import org.json.JSONObject;

/**
 * Tiny embedded HTTP server. Serves demo-ui/ and streams every price update,
 * alert, real-time change and ticker line to browsers as Server-Sent Events.
 * Events are replayed to new clients so a page opened late still shows history.
 */
public class WebDashboard {
    private static final int MAX_HISTORY = 2000;
    private static final List<String> history = new ArrayList<>();
    private static final List<OutputStream> clients = new ArrayList<>();
    private static JSONObject config = new JSONObject();
    private static boolean running = false;

    public static synchronized void start(int port, Path uiDir, JSONObject cfg) throws IOException {
        config = cfg;
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", port), 0);
        server.createContext("/events", WebDashboard::handleEvents);
        server.createContext("/", exchange -> handleStatic(exchange, uiDir));
        server.setExecutor(Executors.newCachedThreadPool(r -> {
            Thread t = new Thread(r);
            t.setDaemon(true);
            return t;
        }));
        server.start();
        running = true;
        System.out.println("[WEB] Dashboard on http://127.0.0.1:" + port + "/ (simulated feed)");
    }

    /** Called by viewers and Logger; a no-op when the dashboard is not started. */
    public static synchronized void publish(String type, JSONObject data) {
        if (!running) return;
        data.put("type", type);
        data.put("ts", System.currentTimeMillis());
        String frame = "data: " + data + "\n\n";
        history.add(frame);
        if (history.size() > MAX_HISTORY) history.remove(0);
        byte[] bytes = frame.getBytes(StandardCharsets.UTF_8);
        for (int i = clients.size() - 1; i >= 0; i--) {
            try {
                clients.get(i).write(bytes);
                clients.get(i).flush();
            } catch (IOException e) {
                clients.remove(i);
            }
        }
    }

    private static void handleEvents(HttpExchange ex) throws IOException {
        ex.getResponseHeaders().set("Content-Type", "text/event-stream");
        ex.getResponseHeaders().set("Cache-Control", "no-cache");
        ex.sendResponseHeaders(200, 0);
        OutputStream out = ex.getResponseBody();
        synchronized (WebDashboard.class) {
            try {
                JSONObject c = new JSONObject(config.toString());
                c.put("type", "config");
                out.write(("data: " + c + "\n\n").getBytes(StandardCharsets.UTF_8));
                for (String frame : history) out.write(frame.getBytes(StandardCharsets.UTF_8));
                out.flush();
                clients.add(out);
            } catch (IOException e) {
                ex.close();
            }
        }
    }

    private static void handleStatic(HttpExchange ex, Path uiDir) throws IOException {
        String p = ex.getRequestURI().getPath();
        if (p.equals("/")) p = "/index.html";
        Path file = uiDir.resolve(p.substring(1)).normalize();
        byte[] body;
        int status = 200;
        if (!file.startsWith(uiDir) || !Files.isRegularFile(file)) {
            body = "Not found".getBytes(StandardCharsets.UTF_8);
            status = 404;
        } else {
            body = Files.readAllBytes(file);
            String name = file.getFileName().toString();
            String type = name.endsWith(".html") ? "text/html; charset=utf-8"
                : name.endsWith(".css") ? "text/css" : name.endsWith(".js") ? "text/javascript" : "application/octet-stream";
            ex.getResponseHeaders().set("Content-Type", type);
        }
        ex.sendResponseHeaders(status, body.length);
        try (OutputStream out = ex.getResponseBody()) {
            out.write(body);
        }
    }
}
