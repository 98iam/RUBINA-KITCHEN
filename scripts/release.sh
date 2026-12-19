#!/usr/bin/env bash
set -euo pipefail

VERSION_TAG="${1:-}"
if [[ -z "$VERSION_TAG" ]]; then
  echo "Usage: ./scripts/release.sh <version-tag>  (example: ./scripts/release.sh v1.1.0)" >&2
  exit 1
fi

REPO_ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
DIST_DIR="$REPO_ROOT/dist-apks"
CUSTOMER_SRC="$REPO_ROOT/android/app-customer/build/outputs/apk/release/app-customer-release.apk"
PARTNER_SRC="$REPO_ROOT/android/app-kitchen/build/outputs/apk/release/app-kitchen-release.apk"
CUSTOMER_OUT="$DIST_DIR/RUBINA-KITCHEN-Customer.apk"
PARTNER_OUT="$DIST_DIR/RUBINA-KITCHEN-Partner.apk"

echo "==> Building release APKs for $VERSION_TAG"
(
  cd "$REPO_ROOT/android"
  ./gradlew :app-customer:assembleRelease :app-kitchen:assembleRelease
)

mkdir -p "$DIST_DIR"
cp "$CUSTOMER_SRC" "$CUSTOMER_OUT"
cp "$PARTNER_SRC" "$PARTNER_OUT"

CUSTOMER_SHA="$(sha256sum "$CUSTOMER_OUT" | awk '{print $1}')"
PARTNER_SHA="$(sha256sum "$PARTNER_OUT" | awk '{print $1}')"
CUSTOMER_SIZE="$(stat -c%s "$CUSTOMER_OUT" 2>/dev/null || stat -f%z "$CUSTOMER_OUT")"
PARTNER_SIZE="$(stat -c%s "$PARTNER_OUT" 2>/dev/null || stat -f%z "$PARTNER_OUT")"

echo ""
echo "==> Built release APKs:"
echo "  RUBINA-KITCHEN-Customer.apk"
echo "    sizeBytes: $CUSTOMER_SIZE"
echo "    sha256:    $CUSTOMER_SHA"
echo "  RUBINA-KITCHEN-Partner.apk"
echo "    sizeBytes: $PARTNER_SIZE"
echo "    sha256:    $PARTNER_SHA"
echo ""
echo "==> Next steps (order matters: upload assets before deploying manifest):"
echo "  1. Upload the APKs to GitHub Releases first:"
echo "       gh release create \"$VERSION_TAG\" \"$CUSTOMER_OUT\" \"$PARTNER_OUT\" --title \"RUBINA KITCHEN $VERSION_TAG\" --notes \"Bug fixes and improvements\""
echo "  2. Update backend/src/releases.ts with the versionCode, versionName, apkUrl,"
echo "     sha256, and sizeBytes above."
echo "  3. Run: bun run --cwd backend typecheck && bun run --cwd backend deploy"
echo ""

if [[ "${2:-}" == "--upload" ]]; then
  echo "==> Uploading release $VERSION_TAG via gh..."
  gh release create "$VERSION_TAG" "$CUSTOMER_OUT" "$PARTNER_OUT" \
    --title "RUBINA KITCHEN $VERSION_TAG" \
    --notes "Bug fixes and improvements"
else
  read -r -p "Upload $VERSION_TAG to GitHub Releases now with gh? [y/N] " REPLY
  if [[ "$REPLY" =~ ^[Yy]$ ]]; then
    gh release create "$VERSION_TAG" "$CUSTOMER_OUT" "$PARTNER_OUT" \
      --title "RUBINA KITCHEN $VERSION_TAG" \
      --notes "Bug fixes and improvements"
  else
    echo "Skipped upload. Pass --upload as the second argument or run the gh command above when ready."
  fi
fi
