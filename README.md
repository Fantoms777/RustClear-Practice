# RustClear Practice

Practice Catacombs clears, timed secret routes and Goldor’s P3 on a local **Minecraft Java 1.8.9** server. Add the [Forge corner map](#optional-corner-map) for an in-game overlay.

**[Download ZIP](https://github.com/thesmir/RustClear-Practice/archive/refs/heads/main.zip)** · [Setup](#setup) · [Launch modes](#launch-modes) · [Commands](#commands)

## Setup

Extract the ZIP and open the folder containing `setup.sh`. Install the tools for your platform, then run `bash setup.sh` **once** in that folder.

| Platform | Requirements | Where to run setup |
| --- | --- | --- |
| Windows 10/11 (experimental) | [Git for Windows](https://gitforwindows.org/), [Rust](https://rustup.rs/) with MSVC, Visual Studio C++ Build Tools and Windows SDK | Right-click the folder and choose **Open Git Bash here** |
| macOS / Linux | Git, Bash, [Rust](https://rustup.rs/) and a system linker | Terminal |

Setup downloads [Smalldungeons](https://github.com/Moo-ody/Smalldungeons/tree/833946a55ee7de0b367b45855968f3edb42ede83) by Moo-ody and its [room data](https://github.com/Moo-ody/Evensmallerdungeonsdata), applies the practice patch and builds the server. Wait for Cargo to finish.

## Launch modes

- **Windows** — Open PowerShell in the project folder, or double-click **RustClear.cmd** for a dungeon clear.
- **macOS / Linux** — Open Terminal in the project folder and run `cd server` first.

Choose one mode.

| Mode | Windows · PowerShell | macOS / Linux · Terminal |
| --- | --- | --- |
| Dungeon clear | `.\RustClear.cmd` | `./target/release/RustClear` |
| Single room | `.\RustClear.cmd practice` | `./target/release/RustClear practice` |
| Goldor P3 | `.\RustClear.cmd p3` | `./target/release/RustClear p3` |

In Minecraft, choose **Multiplayer → Direct Connect**, enter **`localhost:4972`** and join. Keep the server window open. To switch modes, stop the server with **Ctrl+C**, launch another mode and reconnect.

## Commands

Type `/help` for the current mode. Press **Tab** to complete room names and terminal types.

| Mode | Command | What it does |
| --- | --- | --- |
| Clear | `/mort` | Open the ready menu |
| Clear | `/newrun` | Open the party menu, then click the head for a fresh run |
| Clear | `/dscore show` | Show the score breakdown |
| Clear | `/term <type>` | Practice a terminal |
| Room | `/practice <room> <door> <secrets>` | Choose an entrance and a secret target. Use `random` for any available door |
| Room | `/rs` | Restart from the same entrance |
| P3 | `/p3` · `/p3 retry` | Start the full route or retry your drill |
| P3 | `/p3 s1` through `/p3 s4` | Practice one section |
| P3 | `/p3 next` · `/p3 device` | Jump to the next station or the device |
| P3 | `/p3 simon` · `/p3 lamps` · `/p3 align` · `/p3 targets` | Practice a specific device |
| P3 | `/boss p1` through `/boss p4` | Explore a boss arena |

**Room timer** — The clock starts when you move and stops when you reach your secret target.

**Inventory** — Hotbar and inventory layouts save locally per username across all modes. Use `/resetinv` to restore the full kit and save the default layout.

**Mining** — `/pickaxe new` removes eligible blocks for 10 seconds. Mining a 21st block restores the oldest one. Use `/pickaxe old` for instant restoration. Your choice is saved locally.

**Practice limits** — Boss arenas support exploration and P3 drills. Full boss fights aren’t implemented. Crushers stay stationary.

**Appearance** — Everyone keeps their username and shares the featured skin and cape. The server checks Mojang at startup using curl and falls back to the offline appearance if the lookup fails.

## Optional corner map

With JDK 17 installed, run this from the project folder in Terminal or Git Bash. Replace both paths with your Forge 1.8.9 and LWJGL 2 JARs.

```sh
bash client/build.sh "/path/to/forge.jar" "/path/to/lwjgl.jar"
```

Close Minecraft, copy `client/RustClearCorner.jar` into your Forge instance’s `mods` folder and relaunch. Use **Shift + [** to shrink the map and **Shift + ]** to enlarge it. Compatible Odin versions can show map info underneath.
