#!/usr/bin/env bash
# Macht einen Absturzbericht aus einer Release-Version lesbar (R8 kürzt Klassen- und Methodennamen).
#
#   tools/retrace.sh dist/release-1.0.0/mapping-1.0.0.txt bericht.txt
#
# bericht.txt ist der Text aus der Support-E-Mail (ab „Stack trace:“ genügt). Nutzt „retrace“ aus den
# Android-SDK-Kommandozeilenwerkzeugen.
set -euo pipefail
if [[ $# -ne 2 ]]; then
  echo "Aufruf: $0 <mapping.txt> <bericht.txt>" >&2
  exit 2
fi
sdk="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-}}"
if [[ -z "$sdk" && -f "$(dirname "$0")/../local.properties" ]]; then
  sdk=$(sed -n 's/^sdk.dir=//p' "$(dirname "$0")/../local.properties")
fi
tool="$sdk/cmdline-tools/latest/bin/retrace"
if [[ ! -x "$tool" ]]; then
  echo "retrace nicht gefunden ($tool). Android-SDK-Kommandozeilenwerkzeuge installieren." >&2
  exit 1
fi
"$tool" "$1" "$2"
