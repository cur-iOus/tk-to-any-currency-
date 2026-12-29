#!/bin/sh
# Builds an installable APK without Gradle.
# Needs: aapt2, javac, dalvik-exchange (dx), zipalign, apksigner, zip.
# Usage: ANDROID_JAR=/path/to/android.jar ./build-apk.sh
# Optional: KEYSTORE, KS_PASS, KEY_ALIAS to sign with your own key.
set -eu
cd "$(dirname "$0")"
: "${ANDROID_JAR:?set ANDROID_JAR to an android.jar with API 31 or newer}"
DX=${DX:-dalvik-exchange}
M=app/src/main
B=build
rm -rf "$B"
mkdir -p "$B/gen" "$B/classes"

aapt2 compile --dir $M/res -o $B/res.zip
aapt2 link -I "$ANDROID_JAR" --manifest $M/AndroidManifest.xml --java $B/gen \
    --min-sdk-version 21 --target-sdk-version 34 --version-code 1 --version-name 1.0 \
    -o $B/unsigned.apk $B/res.zip
javac -nowarn --release 8 -encoding utf-8 -classpath "$ANDROID_JAR" -d $B/classes \
    $(find $M/java $B/gen -name '*.java')
$DX --dex --min-sdk-version=21 --output=$B/classes.dex $B/classes
(cd $B && zip -q unsigned.apk classes.dex)
zipalign -f 4 $B/unsigned.apk $B/aligned.apk

if [ -z "${KEYSTORE:-}" ]; then
    KEYSTORE=debug.keystore KS_PASS=android KEY_ALIAS=androiddebugkey
    [ -f $KEYSTORE ] || keytool -genkeypair -keystore $KEYSTORE -storepass $KS_PASS \
        -keypass $KS_PASS -alias $KEY_ALIAS -keyalg RSA -keysize 2048 \
        -validity 10000 -dname "CN=Android Debug"
fi
apksigner sign --ks "$KEYSTORE" --ks-pass "pass:$KS_PASS" --ks-key-alias "$KEY_ALIAS" \
    --out $B/tk-to-any-currency.apk $B/aligned.apk
apksigner verify $B/tk-to-any-currency.apk
echo "Built $B/tk-to-any-currency.apk"
