@echo off
setlocal
cd /d %~dp0
title Excel Compare

set "JAR=%~dp0target\excel-diff-tool-1.0.0.jar"
set "PORT=8080"

echo ========================================
echo   Excel Compare - Start
echo ========================================

for /f "tokens=5" %%p in ('netstat -ano 2^>nul ^| findstr ":%PORT% " ^| findstr LISTENING') do (
  echo Stop port %PORT% PID %%p
  taskkill /F /PID %%p >nul 2>&1
)

if not exist "%JAR%" (
  echo Building jar...
  call mvn -q package -DskipTests
  if errorlevel 1 (
    echo Build failed.
    pause
    exit /b 1
  )
)

echo Open http://localhost:%PORT%/
start http://localhost:%PORT%/
java -jar "%JAR%"
pause
