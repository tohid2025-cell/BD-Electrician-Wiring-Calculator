#!/usr/bin/env bash
set -euo pipefail

VERSION_NAME="${1:-unknown}"
git config user.name "github-actions[bot]"
git config user.email "41898282+github-actions[bot]@users.noreply.github.com"

git add README.md config/version.json app/src/main/assets/config/version.json
if ! git diff --cached --quiet; then
  git commit -m "chore: update README and version metadata for v${VERSION_NAME} [skip ci]"
  git push
else
  echo "README.md ও version.json এ কোনো পরিবর্তন নেই / No generated file changes to commit."
fi
