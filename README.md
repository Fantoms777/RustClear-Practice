# RustClear Practice

Local Minecraft 1.8.9 dungeon practice based on [Smalldungeons](https://github.com/Moo-ody/Smalldungeons) by Moo-ody. This repository contains a patch and an optional Forge corner map. The setup script fetches the original server at commit `833946a` and the [room data](https://github.com/Moo-ody/Evensmallerdungeonsdata) separately. Access to both repositories is required.

## Start a server

### Windows 10 and 11

1. Install [Git for Windows](https://gitforwindows.org/) and [Rust](https://rustup.rs/) with the default MSVC toolchain. Install the Visual Studio C++ build tools and Windows SDK when prompted.
2. Download and extract the [project ZIP](https://github.com/thesmir/RustClear-Practice/archive/refs/heads/main.zip) into a short local path. Open the folder containing `setup.sh`, right-click inside it and choose **Open Git Bash here**.
3. Run `bash setup.sh` once. Wait for Cargo to finish building.
4. Double-click `RustClear.cmd` to play. For Goldor practice run `.\RustClear.cmd p3` in PowerShell from the project folder. Use `.\RustClear.cmd practice` for individual rooms.

The launcher runs `server\target\release\RustClear.exe`. No WSL is required. Windows support is experimental until verified on a Windows machine.

### macOS and Linux

With Git, Bash and a current Rust toolchain installed, run the following from the project directory.

```sh
bash setup.sh
cd server
./target/release/RustClear
```

For later sessions, repeat just the last two lines from the project directory. For Goldor practice, add `p3` to the launch command. Use `practice` for individual rooms.

### Connect on any platform

Join `localhost:4972` in Minecraft Java Edition 1.8.9. Keep the server window open while playing. Press Ctrl+C there to stop the server.

| Minecraft command | Action |
| --- | --- |
| `/help` | List commands in the current mode |
| `/newrun` | Open the undersized party menu. Click the head to start a fresh run. |
| `/mort` | Open the ready menu |
| `/pickaxe old` | Keep blocks intact |
| `/pickaxe new` | Temporarily mine up to 20 blocks for 10 seconds |
| `/practice <room> <door> <secrets>` | Load a practice room |
| `/rs` | Restart the practice room |
| `/p3 help` | List route and device drills |
| `/boss p1` through `/boss p4` | Visit boss arenas |

The boss arenas support exploration and P3 drills. Full boss battles are unimplemented. Crushers stay stationary in every room. Pickaxe preferences stay in the local server directory.

## Player appearance

At startup the server uses curl to fetch the featured profile’s current signed skin and equipped cape from Mojang. The UUID in the source is public and can be used to look up that profile. All local players use its appearance and keep their own names. Restart the server and reconnect after changing the skin or cape. Mojang and Minecraft may cache earlier textures. If curl is missing or the lookup fails, the server continues with the offline profile. No login or account token is required.

## Optional corner map

From the project directory, use JDK 17 with the Forge 1.8.9 and LWJGL 2 jars from your installation.

```sh
bash client/build.sh /path/to/forge.jar /path/to/lwjgl.jar
```

On Windows, run the same command in Git Bash with your actual jar paths, for example `bash client/build.sh "/c/Minecraft/forge.jar" "/c/Minecraft/lwjgl.jar"`. The script selects the Windows Java classpath separator automatically.

Copy `client/RustClearCorner.jar` into your Forge instance's mods folder while the game is closed. Use Shift + [ and Shift + ] to resize the map. Compatible Odin versions can display map information underneath.

## Verification

From the server directory, run `cargo test --locked --bin RustClear -- --test-threads=1`. The room data repository can change independently of the server commit.
