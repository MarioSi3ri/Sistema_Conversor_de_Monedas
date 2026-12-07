# 💱 Sistema Conversor de Monedas

<p align="center">Convierte divisas desde Windows, Android o la terminal.</p>

<p align="center">
  <a href="https://www.java.com/"><img src="https://img.shields.io/badge/Java-17%2B-orange?logo=openjdk&logoColor=white" alt="Java 17 o superior"></a>
  <a href="https://developer.android.com/"><img src="https://img.shields.io/badge/Android-7.0%2B-3DDC84?logo=android&logoColor=white" alt="Android 7.0 o superior"></a>
  <a href="https://github.com/MarioSi3ri/Sistema_Conversor_de_Monedas/releases"><img src="https://img.shields.io/badge/Platform-Windows-0078D6?logo=windows&logoColor=white" alt="Aplicación de escritorio para Windows"></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-MIT-yellow.svg" alt="Licencia MIT"></a>
</p>

## 📄 Descripción

Aplicación de conversión de divisas desarrollada en <strong>Java</strong>. El proyecto conserva su versión interactiva de terminal y también incluye aplicaciones con interfaz gráfica para <strong>Windows</strong> y <strong>Android</strong>. Consulta tasas de cambio en línea y permite convertir seis divisas desde la consola o buscar entre más de 160 monedas en las aplicaciones gráficas.

El proyecto comenzó como parte del Grupo 6 (**G6**) del programa **ONE - Oracle Next Education**, en colaboración con **Alura LATAM y Oracle**.

## 📦 Descargar las aplicaciones gráficas

