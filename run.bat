@echo off
cd /d "%~dp0"
if not exist out mkdir out
javac --release 17 -encoding UTF-8 -d out src\*.java
if errorlevel 1 exit /b 1
java -Dfile.encoding=UTF-8 -cp out Main
