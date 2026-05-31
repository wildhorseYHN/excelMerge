@echo off
setlocal
set MVN=%~dp0.tools\apache-maven-3.9.9\bin\mvn.cmd
if not exist "%MVN%" (
  set MVN=mvn
)
cd /d %~dp0
"%MVN%" -q clean test exec:java
echo.
echo Output: %~dp0demo-data\merged-diff.xlsx
pause