La versión publicada más reciente es **v2026.1.0**. Los archivos ejecutables y las notas de versión están disponibles en [Releases](https://github.com/MarioSi3ri/Sistema_Conversor_de_Monedas/releases/tag/v2026.1.0):

- **Windows:** [Descargar ConversorGlass.exe](https://github.com/MarioSi3ri/Sistema_Conversor_de_Monedas/releases/download/v2026.1.0/ConversorGlass.exe)
- **Android:** [Descargar ConversorGlass.apk](https://github.com/MarioSi3ri/Sistema_Conversor_de_Monedas/releases/download/v2026.1.0/ConversorGlass.apk)
- [Ver todas las versiones](https://github.com/MarioSi3ri/Sistema_Conversor_de_Monedas/releases)

### Requisitos para las aplicaciones gráficas

- **Windows:** Java 17 o superior. Microsoft Edge o Google Chrome es recomendado para abrir la aplicación como ventana de escritorio.
- **Android:** Android 7.0 (API 24) o superior. Al instalar el APK, Android puede solicitar permiso para instalar aplicaciones desde esa fuente.
- Se requiere conexión a Internet para consultar las tasas actuales. La aplicación gráfica conserva tasas en caché como respaldo si no puede conectarse a los servicios de cambio.

## 📸 Capturas ilustrativas de las aplicaciones

### Windows 11
<p align="center">
  <img width="956" height="506" alt="conversor" src="https://github.com/user-attachments/assets/075a2d2e-6cf0-4754-9909-0fcc154fdc4e" />
</p>
<p align="center">
  <em>Imagen ilustrativa del programa de Conversión de monedas para Windows 11.</em>
</p>

### Android +7
<p align="center">
  <img width="350" alt="5010" src="https://github.com/user-attachments/assets/a085ccb0-7908-4d73-9c93-334ac4e4540e" />
</p>
<p align="center">
  <em>Imagen ilustrativa del programa de Conversión de monedas para Android.</em>
</p>

## 🖥️ Ejecutar la versión de terminal

La aplicación de consola sigue disponible en el código fuente. Necesitas **JDK 17 o superior** y una conexión a Internet. El repositorio incluye Gson en `CountryCurrencyConverter/lib`, así que no hace falta descargar esa dependencia por separado.

### Linux o macOS

```bash
git clone https://github.com/MarioSi3ri/Sistema_Conversor_de_Monedas.git
cd Sistema_Conversor_de_Monedas/CountryCurrencyConverter
mkdir -p out
javac -cp "lib/*" -d out $(find src/main/org -name "*.java" ! -path "*/ui/*")
java -cp "out:lib/*" main.org.si3ri.convert.BackendCurrencyConverter
```

### Windows PowerShell

```powershell
git clone https://github.com/MarioSi3ri/Sistema_Conversor_de_Monedas.git
Set-Location Sistema_Conversor_de_Monedas/CountryCurrencyConverter
New-Item -ItemType Directory -Force out | Out-Null
$sources = Get-ChildItem -Path src/main/org -Recurse -Filter *.java | Where-Object { $_.FullName -notmatch '[\\/]ui[\\/]' } | ForEach-Object { $_.FullName }
javac -cp "lib/*" -d out $sources
java -cp "out;lib/*" main.org.si3ri.convert.BackendCurrencyConverter
```

Sigue las indicaciones de la consola: elige una moneda de origen y otra de destino ingresando sus números, escribe el monto y decide si quieres realizar otra conversión.

| Opción | Código | Moneda |
|:------:|:------:|--------|
| 1 | `USD` | Dólar estadounidense |
| 2 | `EUR` | Euro |
| 3 | `BRL` | Real brasileño |
| 4 | `COP` | Peso colombiano |
| 5 | `ARS` | Peso argentino |
| 6 | `MXN` | Peso mexicano |

## ✨ Funcionalidades

### Terminal

- Consulta las tasas actuales y realiza conversiones entre las seis divisas disponibles.
- Menú interactivo, validación de opciones y montos, y hasta tres intentos para entradas inválidas.
- Permite realizar varias conversiones durante una misma ejecución y evita convertir una moneda a sí misma.

### Windows y Android

- Conversión bidireccional instantánea, con búsqueda de más de 160 monedas y accesos rápidos a `USD`, `EUR`, `BRL`, `COP`, `ARS` y `MXN`.
- Tasas del día, montos rápidos, historial reciente y copia de resultados al portapapeles.
- Temas claro y oscuro; interfaz de escritorio inspirada en Windows 11 e interfaz Android con diseño translúcido.
- Actualización manual y caché de tasas de 15 minutos con indicador de estado.
- ExchangeRate-API como servicio principal y `open.er-api.com` como respaldo.

## 🛠️ Tecnologías

- **Java 17 o superior:** lenguaje de las aplicaciones de terminal y escritorio.
- **Gson 2.12.1:** análisis de las respuestas JSON de las API de tasas.
- **Java HttpClient:** solicitudes HTTP desde el servicio de conversión.
- **Java HttpServer:** servidor local que conecta la aplicación de escritorio con su interfaz.
- **HTML, CSS y JavaScript:** construcción de las interfaces gráficas.
- **Android SDK y Android WebView:** integración de la interfaz y las funciones nativas de la aplicación Android (compatible con Android 7.0 / API 24 en adelante).
- **ExchangeRate-API** y **open.er-api.com:** fuente principal y servicio de respaldo para los tipos de cambio.
- **IntelliJ IDEA:** entorno de desarrollo opcional; el repositorio no incluye configuración de Maven o Gradle.

## 📁 Estructura del repositorio

```text
Sistema_Conversor_de_Monedas/
├── .idea/                                  # Configuración del proyecto en IntelliJ IDEA
├── CountryCurrencyConverter/
│   ├── lib/                                # Gson y dependencias incluidas
│   ├── src/main/org/si3ri/convert/
│   │   ├── BackendCurrencyConverter.java   # Aplicación interactiva de terminal
│   │   ├── exception/                      # Excepciones de consulta
│   │   ├── model/                          # Modelos de monedas y tasas
│   │   ├── service/                        # Consultas y servicios de cambio
│   │   └── ui/                             # Aplicación de escritorio
│   ├── src/main/resources/ui/              # Interfaces gráficas de escritorio
│   └── src/main/test/                      # Pruebas existentes
├── android-app/
│   ├── assets/                             # Interfaz de Android
│   ├── res/                                # Recursos y estilos
│   ├── src/com/si3ri/conversorglass/       # Actividad y puente Android
│   └── AndroidManifest.xml                 # Configuración y versión mínima
├── LICENSE
└── README.md
```

## 🧩 Componentes principales

- **`BackendCurrencyConverter`**: punto de entrada y flujo de interacción de la versión de terminal.
- **`QueryCurrencyChange`**: consulta las tasas para la aplicación de terminal.
- **`CurrencyRateService`**: obtiene y almacena tasas con caché local para la aplicación gráfica.
- **`GlassDesktopApp`**: inicia la interfaz de escritorio y conecta la interfaz con el servicio de tasas.
- **`MainActivity` y `CurrencyBridge`**: integran la interfaz Android con las funciones nativas.

## 🧪 Pruebas

El repositorio incluye pruebas iniciales en `CountryCurrencyConverter/src/main/test/org/si3ri/convert/BackendCurrencyConverterTests.java`. No se incluye una configuración de Maven o Gradle ni un framework de pruebas automatizadas.

## 📄 Licencia

El código de este proyecto se distribuye bajo la **Licencia MIT**. Consulta el archivo [LICENSE](LICENSE) para conocer las condiciones completas de uso, modificación y distribución.

## 👤 Autor

**Mario Sierra Neri**

- GitHub: [@MarioSi3ri](https://github.com/MarioSi3ri)

---

<p align="center">
⭐ Si este proyecto te resulta útil, considera darle una estrella al repositorio.
</p>
