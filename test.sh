#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
mkdir -p out
javac --release 17 -encoding UTF-8 -d out src/*.java tests/*.java
java -cp out PoolTests
if command -v xvfb-run >/dev/null; then xvfb-run -a -s '-screen 0 1500x950x24' java -cp out GuiSmokeTest; elif [[ -n "${DISPLAY:-}" ]]; then java -cp out GuiSmokeTest; else echo 'GUI SKIPPED: no display'; fi
