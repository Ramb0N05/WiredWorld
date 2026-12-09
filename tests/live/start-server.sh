#!/usr/bin/env bash
# Starts the dedicated server headless in the background (nohup) and records the PID.
# Usage: start-server.sh <server-dir>
set -euo pipefail

SERVER_DIR="${1:?server dir required}"
RED='\033[0;31m'; YELLOW='\033[1;33m'; NC='\033[0m'
log()  { echo -e "${YELLOW}[start]${NC} $*"; }
err()  { echo -e "${RED}[start][ERROR]${NC} $*" >&2; }

cd "$SERVER_DIR"
if [ -f server.pid ] && kill -0 "$(cat server.pid)" 2>/dev/null; then
  err "server already running (pid $(cat server.pid))"
  exit 1
fi

if [ -f run.sh ]; then
  nohup ./run.sh --nogui > console.log 2>&1 &
else
  # Fallback: launch the neoforge server jar directly.
  nohup java -jar neoforge-*-server.jar --nogui > console.log 2>&1 &
fi
echo $! > server.pid
log "server starting, pid $(cat server.pid), logs: $SERVER_DIR/logs/latest.log, $SERVER_DIR/logs/wiredworld/wiredworld.log"
