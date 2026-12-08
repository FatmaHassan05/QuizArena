#!/usr/bin/env bash
# Compile and run. Usage: ./run.sh [admin|client]   (no argument = both windows)
set -e
cd "$(dirname "$0")"
mkdir -p out
javac --release 11 -encoding UTF-8 -d out $(find src -name '*.java')
java -cp out Main "$@"
