#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
: "${ANDROID_JAR:?Set ANDROID_JAR to the Android 35 platform android.jar}"
: "${BUILD_TOOLS:?Set BUILD_TOOLS to the Android build-tools directory}"
mkdir -p build/gen build/classes build/dex
"$BUILD_TOOLS/aapt2" compile --dir res -o build/res.zip
"$BUILD_TOOLS/aapt2" link -I "$ANDROID_JAR" --manifest AndroidManifest.xml --java build/gen -o build/unsigned.apk build/res.zip
if command -v javac >/dev/null; then
 javac -source 8 -target 8 -encoding UTF-8 -classpath "$ANDROID_JAR" -d build/classes $(find src build/gen -name '*.java')
else
 : "${ECJ_JAR:?Set ECJ_JAR when javac is unavailable}"
 java -jar "$ECJ_JAR" -1.8 -encoding UTF-8 -bootclasspath "$ANDROID_JAR:$BUILD_TOOLS/core-lambda-stubs.jar" -classpath "$ANDROID_JAR" -d build/classes $(find src build/gen -name '*.java')
fi
"$BUILD_TOOLS/d8" --min-api 26 --lib "$ANDROID_JAR" --output build/dex $(find build/classes -name '*.class')
(cd build/dex && zip -q -j ../unsigned.apk classes.dex)
"$BUILD_TOOLS/zipalign" -f -p 4 build/unsigned.apk build/aligned.apk
if [[ ! -f build/fietsweer.keystore ]]; then keytool -genkeypair -keystore build/fietsweer.keystore -storepass fietsweer-local -keypass fietsweer-local -alias fietsweer -dname "CN=Fietsweer" -keyalg RSA -keysize 2048 -validity 10000; fi
"$BUILD_TOOLS/apksigner" sign --ks build/fietsweer.keystore --ks-key-alias fietsweer --ks-pass pass:fietsweer-local --key-pass pass:fietsweer-local --v1-signing-enabled true --v2-signing-enabled true --v3-signing-enabled true --out build/Fietsweer.apk build/aligned.apk
"$BUILD_TOOLS/apksigner" verify --verbose --print-certs build/Fietsweer.apk
