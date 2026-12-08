# WiredWorld

This project was developed with AI assistance (Mistral Vibe Code).

WiredWorld is a Minecraft mod (NeoForge) that brings virtualized computers, routers, switches, modems, browsers and monitors into the world, each backed by a real Docker container on the host.

![WiredWorld](src/main/resources/icon.png)

[![Build status](https://github.com/Ramb0N05/WiredWorld/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/Ramb0N05/WiredWorld/actions/workflows/ci.yml?query=branch%3Amain)
[![Release](https://img.shields.io/github/v/release/Ramb0N05/WiredWorld?filter=v1.0.0&label=release)](https://github.com/Ramb0N05/WiredWorld/releases)

## Distribution

WiredWorld is distributed exclusively via CurseForge and GitHub. Dual installation of the full and client artifacts on the same server is not supported.

## Admin browser

The admin browser computer is the documented exception for creative-only availability: it has no crafting recipe and is only available to players in creative mode or with permission level 2.

## Supported versions

The repository is a single-branch project built with [Stonecutter](https://stonecutter.kikugie.dev/). Both Minecraft versions are built from the `main` branch; release artifacts use the version schema `1.0.0+<mc_version>`.

| Minecraft | NeoForge | Java |
|-----------|----------|------|
| 1.21.1    | 21.1.268 | 21   |
| 26.3      | 26.3.0.119 | 25 |

## Blocks

| Block | Image |
|-------|-------|
| Computer | ![Computer](docs/img/blocks/computer.png) |
| Router | ![Router](docs/img/blocks/router.png) |
| Switch | ![Switch](docs/img/blocks/switch.png) |
| Modem | ![Modem](docs/img/blocks/modem.png) |
| Network cable | ![Network cable](docs/img/blocks/network_cable.png) |
| Browser computer | ![Browser computer](docs/img/blocks/browser_computer.png) |
| Admin browser computer | ![Admin browser computer](docs/img/blocks/admin_browser_computer.png) |
| PoE injector | ![PoE injector](docs/img/blocks/poe_injector.png) |
| PoE switch | ![PoE switch](docs/img/blocks/poe_switch.png) |
| PoE extractor | ![PoE extractor](docs/img/blocks/poe_extractor.png) |
| Monitor | ![Monitor](docs/img/blocks/monitor.png) |
| Monitor cable | ![Monitor cable](docs/img/blocks/monitor_cable.png) |

## Items

| Item | Image |
|------|-------|
| Circuit board | ![Circuit board](docs/img/items/circuit_board.png) |
| Copper coil | ![Copper coil](docs/img/items/copper_coil.png) |

All blocks also have a block item using the block texture shown above.

## Recipes

| Recipe | Image |
|--------|-------|
| Browser computer | ![Browser computer recipe](docs/img/recipes/browser_computer.png) |
| Circuit board | ![Circuit board recipe](docs/img/recipes/circuit_board.png) |
| Computer | ![Computer recipe](docs/img/recipes/computer.png) |
| Copper coil (x2) | ![Copper coil recipe](docs/img/recipes/copper_coil.png) |
| Modem | ![Modem recipe](docs/img/recipes/modem.png) |
| Monitor | ![Monitor recipe](docs/img/recipes/monitor.png) |
| Monitor cable (x8) | ![Monitor cable recipe](docs/img/recipes/monitor_cable.png) |
| Network cable (x12) | ![Network cable recipe](docs/img/recipes/network_cable.png) |
| PoE extractor | ![PoE extractor recipe](docs/img/recipes/poe_extractor.png) |
| PoE injector | ![PoE injector recipe](docs/img/recipes/poe_injector.png) |
| PoE switch | ![PoE switch recipe](docs/img/recipes/poe_switch.png) |
| Router | ![Router recipe](docs/img/recipes/router.png) |
| Switch | ![Switch recipe](docs/img/recipes/switch.png) |

The admin browser computer intentionally has no crafting recipe (creative mode or permission level 2 only, see [Admin browser](#admin-browser)).
