@echo off
REM Compile and run. Usage: run.bat [admin|client]   (no argument = both windows)
cd /d "%~dp0"
if not exist out mkdir out
dir /s /b src\*.java > sources.txt
javac --release 11 -encoding UTF-8 -d out @sources.txt || exit /b 1
del sources.txt
java -cp out Main %*
