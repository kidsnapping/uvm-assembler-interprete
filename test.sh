#!/usr/bin/env bash
set -e

mkdir -p out
javac -encoding UTF-8 -d out src/uvm/*.java tests/Stage1Test.java
java -cp out tests.Stage1Test
./run.sh tests/spec_test.uvm out/spec.bin --test