#!/bin/sh
# Runs the measurements. Optional argument: the output CSV file.
cd "$(dirname "$0")"
java -Xms4g -Xmx4g -cp out:lib/algs4.jar courseplanner.benchmark.Benchmark "$@"
