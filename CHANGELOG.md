# Changelog

## [1.0.4] - 2026-12-20
### বাংলা
- `ExampleRobolectricTest` এর `UnsupportedOperationException (DefaultSdkProvider.java:170)` ত্রুটির প্রকৃত কারণ চিহ্নিত ও সমাধান করা হয়েছে: Robolectric `4.16.1` এর Android SDK `36` স্যান্ডবক্স চালাতে Java 21 প্রয়োজন, অথচ GitHub Actions এ JDK 17 ছিল।
- `.github/workflows/build.yml` এ `actions/setup-java@v4` কে `java-version: "17"` থেকে `java-version: "21"` (Temurin 21) এ উন্নীত করা হয়েছে।
- কোনো টেস্ট বাদ বা দুর্বল করা হয়নি; `robolectric.properties` (`sdk=36`) ও `@Config(sdk = [36])` অক্ষত রাখা হয়েছে।
- `.github/scripts/build_release.sh` এ সক্রিয় Java সংস্করণ লগ করা এবং `versionCode` বাড়িয়ে `4` (`1.0.4`) করা হয়েছে।

### English
- Fixed `ExampleRobolectricTest` failure (`java.lang.UnsupportedOperationException at DefaultSdkProvider.java:170`): bytecode inspection confirmed Robolectric `4.16.1` requires **Java 21** for Android SDK `36` (`Android SDK 36 requires Java 21 (have Java 17)`), while CI was running JDK 17.
- Upgraded `actions/setup-java@v4` in `.github/workflows/build.yml` from `java-version: "17"` to `java-version: "21"` (Temurin 21).
- Kept all tests intact (`robolectric.properties` `sdk=36` and `@Config(sdk = [36])`); no tests were deleted, skipped, or weakened.
- Logged active `java -version` in `.github/scripts/build_release.sh` and bumped `versionCode` to `4` (`1.0.4`).

## [1.0.3] - 2026-12-20
### বাংলা
- বাইনারি কীস্টোর গিটহাবে সিঙ্ক না হওয়ার সমস্যা সমাধানে স্থায়ী কীস্টোরটি প্লেইন-টেক্সট base64 (`signing/release.keystore.b64`) হিসেবে রাখা হয়েছে, সাথে `signing/keystore.properties` ও `signing/release.keystore.sha256` (আগের একই কীস্টোর, নতুন করে তৈরি করা হয়নি)।
- `.gitignore` থেকে `signing/` ফাইলগুলোকে সুরক্ষিত রেখে ডিকোড করা বাইনারি `app/release.keystore` কে git-এর বাইরে রাখা হয়েছে।
- `.github/scripts/prepare_keystore.sh` যোগ করা হয়েছে এবং `app/build.gradle.kts` এ স্বয়ংক্রিয় ডিকোড যুক্ত করা হয়েছে যাতে CI ও লোকাল বিল্ডে কোনো GitHub Secret ছাড়াই কীস্টোর পাওয়া যায়।
- ইউনিট টেস্ট ও রিলিজ বিল্ড `.github/scripts/build_release.sh` এ সরানো হয়েছে, `versionCode` বাড়িয়ে `3` (`1.0.3`) করা হয়েছে এবং GitHub Release এ `app-release.apk` এর সাথে `config/version.json` যুক্ত করা হয়েছে।
- সীমাবদ্ধতা: কীস্টোরটি রিপোতে পাবলিকভাবে সংরক্ষিত; এটি শুধুমাত্র ব্যক্তিগত অ্যাপের জন্য গ্রহণযোগ্য।

### English
- Fixed missing binary keystore in GitHub by storing the exact same permanent keystore as plain-text ASCII base64 at `signing/release.keystore.b64`, alongside `signing/keystore.properties` and `signing/release.keystore.sha256` (not regenerated).
- Updated `.gitignore` with explicit `!signing/...` exceptions while keeping the decoded binary `app/release.keystore` out of git.
- Added `.github/scripts/prepare_keystore.sh` and automatic base64 decoding inside `app/build.gradle.kts` so both CI and local/AI Studio builds work with zero GitHub Secrets.
- Moved unit test and release build calls into `.github/scripts/build_release.sh`, bumped `versionCode` to `3` (`1.0.3`), and attached `config/version.json` alongside `app-release.apk` on GitHub Releases.
- Honest limit: the keystore is public in the repo, acceptable only for a personal app.

