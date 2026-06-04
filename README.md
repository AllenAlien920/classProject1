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
- scripts/ - 自动交卷与 API 冒烟测试

默认登录账号：
- 管理员：admin / admin 或 examadmin / admin123
- 普通用户：student / student（也可在登录页注册）

登录后即可进入考试列表，选择考试并开始答题。

自动交卷（需后端已启动）：
```powershell
cd .\scripts
.\submit_exam.ps1
```

```bash
cd scripts
./submit_exam.sh
```

API 冒烟测试（创建/删除测试考试，不污染已有数据时可手动清理）：
```powershell
python scripts/test_admin_flow.py
```
