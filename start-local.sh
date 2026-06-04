#!/bin/bash
# 本地开发启动脚本（Linux/macOS）

set -e

echo "======================================"
echo "在线考试系统 - 本地开发启动"
echo "======================================"

# 检查 Docker
if ! command -v docker &> /dev/null; then
    echo "❌ Docker 未安装，请先安装 Docker"
    exit 1
fi

# 启动 MySQL 容器
echo ""
echo "📦 启动 MySQL 容器..."
docker run -d \
  --name exam-db \
  -e MYSQL_ROOT_PASSWORD=rootpass \
  -e MYSQL_DATABASE=examdb \
  -e MYSQL_USER=exam \
  -e MYSQL_PASSWORD=exampass \
  -p 3306:3306 \
  mysql:8.0 \
  --character-set-server=utf8mb4 \
  --collation-server=utf8mb4_unicode_ci

# 等待 MySQL 就绪
echo "⏳ 等待 MySQL 初始化（约 10-15 秒）..."
sleep 15

echo "✅ MySQL 已启动"
echo ""
echo "接下来请在两个不同的终端分别运行："
echo ""
echo "终端 1（后端）："
echo "  cd backend"
echo "  mvn clean package -DskipTests"
echo "  java -jar target/backend-0.0.1-SNAPSHOT.jar"
echo ""
echo "终端 2（前端）："
echo "  cd frontend"
echo "  npm install"
echo "  npm run dev"
echo ""
echo "然后打开浏览器访问：http://localhost:5173"
echo ""
