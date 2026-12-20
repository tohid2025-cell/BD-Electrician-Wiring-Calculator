#!/usr/bin/env bash
set -euo pipefail

KEYSTORE_FILE="app/release.keystore"
PROPS_FILE="keystore.properties"
SHA_FILE="app/release.keystore.sha256"

for f in "$KEYSTORE_FILE" "$PROPS_FILE" "$SHA_FILE"; do
  if [ ! -f "$f" ]; then
    echo "ত্রুটি: প্রয়োজনীয় ফাইল অনুপস্থিত ($f) / ERROR: Missing required signing file: $f" >&2
    exit 1
  fi
done

STORE_PASS=$(grep -E '^storePassword=' "$PROPS_FILE" | head -n 1 | cut -d= -f2- | tr -d '\r')
KEY_ALIAS=$(grep -E '^keyAlias=' "$PROPS_FILE" | head -n 1 | cut -d= -f2- | tr -d '\r')

if [ -z "$STORE_PASS" ] || [ -z "$KEY_ALIAS" ]; then
  echo "ত্রুটি: keystore.properties এ storePassword বা keyAlias নেই / ERROR: Missing storePassword or keyAlias in $PROPS_FILE" >&2
  exit 1
fi

ACTUAL_RAW=$(keytool -list -v -keystore "$KEYSTORE_FILE" -storepass "$STORE_PASS" -alias "$KEY_ALIAS" \
  | grep -i 'SHA256:' | head -n 1 | sed 's/.*SHA256:[[:space:]]*//')
EXPECTED_RAW=$(tr -d '[:space:]' < "$SHA_FILE")

ACTUAL_NORM=$(echo "$ACTUAL_RAW" | tr -d ':[:space:]' | tr '[:lower:]' '[:upper:]')
EXPECTED_NORM=$(echo "$EXPECTED_RAW" | tr -d ':[:space:]' | tr '[:lower:]' '[:upper:]')

if [ -z "$ACTUAL_NORM" ] || [ "$ACTUAL_NORM" != "$EXPECTED_NORM" ]; then
  echo "ত্রুটি: কীস্টোর SHA-256 ফিঙ্গারপ্রিন্ট মিলছে না! / ERROR: Keystore SHA-256 fingerprint mismatch!" >&2
  echo "Expected: $EXPECTED_RAW" >&2
  echo "Actual  : $ACTUAL_RAW" >&2
  exit 1
fi

echo "কীস্টোর যাচাই সফল / Keystore SHA-256 verified: $ACTUAL_RAW"
