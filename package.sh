#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
mvn -f sources/coffeeshop/pom.xml clean verify
tmp=$(mktemp -d)
trap 'rm -rf "$tmp"' EXIT
mkdir "$tmp/lib"
cp sources/coffeeshop/kata/target/{kata-*.jar,dependency/*.jar} "$tmp/lib/"
(cd "$tmp" && zip -q cafe.zip lib/*.jar)
mv "$tmp/cafe.zip" terraform/
