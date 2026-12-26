set -e
cd "$(dirname "$0")"
python3 web.py
J=/usr/lib/android-sdk/platforms/android-23/android.jar
rm -rf obj out; mkdir -p obj out
aapt package -f -M AndroidManifest.xml -S res -A assets -I $J -0 arsc -0 jpg -0 woff2 -F out/u.apk
javac -nowarn -source 8 -target 8 -bootclasspath $J -d obj src/no/skogslogg/app/Main.java 2>&1 | grep -v "^warning\|^Note" || true
dalvik-exchange --dex --min-sdk-version=26 --output=out/classes.dex obj
(cd out && aapt add u.apk classes.dex >/dev/null)
zipalign -p -f 4 out/u.apk out/a.apk
# Without a key (as on F-Droid) stop here with an unsigned app.
if [ -z "${KEYSTORE:-}" ]; then echo "Unsigned app: android/out/a.apk"; exit 0; fi
: "${KEYPASS:?set KEYPASS}"
apksigner sign --v2-signing-enabled true --ks "$KEYSTORE" --ks-pass env:KEYPASS --out out/Skogslogg.apk out/a.apk
apksigner verify -v out/Skogslogg.apk | head -5
aapt dump badging out/Skogslogg.apk | grep -E "package|sdkVersion|permission|label:"
