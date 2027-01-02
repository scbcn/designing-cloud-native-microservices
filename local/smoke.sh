#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
unset CAFE_TABLE
classpath='sources/coffeeshop/kata/target/*:sources/coffeeshop/kata/target/dependency/*'
java -cp "$classpath" bcn.Cafe 2 | tail -1 | grep -Fx 5.00
java -cp "$classpath" bcn.Cafe &
server=$!
trap 'kill "$server" 2>/dev/null || true' EXIT
curl --retry 30 --retry-connrefused --retry-delay 1 -fsS http://127.0.0.1:8080/ -o /dev/null
python3 exercise.py
