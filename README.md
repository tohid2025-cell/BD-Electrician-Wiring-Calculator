# WireGuide BD (ওয়্যারগাইড বিডি)

> সর্বশেষ সংস্করণ / Latest Version: **v1.0.2** (code `2`)

---

## বাংলা

### অ্যাপটি কী করে
**WireGuide BD** হলো বাংলাদেশের ইলেকট্রিশিয়ান ও বাড়ির মালিকদের জন্য একটি দ্বিভাষিক (বাংলা ও ইংরেজি) অ্যান্ড্রয়েড ওয়্যারিং গাইড অ্যাপ। এটি ঘরের লোড অনুযায়ী আনুমানিক কেবল সাইজ (mm²), MCB ব্রেকার রেটিং (A), মেইন লাইন সাইজ এবং সাধারণ ওয়্যারিং সমস্যার সমাধান দেখায়।

> **নিরাপত্তা সতর্কতা:** এগুলো আনুমানিক মান। চূড়ান্ত কেবল ও ব্রেকারের সাইজ অবশ্যই IEC বা BS 7671 টেবিল অনুযায়ী অথবা একজন লাইসেন্সপ্রাপ্ত ইলেকট্রিশিয়ানের মাধ্যমে যাচাই করতে হবে। যেকোনো কাজের আগে মেইন সুইচ বন্ধ করুন।

### বৈশিষ্ট্যসমূহ
- বাংলা ও ইংরেজি ভাষা পরিবর্তন (টগল)।
- এডিটযোগ্য লোড তালিকা (নাম, ওয়াট, সংখ্যা ও ক্যাটাগরি)।
- প্রতিটি এসির (AC) জন্য স্বয়ংক্রিয়ভাবে আলাদা সার্কিট, কেবল ও MCB।
- লাইট ও ফ্যান একত্রে গ্রুপিং (প্রতি সার্কিটে সর্বোচ্চ ১,০০০ ওয়াট বা ১০ পয়েন্ট, যেটি আগে আসে)।
- ফ্রিজ ও সকেটের জন্য আলাদা সার্কিট।
- মিটার/কাট-আউট থেকে ডিস্ট্রিবিউশন বোর্ড (DB) পর্যন্ত মেইন লাইনের MCB ও কেবল সাইজ হিসাব (ডাইভার্সিটি ফ্যাক্টর সহ)।
- বিদ্যুৎ বিলের অনুমোদিত লোড (Sanctioned Load) অতিক্রম করলে সতর্কতা।
- ৭টি সাধারণ সমস্যার (ওভারলোডিং, ভোল্টেজ ড্রপ, আলগা সংযোগ, গরম হওয়া, এসির ভুল কেবল, আর্থিং না থাকা, বারবার ট্রিপ) সমাধান নির্দেশিকা।
- `config/settings.json` ও `config/wiring_rules.json` দিয়ে কোড না বদলে নিয়ম পরিবর্তন।
- পর্ব ২ (বিদ্যুৎ বিল ক্যালকুলেটর) এর জন্য প্রস্তুত প্লেসহোল্ডার (`modules/bill_calculator/README.md`)।

### এটি কীভাবে কাজ করে (ধাপে ধাপে)
1. `config/wiring_rules.json` থেকে ভোল্টেজ (230V), সেফটি মার্জিন (25%), MCB রেটিং এবং কেবল ম্যাপ লোড হয়।
2. প্রতিটি এসি আলাদা সার্কিট হিসেবে যুক্ত হয়।
3. লাইট ও ফ্যান পয়েন্ট ধরে ১,০০০ ওয়াট বা ১০ পয়েন্ট সীমার মধ্যে গ্রুপ করা হয়।
4. প্রতিটি সার্কিটের কারেন্ট = `(মোট ওয়াট ÷ 230) × 1.25`, এরপর পরবর্তী স্ট্যান্ডার্ড MCB (`[6, 10, 16, 20, 25, 32]` A) ও কপার PVC কেবল সাইজ নির্বাচন করা হয়।
5. প্রতিটি সার্কিটে ২টি কন্ডাক্টর (লাইভ + নিউট্রাল) + আর্থিং ধরা হয়।
6. সব সার্কিটের মোট লোডে ডাইভার্সিটি ফ্যাক্টর প্রয়োগ করে মেইন MCB ও মেইন কেবল নির্ধারণ করা হয়।

