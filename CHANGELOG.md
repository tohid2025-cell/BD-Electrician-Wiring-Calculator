# Changelog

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
