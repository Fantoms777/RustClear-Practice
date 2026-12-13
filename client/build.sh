#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
if [[ $# != 2 ]]; then
    echo 'Usage: bash build.sh /path/to/forge.jar /path/to/lwjgl.jar'
    exit 1
fi
case "$(uname -s)" in
    MINGW*|MSYS*|CYGWIN*)
        classpath="$(cygpath -aw "$1");$(cygpath -aw "$2")"
        ;;
    *) classpath="$1:$2" ;;
esac
mkdir -p build
javac --release 8 -proc:none -cp "$classpath" -d build CornerMap.java
jar cf RustClearCorner.jar -C build local
