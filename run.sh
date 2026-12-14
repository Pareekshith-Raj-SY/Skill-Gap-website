#!/bin/sh
# Compiles and starts Skill GAP. Needs JDK 17+ (tested on 21).
set -e
rm -rf out && mkdir out
javac -d out $(find src -name '*.java')
cp src/skillgap/web/style.css out/skillgap/web/
java -cp out skillgap.Main "${1:-8080}"
