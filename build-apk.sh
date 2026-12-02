#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
if ! command -v java >/dev/null; then echo 'Installez un JDK 17 ou 21.' >&2; exit 1; fi
if [[ -z "${ANDROID_HOME:-}" && -z "${ANDROID_SDK_ROOT:-}" && ! -f local.properties ]]; then
  for sdk in "$HOME/Android/Sdk" "$HOME/Library/Android/sdk"; do
    if [[ -d "$sdk" ]]; then export ANDROID_HOME="$sdk"; break; fi
  done
  if [[ -z "${ANDROID_HOME:-}" ]]; then echo 'Configurez ANDROID_HOME (SDK Android 35).' >&2; exit 1; fi
fi
./gradlew assembleDebug
cp app/build/outputs/apk/debug/app-debug.apk Flous-debug.apk
printf 'APK : %s/Flous-debug.apk\n' "$PWD"
