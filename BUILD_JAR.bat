@echo off
setlocal
cd /d "%~dp0"
echo ================================================
echo   BUILD SIKURSUS DESKTOP - EXECUTABLE JAR
echo ================================================
set "MVN_CMD="
where mvn >nul 2>nul
if not errorlevel 1 set "MVN_CMD=mvn"
if not defined MVN_CMD if exist "C:\Program Files\NetBeans 8.2\java\maven\bin\mvn.bat" set "MVN_CMD=C:\Program Files\NetBeans 8.2\java\maven\bin\mvn.bat"
if not defined MVN_CMD (
  echo Maven tidak ditemukan. Buka NetBeans 8.2 atau periksa instalasi Maven.
  pause
  exit /b 1
)
call "%MVN_CMD%" clean package
if errorlevel 1 (
  echo Build gagal. Periksa pesan Maven di atas.
  pause
  exit /b 1
)
if not exist dist mkdir dist
copy /Y "target\sikursus-desktop-1.0-SNAPSHOT.jar" "dist\SIKURSUS-Desktop.jar" >nul
if errorlevel 1 (
  echo JAR hasil build tidak ditemukan.
  pause
  exit /b 1
)
echo.
echo JAR berhasil dibuat: %CD%\dist\SIKURSUS-Desktop.jar
pause
