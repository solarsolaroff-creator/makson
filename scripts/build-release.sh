#!/usr/bin/env bash
# One-command signed release build for Maxik.
# Usage: ./scripts/build-release.sh
# Reads signing key from keystore.properties (repo root) or MAXIK_KEYSTORE* env vars.
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"

# --- JDK 17 ---
if [ -z "${JAVA_HOME:-}" ]; then
    for candidate in /usr/lib/jvm/java-17-openjdk /usr/lib/jvm/java-21-openjdk /usr/lib/jvm/java-17-openjdk-amd64; do
        if [ -x "$candidate/bin/java" ]; then
            export JAVA_HOME="$candidate"
            break
        fi
    done
fi
if [ -n "${JAVA_HOME:-}" ]; then
    export PATH="$JAVA_HOME/bin:$PATH"
fi
if ! command -v java >/dev/null 2>&1; then
    echo "Java не найдена. Установите JDK 17." >&2
    exit 1
fi

# --- Android SDK ---
SDK_DIR="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-}}"
if [ -z "$SDK_DIR" ] && [ -f local.properties ]; then
    SDK_DIR="$(grep -E '^sdk\.dir=' local.properties | head -1 | cut -d= -f2- || true)"
fi
if [ -z "$SDK_DIR" ] || [ ! -d "$SDK_DIR" ]; then
    echo "Android SDK не найден. Укажите ANDROID_HOME или sdk.dir в local.properties." >&2
    exit 1
fi

# --- Signing key ---
if [ -z "${MAXIK_KEYSTORE:-}" ] && [ ! -f keystore.properties ]; then
    echo "keystore.properties не найден. Задайте MAXIK_KEYSTORE/MAXIK_KEYSTORE_PASSWORD/MAXIK_KEY_ALIAS/MAXIK_KEY_PASSWORD или создайте keystore.properties." >&2
    exit 1
fi

VERSION="${MAXIK_VERSION_NAME:-1.0.0}"
export MAXIK_VERSION_NAME="$VERSION"

# On aarch64 (e.g. building on a phone) the Maven aapt2 binary is x86_64;
# use the native aapt2 if it is available.
EXTRA_ARGS=()
if [ "$(uname -m)" = "aarch64" ] && [ -x /root/tools/aapt2 ]; then
    EXTRA_ARGS+=("-Pandroid.aapt2FromMavenOverride=/root/tools/aapt2")
fi

./gradlew :composeApp:assembleRelease --console=plain "${EXTRA_ARGS[@]}"

APK="composeApp/build/outputs/apk/release/composeApp-release.apk"
if [ ! -f "$APK" ]; then
    APK="$(ls composeApp/build/outputs/apk/release/*release*.apk 2>/dev/null | head -1 || true)"
fi
if [ -z "$APK" ] || [ ! -f "$APK" ]; then
    echo "APK не найден в composeApp/build/outputs/apk/release/" >&2
    exit 1
fi

mkdir -p dist
OUT="dist/Maxik-${VERSION}.apk"
cp "$APK" "$OUT"

# --- Verify signature if apksigner is available ---
APKSIGNER="$(ls "$SDK_DIR"/build-tools/*/apksigner 2>/dev/null | sort -V | tail -1 || true)"
if [ -n "$APKSIGNER" ] && [ -x "$APKSIGNER" ]; then
    "$APKSIGNER" verify --print-certs "$OUT" | head -5
fi

# --- Also copy to shared Downloads when available ---
DOWNLOAD_DIR="/storage/emulated/0/Download"
if [ -d "$DOWNLOAD_DIR" ] && [ -w "$DOWNLOAD_DIR" ]; then
    cp "$OUT" "$DOWNLOAD_DIR/Maxik-${VERSION}.apk"
    echo "Скопировано: $DOWNLOAD_DIR/Maxik-${VERSION}.apk"
fi

echo
echo "Готово: $OUT"
ls -lh "$OUT"
