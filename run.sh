#!/bin/sh
# Starts the application. Optional argument: a catalog folder.
cd "$(dirname "$0")"
java -cp out:lib/algs4.jar courseplanner.Main "$@"
