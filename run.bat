@echo off
cd /d "%~dp0"
javac -d out -sourcepath src src/arena/App.java || exit /b 1
java -cp out arena.App %*
