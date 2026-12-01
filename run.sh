#!/bin/sh
# Сборка и запуск. ./run.sh - интерактивный режим, ./run.sh demo/input.txt - демонстрация
set -e
cd "$(dirname "$0")"
rm -rf out
javac -encoding UTF-8 -d out -sourcepath src src/university/Main.java
if [ $# -gt 0 ]; then
    java -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -cp out university.Main "$@"
else
    java -cp out university.Main
fi
