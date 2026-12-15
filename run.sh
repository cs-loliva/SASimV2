#!/bin/sh
# Compile and run SASimV2 (macOS/Linux). Usage: ./run.sh [options]   e.g. ./run.sh --experiment
mkdir -p out
javac -d out $(find src -name '*.java') || exit 1
java -cp out sasimv2.Main "$@"
