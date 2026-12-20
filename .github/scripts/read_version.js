const fs = require("fs");
const path = require("path");

const versionPath = path.resolve(__dirname, "..", "..", "config", "version.json");
const data = JSON.parse(fs.readFileSync(versionPath, "utf8"));

if (!Number.isInteger(data.versionCode) || data.versionCode <= 0) {
  console.error("ERROR: versionCode in config/version.json must be a positive integer.");
  process.exit(1);
}
if (!data.versionName || typeof data.versionName !== "string") {
  console.error("ERROR: versionName in config/version.json must be a non-empty string.");
  process.exit(1);
}

const outputFile = process.env.GITHUB_OUTPUT;
if (outputFile) {
  fs.appendFileSync(outputFile, `code=${data.versionCode}\nname=${data.versionName}\n`, "utf8");
} else {
  console.log(`code=${data.versionCode}`);
  console.log(`name=${data.versionName}`);
}
