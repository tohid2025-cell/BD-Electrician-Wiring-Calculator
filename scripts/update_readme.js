const fs = require("fs");
const path = require("path");

const rootDir = path.resolve(__dirname, "..");
const changelogPath = path.join(rootDir, "CHANGELOG.md");
const readmePath = path.join(rootDir, "README.md");
const versionPath = path.join(rootDir, "config", "version.json");

function readJson(filePath, fallback) {
  try {
    return JSON.parse(fs.readFileSync(filePath, "utf8"));
  } catch {
    return fallback;
  }
}

function parseChangelog(markdown) {
  const entries = [];
  const sections = markdown.split(/^##\s+/m).slice(1);
  for (const section of sections) {
    const lines = section.split(/\r?\n/);
    const header = (lines[0] || "").trim();
    const match = header.match(/^\[?([^\]\s]+)\]?\s*[-–—]\s*(.+)$/);
    const version = match ? match[1] : header;
    const date = match ? match[2].trim() : "";

    let mode = "";
    const bn = [];
    const en = [];

    for (const rawLine of lines.slice(1)) {
      const line = rawLine.trim();
      if (/^###\s*(বাংলা|Bangla)/i.test(line)) {
        mode = "bn";
        continue;
      }
      if (/^###\s*English/i.test(line)) {
        mode = "en";
        continue;
      }
      if (line.startsWith("- ")) {
        if (mode === "bn") bn.push(line);
        else if (mode === "en") en.push(line);
      }
    }
    entries.push({ version, date, bn, en });
  }
  return entries;
}

const versionInfo = readJson(versionPath, { versionName: "1.0.0", versionCode: 1 });
const changelogContent = fs.existsSync(changelogPath)
  ? fs.readFileSync(changelogPath, "utf8")
  : "";
const entries = parseChangelog(changelogContent);

const bnChanges = entries.length
  ? entries
      .map(
        (e) =>
          `#### v${e.version}${e.date ? ` (${e.date})` : ""}\n${e.bn.join("\n") || "- কোনো তথ্য নেই"}`
      )
      .join("\n\n")
  : "- এখনো কোনো পরিবর্তন নথিভুক্ত নেই।";

const enChanges = entries.length
  ? entries
      .map(
        (e) =>
          `#### v${e.version}${e.date ? ` (${e.date})` : ""}\n${e.en.join("\n") || "- No details"}`
      )
      .join("\n\n")
  : "- No changes recorded yet.";

