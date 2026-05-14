#!/usr/bin/env bash
# run_tests.sh - run every test and diff against expected output.

set -u
cd "$(dirname "$0")"

pass=0
fail=0

for input in tests/test*.json; do
    name=$(basename "$input" .json)
    expected="tests/${name}.expected.xml"
    [ -f "$expected" ] || { echo "SKIP  $name (no expected file)"; continue; }

    actual=$(./json2xml.sh < "$input" 2>/dev/null)
    if [ "$actual" = "$(cat "$expected")" ]; then
        echo "PASS  $name"
        pass=$((pass+1))
    else
        echo "FAIL  $name"
        echo "----- expected -----"; cat "$expected"
        echo "----- actual -------"; echo "$actual"
        echo "--------------------"
        fail=$((fail+1))
    fi
done

echo
echo "Results: $pass passed, $fail failed"
[ $fail -eq 0 ]
