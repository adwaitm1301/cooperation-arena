#!/bin/sh
cd "$(dirname "$0")" || exit 1
javac -d out -sourcepath src src/arena/App.java && exec java -cp out arena.App "$@"
