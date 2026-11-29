#!/usr/bin/env bash
# Decode NFD_* Android signing secrets into a keystore + source-able signing.env.
# Prints a single line: "debug" (no secret) or "ready /path/to/signing.env".
# Never prints secret values. keytool/jarsigner output is discarded.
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
mv "$raw" "$dest"

# jarsigner decrypts the private key, unlike keytool -list. PKCS12 keys often use the
# store password even when a separate key password is configured.
mkdir -p "$dir/probe"
printf 'nfd\n' > "$dir/probe/nfd.txt"
jar cf "$dir/probe.jar" -C "$dir/probe" nfd.txt

sign_probe() {
  local pass_var="$1"
  jarsigner -keystore "$dest" -storetype "$storetype" \
    -storepass:env KEYSTORE_PASSWORD -keypass:env "$pass_var" \
    -signedjar "$dir/probe-signed.jar" "$dir/probe.jar" "$KEY_ALIAS" \
    >/dev/null 2>"$dir/jarsigner.err"
}

if sign_probe KEY_PASSWORD; then
  :
elif sign_probe KEYSTORE_PASSWORD; then
  KEY_PASSWORD="$KEYSTORE_PASSWORD"
  echo "::notice::The signing key unlocks with the keystore password." >&2
else
  die "The Android release key could not be unlocked for signing. Check NFD_KEY_ALIAS and NFD_KEY_PASSWORD."
fi
rm -rf "$dir/probe" "$dir/probe.jar" "$dir/probe-signed.jar" "$dir/keytool.err" "$dir/jarsigner.err"

{
  printf '%s=%q\n' NFD_KEYSTORE_FILE "$dest"
  printf '%s=%q\n' NFD_KEYSTORE_TYPE "$storetype"
  printf '%s=%q\n' NFD_KEYSTORE_PASSWORD "$KEYSTORE_PASSWORD"
  printf '%s=%q\n' NFD_KEY_ALIAS "$KEY_ALIAS"
  printf '%s=%q\n' NFD_KEY_PASSWORD "$KEY_PASSWORD"
} > "$dir/signing.env"
chmod 600 "$dir/signing.env"
echo "ready $dir/signing.env"
