#!/usr/bin/env bash
set -euo pipefail

MODE="${1:-all}"

if [ -f "./gradlew" ]; then
  chmod +x ./gradlew
  GRADLE_CMD="./gradlew"
elif command -v gradle >/dev/null 2>&1; then
  echo "gradlew অনুপস্থিত, সিস্টেম gradle ব্যবহার করা হচ্ছে / gradlew missing, using system gradle."
  GRADLE_CMD="gradle"
else
  echo "ত্রুটি: gradlew বা gradle পাওয়া যায়নি / ERROR: Neither ./gradlew nor gradle found." >&2
  exit 1
fi

echo "ব্যবহৃত Java সংস্করণ / Active Java version:"
java -version 2>&1 || true

case "$MODE" in
  test)
    echo "ইউনিট টেস্ট চালানো হচ্ছে / Running unit tests..."
    "$GRADLE_CMD" :app:testDebugUnitTest
    ;;
  release)
    echo "সাইনড রিলিজ APK বিল্ড করা হচ্ছে / Building signed release APK..."
    "$GRADLE_CMD" :app:assembleRelease
    if [ ! -f "app/build/outputs/apk/release/app-release.apk" ]; then
      echo "ত্রুটি: app-release.apk তৈরি হয়নি / ERROR: Signed APK output not found." >&2
      exit 1
    fi
    cp app/build/outputs/apk/release/app-release.apk app-release.apk
    ls -lh app-release.apk
    ;;
  *)
    echo "Usage: $0 {test|release}" >&2
    exit 1
    ;;
esac
