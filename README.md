<div align="center">
  <img src="docs/logo.png" width="112" alt="Fietsweer: a gravel bike, pine tree, sun and winding trail">
  <h1>Fietsweer</h1>
  <p><strong>Find the best day for your next cycling adventure.</strong></p>
  <p>A minimalist Android cycling-weather app and home-screen widget.</p>
  <img src="docs/widget-preview.png" width="360" alt="Example of the Fietsweer home-screen widget with illustrative forecast data">
</div>

*Widget preview showing illustrative data, not a live forecast.*

[Download Android APK (v1.9.3)](https://github.com/adjoema-hash/Fietsweer/raw/refs/heads/main/downloads/Fietsweer-1.9.3.apk) · [Nederlandse documentatie](README.nl.md)

## Why Fietsweer?

Fietsweer is Dutch for “cycling weather”. It helps gravel riders, touring cyclists and anyone who loves being outdoors choose the best day to ride. Instead of studying seven weather forecasts, see at a glance which days look promising.

- Seven-day forecast for the rider’s location.
- Four sky-inspired categories: poor, fair, good and top.
- Route flags mark every fully dry day with dry hours still ahead.
- Daytime temperature range, precipitation, wind in Beaufort, wind direction, gusts and sunshine duration.
- Optional hourly rain tolerance for an additional riding interval; wind and temperature remain informational.
- Longest dry period and total remaining dry daylight hours, with one simple timeline and no fixed minimum ride duration.
- A redesigned settings screen, first-launch setup guide and explanations in the menu.
- A home-screen widget that updates periodically, subject to Android’s background scheduling and network availability.
- No account, advertisements or API key needed for personal, non-commercial use.
- Dutch app interface; English and Dutch project documentation.

## How days are rated

Fietsweer rates complete daylight hours by actual dryness.

| Rating | Conditions |
| --- | --- |
| Poor | Less than one quarter of complete daylight hours are dry. |
| Fair | At least one quarter, but not all, of complete daylight hours are dry. |
| Good | Every complete daylight hour is dry. |
| Top | Every complete daylight hour is dry and sunshine is forecast. |

If there are no complete daylight hours, the rating is fair. All good and top days with dry hours still ahead receive a route flag. The summary ranks days by remaining dry hours, then the longest consecutive dry period, then sunshine during remaining dry hours. A fair or poor day can still offer a dry riding opportunity.

Temperature, wind speed and direction, gusts and sunshine remain visible. Wind and temperature do not filter out dry periods. The wind arrow points in the direction the wind blows towards, while the compass abbreviation describes where it comes from. Weather warnings remain visible. Forecasts are not safety advice; check local warnings before riding, especially thunderstorms, ice, extreme temperatures and strong gusts.

## Dry riding time

The longest consecutive dry daylight period and the total remaining dry hours appear under each day. There is one timeline: blue is completely dry, grey is precipitation, and faded segments are elapsed or already-started hours. A dry hour requires 0 mm precipitation and no rain, snow, freezing precipitation or thunderstorm code. Open-Meteo's hourly precipitation sum applies to the preceding hour, so the end-time measurement is used for each interval.

An optional rain tolerance can show a longer additional period with precipitation within your chosen hourly limit. It does not change the dry count, flags, colours or rankings and is off by default. Previous preferences remain stored, but wind and temperature thresholds and the old sunshine threshold no longer determine the rating.

## Install on Android

1. Download [Fietsweer-1.9.3.apk](https://github.com/adjoema-hash/Fietsweer/raw/refs/heads/main/downloads/Fietsweer-1.9.3.apk).
2. Open the downloaded APK on Android 8 (API 26) or later. Android may ask whether to allow installation from the app that opened the file. Only install a release you trust.
3. Open Fietsweer, optionally choose a rain tolerance in the first-launch guide and allow location access; approximate location is sufficient for the forecast.
4. Open the menu and tap **Widget toevoegen**, or add Fietsweer from your launcher's widget picker.
5. Use **Instellingen** to adjust optional rain tolerance and **Locatie-instellingen** for optional background location permission: without it, the widget uses the last available location.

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
# After ./build.sh:
javac -cp "build/classes:$ANDROID_JAR" -d build/test tests/ConsistencyTest.java
java -cp "build/test:build/classes:$ANDROID_JAR" nl.fietsweer.app.ConsistencyTest
```

Version 1.9.3 passed 128 assertions: 105 legacy scoring and riding-time assertions plus 23 new dry-weather consistency assertions. The latter can be compiled with the built app classes and Android SDK jar. APK signing and alignment have been checked; the signing certificate matches the previous public APK. The project has not undergone comprehensive on-device compatibility testing.

[Release notes](downloads/RELEASE-NOTES.md) · [SHA-256 checksums](downloads/SHA256SUMS.txt) · [Source archive](downloads/Fietsweer-1.9.3-broncode.zip)

## License

[MIT](LICENSE). Contributions and improvements are welcome.
