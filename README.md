# RustClear Practice

A local **Minecraft Java 1.8.9** server for Catacombs clears, timed secret routes and Goldor’s P3. Play with a vanilla client or add the [Forge corner map](#corner-map).

[Download ZIP](https://github.com/thesmir/RustClear-Practice/archive/refs/heads/main.zip) · [Commands](#commands) · [Updates](#updates) · [Troubleshooting](#troubleshooting)

## First run

1. Install [stable Rust](https://rustup.rs/) and the tools for your platform.
2. Extract the ZIP. Open the folder containing `setup.sh`.
3. Start a mode from the table below. The first launch downloads the source and rooms, then builds an optimized server. Allow several minutes. Later launches use the existing executable.
4. When the server is listening, open **Multiplayer → Add Server** and join **`127.0.0.1:4972`**. Keep the terminal open.

| Platform | Required tools |
| --- | --- |
| macOS | Xcode Command Line Tools (`xcode-select --install`) |
| Linux | Git, Bash and a C linker. On Debian or Ubuntu, install `git` and `build-essential`. |
| Windows 10/11 · experimental | [Git for Windows](https://gitforwindows.org/), Rust MSVC and Visual Studio Build Tools with **Desktop development with C++** and a Windows SDK |

### Launch modes

Run from the project folder. On Windows, double-click **RustClear.cmd** for a clear or use PowerShell for any mode.

| Mode | macOS / Linux | Windows | In Minecraft |
| --- | --- | --- | --- |
| Dungeon clear | `bash run.sh` | `.\RustClear.cmd` | Talk to Mort or type `/mort` |
| Secret routes | `bash run.sh practice` | `.\RustClear.cmd practice` | Try `/practice Market random 1` |
| Boss practice | `bash run.sh p3` | `.\RustClear.cmd p3` | Use `/p3` or `/boss p1` |

Press **Ctrl+C** to stop. To switch modes, start the next mode and reconnect.

## Commands

Use `/restart` for a fresh session in the same launch mode. You’ll disconnect once. Double-click your saved server in Multiplayer to rejoin. The terminal stays open. Use `/stop` to shut down. Both commands require you to be the only player online.

Type `/help` for the current mode. Use **Tab** to complete room names and terminal types.

### Dungeon clear

| Command | Action |
| --- | --- |
| `/mort` | Open the ready menu |
| `/newrun` | Click the head in the party menu to generate a new dungeon |
| `/room` | Show the current room, its objective and up to three remaining starred mob locations |
| `/dscore` | Show room and secret counts and the projected score after Blood and the boss |
| `/term <type>` | Practice a terminal |

Wither and Blood keys go straight to the party when you clear the room leading to a locked door. Check the sidebar for available keys. Right-click a door to spend one.

### Secret routes

Use `/practice <room> <door> <secrets>`. Choose `north`, `east`, `south`, `west` or `random`. The timer starts when you move and ends at your secret target. Use `/rs` to retry from the same entrance.

### Boss practice

Explore the four arenas and practice P3 mechanics. Full boss fights are outside the current scope.

| Command | Action |
| --- | --- |
| `/boss p1` through `/boss p4` | Visit Maxor, Storm, Goldor or Necron |
| `/fly` · `/fly on` · `/fly off` | Toggle flight or set it explicitly. Flight starts off and resets on reconnect. |
| `/p3` · `/p3 retry` | Start the full route or retry your drill |
| `/p3 s1` through `/p3 s4` | Practice one section |
| `/p3 t1` through `/p3 t5` | Face a terminal in your current section. T5 is exclusive to S2. |
| `/p3 l1` · `/p3 l2` | Face either lever without resetting progress |
| `/term melody` | Practice three timed clicks independently |
| `/p3 next` · `/p3 device` | Jump to the next station or device |
| `/p3 simon` · `/p3 lamps` · `/p3 align` · `/p3 targets` | Practice one device |

Try `/p3 s2`, then `/p3 t5`. Open the terminal and click the button on the active row when its moving pane turns green. A miss pauses the slider. Terminal times start when you open the board. Section times start on the first interaction.

Start at `100 116 40` facing +Z. Finish every terminal, both levers and the device in any order. In S1–S3, the gate opens after five seconds or immediately if you use Superboom during the countdown. In S4, the gold door opens as soon as you finish the last objective and stays open for the rest of the run.

| Device | How to finish |
| --- | --- |
| Simon Says | Press the start button and repeat the flashing pattern for five rounds. |
| Lights | Light all 20 lamps. Each lever powers its own lamp and its direct neighbors. |
| Arrow Align | Right-click the arrows on the 5×5 wall to form a path from green wool to red wool. |
| Targets | Shoot the emerald block with the Terminator each time it moves. Hit all nine targets. |

### Player settings

- **Simulated ping** works in every mode. Use `/ping` to check the setting, `/ping 87` to add 87 ms of round-trip delay, or `/ping 0` to turn it off. Any whole number from 0 to 2000 works. The server saves it locally per username and splits the delay evenly between incoming and outgoing traffic. Normal tick timing still applies.
- **Inventory** saves locally per username. `/resetinv` restores the full kit and resets the layout.
- **AOTV** keeps its usual right-click controls. With [RustClear Corner 4.2](#corner-map) installed, `/etherwarp on` turns left-click into sneak-right-click without a swing. Use `/etherwarp off` to disable it or `/etherwarp` to check. This defaults to off and saves locally per username.
- **Secret preload** is off by default. Use `/preload on` to spawn all remaining secrets immediately during a clear or route, and at the start of future runs. Timed bats still trigger on approach. `/preload off` restores normal spawning on the next run.
- **Mining** uses `/pickaxe new` for temporary openings and `/pickaxe old` for instant restoration. Up to 20 blocks stay open for 10 seconds. Protected blocks stay intact. Crushers remain stationary.
- **Appearance** keeps your username and uses a shared featured skin and cape. The server checks Mojang at startup using curl and falls back to the offline appearance if unavailable.

## Updates

Stop the server first. For a Git checkout, run `git pull --ff-only`. For a ZIP install, extract the new ZIP separately and copy its contents into the existing project folder, keeping `server/` in place.

Run `bash setup.sh --update` in Terminal or Git Bash. Setup builds separately, copies `server/config/` and keeps the previous server under `server-backup.*/server/`. Custom source edits stay in the backup. To roll back, move the new server aside and move the backup’s server folder back into place.

## Corner map

Optional for **Forge 1.8.9**. With JDK 17 or newer, run this from the project folder in Terminal or Git Bash. Supply the actual Forge and LWJGL 2 JAR paths.

```sh
bash client/build.sh "/path/to/forge.jar" "/path/to/lwjgl.jar"
```

Close Minecraft, copy `client/RustClearCorner.jar` into the instance’s `mods` folder and relaunch. Join using `127.0.0.1:4972` or `localhost:4972`. Use `/rcmap` to hide or show the corner map (Corner 4.2+). Your choice is saved in this Minecraft instance. Odin’s Map Info stays enabled if you had it on. Resize with **Shift + [** and **Shift + ]**. Compatible Odin versions can display map info underneath.

## Troubleshooting

| Symptom | What to do |
| --- | --- |
| Rust or Git missing | Reopen Terminal or Git Bash and run `bash setup.sh --check`. If rustup has no default, run `rustup default stable`. |
| Windows cannot find Bash | Open Git Bash in the project folder and run `bash run.sh`. |
| First build interrupted | Run the same launcher again. If an older server exists, follow [Updates](#updates). |
| Address already in use | Stop the other RustClear process with **Ctrl+C**. |
| Odin skips a puzzle or the map disappears after `/newrun` | Try reconnecting first. For a fresh run, use `/restart` and rejoin. |

## Building and testing

`bash setup.sh` builds without launching. `bash setup.sh --test` runs the Rust tests serially. The build applies `practice.patch` to [Moo-ody’s Smalldungeons](https://github.com/Moo-ody/Smalldungeons/tree/833946a55ee7de0b367b45855968f3edb42ede83) and embeds [the matching room data](https://github.com/Moo-ody/Evensmallerdungeonsdata/tree/f38c53b9e1f9fa1a0153aa499d25c283ac1bbfe0). Both revisions are pinned in `setup.sh`. Cargo uses the locked dependencies and release profile.
