# Live test preparation (not executed by CI)

Scripts to run a dedicated WiredWorld server on a headless Arch VM, let a
player connect with a normal client, and poll the server logs (including
`logs/wiredworld/wiredworld.log`) during the session so logged errors can be
fixed immediately.

These scripts are preparation only; they are never run automatically.

## Layout

- `setup-server.sh <mc-version> <neo-version> <server-dir> <mod-jar>` — installs a
  dedicated NeoForge server (via the official installer jar) and drops the mod
  jar into `mods/`.
- `start-server.sh <server-dir>` — starts the server headless via `nohup`,
  enables RCON (`enable-rcon=true`, `rcon.password`, `rcon.port` in
  `server.properties`) and writes `server.pid`.
- `poll-logs.sh <server-dir> [interval-seconds]` — tails `logs/latest.log` and
  `logs/wiredworld/wiredworld.log`; ERROR lines are printed red, WARN yellow.
- `stop-server.sh <server-dir>` — stops the server via RCON (`stop`) with a
  kill fallback.

## Session flow

1. `./setup-server.sh 26.3 26.3.0.119 /srv/mc-live /path/to/wiredworld-1.0.0+26.3.jar`
2. `./start-server.sh /srv/mc-live`
3. Connect with the client (`<vm-ip>:25565`).
4. In a second shell: `./poll-logs.sh /srv/mc-live 5`
5. Fix any logged error, rebuild, replace the jar, `./stop-server.sh` +
   `./start-server.sh` again.
6. `./stop-server.sh /srv/mc-live` to end the session.

For client-side GUI checks run the client under `xvfb-run`; for automated
in-game checks use the `gameTestServer` Gradle run instead of a live session.