### কীভাবে ইনস্টল ও আপডেট করবেন
1. GitHub Releases থেকে সর্বশেষ `app-release.apk` ডাউনলোড করে ফোনে ইনস্টল করুন।
2. অ্যাপ চালু হলে এবং দিনে একবার অ্যাপ `config/version.json` চেক করে।
3. নতুন সংস্করণ থাকলে বাংলা ও ইংরেজি চেঞ্জলগসহ একটি ডায়ালগ দেখাবে; **আপডেট** বাটনে চাপলে APK ডাউনলোড হয়ে অ্যান্ড্রয়েড ইনস্টলার খুলবে।
4. **গুরুত্বপূর্ণ:** অ্যান্ড্রয়েড নিরাপত্তার কারণে ব্যবহারকারীকে অবশ্যই **"Install"** বাটনে একবার ট্যাপ করতে হবে। Play Store বা Device Owner অধিকার ছাড়া এটি স্বয়ংক্রিয়ভাবে এড়ানো সম্ভব নয়।

### সর্বশেষ পরিবর্তনসমূহ
#### v1.0.2 (2026-12-20)
- GitHub Secrets ছাড়া বিল্ড করার জন্য একটি স্থায়ী রিলিজ কীস্টোর (`app/release.keystore`), কনফিগ (`keystore.properties`) এবং ফিঙ্গারপ্রিন্ট (`app/release.keystore.sha256`) রিপোতে যোগ করা হয়েছে।
- `ANDROID_KEYSTORE_BASE64` ডিকোড ও অস্থায়ী কীস্টোর ডিলিট ধাপ বাদ দিয়ে `app/build.gradle.kts` থেকে সরাসরি কমিটকৃত কীস্টোর পড়ার ব্যবস্থা করা হয়েছে (AI Studio বিল্ডের `signingConfigs` অক্ষত রেখে)।
- `versionCode` বাড়িয়ে `2` (`1.0.2`) করা হয়েছে যাতে পরবর্তী অটো-আপডেট কাজ করে।
- Android SDK সেটআপ স্ক্রিপ্ট `platforms;android-37.0` ও `build-tools;37.0.0` এ আপডেট করা হয়েছে (অপ্রচলিত `tools` প্যাকেজ ছাড়া)।
- CI ওয়ার্কফ্লোতে স্ক্রিপ্টগুলো `.github/scripts/` ফোল্ডারে আলাদা করা হয়েছে এবং ইউনিট টেস্ট, কীস্টোর SHA-256 যাচাই ও APK সিগনেচার যাচাই ধাপ যোগ করা হয়েছে।
- সীমাবদ্ধতা: কীস্টোরটি রিপোতে সবার জন্য দৃশ্যমান (পাবলিক), যা শুধুমাত্র ব্যক্তিগত অ্যাপের জন্য গ্রহণযোগ্য।

#### v1.0.1 (2026-12-20)
- GitHub Actions বিল্ডে "Failed to find package 'tools'" ত্রুটি ঠিক করা হয়েছে।
- `android-actions/setup-android` অ্যাকশন বাদ দিয়ে রানারের পূর্ব-ইনস্টলকৃত `$ANDROID_HOME` এর `sdkmanager` ব্যবহার করে সরাসরি লাইসেন্স গ্রহণ এবং শুধু `platform-tools`, `platforms;android-34`, `build-tools;34.0.0` ইনস্টল করার ব্যবস্থা করা হয়েছে।
- বাংলা ও ইংরেজি লগ বার্তা এবং ত্রুটির ক্ষেত্রে শেষ ৫০ লাইনের আউটপুট দেখানোর সুবিধা যোগ করা হয়েছে।

#### v1.0.0 (2026-12-20)
- প্রাথমিক সংস্করণ প্রকাশ (পর্ব ১: ওয়্যারিং মডিউল)।
- প্রতিটি এসির জন্য আলাদা সার্কিট, লাইট ও ফ্যানের জন্য সর্বোচ্চ ১,০০০ ওয়াট বা ১০ পয়েন্ট গ্রুপিং, ফ্রিজ ও সকেটের আলাদা সার্কিট হিসাব।
- মিটার/কাট-আউট থেকে DB পর্যন্ত মেইন লাইনের MCB ও কেবল সাইজ হিসাব এবং অনুমোদিত লোড (Sanctioned Load) সতর্কতা।
- ৭টি সাধারণ ওয়্যারিং সমস্যার বাংলা ও ইংরেজি সমাধান নির্দেশিকা ও নিরাপত্তা সতর্কতা।
- `config/settings.json`, `config/wiring_rules.json` ও `config/version.json` ভিত্তিক কনফিগারেশন ও অটো-আপডেট যাচাইয়ের সুবিধা।
- পর্ব ২ (বিদ্যুৎ বিল ক্যালকুলেটর) এর জন্য প্লেসহোল্ডার যুক্ত করা হয়েছে।

