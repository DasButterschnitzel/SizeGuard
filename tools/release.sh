#!/usr/bin/env bash
# Baut das signierte Release-Bundle für Google Play und legt es mit der R8-Zuordnung (mapping.txt) ab.
# Lädt nichts hoch. Voraussetzung: keystore.properties mit dem Upload-Schlüssel (siehe keystore.properties.example).
#
#   tools/release.sh            → Lint, alle Tests, signiertes Bundle nach dist/release-<version>/
#
# mapping.txt braucht man, um Absturzberichte aus „Problem melden“ lesbar zu machen (tools/retrace.sh) und für
# die Play Console (App-Bundle-Explorer → Downloads → Deobfuscation-Datei hochladen).
set -euo pipefail
cd "$(dirname "$0")/.."

if [[ ! -f keystore.properties && -z "${PIP_KEYSTORE_FILE:-}" ]]; then
  echo "Kein Upload-Schlüssel: keystore.properties fehlt (Vorlage: keystore.properties.example)." >&2
  exit 1
fi

version=$(sed -n 's/^ *versionName = "\(.*\)"/\1/p' app/build.gradle.kts)
code=$(sed -n 's/^ *versionCode = \([0-9]*\)/\1/p' app/build.gradle.kts)
out="dist/release-$version"
echo "Sizeguard $version (versionCode $code)"

# GRADLE_ARGS z. B. "--offline", falls ohne Netz gebaut wird.
./gradlew ${GRADLE_ARGS:-} :app:lintDebug :core:test :app:testDebugUnitTest :app:bundleRelease

mkdir -p "$out"
cp app/build/outputs/bundle/release/app-release.aab "$out/Sizeguard-$version.aab"
cp app/build/outputs/mapping/release/mapping.txt "$out/mapping-$version.txt"

# Signatur prüfen: Das Bundle muss signiert sein, und zwar mit dem Upload-Schlüssel, nicht mit dem Debug-Schlüssel.
# (jarsigner endet auch bei unsignierten Dateien mit 0, darum „jar verified“ verlangen; den Unterzeichner zeigt keytool.)
jarsigner -verify "$out/Sizeguard-$version.aab" > "$out/signatur.txt" 2>&1 || true
if ! grep -q "jar verified" "$out/signatur.txt"; then
  echo "Das Bundle ist nicht (gültig) signiert, siehe $out/signatur.txt" >&2
  exit 1
fi
keytool -printcert -jarfile "$out/Sizeguard-$version.aab" > "$out/zertifikat.txt" 2>&1
if grep -q "CN=Android Debug" "$out/zertifikat.txt"; then
  echo "Achtung: Das Bundle ist mit dem Debug-Schlüssel signiert." >&2
  exit 1
fi
echo "Signiert von: $(grep -m1 -E '^(Owner|Eigentümer):' "$out/zertifikat.txt")"
(cd "$out" && sha256sum "Sizeguard-$version.aab" "mapping-$version.txt" > SHA256SUMS.txt)
echo "Fertig: $out (nicht hochgeladen)"
ls -l "$out"
