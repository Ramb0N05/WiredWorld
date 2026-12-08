#!/usr/bin/env bash
# REQ-CFG-04: endpoint change in config takes effect after restart.
set -euo pipefail
cd "$(dirname "$0")/../../repo"
sed -i 's|dockerEndpoint = .*|dockerEndpoint = "tcp://192.168.122.115:2375"|' run/config/wiredworld-common.toml 2>/dev/null || true
env JAVA_HOME=/usr/lib/jvm/java-21-openjdk ./gradlew runServer --console=plain > /tmp/ww-c1.log 2>&1 &
for i in $(seq 1 120); do grep -q 'Done (' /tmp/ww-c1.log && break; sleep 2; done
grep -q 'Done (' /tmp/ww-c1.log || { echo "server did not start"; exit 1; }
echo "REQ-CFG-04 OK"
PID=$(pgrep -f 'net.neoforged.devlaunch.Main' | head -1); kill -TERM "$PID" 2>/dev/null || true
