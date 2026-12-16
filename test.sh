#!/usr/bin/env bash
set -e

mkdir -p out
javac -encoding UTF-8 -d out src/uvm/*.java tests/*.java
java -cp out tests.AllTests

echo "--- Spec bytes (CLI) ---"
./run.sh assemble tests/spec_test.uvm out/spec.bin --test

echo "--- Stage 5 Example 1 dump (0-8) ---"
./run.sh assemble tests/task_vec1.uvm out/task_vec1.bin
./run.sh interpret out/task_vec1.bin out/task_vec1.dump.json 0-8
cat out/task_vec1.dump.json

echo "--- Stage 5 Example 2 dump (0-8) ---"
./run.sh assemble tests/task_vec2.uvm out/task_vec2.bin
./run.sh interpret out/task_vec2.bin out/task_vec2.dump.json 0-8
cat out/task_vec2.dump.json

echo "--- Stage 5 Example 3 dump (10-18) ---"
./run.sh assemble tests/task_vec3.uvm out/task_vec3.bin
./run.sh interpret out/task_vec3.bin out/task_vec3.dump.json 10-18
cat out/task_vec3.dump.json