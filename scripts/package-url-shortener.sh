#!/bin/sh
set -eu
ROOT=$(CDPATH= cd -- "$(dirname -- "$0")/.." && pwd)
OUT="$ROOT/dist/url-shortener"
mkdir -p "$OUT"
rm -f "$OUT/backend-source.zip" "$OUT/frontend-source.zip"
cd "$ROOT"
zip -qr "$OUT/backend-source.zip" backend docs/ARCHITECTURE.md docs/API.md docs/LOCAL-SETUP.md docs/DEPLOYMENT.md docs/INTERVIEW-GUIDE.md postman/URL-Shortener.postman_collection.json LICENSE \
  -x 'backend/target/*' 'backend/.env*' '*/.DS_Store'
zip -q "$OUT/backend-source.zip" backend/.env.example
zip -qr "$OUT/frontend-source.zip" frontend docs/ARCHITECTURE.md docs/API.md docs/LOCAL-SETUP.md docs/DEPLOYMENT.md docs/INTERVIEW-GUIDE.md LICENSE \
  -x 'frontend/node_modules/*' 'frontend/dist/*' 'frontend/.env*' '*/.DS_Store'
zip -q "$OUT/frontend-source.zip" frontend/.env.example
printf 'Created buyer source archives:\n  %s\n  %s\n' "$OUT/backend-source.zip" "$OUT/frontend-source.zip"


