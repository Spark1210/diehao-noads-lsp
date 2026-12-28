#!/bin/bash
set -euo pipefail
cd "$(dirname "$0")"
export PATH=/home/hatch/workspace/tools/jdk-17/bin:$PATH
SDK=/home/hatch/workspace/tools/android-sdk
BT=$SDK/build-tools/36.0.0
ANDROID_JAR=$SDK/platforms/android-34/android.jar
rm -rf build && mkdir -p build/stub-classes build/classes build/dex build/res-compiled
find stubs -name '*.java' > build/stubs.txt
javac -encoding UTF-8 -d build/stub-classes @build/stubs.txt
find src -name '*.java' > build/srcs.txt
javac -encoding UTF-8 --release 8 -cp "$ANDROID_JAR:build/stub-classes:libs/api101/classes.jar" -d build/classes @build/srcs.txt
$BT/d8 --lib "$ANDROID_JAR" --min-api 24 --output build/dex $(find build/classes -name '*.class')
$BT/aapt2 compile --dir res -o build/res-compiled/res.zip
$BT/aapt2 link -o build/module-unsigned.apk -I "$ANDROID_JAR" --manifest AndroidManifest.xml -A assets build/res-compiled/res.zip
cd build/dex && zip -q ../module-unsigned.apk classes.dex && cd ../..
cd meta && zip -q ../build/module-unsigned.apk META-INF/xposed/java_init.list META-INF/xposed/module.prop META-INF/xposed/scope.list && cd ..
$BT/zipalign -f 4 build/module-unsigned.apk build/module-aligned.apk
# Unified signing (private sia-signing repo): ~/workspace/signing/
SIGN_PROPS=~/workspace/signing/signing.properties
STORE_FILE=$(grep '^storeFile=' "$SIGN_PROPS" | cut -d= -f2-)
KEY_ALIAS=$(grep '^keyAlias=' "$SIGN_PROPS" | cut -d= -f2-)
umask 077
{ grep '^storePassword=' "$SIGN_PROPS" | cut -d= -f2-; grep '^keyPassword=' "$SIGN_PROPS" | cut -d= -f2-; } > build/.pw
$BT/apksigner sign --ks "$STORE_FILE" --ks-key-alias "$KEY_ALIAS" \
  --ks-pass file:build/.pw --key-pass file:build/.pw \
  --v1-signing-enabled true --v2-signing-enabled true --v3-signing-enabled true \
  --out ~/workspace/your_files/diehao-noads-lsp-v1.8.apk build/module-aligned.apk
rm -f build/.pw ~/workspace/your_files/diehao-noads-lsp-v1.8.apk.idsig
$BT/apksigner verify --verbose ~/workspace/your_files/diehao-noads-lsp-v1.8.apk | head -6
$BT/aapt dump badging ~/workspace/your_files/diehao-noads-lsp-v1.8.apk | head -4
unzip -l ~/workspace/your_files/diehao-noads-lsp-v1.8.apk
ls -lh ~/workspace/your_files/diehao-noads-lsp-v1.8.apk
sha256sum ~/workspace/your_files/diehao-noads-lsp-v1.8.apk
