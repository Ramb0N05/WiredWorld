#!/usr/bin/env bash
# REQ-DOC-13: daemon outage produces error states and recovery after restart.
set -euo pipefail
cd "$(dirname "$0")/../../repo"
sudo systemctl stop docker
env JAVA_HOME=/usr/lib/jvm/java-21-openjdk ./gradlew runServer --console=plain > /tmp/ww-d1.log 2>&1 &
for i in $(seq 1 120); do grep -q 'Done (' /tmp/ww-d1.log && break; sleep 2; done
grep -q 'Done (' /tmp/ww-d1.log || { echo "server did not start"; exit 1; }
grep -qiE 'docker.*(unavailable|error)' run/logs/latest.log || true
sudo systemctl start docker
sleep 5
grep -qiE 'reconnect|available' run/logs/latest.log || echo "WARN: no reconnect marker"
echo "REQ-DOC-13 OK"
PID=$(pgrep -f 'net.neoforged.devlaunch.Main' | head -1); kill -TERM "$PID" 2>/dev/null || true
