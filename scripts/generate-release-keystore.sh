#!/usr/bin/env bash
# Creates a private release keystore for local/CI use. Secrets never belong in git.
set -euo pipefail

STORE="${1:-signing/release.jks}"
ALIAS="${2:-stillwater}"
PASSWORD="${3:-}"

if [ -z "$PASSWORD" ]; then
  echo "usage: scripts/generate-release-keystore.sh <path> <alias> <password>" >&2
  exit 2
fi

mkdir -p "$(dirname "$STORE")"
keytool -genkeypair -v -keystore "$STORE" -alias "$ALIAS" \
  -keyalg RSA -keysize 4096 -validity 10000 \
  -storepass "$PASSWORD" -keypass "$PASSWORD" \
  -dname "CN=Stillwater Home, OU=Release, O=Stillwater Home, L=Local, ST=Local, C=IN"

cat <<EOF
Created $STORE (git-ignored). Create keystore.properties in the project root:

storeFile=$STORE
keyAlias=$ALIAS
storePassword=<the password you passed>
keyPassword=<the password you passed>
EOF
