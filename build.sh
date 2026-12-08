#!/usr/bin/env bash
# Compiles QuizArena and creates dist/QuizArena.jar (requires JDK 11+).
set -e
cd "$(dirname "$0")"
rm -rf out dist && mkdir -p out dist
javac --release 11 -encoding UTF-8 -d out $(find src -name '*.java')
printf 'Main-Class: Main\n' > out/manifest.txt
jar cfm dist/QuizArena.jar out/manifest.txt -C out .
echo "Built dist/QuizArena.jar  ->  run with: java -jar dist/QuizArena.jar"
