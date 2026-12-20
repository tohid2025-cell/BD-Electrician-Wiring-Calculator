const fs = require("fs");
const path = require("path");

const rootDir = path.resolve(__dirname, "..", "..");
const versionPath = path.join(rootDir, "config", "version.json");
const assetVersionPath = path.join(rootDir, "app", "src", "main", "assets", "config", "version.json");

const repo = process.env.GITHUB_REPOSITORY || "";
if (!repo) {
  console.log("GITHUB_REPOSITORY is not set; leaving config/version.json apkUrl unchanged.");
  process.exit(0);
}

const data = JSON.parse(fs.readFileSync(versionPath, "utf8"));
data.apkUrl = `https://github.com/${repo}/releases/latest/download/app-release.apk`;
const formatted = JSON.stringify(data, null, 2) + "\n";

fs.writeFileSync(versionPath, formatted, "utf8");
if (fs.existsSync(path.dirname(assetVersionPath))) {
  fs.writeFileSync(assetVersionPath, formatted, "utf8");
}
console.log(`Updated apkUrl to ${data.apkUrl}`);
