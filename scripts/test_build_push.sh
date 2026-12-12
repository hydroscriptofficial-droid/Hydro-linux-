#!/data/data/com.termux/files/usr/bin/bash
set -e

VERSION="${1:-0.1.0}"
echo "=== [1/4] Testing Hydro Linux v${VERSION} on Termux ==="
cmake -B build -G Ninja
cmake --build build
ctest --test-dir build --output-on-failure

echo "=== [2/4] Building APK for v${VERSION} ==="
ANDROID_JAR=$(find /data/data/com.termux/files/usr -name "android.jar" | head -n 1)
if [ -z "$ANDROID_JAR" ]; then
    echo "Downloading minimal android-34.jar for Termux APK build..."
    mkdir -p ~/.android-sdk
    curl -L -s "https://raw.githubusercontent.com/Sable/android-platforms/master/android-34/android.jar" -o ~/.android-sdk/android.jar
    ANDROID_JAR=~/.android-sdk/android.jar
fi

rm -rf build_apk && mkdir -p build_apk/gen build_apk/obj build_apk/dex
aapt2 compile --dir android/res -o build_apk/res.zip 2>/dev/null || true
aapt2 link -o build_apk/unaligned.apk \
    --manifest android/AndroidManifest.xml \
    -I "$ANDROID_JAR" \
    --java build_apk/gen

javac -source 1.8 -target 1.8 \
    -bootclasspath "$ANDROID_JAR" \
    -d build_apk/obj \
    $(find android/src build_apk/gen -name "*.java")

d8 --release --lib "$ANDROID_JAR" --output build_apk/dex $(find build_apk/obj -name "*.class")
cp build_apk/unaligned.apk build_apk/unsigned.apk
(cd build_apk/dex && zip -u ../unsigned.apk classes.dex)

if [ ! -f ~/.android-sdk/debug.keystore ]; then
    mkdir -p ~/.android-sdk
    keytool -genkey -v -keystore ~/.android-sdk/debug.keystore \
        -storepass android -alias androiddebugkey -keypass android \
        -keyalg RSA -keysize 2048 -validity 10000 \
        -dname "CN=HydroLinux,O=Hydro,C=TH"
fi

OUT_APK="/sdcard/Download/HydroLinux-v${VERSION}.apk"
apksigner sign --ks ~/.android-sdk/debug.keystore \
    --ks-pass pass:android --key-pass pass:android \
    --out "$OUT_APK" build_apk/unsigned.apk

echo "=== [3/4] APK Ready: $OUT_APK ==="

echo "=== [4/4] Pushing v${VERSION} to GitHub ==="
git add .
git commit -m "Release v${VERSION}: Hydro Linux" || true
git tag -f "v${VERSION}"
git push -u origin main --tags
echo "=== DONE! ติดตั้ง $OUT_APK เพื่อเทสบนเครื่องได้เลย ==="
