#!/usr/bin/env bash
# json2xml.sh - convenience wrapper to run the program on Linux/macOS.
ROOT="$(cd "$(dirname "$0")" && pwd)"
exec java -cp "$ROOT/build:$ROOT/lib/java-cup-runtime.jar" json2xml.Main "$@"
