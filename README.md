# Meteo — a native Android weather app

A small but production-shaped **weather app** built with **Kotlin** and **Jetpack Compose**.
Search for any city and see current conditions plus a 7-day forecast; the last-viewed
location is cached with **Room** so the app opens on it instantly, even offline.

Weather data comes from the free [Open-Meteo](https://open-meteo.com) API (no API key).

## Highlights

- **100% Kotlin + Jetpack Compose** (Material 3, dynamic color, light/dark).
- **MVVM** with **ViewModel** + `StateFlow`, unidirectional data flow, stateless composables.
- **Navigation Compose** — weather ↔ search destinations sharing one ViewModel.
- **Room** offline cache of the last-viewed location.
- **Retrofit + OkHttp + kotlinx.serialization** + Kotlin **coroutines/Flow** networking.
- Clean **layered architecture** (`data` / `domain` / `ui`) with a repository abstraction.
- **Unit tests** for the ViewModel (fake repository, `coroutines-test`) and the WMO
  weather-code mapper.
- Lightweight **manual DI** (`AppContainer`) — easy to swap for Hilt.

## Architecture

```
ui/            Compose screens, theme, WeatherViewModel (MVVM)
 └─ weather/   main forecast screen + UI state
 └─ search/    city search screen
domain/        framework-free models + WeatherRepository interface
data/
 ├─ remote/    Retrofit OpenMeteoApi + DTOs
 ├─ local/     Room database, DAO, cached entity
 └─ repository WeatherRepositoryImpl + mappers
di/            AppContainer (manual dependency graph)
```

The `domain` layer knows nothing about Android, Retrofit or Room, so business logic and the
`WeatherViewModel` are tested with plain JUnit.

## Run it

**Requirements:** Android Studio (JDK 17+), Android SDK 35.

```bash
git clone https://github.com/Erendenizkusu/meteo.git
cd meteo
./gradlew :app:testDebugUnitTest   # run unit tests
./gradlew :app:assembleDebug       # build the debug APK
```

Then open in Android Studio and run on an emulator or device.

## Screenshots

<p align="center">
  <img src="screenshots/03_weather.png" width="30%" alt="Weather forecast screen" />
  &nbsp;
  <img src="screenshots/02_search.png" width="30%" alt="City search screen" />
  &nbsp;
  <img src="screenshots/01_empty.png" width="30%" alt="Empty state" />
</p>

## Tech stack

`Kotlin` · `Jetpack Compose (Material 3)` · `MVVM` · `ViewModel` · `Navigation` · `Room` ·
`Retrofit` · `OkHttp` · `kotlinx.serialization` · `Coroutines / Flow` · `JUnit`

---

_Built as a focused demo of a native Android (Kotlin/Compose) stack._
