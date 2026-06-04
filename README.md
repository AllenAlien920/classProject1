# 在线考试系统 (Scaffold)

前端: Vue 3 + Vite + Element Plus
后端: Java 17 + Spring Boot 3
数据库: MySQL 8

启动示例（需安装 Docker Compose）:

```bash
docker-compose up --build
```

目录:
- backend/ - Spring Boot 后端
- frontend/ - Vue 3 前端
- docker-compose.yml - MySQL + 后端 + 前端
- scripts/ - 自动化测试与提交脚本

默认登录账号：
- 管理员：admin / admin
- 普通用户：student / student

登录后即可进入考试列表，选择考试并开始答题。

快速运行自动提交脚本：
```powershell
cd .\scripts
.\submit_exam.ps1
```

如果你想使用 curl + Python 方式运行：
```bash
cd scripts
./submit_exam.sh
```
