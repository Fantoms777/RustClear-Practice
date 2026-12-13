#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
if [[ -e server || -e data ]]; then
    echo "Use a fresh directory, or rebuild your existing server with cargo build --release --locked inside server."
    exit 1
fi
git clone -c core.autocrlf=false --no-checkout https://github.com/Moo-ody/Smalldungeons.git server
git -C server checkout --detach 833946a55ee7de0b367b45855968f3edb42ede83
git -C server apply --check ../practice.patch
git -C server apply ../practice.patch
git clone -c core.autocrlf=false --depth 1 --branch main https://github.com/Moo-ody/Evensmallerdungeonsdata.git data
cp -R data/room_data server/src/
cd server
cargo build --release --locked
