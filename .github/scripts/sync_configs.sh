#!/usr/bin/env bash
set -euo pipefail

mkdir -p app/src/main/assets/config
cp config/settings.json app/src/main/assets/config/settings.json
cp config/wiring_rules.json app/src/main/assets/config/wiring_rules.json
cp config/version.json app/src/main/assets/config/version.json
cp config/tariff.json app/src/main/assets/tariff.json
echo "কনফিগ JSON ফাইলগুলো assets/config/ এবং tariff.json assets/ এ কপি করা হয়েছে / Synced config JSONs into app/src/main/assets/."
