# 💱 Sistema Conversor de Monedas

Aplicación multiplataforma para consultar tasas de cambio y convertir divisas. Incluye una versión de escritorio para Windows y una aplicación para Android, con interfaz clara u oscura, búsqueda de monedas y tasas actualizadas desde Internet.

## 📦 Descargas

La versión publicada más reciente es **v2026.1.0**. Descarga el instalador correspondiente desde los recursos de la versión:

- **Windows:** [Descargar ConversorGlass.exe](https://github.com/MarioSi3ri/Sistema_Conversor_de_Monedas/releases/download/v2026.1.0/ConversorGlass.exe)
- **Android:** [Descargar ConversorGlass.apk](https://github.com/MarioSi3ri/Sistema_Conversor_de_Monedas/releases/download/v2026.1.0/ConversorGlass.apk)
- [Ver esta versión y sus notas](https://github.com/MarioSi3ri/Sistema_Conversor_de_Monedas/releases/tag/v2026.1.0) · [Ver todas las versiones](https://github.com/MarioSi3ri/Sistema_Conversor_de_Monedas/releases)

### Requisitos

- **Windows:** Java 17 o superior. Se recomienda tener Microsoft Edge o Google Chrome instalado para abrir la aplicación como ventana de escritorio.
- **Android:** Android 7.0 (API 24) o superior. Para instalar el APK descargado, permite la instalación desde esta fuente cuando Android lo solicite.
- Se necesita conexión a Internet para consultar tasas actuales. Si no se puede conectar a las API, la aplicación puede recurrir a las tasas guardadas en caché.

## ✨ Funcionalidades

- Conversión bidireccional de divisas con actualización de resultados al instante.
- Búsqueda en un catálogo de más de 160 monedas y accesos rápidos a `USD`, `EUR`, `BRL`, `COP`, `ARS` y `MXN`.
- Tasas del día, montos rápidos e historial reciente de conversiones.
- Temas claro y oscuro; interfaz de escritorio inspirada en Windows 11 e interfaz Android con diseño translúcido.
- Caché local de tasas con duración de 15 minutos, indicador de estado y opción de actualización manual.
- Consulta a ExchangeRate-API con una API de respaldo para mejorar la disponibilidad.
- Copia rápida de resultados al portapapeles.

## 🧰 Tecnologías

- **Java 17 o superior** y **Gson 2.12.1** para procesar las tasas recibidas en JSON.
- **ExchangeRate-API** como fuente principal y `open.er-api.com` como respaldo.
- Interfaz web integrada en la aplicación de escritorio y Android WebView en la aplicación móvil.

## 📁 Estructura del repositorio

```text
.
├── CountryCurrencyConverter/
│   └── src/main/
│       ├── org/si3ri/convert/       # Lógica de conversión y aplicación de escritorio
│       └── resources/ui/            # Interfaces de escritorio
├── android-app/
│   ├── src/                         # Actividad Android y puente con la lógica
│   ├── assets/                      # Interfaz de Android
│   └── AndroidManifest.xml          # Configuración y versión mínima de Android
├── LICENSE
└── README.md
```

La distribución de Windows y el APK listos para usar se publican en [Releases](https://github.com/MarioSi3ri/Sistema_Conversor_de_Monedas/releases). El código fuente de cada versión está disponible en este repositorio.

## 👨‍💻 Autor y licencia

Desarrollado por **Mario Si3ri** como evolución del proyecto de conversión de monedas realizado en el programa **ONE - Oracle Next Education**, en colaboración con **Alura LATAM y Oracle**.

Se distribuye bajo la licencia **MIT**. Consulta [LICENSE](LICENSE) para más información.
