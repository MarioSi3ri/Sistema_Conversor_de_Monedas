package main.org.si3ri.convert.ui;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import main.org.si3ri.convert.service.CurrencyRateService;

import java.awt.Desktop;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Servidor local embebido y lanzador de aplicaciones para Windows para la interfaz iOS Glass 2026.
 * Sirve la interfaz de usuario y actúa como proxy para las solicitudes en vivo de ExchangeRate-API a través de Gson.
 */
public class GlassDesktopApp {
    private static final String APP_TITLE = "Conversor de Monedas — Windows 11";
    private final CurrencyRateService rateService = new CurrencyRateService();
    private final AtomicLong lastHeartbeatMs = new AtomicLong(System.currentTimeMillis());
    private final AtomicBoolean running = new AtomicBoolean(true);

    public static void main(String[] args) {
        try {
            new GlassDesktopApp().start();
        } catch (Exception e) {
            e.printStackTrace();
            System.exit(1);
        }
    }

    public void start() throws Exception {
        byte[] htmlBytes = loadUiHtml();
        HttpServer server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
        server.setExecutor(Executors.newCachedThreadPool());

        server.createContext("/", exchange -> {
            if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
                sendResponse(exchange, 405, "text/plain; charset=utf-8", "Method Not Allowed".getBytes(StandardCharsets.UTF_8));
                return;
            }
            sendResponse(exchange, 200, "text/html; charset=utf-8", htmlBytes);
        });

        server.createContext("/api/rates", exchange -> {
            lastHeartbeatMs.set(System.currentTimeMillis());
            Map<String, String> query = parseQuery(exchange.getRequestURI().getRawQuery());
            String base = query.getOrDefault("base", "USD");
            boolean force = "1".equals(query.get("force")) || "true".equalsIgnoreCase(query.get("force"));
            String json = rateService.getRatesJson(base, force);
            exchange.getResponseHeaders().set("Cache-Control", "no-store");
            sendResponse(exchange, 200, "application/json; charset=utf-8", json.getBytes(StandardCharsets.UTF_8));
        });

        server.createContext("/api/ping", exchange -> {
            lastHeartbeatMs.set(System.currentTimeMillis());
            sendResponse(exchange, 200, "application/json; charset=utf-8", "{\"ok\":true}".getBytes(StandardCharsets.UTF_8));
        });

        server.createContext("/api/shutdown", exchange -> {
            sendResponse(exchange, 200, "application/json; charset=utf-8", "{\"closing\":true}".getBytes(StandardCharsets.UTF_8));
        });

        server.start();
        int port = server.getAddress().getPort();
        String url = "http://127.0.0.1:" + port + "/";
        System.out.println(APP_TITLE + " ejecutándose en " + url);

        // Pre-warm USD rates asynchronously so first paint feels instant
        Thread prewarm = new Thread(() -> rateService.getRates("USD", false), "rates-prewarm");
        prewarm.setDaemon(true);
        prewarm.start();

        Process appWindowProcess = launchAppWindow(url);
        if (appWindowProcess != null) {
            appWindowProcess.waitFor();
            running.set(false);
            server.stop(0);
            System.exit(0);
        } else {
            // Fallback browser mode: keep alive until heartbeat goes silent for > 20s after initial grace period
            Thread.sleep(15_000);
            while (running.get()) {
                if (System.currentTimeMillis() - lastHeartbeatMs.get() > 20_000) {
                    break;
                }
                Thread.sleep(2_000);
            }
            server.stop(0);
            System.exit(0);
        }
    }

    private Process launchAppWindow(String url) {
        String browserExe = findChromiumAppBrowser();
        if (browserExe != null) {
            try {
                Path profileDir = getProfileDir();
                Files.createDirectories(profileDir);
                ProcessBuilder pb = new ProcessBuilder(
                        browserExe,
                        "--app=" + url,
                        "--window-size=960,670",
                        "--user-data-dir=" + profileDir.toAbsolutePath(),
                        "--no-first-run",
                        "--no-default-browser-check",
                        "--disable-features=TranslateUI"
                );
                pb.redirectErrorStream(true);
                return pb.start();
            } catch (IOException ignored) {
            }
        }

        try {
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                Desktop.getDesktop().browse(URI.create(url));
            }
        } catch (IOException ignored) {
        }
        return null;
    }

    private static String findChromiumAppBrowser() {
        String localAppData = System.getenv("LOCALAPPDATA");
        String programFiles = System.getenv("ProgramFiles");
        String programFilesX86 = System.getenv("ProgramFiles(x86)");

        List<String> candidates = List.of(
                safePath(programFilesX86, "Microsoft", "Edge", "Application", "msedge.exe"),
                safePath(programFiles, "Microsoft", "Edge", "Application", "msedge.exe"),
                safePath(localAppData, "Microsoft", "Edge", "Application", "msedge.exe"),
                safePath(programFiles, "Google", "Chrome", "Application", "chrome.exe"),
                safePath(programFilesX86, "Google", "Chrome", "Application", "chrome.exe"),
                safePath(localAppData, "Google", "Chrome", "Application", "chrome.exe")
        );

        for (String candidate : candidates) {
            if (candidate != null && Files.isRegularFile(Paths.get(candidate))) {
                return candidate;
            }
        }
        return null;
    }

    private static String safePath(String root, String... parts) {
        if (root == null || root.isBlank()) {
            return null;
        }
        return Paths.get(root, parts).toString();
    }

    private static Path getProfileDir() {
        String localAppData = System.getenv("LOCALAPPDATA");
        if (localAppData != null && !localAppData.isBlank()) {
            return Paths.get(localAppData, "ConversorGlass", "WebAppProfile");
        }
        return Paths.get(System.getProperty("java.io.tmpdir"), "ConversorGlass", "WebAppProfile");
    }

    private static byte[] loadUiHtml() throws IOException {
        try (InputStream is = GlassDesktopApp.class.getResourceAsStream("/ui/windows11.html")) {
            if (is != null) {
                return is.readAllBytes();
            }
        }
        Path devPath = Paths.get("src", "main", "resources", "ui", "windows11.html");
        if (Files.isRegularFile(devPath)) {
            return Files.readAllBytes(devPath);
        }
        throw new IOException("No se encontró el recurso /ui/windows11.html");
    }

    private static void sendResponse(HttpExchange exchange, int status, String contentType, byte[] body) throws IOException {
        exchange.getResponseHeaders().set("Content-Type", contentType);
        exchange.sendResponseHeaders(status, body.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(body);
        }
    }

    private static Map<String, String> parseQuery(String rawQuery) {
        Map<String, String> map = new HashMap<>();
        if (rawQuery == null || rawQuery.isEmpty()) {
            return map;
        }
        for (String pair : rawQuery.split("&")) {
            int idx = pair.indexOf('=');
            if (idx > 0) {
                String k = URLDecoder.decode(pair.substring(0, idx), StandardCharsets.UTF_8);
                String v = URLDecoder.decode(pair.substring(idx + 1), StandardCharsets.UTF_8);
                map.put(k, v);
            }
        }
        return map;
    }
}
