#!/usr/bin/env bash
# Decode NFD_* Android signing secrets into a keystore + source-able signing.env.
# Prints a single line: "debug" (no secret) or "ready /path/to/signing.env".
# Never prints secret values. keytool output is discarded.
set -euo pipefail
set +x

die() { echo "::error::$*" >&2; exit 1; }

if [ -z "${KEYSTORE_BASE64:-}" ]; then
  if [ "${NFD_REQUIRE_SIGNING:-}" = 1 ]; then
    die "NFD_KEYSTORE_BASE64 is not set; official/tag builds must use the release signing key."
  fi
  echo "debug"
  exit 0
fi

[ -n "${KEYSTORE_PASSWORD:-}" ] || die "NFD_KEYSTORE_PASSWORD is empty."
[ -n "${KEY_ALIAS:-}" ] || die "NFD_KEY_ALIAS is empty."
[ -n "${KEY_PASSWORD:-}" ] || die "NFD_KEY_PASSWORD is empty."
[ -n "${RUNNER_TEMP:-}" ] || die "RUNNER_TEMP is not set."

dir="$RUNNER_TEMP/nfd-signing"
rm -rf "$dir"
mkdir -p "$dir"
chmod 700 "$dir"
raw="$dir/release.key"
umask 077
printf '%s' "$KEYSTORE_BASE64" | base64 -d > "$raw"
chmod 600 "$raw"

can_open() {
  local type="$1"
  keytool -list -keystore "$raw" -storetype "$type" -alias "$KEY_ALIAS" \
    -storepass:env KEYSTORE_PASSWORD >/dev/null 2>"$dir/keytool.err"
}

if can_open PKCS12; then
  storetype=PKCS12
  dest="$dir/release.p12"
elif can_open JKS; then
  storetype=JKS
  dest="$dir/release.jks"
else
  die "The Android release keystore could not be opened as PKCS12 or JKS. Check NFD_* signing secrets and store type."
fi

if ! keytool -certreq -keystore "$raw" -storetype "$storetype" -alias "$KEY_ALIAS" \
    -storepass:env KEYSTORE_PASSWORD -keypass:env KEY_PASSWORD -file "$dir/check.csr" \
    >/dev/null 2>"$dir/keytool.err"; then
  die "The Android release key could not be unlocked. Check NFD_KEY_ALIAS and NFD_KEY_PASSWORD."
fi
rm -f "$dir/check.csr" "$dir/keytool.err"
mv "$raw" "$dest"

{
  printf '%s=%q\n' NFD_KEYSTORE_FILE "$dest"
  printf '%s=%q\n' NFD_KEYSTORE_TYPE "$storetype"
  printf '%s=%q\n' NFD_KEYSTORE_PASSWORD "$KEYSTORE_PASSWORD"
  printf '%s=%q\n' NFD_KEY_ALIAS "$KEY_ALIAS"
  printf '%s=%q\n' NFD_KEY_PASSWORD "$KEY_PASSWORD"
} > "$dir/signing.env"
chmod 600 "$dir/signing.env"
echo "ready $dir/signing.env"
