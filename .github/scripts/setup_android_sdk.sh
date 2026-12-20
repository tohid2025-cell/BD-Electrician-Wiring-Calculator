#!/usr/bin/env bash
set -euo pipefail

SDK_ROOT="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-}}"
if [ -z "$SDK_ROOT" ] || [ ! -d "$SDK_ROOT" ]; then
  echo "Android SDK পাওয়া যায়নি / ANDROID_HOME is not set or does not exist." >&2
  echo "Android SDK setup failed. Check the sdkmanager output above." >&2
  exit 1
fi

SDKMANAGER="$SDK_ROOT/cmdline-tools/latest/bin/sdkmanager"
if [ ! -x "$SDKMANAGER" ]; then
  FIRST_DIR=$(find "$SDK_ROOT/cmdline-tools" -mindepth 1 -maxdepth 1 -type d 2>/dev/null | sort | head -n 1 || true)
  if [ -n "$FIRST_DIR" ] && [ -x "$FIRST_DIR/bin/sdkmanager" ]; then
    SDKMANAGER="$FIRST_DIR/bin/sdkmanager"
  fi
fi

if [ ! -x "$SDKMANAGER" ]; then
  echo "sdkmanager পাওয়া যায়নি: $SDK_ROOT/cmdline-tools / sdkmanager not found under $SDK_ROOT/cmdline-tools" >&2
  echo "Android SDK setup failed. Check the sdkmanager output above." >&2
  exit 1
fi

echo "ব্যবহৃত sdkmanager / Using sdkmanager: $SDKMANAGER"
echo "লাইসেন্স গ্রহণ করা হচ্ছে / Accepting Android SDK licenses..."
yes | "$SDKMANAGER" --licenses > /dev/null || true

LOG_FILE="${RUNNER_TEMP:-/tmp}/sdkmanager_install.log"
echo "প্রয়োজনীয় প্যাকেজ ইনস্টল হচ্ছে / Installing required SDK packages (platform-tools, platforms;android-37.0, build-tools;37.0.0)..."
if ! "$SDKMANAGER" "platform-tools" "platforms;android-37.0" "build-tools;37.0.0" > "$LOG_FILE" 2>&1; then
  echo "--- sdkmanager আউটপুটের শেষ ৫০ লাইন / Last 50 lines of sdkmanager output ---" >&2
  tail -n 50 "$LOG_FILE" >&2 || true
  echo "Android SDK সেটআপ ব্যর্থ হয়েছে। উপরের sdkmanager আউটপুট পরীক্ষা করুন।" >&2
  echo "Android SDK setup failed. Check the sdkmanager output above." >&2
  exit 1
fi

echo "ইনস্টলকৃত প্যাকেজ তালিকা / Installed Android SDK packages:"
"$SDKMANAGER" --list_installed
rm -f "$LOG_FILE"
