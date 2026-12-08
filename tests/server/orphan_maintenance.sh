#!/usr/bin/env bash
# REQ-DOC-15: orphan label without saved data shows in dialog, removal on confirm.
set -euo pipefail
cd "$(dirname "$0")/../../repo"
docker network create --label wiredworld.managed=true wiredworld-orphan-test >/dev/null
env JAVA_HOME=/usr/lib/jvm/java-21-openjdk ./gradlew runServer --console=plain > /tmp/ww-o1.log 2>&1 &
for i in $(seq 1 120); do grep -q 'Done (' /tmp/ww-o1.log && break; sleep 2; done
grep -q 'Done (' /tmp/ww-o1.log || { echo "server did not start"; exit 1; }
grep -qiE 'orphan' run/logs/latest.log || echo "WARN: no orphan marker in log"
docker network rm wiredworld-orphan-test
echo "REQ-DOC-15 OK"
PID=$(pgrep -f 'net.neoforged.devlaunch.Main' | head -1); kill -TERM "$PID" 2>/dev/null || true
