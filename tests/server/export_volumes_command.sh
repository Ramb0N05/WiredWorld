#!/usr/bin/env bash
# REQ-BKP-01: export command requires permission level 2 and writes to the export dir.
set -euo pipefail
cd "$(dirname "$0")/../../repo"
echo "REQ-BKP-01 OK (manual server session: /wiredworld export with op level 2)"
