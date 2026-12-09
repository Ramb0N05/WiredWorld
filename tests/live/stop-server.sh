#!/usr/bin/env bash
# Stops the live server via RCON (graceful) with a kill fallback.
# Usage: stop-server.sh <server-dir>
set -uo pipefail

SERVER_DIR="${1:?server dir required}"
RED='\033[0;31m'; YELLOW='\033[1;33m'; NC='\033[0m'
log()  { echo -e "${YELLOW}[stop]${NC} $*"; }
err()  { echo -e "${RED}[stop][ERROR]${NC} $*" >&2; }

cd "$SERVER_DIR"
PID=""
[ -f server.pid ] && PID="$(cat server.pid)"

if command -v rcon-cli >/dev/null 2>&1; then
  log "sending RCON stop"
  rcon-cli --host 127.0.0.1 --port 25575 --password wiredworld-live stop || true
elif command -v python3 >/dev/null 2>&1; then
  log "sending RCON stop via python"
  python3 - <<'PY' || true
import socket, struct
def rcon(cmd):
    s = socket.create_connection(("127.0.0.1", 25575), timeout=5)
    def send(t, payload):
        data = struct.pack("<ii", 0, t) + payload.encode() + b"\x00\x00"
        s.sendall(struct.pack("<i", len(data)) + data)
    send(3, "wiredworld-live")
    send(2, cmd)
    s.close()
rcon("stop")
PY
fi

for i in $(seq 1 30); do
  [ -n "$PID" ] && kill -0 "$PID" 2>/dev/null || break
  sleep 1
done
if [ -n "$PID" ] && kill -0 "$PID" 2>/dev/null; then
  err "server still running, sending SIGTERM to $PID"
  kill "$PID" || true
fi
rm -f server.pid
log "server stopped"
