@echo off
setlocal
cd /d %~dp0

set DIST=%~dp0dist\excel-compare-green
set JAR_NAME=excel-compare.jar

echo [1/3] 编译 Spring Boot...
call mvn -q package -DskipTests
if errorlevel 1 (
  echo 编译失败。
  exit /b 1
)

echo [2/3] 生成绿色部署包...
if not exist "%DIST%" mkdir "%DIST%"
copy /Y "%~dp0target\excel-diff-tool-1.0.0.jar" "%DIST%\%JAR_NAME%" >nul
if exist "%~dp0src\main\resources\static" (
  if not exist "%DIST%\static" mkdir "%DIST%\static"
  xcopy /E /Y /Q "%~dp0src\main\resources\static\*" "%DIST%\static\" >nul 2>&1
)

echo [3/3] 生成启动脚本...
(
  echo @echo off
  echo cd /d %%~dp0
  echo title Excel Compare
  echo start http://localhost:8080/
  echo java -jar "%JAR_NAME%"
  echo pause
) > "%DIST%\start.bat"

echo.
echo 绿色包已生成: %DIST%
echo 双击 start.bat 即可启动（需已安装 Java 8+）
exit /b 0
