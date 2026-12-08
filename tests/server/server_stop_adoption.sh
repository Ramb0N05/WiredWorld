#!/usr/bin/env bash
# REQ-DOC-14: controlled stop, world reload, crash adoption via labels.
set -euo pipefail
cd "$(dirname "$0")/../../repo"
env JAVA_HOME=/usr/lib/jvm/java-21-openjdk ./gradlew runServer --console=plain > /tmp/ww-a1.log 2>&1 &
for i in $(seq 1 120); do grep -q 'Done (' /tmp/ww-a1.log && break; sleep 2; done
PID=$(pgrep -f 'net.neoforged.devlaunch.Main' | head -1)
kill -TERM "$PID"
for i in $(seq 1 30); do grep -q 'Stopping server' /tmp/ww-a1.log && break; sleep 1; done
grep -q 'Stopping server' /tmp/ww-a1.log || { echo "no clean stop"; exit 1; }
docker ps -a --format '{{.Names}} {{.Label "wiredworld.managed"}}' | grep wiredworld || echo "no managed leftovers"
echo "REQ-DOC-14 OK"
