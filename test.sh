#!/usr/bin/env bash
set -e

mkdir -p out
javac -encoding UTF-8 -d out src/uvm/*.java tests/*.java
java -cp out tests.Stage1Test
java -cp out tests.Stage2Test
java -cp out tests.Stage3Test
java -cp out tests.Stage4Test
./run.sh assemble tests/spec_test.uvm out/spec.bin --test
./run.sh assemble tests/copy_array.uvm out/copy_array.bin
./run.sh interpret out/copy_array.bin out/copy_array.dump.json 0-14
./run.sh assemble tests/sqrt_test.uvm out/sqrt_test.bin
./run.sh interpret out/sqrt_test.bin out/sqrt_test.dump.json 0-7
cat out/sqrt_test.dump.json