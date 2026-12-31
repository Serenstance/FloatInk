#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
umask 077
sdk=${ANDROID_HOME:-${ANDROID_SDK_ROOT:-}}
bt=${BUILD_TOOLS:-"$sdk/build-tools/35.0.0"}
platform=${ANDROID_JAR:-"$sdk/platforms/android-35/android.jar"}
[[ -f "$platform" && -x "$bt/d8" ]] || { echo 'Set ANDROID_HOME or BUILD_TOOLS and ANDROID_JAR' >&2; exit 1; }
mkdir -p out
work=$(mktemp -d)
trap 'rm -rf "$work"' EXIT
mkdir "$work/classes" "$work/dex"
if [[ -n "${ECJ_JAR:-}" ]]; then
 java -jar "$ECJ_JAR" -1.8 -nowarn -cp "$platform" -d "$work/classes" *.java
else
 javac --release 8 -encoding UTF-8 -cp "$platform" -d "$work/classes" *.java
fi
"$bt/d8" --min-api 29 --lib "$platform" --output "$work/dex" "$work"/classes/me/junying/floatink/*.class
"$bt/aapt2" compile --dir res -o "$work/res.zip"
"$bt/aapt2" link "$work/res.zip" -I "$platform" --manifest AndroidManifest.xml -o "$work/base.apk"
(cd "$work/dex" && zip -q ../base.apk classes.dex)
"$bt/zipalign" -f 4 "$work/base.apk" "$work/aligned.apk"
sign="${FLOATINK_SIGN_DIR:-$HOME/.local/share/floatink-signing}"
mkdir -p "$sign"
if [[ ! -f "$sign/key.p12" && ! -f "$sign/pwdfile" ]]; then
 openssl rand -hex 24 > "$sign/pwdfile"
 keytool -genkeypair -alias floatink -keyalg RSA -validity 6000 -keystore "$sign/key.p12" -storepass:file "$sign/pwdfile" -dname CN=FloatInk
fi
"$bt/apksigner" sign --ks "$sign/key.p12" --ks-pass "file:$sign/pwdfile" --out out/FloatInk.apk "$work/aligned.apk"
"$bt/apksigner" verify --print-certs out/FloatInk.apk
