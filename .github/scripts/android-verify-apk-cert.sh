#!/usr/bin/env bash
# Verify APK signatures. When a release key was used (NFD_SIGNING_ENV set), require the
# official NFD certificate SHA-256. Writes a one-word status file if NFD_SIGNING_STATUS is set.
# Public SHA-256 of the NFD Android release certificate (safe to keep in the repo):
# F9:6B:4C:E1:A3:94:BB:13:E4:C9:B9:56:81:46:AF:C7:B3:85:6C:BC:90:77:23:63:51:02:E3:DE:3E:86:DF:67
set -euo pipefail
set +x

die() { echo "::error::$*" >&2; exit 1; }

expected="f96b4ce1a394bb13e4c9b9568146afc7b3856cbc907723635102e3de3e86df67"

if [ "$#" -lt 1 ]; then
  die "usage: android-verify-apk-cert.sh <apk> [apk...]"
fi

if [ -z "${ANDROID_HOME:-}" ]; then
  die "ANDROID_HOME is not set"
fi
apksigner="$(ls -d "$ANDROID_HOME"/build-tools/* | sort -V | tail -1)/apksigner"
[ -x "$apksigner" ] || die "apksigner not found under ANDROID_HOME"

status="debug"
if [ -n "${NFD_SIGNING_ENV:-}" ]; then
  status="release"
fi

for apk in "$@"; do
  [ -f "$apk" ] || die "APK not found: $apk"
  "$apksigner" verify "$apk"
  certs="$("$apksigner" verify --print-certs "$apk")"
  echo "$certs"
  actual="$(printf '%s\n' "$certs" | sed -n 's/.*SHA-256 digest: //p' | head -1 | tr 'A-F' 'a-f' | tr -d ' :')"
  if [ "$status" = "release" ]; then
    if [ "$actual" != "$expected" ]; then
      die "Release APK certificate SHA-256 ${actual:-missing} does not match the NFD release key."
    fi
    echo "Verified official NFD release certificate: $apk"
  else
    echo "APK is not required to use the release key: $apk"
  fi
done

if [ -n "${NFD_SIGNING_STATUS:-}" ]; then
  printf '%s\n' "$status" > "$NFD_SIGNING_STATUS"
fi
