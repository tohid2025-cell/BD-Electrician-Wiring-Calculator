#!/usr/bin/env bash
set -euo pipefail

B64_FILE="signing/release.keystore.b64"
PROPS_FILE="signing/keystore.properties"
OUT_FILE="app/release.keystore"

for f in "$B64_FILE" "$PROPS_FILE"; do
  if [ ! -f "$f" ]; then
    echo "ত্রুটি: প্লেইন-টেক্সট সাইনিং ফাইল অনুপস্থিত ($f) / ERROR: Missing plain-text signing file: $f" >&2
    exit 1
  fi
done

STORE_PATH=$(grep -E '^storeFile=' "$PROPS_FILE" | head -n 1 | cut -d= -f2- | tr -d '\r' | xargs || true)
if [ -n "$STORE_PATH" ]; then
  OUT_FILE="$STORE_PATH"
fi

mkdir -p "$(dirname "$OUT_FILE")"

# Decode base64 safely (ignore whitespace/CRLF across platforms)
tr -d '[:space:]' < "$B64_FILE" | base64 --decode > "$OUT_FILE"

if [ ! -s "$OUT_FILE" ]; then
  echo "ত্রুটি: ডিকোড করা কীস্টোর খালি ($OUT_FILE) / ERROR: Decoded keystore is empty: $OUT_FILE" >&2
  exit 1
fi

echo "প্লেইন-টেক্সট কীস্টোর ডিকোড সফল / Decoded $B64_FILE -> $OUT_FILE ($(wc -c < "$OUT_FILE") bytes)"
