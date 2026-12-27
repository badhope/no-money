#!/usr/bin/env bash
# 没钱 No Money Android APK 构建脚本（零第三方依赖，仅用 Android SDK build-tools 35.0.0 + JDK 11）
# 原生 Android 版（Java + 原生 View + Canvas 纸墨办事桌，无 WebView）；数据由 scripts/export-android-native-data.ts 导出到 assets/data。
# 用法：NOMONEY_KS=/path/nomoney-android-release.keystore NOMONEY_KS_PASS=$(cat /path/nomoney-android-release.pass) \
#       ./android/build_apk.sh [输出apk路径]
set -euo pipefail
ORIG_PWD="$PWD"
cd "$(dirname "$0")"

SDK="${ANDROID_HOME:-$HOME/Android/Sdk}"
BT="${ANDROID_SDK_BUILD_TOOLS:-$SDK/build-tools/35.0.0}"
PLATFORM="${ANDROID_SDK_PLATFORM:-$SDK/platforms/android-35/android.jar}"
OUT="${1:-$PWD/../releases/0.1.27/NoMoney_0.4.0_android.apk}"
case "$OUT" in /*) ;; *) OUT="$ORIG_PWD/$OUT" ;; esac

if [ -z "${NOMONEY_KS:-}" ] || [ -z "${NOMONEY_KS_PASS:-}" ]; then
  echo "需要设置 NOMONEY_KS（签名 keystore 路径）与 NOMONEY_KS_PASS（签名密码）；别名可选用 NOMONEY_KS_ALIAS（默认 nomoney）" >&2
  exit 1
fi
[ -f "$BT/aapt2" ] || { echo "找不到 $BT/aapt2" >&2; exit 1; }
[ -f "$PLATFORM" ] || { echo "找不到 $PLATFORM" >&2; exit 1; }
[ -f "$PWD/assets/data/app-data.json" ] || { echo "缺少 assets/data/app-data.json；请先执行 npx tsx scripts/export-android-native-data.ts" >&2; exit 1; }
[ -d "$PWD/assets/textures/first-lesson" ] || { echo "缺少 assets/textures/first-lesson 贴图" >&2; exit 1; }
[ -f "$NOMONEY_KS" ] || { echo "找不到签名 keystore：$NOMONEY_KS" >&2; exit 1; }

mkdir -p "$(dirname "$OUT")"
rm -rf build
mkdir -p build/gen build/classes build/dex

echo "[1/6] aapt2 compile/link（含原生数据与贴图 assets）"
"$BT/aapt2" compile --dir res -o build/res.zip
"$BT/aapt2" link -o build/app-unsigned.apk \
  -I "$PLATFORM" \
  --manifest AndroidManifest.xml \
  -R build/res.zip \
  -A assets \
  --java build/gen \
  --auto-add-overlay

echo "[2/6] compile java"
find src build/gen -name '*.java' > build/sources.txt
if command -v javac >/dev/null 2>&1; then
  javac -encoding UTF-8 -source 8 -target 8 -Xlint:-options \
    -bootclasspath "$PLATFORM" \
    -d build/classes \
    @build/sources.txt
else
  [ -n "${ECJ_JAR:-}" ] || { echo "缺少 javac，也未设置 ECJ_JAR（指向 Eclipse ECJ jar）" >&2; exit 1; }
  # ECJ 在 Android bootclasspath 下编译 lambda 需要 LambdaMetafactory 桩（仅编译期用；d8 负责脱糖）
  ECJ_BOOT="$PLATFORM"
  [ -f "$PWD/ecj-jdk-stub.jar" ] && ECJ_BOOT="$PLATFORM:$PWD/ecj-jdk-stub.jar"
  java -jar "$ECJ_JAR" -source 8 -target 8 -bootclasspath "$ECJ_BOOT" -encoding UTF-8 -nowarn \
    -d build/classes \
    @build/sources.txt
fi

echo "[3/6] d8"
find build/classes -name '*.class' > build/classes.txt
"$BT/d8" --release --lib "$PLATFORM" --min-api 26 \
  --output build/dex \
  @build/classes.txt

echo "[4/6] package classes.dex"
( cd build/dex && zip -qj ../app-unsigned.apk classes.dex )

echo "[5/6] zipalign"
"$BT/zipalign" -f -p 4 build/app-unsigned.apk build/app-aligned.apk

echo "[6/6] apksigner sign + verify"
"$BT/apksigner" sign \
  --ks "$NOMONEY_KS" \
  --ks-key-alias "${NOMONEY_KS_ALIAS:-nomoney}" \
  --ks-pass env:NOMONEY_KS_PASS \
  --key-pass env:NOMONEY_KS_PASS \
  --v4-signing-enabled false \
  --out "$OUT" \
  build/app-aligned.apk
"$BT/apksigner" verify --verbose --print-certs "$OUT"
"$BT/aapt2" dump badging "$OUT" | sed -n '1,4p'
ls -lh "$OUT"
sha256sum "$OUT"
echo "APK 输出：$OUT"
