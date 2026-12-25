#!/bin/sh
# Runs all automatic tests.
cd "$(dirname "$0")"
java -cp out:lib/algs4.jar courseplanner.AllTests
