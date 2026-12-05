package com.si3ri.conversorglass;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Type;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class CurrencyBridge {
    private static final String PRIMARY_API = "https://v6.exchangerate-api.com/v6/09b8636821aeea6bf42f8765/latest/";
    private static final String FALLBACK_API = "https://open.er-api.com/v6/latest/";
    private static final long CACHE_TTL_MS = 15L * 60L * 1000L;

    private final Context context;
    private final WebView webView;
    private final Gson gson = new GsonBuilder().create();
    private final ExecutorService executor = Executors.newCachedThreadPool();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    public CurrencyBridge(Context context, WebView webView) {
        this.context = context.getApplicationContext();
        this.webView = webView;
    }

    @JavascriptInterface
    public void requestRates(final String requestId, final String baseCurrency, final boolean forceRefresh) {
        executor.execute(() -> {
            String json = fetchRatesJson(baseCurrency, forceRefresh);
            final String jsCall = "window.__onAndroidRates(" + gson.toJson(requestId) + "," + gson.toJson(json) + ");";
            mainHandler.post(() -> webView.evaluateJavascript(jsCall, null));
        });
    }

    private String fetchRatesJson(String baseCurrency, boolean forceRefresh) {
        String base = sanitizeBase(baseCurrency);
        long now = System.currentTimeMillis();

        if (!forceRefresh) {
            Map<String, Object> cached = readCache(base);
            if (cached != null) {
                Object fetchedObj = cached.get("fetched_at_ms");
                long fetchedAt = fetchedObj instanceof Number ? ((Number) fetchedObj).longValue() : 0L;
                if ((now - fetchedAt) < CACHE_TTL_MS && cached.get("conversion_rates") != null) {
                    return gson.toJson(cached);
                }
            }
        }

        String lastError = null;
        try {
            Map<String, Object> live = fetchUrl(PRIMARY_API + base, "live");
            saveCache(base, live);
            return gson.toJson(live);
        } catch (Exception e) {
            lastError = e.getMessage();
        }

        try {
            Map<String, Object> fallback = fetchUrl(FALLBACK_API + base, "fallback");
            saveCache(base, fallback);
            return gson.toJson(fallback);
        } catch (Exception e) {
            lastError = e.getMessage();
        }

        Map<String, Object> cached = readCache(base);
        if (cached != null && cached.get("conversion_rates") != null) {
            cached.put("source", "cache");
            cached.put("stale", true);
            cached.put("error", lastError);
            return gson.toJson(cached);
        }

        return "{\"result\":\"error\",\"source\":\"error\",\"stale\":true,\"error\":" + gson.toJson(lastError) + "}";
    }

    private Map<String, Object> fetchUrl(String urlStr, String sourceLabel) throws IOException {
        HttpURLConnection conn = null;
        try {
            URL url = new URL(urlStr);
            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(8000);
            conn.setReadTimeout(10000);
            conn.setRequestProperty("Accept", "application/json");

            int status = conn.getResponseCode();
            if (status != 200) {
                throw new IOException("HTTP " + status);
            }
            String body = readAll(conn.getInputStream());
            Type mapType = new TypeToken<Map<String, Object>>() {}.getType();
            Map<String, Object> parsed = gson.fromJson(body, mapType);
            if (parsed == null || !"success".equalsIgnoreCase(String.valueOf(parsed.get("result")))) {
                throw new IOException("Respuesta inválida de la API");
            }
            parsed.put("source", sourceLabel);
            parsed.put("fetched_at_ms", System.currentTimeMillis());
            parsed.put("stale", false);
            return parsed;
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }
    }

    private void saveCache(String base, Map<String, Object> payload) {
        File dir = new File(context.getFilesDir(), "rates_cache");
        if (!dir.exists()) {
            dir.mkdirs();
        }
        File file = new File(dir, "rates_" + base + ".json");
        try (FileOutputStream fos = new FileOutputStream(file)) {
            fos.write(gson.toJson(payload).getBytes(StandardCharsets.UTF_8));
        } catch (IOException ignored) {
        }
    }

    private Map<String, Object> readCache(String base) {
        File file = new File(new File(context.getFilesDir(), "rates_cache"), "rates_" + base + ".json");
        if (!file.exists()) {
            return null;
        }
        try (FileInputStream fis = new FileInputStream(file)) {
            String json = readAll(fis);
            Type mapType = new TypeToken<Map<String, Object>>() {}.getType();
            return gson.fromJson(json, mapType);
        } catch (Exception ignored) {
            return null;
        }
    }

    private static String readAll(InputStream is) throws IOException {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                sb.append(line);
            }
        }
        return sb.toString();
    }

    private static String sanitizeBase(String base) {
        if (base == null || base.trim().isEmpty()) {
            return "USD";
        }
        String cleaned = base.trim().toUpperCase(Locale.ROOT).replaceAll("[^A-Z]", "");
        return cleaned.length() == 3 ? cleaned : "USD";
    }
}
