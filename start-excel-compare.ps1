# Excel Compare - PowerShell start script
$ErrorActionPreference = "Stop"
Set-Location $PSScriptRoot

$port = 8080
$jar = Join-Path $PSScriptRoot "target\excel-diff-tool-1.0.0.jar"

Write-Host "========================================"
Write-Host "  Excel 对比合并 - 一键启动"
Write-Host "========================================"

Get-NetTCPConnection -LocalPort $port -ErrorAction SilentlyContinue |
    ForEach-Object {
        Write-Host "释放端口 $port PID $($_.OwningProcess)"
        Stop-Process -Id $_.OwningProcess -Force -ErrorAction SilentlyContinue
    }

if (-not (Test-Path $jar)) {
    Write-Host "未找到 jar，正在编译..."
    & mvn -q package -DskipTests
    if ($LASTEXITCODE -ne 0) {
        Write-Host "编译失败。"
        Read-Host "按 Enter 退出"
        exit 1
    }
}

Write-Host "启动服务 http://localhost:$port/"
Start-Process "http://localhost:$port/"
& java -jar $jar
