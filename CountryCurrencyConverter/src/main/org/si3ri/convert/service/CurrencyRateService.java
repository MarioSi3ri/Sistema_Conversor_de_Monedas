package main.org.si3ri.convert.service;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import main.org.si3ri.convert.model.ExchangeRatesPayload;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Se obtienen tipos de cambio diarios en vivo mediante Gson con respaldo automático,
 * caché en memoria y persistencia local en disco.
 */
public class CurrencyRateService {
    private static final String PRIMARY_API = "https://v6.exchangerate-api.com/v6/09b8636821aeea6bf42f8765/latest/";
    private static final String FALLBACK_API = "https://open.er-api.com/v6/latest/";
    private static final long CACHE_TTL_MS = 15L * 60L * 1000L; // 15 minutes

    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();
    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(8))
            .build();
    private final Map<String, ExchangeRatesPayload> memoryCache = new ConcurrentHashMap<>();
    private final Path cacheDir;

    public CurrencyRateService() {
        String localAppData = System.getenv("LOCALAPPDATA");
        if (localAppData != null && !localAppData.isBlank()) {
            this.cacheDir = Paths.get(localAppData, "ConversorGlass", "cache");
        } else {
            this.cacheDir = Paths.get(System.getProperty("java.io.tmpdir"), "ConversorGlass", "cache");
        }
        try {
            Files.createDirectories(this.cacheDir);
        } catch (IOException ignored) {
        }
    }

    public ExchangeRatesPayload getRates(String baseCurrency, boolean forceRefresh) {
        String base = sanitizeBase(baseCurrency);
        long now = System.currentTimeMillis();

        if (!forceRefresh) {
            ExchangeRatesPayload mem = memoryCache.get(base);
            if (mem != null && (now - mem.getFetchedAtMs()) < CACHE_TTL_MS && !mem.getConversionRates().isEmpty()) {
                return mem;
            }
            ExchangeRatesPayload disk = readDiskCache(base);
            if (disk != null && (now - disk.getFetchedAtMs()) < CACHE_TTL_MS && !disk.getConversionRates().isEmpty()) {
                memoryCache.put(base, disk);
                return disk;
            }
        }

        // Intenta con el endpoint principal de ExchangeRate-API.
        String lastError = null;
        try {
            ExchangeRatesPayload live = fetchFromUrl(PRIMARY_API + base, "live");
            if (live != null && !live.getConversionRates().isEmpty()) {
                saveCache(base, live);
                return live;
            }
        } catch (Exception e) {
            lastError = e.getMessage();
        }

        // Intenta con el endpoint de respaldo open.er-api.com
        try {
            ExchangeRatesPayload fallback = fetchFromUrl(FALLBACK_API + base, "fallback");
            if (fallback != null && !fallback.getConversionRates().isEmpty()) {
                saveCache(base, fallback);
                return fallback;
            }
        } catch (Exception e) {
            lastError = e.getMessage();
        }

        // Respaldo sin conexión/ante errores: entregar la última caché conocida si está disponible.
        ExchangeRatesPayload cached = memoryCache.getOrDefault(base, readDiskCache(base));
        if (cached != null && !cached.getConversionRates().isEmpty()) {
            cached.setSource("cache");
            cached.setStale(true);
            cached.setError(lastError);
            return cached;
        }

        ExchangeRatesPayload errorPayload = new ExchangeRatesPayload();
        errorPayload.setSource("error");
        errorPayload.setStale(true);
        errorPayload.setError(lastError != null ? lastError : "No se pudieron obtener las tasas de cambio.");
        return errorPayload;
    }

    public String getRatesJson(String baseCurrency, boolean forceRefresh) {
        return gson.toJson(getRates(baseCurrency, forceRefresh));
    }

    private ExchangeRatesPayload fetchFromUrl(String url, String sourceLabel) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(10))
                .header("Accept", "application/json")
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        if (response.statusCode() != 200) {
            throw new IOException("HTTP " + response.statusCode());
        }

        ExchangeRatesPayload payload = gson.fromJson(response.body(), ExchangeRatesPayload.class);
        if (payload == null || !"success".equalsIgnoreCase(payload.getResult()) || payload.getConversionRates().isEmpty()) {
            throw new IOException("Respuesta inválida de la API");
        }
        payload.setSource(sourceLabel);
        payload.setFetchedAtMs(System.currentTimeMillis());
        payload.setStale(false);
        payload.setError(null);
        return payload;
    }

    private void saveCache(String base, ExchangeRatesPayload payload) {
        memoryCache.put(base, payload);
        try {
            Path file = cacheDir.resolve("rates_" + base + ".json");
            Files.writeString(file, gson.toJson(payload), StandardCharsets.UTF_8);
        } catch (IOException ignored) {
        }
    }

    private ExchangeRatesPayload readDiskCache(String base) {
        try {
            Path file = cacheDir.resolve("rates_" + base + ".json");
            if (!Files.exists(file)) {
                return null;
            }
            String json = Files.readString(file, StandardCharsets.UTF_8);
            ExchangeRatesPayload payload = gson.fromJson(json, ExchangeRatesPayload.class);
            if (payload != null && !payload.getConversionRates().isEmpty()) {
                return payload;
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    private static String sanitizeBase(String baseCurrency) {
        if (baseCurrency == null || baseCurrency.isBlank()) {
            return "USD";
        }
        String cleaned = baseCurrency.trim().toUpperCase(Locale.ROOT).replaceAll("[^A-Z]", "");
        return cleaned.length() == 3 ? cleaned : "USD";
    }
}
