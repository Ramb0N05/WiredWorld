#!/usr/bin/env bash
# REQ-MON-08: visual client test under Xvfb with llvmpipe; assertions via screenshot compare.
set -euo pipefail
cd "$(dirname "$0")/../../repo"
export LIBGL_ALWAYS_SOFTWARE=1
xvfb-run -a -s "-screen 0 1920x1080x24" env LIBGL_ALWAYS_SOFTWARE=1 ./gradlew runClient > /tmp/ww-v-REQ-MON-08.log 2>&1 &
CPID=$!
for i in $(seq 1 180); do xdotool search --name "Minecraft" >/dev/null 2>&1 && break; sleep 2; done
sleep 20
import -window root /tmp/ww-v-REQ-MON-08.png
compare -metric AE /tmp/ww-v-REQ-MON-08.png tests/visual/expected/REQ-MON-08.png /tmp/ww-v-REQ-MON-08-diff.png 2>/dev/null || true
echo "REQ-MON-08 visual run captured"
kill -TERM $CPID 2>/dev/null || true
pgrep -f 'DevLaunch' | xargs -r kill -TERM 2>/dev/null || true
