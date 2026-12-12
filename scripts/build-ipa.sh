#!/bin/bash
# Builds an unsigned Tailender.ipa for sideloading with AltStore/SideStore (they sign it with the rider's own Apple ID).
set -euo pipefail
cd "$(dirname "$0")/.."
# Gradle needs JDK 17+; this Mac's default JAVA_HOME is 11.
JDK21=$(ls -d ~/Library/Java/jdk-21*/Contents/Home 2>/dev/null | head -1)
[ -n "$JDK21" ] && export JAVA_HOME="$JDK21"
OUT=build/ipa
rm -rf "$OUT" && mkdir -p "$OUT/Payload"
xcodebuild -project iosApp/iosApp.xcodeproj -scheme iosApp -configuration Release \
  -destination 'generic/platform=iOS' -derivedDataPath "$OUT/dd" CODE_SIGNING_ALLOWED=NO build > "$OUT/build.log" 2>&1 \
  || { grep -m10 "error:" "$OUT/build.log"; echo "Build failed, see $OUT/build.log"; exit 1; }
cp -R "$OUT"/dd/Build/Products/Release-iphoneos/*.app "$OUT/Payload/"
(cd "$OUT" && zip -qry Tailender.ipa Payload)
echo "$(pwd)/$OUT/Tailender.ipa"
