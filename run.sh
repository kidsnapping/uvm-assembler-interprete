#!/usr/bin/env bash
set -e

if [ "$1" = "test" ]; then
    exec ./test.sh
fi

mkdir -p out
javac -encoding UTF-8 -d out src/uvm/*.java
java -cp out uvm.Main "$@"