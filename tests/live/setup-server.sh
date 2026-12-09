#!/usr/bin/env bash
# Prepares a dedicated NeoForge server directory with the WiredWorld jar in mods/.
# Usage: setup-server.sh <mc-version> <neo-version> <server-dir> <mod-jar>
set -euo pipefail

MC_VERSION="${1:?mc version required}"
NEO_VERSION="${2:?neo version required}"
SERVER_DIR="${3:?server dir required}"
MOD_JAR="${4:?mod jar required}"

RED='\033[0;31m'; YELLOW='\033[1;33m'; NC='\033[0m'
log()  { echo -e "${YELLOW}[setup]${NC} $*"; }
err()  { echo -e "${RED}[setup][ERROR]${NC} $*" >&2; }

command -v java >/dev/null || { err "java not found"; exit 1; }
[ -f "$MOD_JAR" ] || { err "mod jar not found: $MOD_JAR"; exit 1; }

mkdir -p "$SERVER_DIR"
cd "$SERVER_DIR"

INSTALLER="neoforge-${NEO_VERSION}-installer.jar"
if [ ! -f "$INSTALLER" ]; then
  log "downloading NeoForge installer ${NEO_VERSION}"
  curl -sfL -o "$INSTALLER" \
    "https://maven.neoforged.net/releases/net/neoforged/neoforge/${NEO_VERSION}/${INSTALLER}" \
    || { err "failed to download installer"; exit 1; }
fi

if [ ! -f run.sh ] && [ ! -f run.bat ]; then
  log "installing dedicated server into $SERVER_DIR"
  java -jar "$INSTALLER" --installServer . || { err "server install failed"; exit 1; }
fi

mkdir -p mods
cp "$MOD_JAR" mods/
log "mod jar installed: mods/$(basename "$MOD_JAR")"

# Headless-friendly defaults + RCON for remote control during live tests.
if [ -f server.properties ]; then
  sed -i -e 's/^enable-rcon=.*/enable-rcon=true/' \
         -e 's/^rcon.port=.*/rcon.port=25575/' \
         -e 's/^rcon.password=.*/rcon.password=wiredworld-live/' \
         -e 's/^online-mode=.*/online-mode=false/' server.properties
  grep -q '^enable-rcon=true' server.properties || echo 'enable-rcon=true' >> server.properties
  grep -q '^rcon.port=' server.properties || echo 'rcon.port=25575' >> server.properties
  grep -q '^rcon.password=' server.properties || echo 'rcon.password=wiredworld-live' >> server.properties
fi

if [ ! -f eula.txt ]; then
  echo 'eula=true' > eula.txt
fi

log "server ready in $SERVER_DIR (start with start-server.sh)"