---

## English

### What the App Does
**WireGuide BD** is a bilingual (Bangla & English) Android wiring helper built for electricians in Bangladesh. Enter the loads of a house unit to get recommended cable sizes (mm²), MCB ratings (A), main line sizing, and practical troubleshooting advice.

> **Safety Notice:** These are approximate values. Final cable and breaker sizes must be verified against IEC or BS 7671 tables or by a licensed electrician. Turn off the main switch before any work.

### Features
- Live Bangla and English language toggle across all screens.
- Editable load list (name, wattage, quantity, category).
- Automatic dedicated circuit (cable + MCB) for every AC unit.
- Automatic Light & Fan grouping capped at **1,000 W or 10 points** per circuit, whichever is reached first.
- Separate circuits for Fridge and Socket groups.
- Main line calculation (meter / cut-out side to Distribution Board) with configurable diversity factor.
- Warning when total load exceeds the connection's sanctioned load limit (with reminder to verify on the electricity bill).
- Troubleshooting guide for 7 common issues: overloading, voltage drop, loose connections, heating, wrong AC cable, missing earth, and nuisance tripping.
- Editable configuration via `config/settings.json` and `config/wiring_rules.json`.
- Ready placeholder for **Part 2: Electricity Bill Calculator** (`modules/bill_calculator/README.md`).

### How It Works (Step by Step)
1. Loads rules from `config/wiring_rules.json` (230 V single-phase, 25% margin, MCB list, copper PVC cable mapping).
2. Assigns each AC unit its own dedicated circuit.
3. Groups lights and fans point-by-point without exceeding 1,000 W or 10 points per circuit.
4. Calculates circuit current = `(Total Watts ÷ 230) × 1.25`, then picks the next standard MCB from `[6, 10, 16, 20, 25, 32]` A and maps to copper PVC cable size.
5. Allocates 2 conductors (Live + Neutral) + Earth per circuit.
6. Sums all circuit loads, applies the diversity factor, and calculates the main MCB and main cable size for the meter / cut-out side.

### How to Install and Update
1. Download `app-release.apk` from the latest GitHub Release and install it on your Android device.
2. On app start and once a day, the app checks `config/version.json` on the `main` branch.
3. If a newer `versionCode` is found, a bilingual update dialog shows the changelog with an **Update** button.
4. Tapping **Update** downloads the APK and opens the Android package installer.
5. **Note:** Android requires one tap on **"Install"** by the user. This cannot be skipped without Play Store or device-owner rights.

### Latest Changes
#### v1.0.2 (2026-12-20)
- Added a permanent release keystore (`app/release.keystore`), `keystore.properties`, and expected SHA-256 fingerprint (`app/release.keystore.sha256`) so builds require zero GitHub Secrets.
- Removed the `ANDROID_KEYSTORE_BASE64` decode and temp keystore delete steps; configured `app/build.gradle.kts` to fall back to `keystore.properties` while keeping AI Studio's original `signingConfigs` untouched.
- Bumped `versionCode` to `2` (`1.0.2`) for strictly increasing in-app update compatibility.
- Updated SDK setup script to install `platform-tools`, `platforms;android-37.0`, and `build-tools;37.0.0` (matching `compileSdk = 37`, no obsolete `tools` package).
- Extracted workflow logic into `.github/scripts/` and added CI steps for keystore SHA-256 check, unit tests, and APK signer verification against `app/release.keystore.sha256`.
- Honest limit: the keystore is public in the repo, which is acceptable only for a personal app.

#### v1.0.1 (2026-12-20)
- Fixed GitHub Actions Android SDK failure ("Failed to find package 'tools'").
- Removed `android-actions/setup-android` and switched to the runner's preinstalled `$ANDROID_HOME` `sdkmanager` to accept licenses and install only `platform-tools`, `platforms;android-34`, and `build-tools;34.0.0`.
- Added bilingual log messages, installed package listing, and last-50-lines error diagnostics before the keystore decode step.

