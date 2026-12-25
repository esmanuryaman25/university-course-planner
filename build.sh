#!/bin/sh
# Compiles the application and the tests into out/.
set -e
cd "$(dirname "$0")"
rm -rf out
mkdir out
javac --release 11 -Xlint:all -encoding UTF-8 -cp lib/algs4.jar -d out $(find src test -name '*.java')
echo "Build finished."
