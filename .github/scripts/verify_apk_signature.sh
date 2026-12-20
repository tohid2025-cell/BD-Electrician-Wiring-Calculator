#!/usr/bin/env bash
set -euo pipefail

APK_PATH="${1:-app-release.apk}"
SHA_FILE="signing/release.keystore.sha256"

if [ ! -f "$APK_PATH" ]; then
  echo "ত্রুটি: APK পাওয়া যায়নি ($APK_PATH) / ERROR: APK not found at $APK_PATH" >&2
  exit 1
fi

if [ ! -f "$SHA_FILE" ]; then
  echo "ত্রুটি: $SHA_FILE পাওয়া যায়নি / ERROR: Missing $SHA_FILE" >&2
  exit 1
fi

SDK_ROOT="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-}}"
APKSIGNER=""
if [ -n "$SDK_ROOT" ] && [ -d "$SDK_ROOT/build-tools" ]; then
  APKSIGNER=$(find "$SDK_ROOT/build-tools" -maxdepth 2 -name apksigner -type f 2>/dev/null | sort -V | tail -n 1 || true)
fi

if [ -n "$APKSIGNER" ] && [ -x "$APKSIGNER" ]; then
  echo "ব্যবহৃত apksigner / Using apksigner: $APKSIGNER"
  CERT_OUT=$("$APKSIGNER" verify --print-certs "$APK_PATH")
  echo "$CERT_OUT"
  ACTUAL_RAW=$(echo "$CERT_OUT" | grep -i 'SHA-256 digest:' | head -n 1 | sed 's/.*SHA-256 digest:[[:space:]]*//')
else
  echo "apksigner পাওয়া যায়নি, keytool ব্যবহার করা হচ্ছে / Falling back to keytool -printcert..."
  CERT_OUT=$(keytool -printcert -jarfile "$APK_PATH")
  ACTUAL_RAW=$(echo "$CERT_OUT" | grep -i 'SHA256:' | head -n 1 | sed 's/.*SHA256:[[:space:]]*//')
fi

EXPECTED_RAW=$(tr -d '[:space:]' < "$SHA_FILE")
ACTUAL_NORM=$(echo "$ACTUAL_RAW" | tr -d ':[:space:]' | tr '[:lower:]' '[:upper:]')
EXPECTED_NORM=$(echo "$EXPECTED_RAW" | tr -d ':[:space:]' | tr '[:lower:]' '[:upper:]')

if [ -z "$ACTUAL_NORM" ] || [ "$ACTUAL_NORM" != "$EXPECTED_NORM" ]; then
  echo "ত্রুটি: APK সিগনেচার SHA-256 মিলছে না! / ERROR: APK signer SHA-256 does not match $SHA_FILE!" >&2
  echo "Expected: $EXPECTED_RAW" >&2
  echo "Actual  : $ACTUAL_RAW" >&2
  exit 1
fi

echo "APK সিগনেচার যাচাই সফল / APK signer SHA-256 verified: $EXPECTED_RAW"