#### v1.0.0 (2026-12-20)
- Initial release (Part 1: Wiring Module).
- Dedicated circuit for each AC unit, Light & Fan grouping capped at 1,000 W or 10 points (whichever comes first), separate circuits for Fridge and Socket groups.
- Main line MCB and copper PVC cable sizing (from meter/cut-out side to DB) with diversity factor and sanctioned load warning.
- Bilingual troubleshooting guide covering 7 common wiring problems and mandatory safety notice on every result screen.
- Editable `config/settings.json`, `config/wiring_rules.json`, and `config/version.json` support with in-app update checking.
- Added placeholder for Part 2 (Electricity Bill Calculator).

---

## Signing, Building & Security Note / সাইন, বিল্ড ও নিরাপত্তা নোট

| English | বাংলা |
| :--- | :--- |
| **No GitHub Secrets required:** A single permanent release keystore (`app/release.keystore`, RSA 2048, validity 10,000 days, alias `release`) and `keystore.properties` are committed in this repo. Do **not** regenerate or overwrite them, otherwise existing installs cannot update. | **কোনো GitHub Secret প্রয়োজন নেই:** একটি স্থায়ী রিলিজ কীস্টোর (`app/release.keystore`, RSA 2048, মেয়াদ ১০,০০০ দিন, alias `release`) ও `keystore.properties` সরাসরি রিপোতে রাখা হয়েছে। এগুলো কখনো পুনরায় তৈরি বা পরিবর্তন করবেন না, নইলে পুরোনো অ্যাপ আপডেট হবে না। |
| **Fingerprint guard:** `app/release.keystore.sha256` stores the expected certificate SHA-256. GitHub Actions checks both the keystore and the final `app-release.apk` signer via `apksigner` before uploading. | **ফিঙ্গারপ্রিন্ট যাচাই:** `app/release.keystore.sha256` ফাইলে সঠিক SHA-256 সংরক্ষিত আছে। GitHub Actions আপলোডের আগে কীস্টোর ও তৈরি হওয়া `app-release.apk` উভয়ই যাচাই করে। |
| **Workflow & scripts:** `.github/workflows/build.yml` (`build-and-release`) runs on push to `main` and manual **Run workflow** (`workflow_dispatch`). Helper scripts live in `.github/scripts/`: SDK setup (`platform-tools`, `platforms;android-37.0`, `build-tools;37.0.0`), keystore check, config sync, unit tests, release APK build, APK signature check, and GitHub Release upload (`permissions: contents: write`). | **ওয়ার্কফ্লো ও স্ক্রিপ্ট:** `.github/workflows/build.yml` (`build-and-release`) `main` ব্রাঞ্চে পুশ করলে বা ম্যানুয়াল **Run workflow** বাটনে চলে। সব স্ক্রিপ্ট `.github/scripts/` ফোল্ডারে আছে: SDK সেটআপ, কীস্টোর যাচাই, কনফিগ সিঙ্ক, ইউনিট টেস্ট, রিলিজ APK বিল্ড, সিগনেচার যাচাই এবং GitHub Release আপলোড। |
| **Version & updates:** Keep `applicationId` fixed (`com.aistudio.wireguidebd.kqzmtp`) and strictly increase `versionCode` in both `app/build.gradle.kts` and `config/version.json` for every release. | **ভার্সন ও আপডেট:** `applicationId` সবসময় একই (`com.aistudio.wireguidebd.kqzmtp`) রাখুন এবং প্রতি রিলিজে `app/build.gradle.kts` ও `config/version.json` এ `versionCode` অবশ্যই বাড়িয়ে দিন। |
| **Honest limit:** Because the keystore and `keystore.properties` are committed in the repository, anyone with access to the repo can read the signing key. This is acceptable **only for a personal app**, not for Google Play or sensitive multi-user distribution. | **সতর্ক সীমাবদ্ধতা:** কীস্টোর ও `keystore.properties` রিপোতে কমিট থাকায় রিপোর অ্যাক্সেস আছে এমন যে কেউ এটি দেখতে পারে। এটি শুধুমাত্র **ব্যক্তিগত অ্যাপের জন্য** গ্রহণযোগ্য, Play Store বা সংবেদনশীল পাবলিক অ্যাপের জন্য নয়। |

---
*This README is automatically regenerated from `CHANGELOG.md` by `scripts/update_readme.js`.*
*// TODO: PART 2 — bill calculator (per-unit tariff from settings.json, bill estimate, token cost). Waiting for user input.*