## [1.0.2] - 2026-12-20
### বাংলা
- GitHub Secrets ছাড়া বিল্ড করার জন্য একটি স্থায়ী রিলিজ কীস্টোর (`app/release.keystore`), কনফিগ (`keystore.properties`) এবং ফিঙ্গারপ্রিন্ট (`app/release.keystore.sha256`) রিপোতে যোগ করা হয়েছে।
- `ANDROID_KEYSTORE_BASE64` ডিকোড ও অস্থায়ী কীস্টোর ডিলিট ধাপ বাদ দিয়ে `app/build.gradle.kts` থেকে সরাসরি কমিটকৃত কীস্টোর পড়ার ব্যবস্থা করা হয়েছে (AI Studio বিল্ডের `signingConfigs` অক্ষত রেখে)।
- `versionCode` বাড়িয়ে `2` (`1.0.2`) করা হয়েছে যাতে পরবর্তী অটো-আপডেট কাজ করে।
- Android SDK সেটআপ স্ক্রিপ্ট `platforms;android-37.0` ও `build-tools;37.0.0` এ আপডেট করা হয়েছে (অপ্রচলিত `tools` প্যাকেজ ছাড়া)।
- CI ওয়ার্কফ্লোতে স্ক্রিপ্টগুলো `.github/scripts/` ফোল্ডারে আলাদা করা হয়েছে এবং ইউনিট টেস্ট, কীস্টোর SHA-256 যাচাই ও APK সিগনেচার যাচাই ধাপ যোগ করা হয়েছে।
- সীমাবদ্ধতা: কীস্টোরটি রিপোতে সবার জন্য দৃশ্যমান (পাবলিক), যা শুধুমাত্র ব্যক্তিগত অ্যাপের জন্য গ্রহণযোগ্য।

### English
- Added a permanent release keystore (`app/release.keystore`), `keystore.properties`, and expected SHA-256 fingerprint (`app/release.keystore.sha256`) so builds require zero GitHub Secrets.
- Removed the `ANDROID_KEYSTORE_BASE64` decode and temp keystore delete steps; configured `app/build.gradle.kts` to fall back to `keystore.properties` while keeping AI Studio's original `signingConfigs` untouched.
- Bumped `versionCode` to `2` (`1.0.2`) for strictly increasing in-app update compatibility.
- Updated SDK setup script to install `platform-tools`, `platforms;android-37.0`, and `build-tools;37.0.0` (matching `compileSdk = 37`, no obsolete `tools` package).
- Extracted workflow logic into `.github/scripts/` and added CI steps for keystore SHA-256 check, unit tests, and APK signer verification against `app/release.keystore.sha256`.
- Honest limit: the keystore is public in the repo, which is acceptable only for a personal app.

## [1.0.1] - 2026-12-20
### বাংলা
- GitHub Actions বিল্ডে "Failed to find package 'tools'" ত্রুটি ঠিক করা হয়েছে।
- `android-actions/setup-android` অ্যাকশন বাদ দিয়ে রানারের পূর্ব-ইনস্টলকৃত `$ANDROID_HOME` এর `sdkmanager` ব্যবহার করে সরাসরি লাইসেন্স গ্রহণ এবং শুধু `platform-tools`, `platforms;android-34`, `build-tools;34.0.0` ইনস্টল করার ব্যবস্থা করা হয়েছে।
- বাংলা ও ইংরেজি লগ বার্তা এবং ত্রুটির ক্ষেত্রে শেষ ৫০ লাইনের আউটপুট দেখানোর সুবিধা যোগ করা হয়েছে।

### English
- Fixed GitHub Actions Android SDK failure ("Failed to find package 'tools'").
- Removed `android-actions/setup-android` and switched to the runner's preinstalled `$ANDROID_HOME` `sdkmanager` to accept licenses and install only `platform-tools`, `platforms;android-34`, and `build-tools;34.0.0`.
- Added bilingual log messages, installed package listing, and last-50-lines error diagnostics before the keystore decode step.

## [1.0.0] - 2026-12-20
### বাংলা
- প্রাথমিক সংস্করণ প্রকাশ (পর্ব ১: ওয়্যারিং মডিউল)।
- প্রতিটি এসির জন্য আলাদা সার্কিট, লাইট ও ফ্যানের জন্য সর্বোচ্চ ১,০০০ ওয়াট বা ১০ পয়েন্ট গ্রুপিং, ফ্রিজ ও সকেটের আলাদা সার্কিট হিসাব।
- মিটার/কাট-আউট থেকে DB পর্যন্ত মেইন লাইনের MCB ও কেবল সাইজ হিসাব এবং অনুমোদিত লোড (Sanctioned Load) সতর্কতা।
- ৭টি সাধারণ ওয়্যারিং সমস্যার বাংলা ও ইংরেজি সমাধান নির্দেশিকা ও নিরাপত্তা সতর্কতা।
- `config/settings.json`, `config/wiring_rules.json` ও `config/version.json` ভিত্তিক কনফিগারেশন ও অটো-আপডেট যাচাইয়ের সুবিধা।
- পর্ব ২ (বিদ্যুৎ বিল ক্যালকুলেটর) এর জন্য প্লেসহোল্ডার যুক্ত করা হয়েছে।

### English
- Initial release (Part 1: Wiring Module).
- Dedicated circuit for each AC unit, Light & Fan grouping capped at 1,000 W or 10 points (whichever comes first), separate circuits for Fridge and Socket groups.
- Main line MCB and copper PVC cable sizing (from meter/cut-out side to DB) with diversity factor and sanctioned load warning.
- Bilingual troubleshooting guide covering 7 common wiring problems and mandatory safety notice on every result screen.
- Editable `config/settings.json`, `config/wiring_rules.json`, and `config/version.json` support with in-app update checking.
- Added placeholder for Part 2 (Electricity Bill Calculator).
