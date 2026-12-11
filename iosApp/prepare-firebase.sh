#!/bin/bash
set -euo pipefail

source_plist="$SRCROOT/iosApp/GoogleService-Info.plist"
target_plist="$TARGET_BUILD_DIR/$UNLOCALIZED_RESOURCES_FOLDER_PATH/GoogleService-Info.plist"
generated_info="$DERIVED_FILE_DIR/MoneyManager-Info.plist"

mkdir -p "$DERIVED_FILE_DIR" "$(dirname "$target_plist")"
cp "$SRCROOT/iosApp/Info.plist" "$generated_info"

if [[ ! -f "$source_plist" ]]; then
    rm -f "$target_plist"
    exit 0
fi

bundle_id="$(plutil -extract BUNDLE_ID raw "$source_plist")"
if [[ "$bundle_id" != "$PRODUCT_BUNDLE_IDENTIFIER" ]]; then
    printf 'error: Firebase configuration belongs to %s, expected %s\n' "$bundle_id" "$PRODUCT_BUNDLE_IDENTIFIER" >&2
    exit 1
fi

google_scheme="$(plutil -extract REVERSED_CLIENT_ID raw "$source_plist")"
google_app_id="$(plutil -extract GOOGLE_APP_ID raw "$source_plist")"
firebase_scheme="app-${google_app_id//:/-}"
plutil -insert CFBundleURLTypes -json "[{\"CFBundleURLSchemes\":[\"$google_scheme\",\"$firebase_scheme\"]}]" "$generated_info"
cp "$source_plist" "$target_plist"
