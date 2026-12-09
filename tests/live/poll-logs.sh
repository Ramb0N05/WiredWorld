#!/usr/bin/env bash
# Polls the live server logs during a session. ERROR lines are printed red,
# WARN lines yellow; the WiredWorld mod log (logs/wiredworld/wiredworld.log)
# is tailed alongside logs/latest.log.
# Usage: poll-logs.sh <server-dir> [interval-seconds]
set -uo pipefail

SERVER_DIR="${1:?server dir required}"
INTERVAL="${2:-5}"
RED='\033[0;31m'; YELLOW='\033[1;33m'; NC='\033[0m'

LATEST="$SERVER_DIR/logs/latest.log"
MODLOG="$SERVER_DIR/logs/wiredworld/wiredworld.log"

echo -e "${YELLOW}[poll]${NC} watching $LATEST and $MODLOG (interval ${INTERVAL}s, Ctrl-C to stop)"

colorize() {
  while IFS= read -r line; do
    case "$line" in
      *ERROR*|*FATAL*) echo -e "${RED}${line}${NC}" ;;
      *WARN*)         echo -e "${YELLOW}${line}${NC}" ;;
      *)              echo "$line" ;;
    esac
  done
}

touch "$LATEST" 2>/dev/null || true
mkdir -p "$(dirname "$MODLOG")" 2>/dev/null || true
touch "$MODLOG" 2>/dev/null || true

tail -n 0 -F "$LATEST" "$MODLOG" 2>/dev/null | colorize
