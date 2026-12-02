#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
tmp=$(mktemp -d)
trap 'rm -rf "$tmp"' EXIT
javac -encoding UTF-8 -d "$tmp" app/src/main/java/tn/flous/app/Session.java tests/SessionTest.java
java -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -cp "$tmp" tn.flous.app.SessionTest
