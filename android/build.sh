set -e
cd "$(dirname "$0")"
python3 web.py
J=/usr/lib/android-sdk/platforms/android-23/android.jar
rm -rf obj out; mkdir -p obj out
aapt package -f -M AndroidManifest.xml -S res -A assets -I $J -0 arsc -0 jpg -0 woff2 --min-sdk-version 29 --target-sdk-version 34 --version-code ${1:-1} --version-name ${2:-0.${1:-1}} -F out/u.apk
javac -nowarn -source 8 -target 8 -bootclasspath $J -d obj src/no/skogslogg/app/Main.java 2>&1 | grep -v "^warning\|^Note" || true
dalvik-exchange --dex --min-sdk-version=26 --output=out/classes.dex obj
(cd out && aapt add u.apk classes.dex >/dev/null)
zipalign -p -f 4 out/u.apk out/a.apk
: "${KEYSTORE:?set KEYSTORE to your signing key}" "${KEYPASS:?set KEYPASS}"
apksigner sign --v2-signing-enabled true --ks "$KEYSTORE" --ks-pass env:KEYPASS --out "Skogslogg test.apk" out/a.apk
apksigner verify -v "Skogslogg test.apk" | head -5
ls -l "Skogslogg test.apk"; aapt dump badging "Skogslogg test.apk" | grep -E "package|sdkVersion|permission|label:"
