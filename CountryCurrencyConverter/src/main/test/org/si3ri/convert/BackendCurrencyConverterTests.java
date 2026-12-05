package main.test.org.si3ri.convert;

import com.google.gson.Gson;
import main.org.si3ri.convert.model.ExchangeRatesPayload;
import main.org.si3ri.convert.service.CurrencyRateService;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class BackendCurrencyConverterTests {
    public static void main(String[] args) throws Exception {
        // 1. Verify Gson payload deserialization
        String sampleJson = """
                {
                  "result": "success",
                  "base_code": "USD",
                  "time_last_update_utc": "Thu, 03 Dec 2026 00:00:01 +0000",
                  "conversion_rates": {
                    "USD": 1.0,
                    "EUR": 0.92,
                    "BRL": 5.81,
                    "COP": 4380.5,
                    "ARS": 1012.25,
                    "MXN": 20.14
                  }
                }
                """;
        Gson gson = new Gson();
        ExchangeRatesPayload parsed = gson.fromJson(sampleJson, ExchangeRatesPayload.class);
        assertTrue("USD".equals(parsed.getBaseCode()), "Base code should be USD");
        assertTrue(Math.abs(parsed.getConversionRates().get("MXN") - 20.14) < 0.001, "MXN rate should parse");
        assertTrue(parsed.getConversionRates().size() == 6, "Should parse all 6 currencies");

        // 2. Verify embedded UI resources exist (Android iOS Glass + Windows 11 26H2 Fluent)
        Path uiPath = Paths.get("CountryCurrencyConverter", "src", "main", "resources", "ui", "index.html");
        assertTrue(Files.isRegularFile(uiPath), "UI HTML should exist");
        String html = Files.readString(uiPath);
        assertTrue(html.contains("backdrop-filter"), "UI should contain iOS Glass backdrop-filter");
        assertTrue(html.contains("AndroidBridge"), "UI should support AndroidBridge");

        Path winUiPath = Paths.get("CountryCurrencyConverter", "src", "main", "resources", "ui", "windows11.html");
        assertTrue(Files.isRegularFile(winUiPath), "Windows 11 UI HTML should exist");
        String winHtml = Files.readString(winUiPath);
        assertTrue(winHtml.contains("Windows 11"), "Windows UI should target Windows 11 26H2");
        assertTrue(winHtml.contains("Segoe UI Variable"), "Windows UI should use Fluent typography");

        // 3. Verify live or graceful fallback response from CurrencyRateService
        CurrencyRateService service = new CurrencyRateService();
        ExchangeRatesPayload res = service.getRates("USD", true);
        assertTrue(res != null && res.getSource() != null, "CurrencyRateService should always return structured payload");
        System.out.println("CurrencyRateService source=" + res.getSource()
                + " ratesCount=" + res.getConversionRates().size()
                + " error=" + res.getError());

        System.out.println("ALL_TESTS_PASSED");
    }

    private static void assertTrue(boolean cond, String msg) {
        if (!cond) {
            throw new AssertionError("Test failed: " + msg);
        }
    }
}
