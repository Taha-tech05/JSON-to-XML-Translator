#!/usr/bin/env bash
# build.sh - Linux/macOS build script. See build.bat for the Windows version.

set -e
ROOT="$(cd "$(dirname "$0")" && pwd)"
LIB="$ROOT/lib"
SRC="$ROOT/src/json2xml"
BUILD="$ROOT/build"

mkdir -p "$BUILD"

echo "[1/3] Running JFlex on scanner.flex ..."
java -jar "$LIB/jflex.jar" -d "$SRC" "$SRC/scanner.flex"

echo "[2/3] Running CUP on parser.cup ..."
java -jar "$LIB/java-cup.jar" -destdir "$SRC" -package json2xml -parser parser -symbols sym -interface "$SRC/parser.cup"

echo "[3/3] Compiling Java sources ..."
javac -d "$BUILD" -cp "$LIB/java-cup-runtime.jar" "$SRC"/*.java

echo
echo "Build succeeded. Run a test with:"
echo "    ./json2xml.sh < tests/test1.json"
