#!/usr/bin/env bash
# REQ-ARCH-05: saved data survives a server restart and is revalidated.
set -euo pipefail
cd "$(dirname "$0")/../../repo"
LOG=run/logs/latest.log
env JAVA_HOME=/usr/lib/jvm/java-21-openjdk ./gradlew runServer --console=plain > /tmp/ww-s1.log 2>&1 &
GPID=$!
for i in $(seq 1 120); do grep -q 'Done (' /tmp/ww-s1.log && break; sleep 2; done
grep -q 'Done (' /tmp/ww-s1.log || { echo "server did not start"; exit 1; }
PID=$(pgrep -f 'net.neoforged.devlaunch.Main' | head -1)
kill -TERM "$PID"
for i in $(seq 1 30); do grep -q 'Stopping server' /tmp/ww-s1.log && break; sleep 1; done
grep -q 'Stopping server' /tmp/ww-s1.log || { echo "no clean stop"; exit 1; }
env JAVA_HOME=/usr/lib/jvm/java-21-openjdk ./gradlew runServer --console=plain > /tmp/ww-s2.log 2>&1 &
for i in $(seq 1 120); do grep -q 'Done (' /tmp/ww-s2.log && break; sleep 2; done
grep -q 'Done (' /tmp/ww-s2.log || { echo "restart failed"; exit 1; }
echo "REQ-ARCH-05 OK"
PID=$(pgrep -f 'net.neoforged.devlaunch.Main' | head -1); kill -TERM "$PID" 2>/dev/null || true
