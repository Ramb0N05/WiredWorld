# LIVE-TESTS — Live Test Concept for WiredWorld

This document describes the *concept* of the manual live-test procedure only.
It intentionally contains **no test results**. Record findings in the session
log / issue tracker, not here.

## Goals

Verify the mod on a real dedicated NeoForge server with a real human player,
for each supported Minecraft version (order: `1.21.1` first, then `26.3`).
The player connects with a normal client that loads the client jar
(`wiredworld-client` artifact) so client-side rendering and GUIs are exercised.

## Environment

- Headless server VM (Arch Linux), reached via the sandbox-relay
  (`relay_agent_client.py`, submitter role only).
- Scripts in `tests/live/`:
  - `setup-server.sh <mc-version> <neo-version> <server-dir> <mod-jar>`
  - `start-server.sh <server-dir>` (headless `nohup`, enables RCON on port
    `25575`, writes `server.pid`)
  - `poll-logs.sh <server-dir> [interval-seconds]` (tails `logs/latest.log`
    and `logs/wiredworld/wiredworld.log`)
  - `stop-server.sh <server-dir>` (RCON `stop`, kill fallback)
- RCON: port `25575` — used for chat messages to the player (`say`), player
  tracking (`list`), and server control (`stop`).
- 26.3 sessions additionally install Mekanism
  (`Mekanism-Engineer-Edition-26.3-Alpha-15.jar` from ForgeCDN) into `mods/`
  to test cable soft-compat visually.

## Session Flow (per MC version)

1. Run the standard test suite first (unit tests + GameTest server) and publish
   fresh artifacts; live tests only start after those are green.
2. `setup-server.sh` + `start-server.sh`; report server IP and port to the
   player. Default server port: `25565`.
3. Wait for exactly one player to connect (first connection; poll RCON
   `list` / server log). No other players on the server during the session.
4. Announce each test step to the player via in-game chat (RCON `say`), one
   step at a time. Wait until the player confirms execution (chat or RCON).
5. Track player actions exactly: server log + `logs/wiredworld/wiredworld.log`
   (device registrations, GUI opens), RCON `list`, and player chat messages.
6. Log every observed defect with timestamp, coordinates, and expected vs
   actual behavior.
7. When the player writes `Bereit` ("ready") in chat: stop the server, apply
   fixes, rebuild artifacts, restart, and re-run the affected steps.
8. Switch to the next MC version only after the current one is fully tested or
   the player writes `Next` in chat.

## Test Matrix (actions the player performs)

Use explicit coordinates (e.g. via `/tp` or chat-reported positions) when
referencing locations. Suggested structure; extend per version as needed.

| # | Area | Player action | Expected result |
|---|------|---------------|-----------------|
| 1 | Artifact / variant | Open any device GUI (right-click) | GUI opens; with the full variant installed no "simulation only in full version" hint; with minimal client the hint shows |
| 2 | Cables | Place `network_cable` next to computer/router/switch/PoE/monitor | Cable arm connects toward that block |
| 3 | Cables | Place `network_cable` next to another `network_cable` or a Mekanism cable | No connection arm (network cables never connect to cables) |
| 4 | Monitor cable | Place `monitor_cable` next to a monitor | Connection arm forms |
| 5 | Monitor cable | Place `monitor_cable` next to computer/modem/router/other cable | No connection arm (monitors only) |
| 6 | Cable models | Build an L-shaped and a vertical cable run | Arms form a continuous model along every connection, incl. up/down |
| 7 | Power | Place `computer` with no energy input | `powered=false`, no power-on beep, no container activity/errors |
| 8 | Power | Feed energy (redstone signal or FE) into a device | `powered=true` flips, power-on beep once |
| 9 | Power | Remove the energy input | `powered=false` again |
| 10 | Browser | Place `browser_computer`, power it, open GUI | No errors in `wiredworld.log` when unpowered; GUI opens |
| 11 | Monitor multiblock | Place a 2x2 (then 3x2) rectangle of same-facing monitors | Multiblock forms (WIDTH/HEIGHT/COLUMN/ROW set), one continuous screen texture across all segments |
| 12 | Monitor multiblock | Break one segment of the rectangle | Multiblock dissolves, remaining monitors fall back to 1x1 |
| 13 | Switch multiblock | Place a straight line of switches (2..8) | Multiblock forms; L-shape does not |
| 14 | GUI | Right-click each device type | Correct screen opens, game does not pause |
| 15 | Logs | Play ~5 min | No ERROR lines in `logs/latest.log` / `logs/wiredworld/wiredworld.log` (except documented docker-unavailable errors when no engine is reachable) |

## Communication Protocol (agent <-> player)

- Agent -> player: RCON `say` messages on port 25575 (short, numbered steps,
  include coordinates when needed).
- Player -> agent: in-game chat. Control words:
  - `Bereit` — current version finished; agent may stop the server, fix, retest.
  - `Next` — skip to the next MC version.
- Agent tracks the player via `logs/wiredworld/wiredworld.log`,
  `logs/latest.log`, and RCON queries; findings are logged per step with
  coordinates and log line references.

## Automation Notes (for agents)

- All VM interaction goes through `relay_agent_client.py`
  (`run(cmd)`, `batch(cmds)`, `vm_put`/`vm_get`); never use the sandboxrelay
  connector for these tasks.
- RCON example: `rcon-cli --port 25575 --password <pw> "say ..."` or any
  RCON client; the password is set by `setup-server.sh` in
  `server.properties`.
- Keep exactly one live server running at a time; always `stop-server.sh`
  before switching versions.
- Do not record results in this file; keep it a stable, reusable concept doc.
