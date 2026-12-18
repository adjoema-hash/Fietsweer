<div align="center">
  <img src="docs/logo.png" width="112" alt="Fietsweer: a gravel bike, pine tree, sun and winding trail">
  <h1>Fietsweer</h1>
  <p><strong>Find the best day for your next cycling adventure.</strong></p>
  <p>A minimalist Android cycling-weather app and home-screen widget.</p>
  <img src="docs/widget-preview.png" width="360" alt="Example of the Fietsweer home-screen widget with illustrative forecast data">
</div>

*Widget preview showing illustrative data, not a live forecast.*

[Download Android APK (v1.9.1)](https://github.com/adjoema-hash/Fietsweer/raw/refs/heads/main/downloads/Fietsweer-1.9.1.apk) · [Nederlandse documentatie](README.nl.md)

## Why Fietsweer?

Fietsweer is Dutch for “cycling weather”. It helps gravel riders, touring cyclists and anyone who loves being outdoors choose the best day to ride. Instead of studying seven weather forecasts, see at a glance which days look promising.

- Seven-day forecast for the rider’s location.
- Four sky-inspired categories: poor, fair, good and top.
- A small route flag identifies the best day.
- Daytime temperature range, precipitation, wind in Beaufort, wind direction, gusts and sunshine duration.
- Independently adjustable wind, hourly rain, sunshine and optional temperature preferences.
- Best riding time each day, with a simple daylight timeline and no fixed minimum ride duration.
- A redesigned settings screen, first-launch setup guide and explanations in the menu.
- A home-screen widget that updates periodically, subject to Android’s background scheduling and network availability.
- No account, advertisements or API key needed for personal, non-commercial use.
- Dutch app interface; English and Dutch project documentation.

## How days are rated

Fietsweer rates each complete daylight hour against the enabled wind, hourly precipitation and temperature criteria. The least favourable enabled criterion determines the hour's rating. Sunshine can promote a good day to a top day.

| Rating | Default conditions |
| --- | --- |
| Poor | More than half the complete daylight hours are poor. Default poor hourly limits: wind of 6 Bft or above, or at least 0.6 mm/h of precipitation. |
| Fair | All other days that are neither poor nor good. |
| Good | More than half the complete daylight hours are good. Default good hourly limits: wind at or below 3 Bft and precipitation at or below 0.1 mm/h. |
| Top | A good day with at least two hours of sunshine during good hours (adjustable). |

The limits are personal. Wind, rain, sunshine and temperature can be switched on or off individually; temperature is off by default. When sunshine is switched off, no separate top days are designated. Freezing precipitation, snowfall, thunderstorm codes and 8+ Bft are excluded regardless of preferences. Weather warnings remain visible.

The best day is chosen from the highest category. Among top days, more sunshine during good hours wins; otherwise the proportion of good hours is prioritised, followed by enabled weather factors. When no day is good or top, the app offers a light-hearted Watopia message.

Displayed daytime totals, temperature range and wind strength remain visible even if the corresponding preference is disabled. The wind strength is the highest ordinary forecast wind speed during daylight; gusts are reported separately. The arrow shows the direction the wind blows towards, while the compass abbreviation describes where it comes from.

Forecasts are estimates, not safety advice. Check local warnings and changing conditions before riding, especially thunderstorms, ice, extreme temperatures and strong gusts.

## Best riding time

Each day shows the longest consecutive period of good complete daylight hours, wind strength and sunshine. No fixed minimum ride duration is required. The same personal hourly rain threshold is used for both the day rating and the recommended riding time. A period meeting the rain limit can include light rain; at 0.0 mm/h, only fully dry hours qualify when rain is enabled. Open-Meteo's hourly precipitation sum applies to the preceding hour, so the end-time measurement is used for each interval. Past and already-started hours are excluded from the recommended riding time.

The timeline is blue for hours within your rain threshold and grey for hours outside it. With the rain preference disabled, blue represents dry hours only. The legend is under **Uitleg & gegevensbron** in the menu. A good riding time can occur even on a fair or poor day.

## Install on Android

1. Download [Fietsweer-1.9.1.apk](https://github.com/adjoema-hash/Fietsweer/raw/refs/heads/main/downloads/Fietsweer-1.9.1.apk).
2. Open the downloaded APK on Android 8 (API 26) or later. Android may ask whether to allow installation from the app that opened the file. Only install a release you trust.
3. Open Fietsweer, choose your weather preferences in the first-launch guide and allow location access; approximate location is sufficient for the forecast.
4. Open the menu and tap **Widget toevoegen**, or add Fietsweer from your launcher's widget picker.
5. Use **Instellingen** to adjust your criteria and **Locatie-instellingen** for optional background location permission: without it, the widget uses the last available location.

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
javac -d build/test src/nl/fietsweer/app/{Scoring,RideWindow,WeatherRules}.java tests/{ScoringTest,RideWindowTest,WeatherRulesTest}.java
java -cp build/test nl.fietsweer.app.ScoringTest
java -cp build/test nl.fietsweer.app.RideWindowTest
java -cp build/test nl.fietsweer.app.WeatherRulesTest
```

Version 1.9.1 passed all 105 scoring, riding-time and personal weather-rule assertions. APK signing and alignment have been checked; the signing certificate matches the previous public APK. The project has not undergone comprehensive on-device compatibility testing.

[Release notes](downloads/RELEASE-NOTES.md) · [SHA-256 checksums](downloads/SHA256SUMS.txt) · [Source archive](downloads/Fietsweer-1.9.1-broncode.zip)

## License

[MIT](LICENSE). Contributions and improvements are welcome.
