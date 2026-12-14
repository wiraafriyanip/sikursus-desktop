@echo off
setlocal
cd /d "%~dp0"
if exist "dist\SIKURSUS-Desktop.jar" (
    java -jar "dist\SIKURSUS-Desktop.jar"
    exit /b
)
if exist "target\sikursus-desktop-1.0-SNAPSHOT.jar" (
    java -jar "target\sikursus-desktop-1.0-SNAPSHOT.jar"
    exit /b
)
echo JAR belum dibuat. Jalankan BUILD_JAR.bat terlebih dahulu.
pause
