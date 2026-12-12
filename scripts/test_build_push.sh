#!/data/data/com.termux/files/usr/bin/bash
set -e

VERSION="${1:-0.2.0}"
echo "=== [1/4] Testing Hydro Linux v${VERSION} on Termux ==="
cmake -B build -G Ninja
cmake --build build
ctest --test-dir build --output-on-failure

echo "=== [2/4] Building APK for v${VERSION} ==="
ANDROID_JAR=$(find /data/data/com.termux/files/usr -name "android.jar" | head -n 1)
if [ -z "$ANDROID_JAR" ]; then
    mkdir -p ~/.android-sdk
    if [ ! -f ~/.android-sdk/android.jar ]; then
        curl -L -s "https://raw.githubusercontent.com/Sable/android-platforms/master/android-34/android.jar" -o ~/.android-sdk/android.jar
    fi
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
(cd build_apk/dex && zip -u ../unsigned.apk classes.dex >/dev/null)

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

echo "=== [4/4] Pushing Code & Uploading APK to GitHub Releases ==="
git add .
git commit -m "Release v${VERSION}: Live Terminal & Real .deb Installer" || true
git tag -f "v${VERSION}"
git push -u origin main --tags

if command -v gh >/dev/null 2>&1; then
    gh release delete "v${VERSION}" -y 2>/dev/null || true
    gh release create "v${VERSION}" "$OUT_APK" \
        --title "Hydro Linux v${VERSION}" \
        --notes "Hydro Linux v${VERSION} APK (Tested on Termux before release). Max RAM Cap: 4096 MB."
    echo "=== APK Uploaded to GitHub Releases: https://github.com/hydroscriptofficial-droid/Hydro-linux-/releases/tag/v${VERSION} ==="
else
    echo "Warning: 'gh' CLI not found. Run 'pkg install gh && gh auth login' to attach APK to GitHub Releases."
fi
