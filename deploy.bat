@echo off
setlocal
cd /d %~dp0
title Excel Compare - Deploy

echo ========================================
echo   Excel 对比合并 - 一键部署
echo ========================================
echo.

echo [1/2] 编译并打包绿色版...
call "%~dp0build-green.bat"
if errorlevel 1 (
  echo 部署失败。
  exit /b 1
)

echo.
echo [2/2] 部署完成。
echo 绿色包目录: %~dp0dist\excel-compare-green
echo 启动方式: 运行 dist\excel-compare-green\start.bat
echo 或运行: start-excel-compare.bat （开发目录直接启动）
echo.
pause
