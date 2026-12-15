#!/usr/bin/env bash
cd "$(dirname "$0")"
mkdir -p out
javac -encoding UTF-8 -d out -sourcepath src src/laptopfinder/Main.java || exit 1
java -cp out laptopfinder.Main
