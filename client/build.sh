#!/usr/bin/env bash
set -euo pipefail

if [[ $# != 2 ]]; then
    echo 'Usage: bash client/build.sh /path/to/forge.jar /path/to/lwjgl.jar' >&2
    exit 2
fi
for file in "$@"; do
    [[ -s "$file" ]] || { echo "Missing JAR: $file" >&2; exit 1; }
done
# Resolve user paths relative to the caller, even when launched outside client/.
client=$(cd "$(dirname "$0")" && pwd)
case "$(uname -s)" in
    MINGW*|MSYS*|CYGWIN*) classpath="$(cygpath -aw "$1");$(cygpath -aw "$2")" ;;
    *) classpath="$1:$2" ;;
esac
stage=$(mktemp -d "$client/build.XXXXXXXX")
trap 'rm -rf -- "$stage"' EXIT
javac --release 8 -proc:none -cp "$classpath" -d "$stage" "$client/CornerMap.java"
jar cf "$stage/RustClearCorner.jar" -C "$stage" local
mv "$stage/RustClearCorner.jar" "$client/RustClearCorner.jar"
echo 'Built client/RustClearCorner.jar'
