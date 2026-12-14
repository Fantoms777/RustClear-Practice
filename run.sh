#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
usage() { echo 'Usage: bash run.sh [clear | practice | p3]'; }
[[ $# -le 1 ]] || { usage; exit 2; }
case "${1:-clear}" in
    clear) set -- ;;
    practice|p3) ;;
    -h|--help) usage; exit 0 ;;
    *) usage; exit 2 ;;
esac
binary=target/release/RustClear
case "$(uname -s)" in MINGW*|MSYS*|CYGWIN*) binary+=.exe ;; esac
if [[ ! -x server/$binary ]]; then bash setup.sh; fi
cd server
echo 'Minecraft Java 1.8.9  |  127.0.0.1:4972  |  Ctrl+C to stop'
exec "./$binary" "$@"
