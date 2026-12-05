package main.org.si3ri.convert.model;

import java.util.Collections;
import java.util.Map;

/**
 * Carga útil completa de la respuesta de ExchangeRate-API mapeada mediante Gson,
 * incluyendo todos los códigos de moneda compatibles y las marcas de tiempo de actualización.
 */
public class ExchangeRatesPayload {
    private String result;
    private String base_code;
    private String time_last_update_utc;
    private String time_next_update_utc;
    private long time_last_update_unix;
    private Map<String, Double> conversion_rates;

    // Metadatos locales agregados por CurrencyRateService.
    private String source;
    private long fetched_at_ms;
    private boolean stale;
    private String error;

    public String getResult() {
        return result;
    }

    public String getBaseCode() {
        return base_code;
    }

    public String getTimeLastUpdateUtc() {
        return time_last_update_utc;
    }

    public String getTimeNextUpdateUtc() {
        return time_next_update_utc;
    }

    public long getTimeLastUpdateUnix() {
        return time_last_update_unix;
    }

    public Map<String, Double> getConversionRates() {
        return conversion_rates == null ? Collections.emptyMap() : conversion_rates;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public long getFetchedAtMs() {
        return fetched_at_ms;
    }

    public void setFetchedAtMs(long fetchedAtMs) {
        this.fetched_at_ms = fetchedAtMs;
    }

    public boolean isStale() {
        return stale;
    }

    public void setStale(boolean stale) {
        this.stale = stale;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }
}
