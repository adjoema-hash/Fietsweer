<div align="center">
  <img src="docs/logo.png" width="112" alt="Fietsweer: a gravel bike, pine tree, sun and winding trail">
  <h1>Fietsweer</h1>
  <p><strong>Find the best day for your next cycling adventure.</strong></p>
  <p>A minimalist Android cycling-weather app and home-screen widget.</p>
  <img src="docs/widget-preview.png" width="360" alt="Example of the Fietsweer home-screen widget with illustrative forecast data">
</div>

*Widget preview showing illustrative data, not a live forecast.*

[Download Android APK (v1.7.1)](https://github.com/adjoema-hash/Fietsweer/raw/refs/heads/main/downloads/Fietsweer-1.7.1.apk) · [Nederlandse documentatie](README.nl.md)

## Why Fietsweer?

Fietsweer is Dutch for “cycling weather”. It helps gravel riders, touring cyclists and anyone who loves being outdoors choose the best day to ride. Instead of studying seven weather forecasts, see at a glance which days look promising.

- Seven-day forecast for the rider’s location.
- Four sky-inspired categories: poor, fair, good and top.
- A gravel-bike marker identifies the best day.
- Daytime temperature range, precipitation, wind in Beaufort, wind direction, gusts and sunshine duration.
- Personal thresholds for wind, rain and sunshine.
- Daily dry cycling windows with a configurable minimum ride duration (1–8 hours, default 3), including a simple daylight timeline.
- A home-screen widget that updates periodically, subject to Android’s background scheduling and network availability.
- No account, advertisements or API key needed for personal, non-commercial use.
- Dutch app interface; English and Dutch project documentation.

## How days are rated

The calculation uses the forecast hours with daylight. The following defaults can be adjusted as indicated:

| Rating | Default conditions |
| --- | --- |
| Poor | More than 2 mm of precipitation (adjustable) or wind of 6 Bft or higher |
| Fair | At least 0.1 mm of precipitation, or wind above your preferred limit (default 3 Bft) but below 6 Bft, unless rated poor |
| Good | Less than 0.1 mm of precipitation and wind at or below your preferred limit |
| Top | A good day with at least two hours of sunshine (adjustable) |

The best day is chosen from the highest category. Among top days, the sunniest day wins, then lower wind. For other equal categories, the ranking favours less rain, less wind and more sun. Wind strength is calculated from the maximum ordinary forecast wind speed during daylight; gusts are reported separately. The arrow shows the direction the wind blows towards, while the compass abbreviation describes where it comes from.

Forecasts are estimates, not safety advice. Check local warnings and changing conditions before riding, especially thunderstorms, ice, extreme temperatures and strong gusts.

## Dry riding windows

Each day shows a forecast dry interval and its wind strength and sunshine. Fietsweer uses complete, consecutive daylight hours with zero precipitation and no precipitation or thunderstorm weather code. Open-Meteo's hourly precipitation sum applies to the preceding hour, so the end-time measurement is used for each interval. Past and already-started hours are excluded.

The longest dry interval that meets your minimum ride duration and maximum wind limit is preferred. Equal-length intervals are ordered by more sunshine, less wind, then earlier departure. If no interval meets both preferences, the longest dry interval is shown with a short-duration or above-wind-limit notice. The detailed day cards contain a two-colour hourly timeline (blue for dry, grey for precipitation); widget detail rows display dry hours when space permits. Whole-day weather ratings and best-day selection are unchanged. This is a forecast, not a guarantee of safe or dry conditions.

## Install on Android

1. Download [Fietsweer-1.7.1.apk](https://github.com/adjoema-hash/Fietsweer/raw/refs/heads/main/downloads/Fietsweer-1.7.1.apk).
2. Open the downloaded APK on Android 8 (API 26) or later. Android may ask whether to allow installation from the app that opened the file. Only install a release you trust.
3. Open Fietsweer and allow location access; approximate location is sufficient for the forecast.
4. Tap **Widget toevoegen**, or add Fietsweer from your launcher's widget picker.
5. Use the settings button to adjust the rating thresholds. Background location permission is optional: without it, the widget uses the last available location.

## Privacy and weather data

Fietsweer does not require an account or include advertising or analytics libraries. The application stores the latest forecast and location locally. It rounds coordinates to two decimal places before sending them to [Open-Meteo](https://open-meteo.com/) over HTTPS. Android's Geocoder can be used to resolve a place name. When background location is allowed, the widget can update the location while the app is closed, subject to Android limits.

Weather data is provided by Open-Meteo, licensed under [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/). The public API is intended for non-commercial usage within its limits; review [Open-Meteo's terms and pricing](https://open-meteo.com/en/pricing) before using it commercially or at scale. The project software's MIT license does not replace third-party data or service terms.

## Build from source

Requirements: a JDK (17+ recommended), Android SDK Platform 35, Android SDK Build Tools 35 or compatible, `zip`, and Bash.

```bash
export ANDROID_JAR="$ANDROID_HOME/platforms/android-35/android.jar"
export BUILD_TOOLS="$ANDROID_HOME/build-tools/35.0.0"
./build.sh
```

The APK is written to `build/Fietsweer.apk`. The build script generates a local development signing key if none exists. It uses that key for subsequent local builds. The private key used to sign the published APK is intentionally not included; independently signed builds cannot be installed over the official release without uninstalling it first. Never commit your own signing keys.

Run the standalone scoring tests:

```bash
mkdir -p build/test
javac -d build/test src/nl/fietsweer/app/{Scoring,RideWindow}.java tests/{ScoringTest,RideWindowTest}.java
java -cp build/test nl.fietsweer.app.ScoringTest
java -cp build/test nl.fietsweer.app.RideWindowTest
```

Version 1.7.1 retains the existing scoring logic (26 assertions) and adds 21 dry-window assertions, including daylight, precipitation timing, wind, duration, and past-hour handling. APK signing and alignment have been checked. The project has not undergone comprehensive device compatibility testing.

## License

[MIT](LICENSE). Contributions and improvements are welcome.