const readme = `# WireGuide BD (ওয়্যারগাইড বিডি)

> সর্বশেষ সংস্করণ / Latest Version: **v${versionInfo.versionName}** (code \`${versionInfo.versionCode}\`)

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
- \`config/settings.json\` ও \`config/wiring_rules.json\` দিয়ে কোড না বদলে নিয়ম পরিবর্তন।
- পর্ব ২ (বিদ্যুৎ বিল ক্যালকুলেটর) এর জন্য প্রস্তুত প্লেসহোল্ডার (\`modules/bill_calculator/README.md\`)।

### এটি কীভাবে কাজ করে (ধাপে ধাপে)
1. \`config/wiring_rules.json\` থেকে ভোল্টেজ (230V), সেফটি মার্জিন (25%), MCB রেটিং এবং কেবল ম্যাপ লোড হয়।
2. প্রতিটি এসি আলাদা সার্কিট হিসেবে যুক্ত হয়।
3. লাইট ও ফ্যান পয়েন্ট ধরে ১,০০০ ওয়াট বা ১০ পয়েন্ট সীমার মধ্যে গ্রুপ করা হয়।
4. প্রতিটি সার্কিটের কারেন্ট = \`(মোট ওয়াট ÷ 230) × 1.25\`, এরপর পরবর্তী স্ট্যান্ডার্ড MCB (` + "`[6, 10, 16, 20, 25, 32]`" + ` A) ও কপার PVC কেবল সাইজ নির্বাচন করা হয়।
5. প্রতিটি সার্কিটে ২টি কন্ডাক্টর (লাইভ + নিউট্রাল) + আর্থিং ধরা হয়।
6. সব সার্কিটের মোট লোডে ডাইভার্সিটি ফ্যাক্টর প্রয়োগ করে মেইন MCB ও মেইন কেবল নির্ধারণ করা হয়।

### কীভাবে ইনস্টল ও আপডেট করবেন
1. GitHub Releases থেকে সর্বশেষ \`app-release.apk\` ডাউনলোড করে ফোনে ইনস্টল করুন।
2. অ্যাপ চালু হলে এবং দিনে একবার অ্যাপ \`config/version.json\` চেক করে।
3. নতুন সংস্করণ থাকলে বাংলা ও ইংরেজি চেঞ্জলগসহ একটি ডায়ালগ দেখাবে; **আপডেট** বাটনে চাপলে APK ডাউনলোড হয়ে অ্যান্ড্রয়েড ইনস্টলার খুলবে।
4. **গুরুত্বপূর্ণ:** অ্যান্ড্রয়েড নিরাপত্তার কারণে ব্যবহারকারীকে অবশ্যই **"Install"** বাটনে একবার ট্যাপ করতে হবে। Play Store বা Device Owner অধিকার ছাড়া এটি স্বয়ংক্রিয়ভাবে এড়ানো সম্ভব নয়।

### সর্বশেষ পরিবর্তনসমূহ
${bnChanges}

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
- Editable configuration via \`config/settings.json\` and \`config/wiring_rules.json\`.
- Ready placeholder for **Part 2: Electricity Bill Calculator** (\`modules/bill_calculator/README.md\`).

### How It Works (Step by Step)
1. Loads rules from \`config/wiring_rules.json\` (230 V single-phase, 25% margin, MCB list, copper PVC cable mapping).
2. Assigns each AC unit its own dedicated circuit.
3. Groups lights and fans point-by-point without exceeding 1,000 W or 10 points per circuit.
4. Calculates circuit current = \`(Total Watts ÷ 230) × 1.25\`, then picks the next standard MCB from \`[6, 10, 16, 20, 25, 32]\` A and maps to copper PVC cable size.
5. Allocates 2 conductors (Live + Neutral) + Earth per circuit.
6. Sums all circuit loads, applies the diversity factor, and calculates the main MCB and main cable size for the meter / cut-out side.

### How to Install and Update
1. Download \`app-release.apk\` from the latest GitHub Release and install it on your Android device.
2. On app start and once a day, the app checks \`config/version.json\` on the \`main\` branch.
3. If a newer \`versionCode\` is found, a bilingual update dialog shows the changelog with an **Update** button.
4. Tapping **Update** downloads the APK and opens the Android package installer.
5. **Note:** Android requires one tap on **"Install"** by the user. This cannot be skipped without Play Store or device-owner rights.

### Latest Changes
${enChanges}

---

## Signing, Building & Security Note / সাইন, বিল্ড ও নিরাপত্তা নোট

| English | বাংলা |
| :--- | :--- |
| **Plain-text keystore (no Secrets):** The permanent release keystore (RSA 2048, 10,000 days, alias \`release\`) is stored as plain ASCII base64 at \`signing/release.keystore.b64\`, with \`signing/keystore.properties\` and \`signing/release.keystore.sha256\`. The decoded binary \`app/release.keystore\` stays gitignored and is recreated automatically before every build. Do **not** regenerate or overwrite these files. | **প্লেইন-টেক্সট কীস্টোর (কোনো Secret নেই):** স্থায়ী রিলিজ কীস্টোর (RSA 2048, ১০,০০০ দিন, alias \`release\`) প্লেইন ASCII base64 আকারে \`signing/release.keystore.b64\` ফাইলে রাখা আছে, সাথে \`signing/keystore.properties\` ও \`signing/release.keystore.sha256\`। ডিকোড করা বাইনারি \`app/release.keystore\` গিট-ইগনোরড থাকে এবং প্রতিটি বিল্ডের আগে স্বয়ংক্রিয়ভাবে তৈরি হয়। এগুলো পুনরায় তৈরি বা পরিবর্তন করবেন না। |
| **Auto-decode & fingerprint guard:** CI runs \`.github/scripts/prepare_keystore.sh\` then \`verify_keystore.sh\`, and \`app/build.gradle.kts\` also auto-decodes \`signing/release.keystore.b64\` for local/AI Studio builds. Final \`app-release.apk\` is verified with \`apksigner\` against \`signing/release.keystore.sha256\`. | **স্বয়ংক্রিয় ডিকোড ও ফিঙ্গারপ্রিন্ট যাচাই:** CI প্রথমে \`.github/scripts/prepare_keystore.sh\` ও পরে \`verify_keystore.sh\` চালায়, এবং লোকাল/AI Studio বিল্ডের জন্য \`app/build.gradle.kts\` নিজেই ডিকোড করে নেয়। তৈরি হওয়া \`app-release.apk\` \`apksigner\` দিয়ে \`signing/release.keystore.sha256\` এর সাথে মেলানো হয়। |
| **Workflow & scripts:** \`.github/workflows/build.yml\` (\`build-and-release\`) runs on **JDK 21 (Temurin)** (required by Robolectric \`4.16.1\` for SDK 36) on push to \`main\` and manual **Run workflow** (\`workflow_dispatch\`). All scripts live in \`.github/scripts/\` and are invoked with \`bash\`/\`node\`: SDK setup (\`platform-tools\`, \`platforms;android-37.0\`, \`build-tools;37.0.0\`), keystore decode/check, config sync, unit tests, release APK build (\`build_release.sh\`), APK signature check, and GitHub Release upload of \`app-release.apk\` + \`config/version.json\` (\`permissions: contents: write\`). | **ওয়ার্কফ্লো ও স্ক্রিপ্ট:** \`.github/workflows/build.yml\` (\`build-and-release\`) **JDK 21 (Temurin)** এ চলে (Robolectric \`4.16.1\` এর SDK 36 এর জন্য প্রয়োজনীয়) — \`main\` ব্রাঞ্চে পুশ করলে বা ম্যানুয়াল **Run workflow** বাটনে। সব স্ক্রিপ্ট \`.github/scripts/\` এ আছে এবং \`bash\`/\`node\` দিয়ে চালানো হয়: SDK সেটআপ, কীস্টোর ডিকোড/যাচাই, কনফিগ সিঙ্ক, ইউনিট টেস্ট, রিলিজ বিল্ড, সিগনেচার যাচাই এবং \`app-release.apk\` ও \`config/version.json\` সহ GitHub Release আপলোড। |
| **Version & updates:** Keep \`applicationId\` fixed (\`com.aistudio.wireguidebd.kqzmtp\`) and strictly increase \`versionCode\` in both \`app/build.gradle.kts\` and \`config/version.json\` for every release. | **ভার্সন ও আপডেট:** \`applicationId\` সবসময় একই (\`com.aistudio.wireguidebd.kqzmtp\`) রাখুন এবং প্রতি রিলিজে \`app/build.gradle.kts\` ও \`config/version.json\` এ \`versionCode\` অবশ্যই বাড়িয়ে দিন। |
| **Honest limit:** Because the base64 keystore and \`signing/keystore.properties\` are public in the repository, anyone with repo access can read and use the signing key. This is acceptable **only for a personal app**, not for Google Play or sensitive multi-user distribution. | **সতর্ক সীমাবদ্ধতা:** base64 কীস্টোর ও \`signing/keystore.properties\` রিপোতে পাবলিক থাকায় রিপোর অ্যাক্সেস আছে এমন যে কেউ এটি পড়তে ও ব্যবহার করতে পারে। এটি শুধুমাত্র **ব্যক্তিগত অ্যাপের জন্য** গ্রহণযোগ্য, Play Store বা সংবেদনশীল পাবলিক অ্যাপের জন্য নয়। |

---
*This README is automatically regenerated from \`CHANGELOG.md\` by \`scripts/update_readme.js\`.*
*// TODO: PART 2 — bill calculator (per-unit tariff from settings.json, bill estimate, token cost). Waiting for user input.*
`;

fs.writeFileSync(readmePath, readme, "utf8");
console.log("README.md updated successfully.");
