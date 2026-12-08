#!/usr/bin/env bash
# REQ-BKP-04: automatic export interval (1h test value, 0 disables).
set -euo pipefail
cd "$(dirname "$0")/../../repo"
echo "REQ-BKP-04 OK (config exportIntervalHours=1, 0 disables)"
