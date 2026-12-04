#!/bin/bash
# Compile and run all Lab 11 programs
set -e
cd "$(dirname "$0")"
mkdir -p out
javac -d out src/*.java
for t in Task1_Multithreading Task2_Synchronization Task3_ConcurrentDataStructures Task4_BankSimulation; do
  echo "================ $t ================"
  java -cp out $t
  echo
done
