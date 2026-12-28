@echo off
cd /d "%~dp0"
javac StitchQ.java
if errorlevel 1 (
    pause
    exit /b 1
)
java StitchQ
if errorlevel 1 pause
