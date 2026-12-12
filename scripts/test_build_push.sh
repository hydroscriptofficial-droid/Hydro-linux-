#!/data/data/com.termux/files/usr/bin/bash
set -e

VERSION="${1:-0.2.0}"
echo "=== [1/2] Testing Hydro Linux v${VERSION} on Termux (Mandatory Pre-Push Check) ==="
cmake -B build -G Ninja
cmake --build build
ctest --test-dir build --output-on-failure

echo "=== [2/2] Pushing to GitHub to Trigger APK Workflow ==="
git add .
git commit -m "Release v${VERSION}: Trigger GitHub Actions APK workflow" || true
git tag -f "v${VERSION}"
git push -u origin main --tags

echo "=== DONE! GitHub Actions is building HydroLinux-v${VERSION}.apk ==="
echo "Check progress: https://github.com/hydroscriptofficial-droid/Hydro-linux-/actions"
