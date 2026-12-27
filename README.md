# Clima · Kotlin Multiplatform + Compose Multiplatform

App del tiempo (Android + iOS) con **UI 100 % compartida**. Datos de [Open-Meteo](https://open-meteo.com) (gratis, sin API key).

## Demo

<p align="center">
  <img src="docs/alicante.png" width="30%" alt="El tiempo en Alicante, nublado">
  <img src="docs/tokio.png" width="30%" alt="El tiempo en Tokio, noche despejada">
  <img src="docs/sin-conexion.png" width="30%" alt="Modo sin conexión con los últimos datos guardados">
</p>

Vídeo de la app en funcionamiento: carga inicial, pronóstico, búsqueda de ciudad, actualización y modo sin conexión.

<div align="center">

https://github.com/user-attachments/assets/926f02d0-9b50-4d14-8514-257dd7fa1955

</div>

Si no se reproduce, puedes [descargar el MP4](https://github.com/fedorlit/KmpWeather/raw/main/docs/demo.mp4).

## Cómo ejecutarla
1. Clona el repositorio y ábrelo en Android Studio (Ladybug o superior) → *Open* → carpeta `KmpWeather`. Espera al *Gradle sync*.
2. Selecciona la configuración `composeApp` y pulsa ▶ en un emulador o dispositivo Android.
3. Tests: `./gradlew :composeApp:testDebugUnitTest` (o *Run* sobre `commonTest`).

### iOS
El código (`iosMain`) ya está listo. Falta el contenedor Xcode: genera un proyecto en https://kmp.jetbrains.com
(Android + iOS, "Share UI"), copia su carpeta `iosApp/` junto a `composeApp/` y ejecútalo desde Xcode o Android Studio.
`MainViewController()` ya arranca Koin.

## Arquitectura (MVVM + capas limpias)
```
ui/        Compose (WeatherScreen, WeatherContent) + WeatherViewModel (StateFlow<WeatherUiState>)
domain/    modelos, WeatherRepository (interfaz), casos de uso
data/      WeatherApi (Ktor) · DTOs · mappers · WeatherLocalDataSource (caché) · WeatherRepositoryImpl
di/        módulos Koin (data, domain, presentation) + initKoin()
```
Flujo: `Composable → ViewModel → UseCase → Repository → Api / Caché`. El estado baja como `StateFlow`; los eventos suben como funciones.

## Qué incluye
- **Ktor** (OkHttp en Android, Darwin en iOS), `kotlinx.serialization`, timeouts, logging, `expectSuccess`.
- **Koin 4** para inyección de dependencias y `koinViewModel()`.
- **Caché offline** con multiplatform-settings: sin red se muestran los últimos datos guardados con un aviso.
- **Gestión de errores** tipada (`AppException`: red / servidor / desconocido) con pantalla de reintento.
- **Búsqueda de ciudades** con *debounce* (400 ms) y `collectLatest`; recuerda la última ciudad.
- **Pull-to-refresh**, edge-to-edge, fondo degradado que cambia según clima y hora del día.
- **Tests** comunes: ViewModel (fake repository) y repositorio (Ktor `MockEngine` + caché).

## Siguientes pasos típicos
Geolocalización (expect/actual), favoritos con SQLDelight, unidades °C/°F, Compose Resources para i18n, widgets.
