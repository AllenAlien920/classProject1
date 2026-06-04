# 本地开发启动脚本（Windows PowerShell）

$ErrorActionPreference = "Stop"

Write-Host "======================================" -ForegroundColor Cyan
Write-Host "在线考试系统 - 本地开发启动" -ForegroundColor Cyan
Write-Host "======================================" -ForegroundColor Cyan

# 检查 Docker
if (-not (Get-Command docker -ErrorAction SilentlyContinue)) {
    Write-Host "❌ Docker 未安装，请先安装 Docker Desktop" -ForegroundColor Red
    exit 1
}

# 检查是否已有运行的 MySQL 容器
$existing = docker ps --filter "name=exam-db" --quiet
if ($existing) {
    Write-Host "ℹ️  MySQL 容器已存在（ID: $existing）" -ForegroundColor Yellow
    Write-Host "如需重新启动，请先运行：docker rm -f exam-db" -ForegroundColor Yellow
} else {
    Write-Host ""
    Write-Host "📦 启动 MySQL 容器..." -ForegroundColor Green
    docker run -d `
      --name exam-db `
      -e MYSQL_ROOT_PASSWORD=rootpass `
      -e MYSQL_DATABASE=examdb `
      -e MYSQL_USER=exam `
      -e MYSQL_PASSWORD=exampass `
      -p 3306:3306 `
      mysql:8.0 `
      --character-set-server=utf8mb4 `
      --collation-server=utf8mb4_unicode_ci | Out-Null

    Write-Host "⏳ 等待 MySQL 初始化（约 15 秒）..." -ForegroundColor Yellow
    Start-Sleep -Seconds 15
    Write-Host "✅ MySQL 已启动" -ForegroundColor Green
}

Write-Host ""
Write-Host "接下来请在两个不同的终端分别运行：" -ForegroundColor Cyan
Write-Host ""
Write-Host "终端 1（后端）:" -ForegroundColor Green
Write-Host "  cd backend"
Write-Host "  mvn clean package -DskipTests"
Write-Host "  java -jar target/backend-0.0.1-SNAPSHOT.jar"
Write-Host ""
Write-Host "终端 2（前端）:" -ForegroundColor Green
Write-Host "  cd frontend"
Write-Host "  npm install"
Write-Host "  npm run dev"
Write-Host ""
Write-Host "然后打开浏览器访问：" -ForegroundColor Cyan
Write-Host "  http://localhost:5173" -ForegroundColor Cyan
Write-Host ""
Write-Host "登录信息：" -ForegroundColor Yellow
Write-Host "  用户名：admin"
Write-Host "  密码：admin"
Write-Host ""
