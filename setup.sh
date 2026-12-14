#!/usr/bin/env bash
# Build from exact inputs. Never patch a working installation in place.
set -euo pipefail
cd "$(dirname "$0")"

source_rev=833946a55ee7de0b367b45855968f3edb42ede83
data_rev=f38c53b9e1f9fa1a0153aa499d25c283ac1bbfe0
mode=${1:-install}

fail() { printf 'RustClear: %s\n' "$*" >&2; exit 1; }
usage() { echo 'Usage: bash setup.sh [--check | --update | --test]'; }
[[ $# -le 1 ]] || { usage; exit 2; }
case "$mode" in
    --help|-h) usage; exit 0 ;;
    install|--check|--update|--test) ;;
    *) usage; exit 2 ;;
esac

# A rustup shim without a default toolchain can hide a working system Rust.
if ! cargo --version >/dev/null 2>&1 || ! rustc --version >/dev/null 2>&1; then
    for bin in /opt/homebrew/bin /usr/local/bin /usr/bin "$HOME/.cargo/bin"; do
        if "$bin/cargo" --version >/dev/null 2>&1 && "$bin/rustc" --version >/dev/null 2>&1; then
            export PATH="$bin:$PATH"
            break
        fi
    done
fi
git --version || fail 'Install Git and reopen the terminal.'
cargo --version && rustc --version || fail 'Install stable Rust or run rustup default stable.'
[[ -s practice.patch ]] || fail 'Missing practice.patch. Extract the complete ZIP first.'
[[ $mode != --check ]] || exit 0

case "$(uname -s)" in
    MINGW*|MSYS*|CYGWIN*) binary=RustClear.exe ;;
    *) binary=RustClear ;;
esac
fingerprint="$source_rev $data_rev $(git hash-object practice.patch)"
if [[ -f server/.practice-version && $(<server/.practice-version) == "$fingerprint" &&
      -x server/target/release/$binary && $mode != --update ]]; then
    if [[ $mode == --test ]]; then
        (cd server && cargo test --locked -- --test-threads=1)
    fi
    echo 'RustClear is ready. Run bash run.sh or open RustClear.cmd on Windows.'
    exit 0
fi
if [[ -e server || -L server ]]; then
    [[ -d server && ! -L server && -f server/Cargo.toml && -f server/src/main.rs ]] ||
        fail 'Unexpected server path. Use a fresh project folder.'
    [[ $mode == --update ]] ||
        fail 'Existing server detected. Stop it and run bash setup.sh --update to rebuild with a backup.'
fi

fetch_revision() {
    local repo=$1 revision=$2 destination=$3
    git init -q "$destination"
    git -C "$destination" config core.autocrlf false
    git -C "$destination" remote add origin "https://github.com/Moo-ody/$repo.git"
    git -C "$destination" fetch -q --depth=1 origin "$revision"
    git -C "$destination" checkout -q --detach "$revision"
}

stage=$(mktemp -d ./.rustclear-build.XXXXXXXX)
trap 'rm -rf -- "$stage"' EXIT
echo '[1/3] Fetching Smalldungeons and checking the practice patch'
fetch_revision Smalldungeons "$source_rev" "$stage/server"
git -C "$stage/server" apply --check "$PWD/practice.patch"
git -C "$stage/server" apply "$PWD/practice.patch"

echo '[2/3] Fetching room data'
fetch_revision Evensmallerdungeonsdata "$data_rev" "$stage/data"
rooms="$stage/data/room_data"
for file in rooms/bettermapRooms.json rooms/146,bossroom,-8,-8.json mobs/default.json; do
    [[ -s "$rooms/$file" ]] || fail "Missing room data: $file"
done
mv "$rooms" "$stage/server/src/room_data"

echo '[3/3] Building the optimized server. The first build can take several minutes.'
(
    cd "$stage/server"
    export CARGO_TARGET_DIR="$PWD/target"
    if [[ $mode == --test ]]; then
        cargo test --locked -- --test-threads=1
    fi
    cargo build --release --locked
    [[ -x target/release/$binary ]] || fail "Missing release executable: $binary"
    echo "$fingerprint" > .practice-version
)

backup=
if [[ -e server ]]; then
    [[ $mode == --update ]] || fail 'Another setup finished first. Run bash run.sh.'
    if [[ -d server/config ]]; then
        cp -R server/config "$stage/server/"
    fi
    backup=$(mktemp -d ./server-backup.XXXXXXXX)
    mv server "$backup/server"
    echo "Previous installation saved in $backup/server"
fi
if ! mv "$stage/server" server; then
    if [[ -n $backup && ! -e server ]]; then mv "$backup/server" server; fi
    fail 'Could not activate the new server. Close RustClear and retry.'
fi
echo 'RustClear is ready. Run bash run.sh or open RustClear.cmd on Windows.'
