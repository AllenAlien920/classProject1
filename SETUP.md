# 在线考试系统 - 开发与部署指南

## 环境配置

### 方案 A：本地开发（推荐用于快速迭代）

#### 前置条件
- **Java 17+** （下载：https://adoptium.net/）
- **Maven 3.9+** （下载：https://maven.apache.org/download.cgi）
- **Node.js 18+** （下载：https://nodejs.org/）
- **MySQL 8+** （本地安装或 Docker 容器）

#### 步骤 1：启动 MySQL

**选项 A1：本地 MySQL**
```bash
# Windows 下（假设已安装 MySQL）
# 创建数据库和用户
mysql -u root -p
  CREATE DATABASE examdb;
  CREATE USER 'exam'@'localhost' IDENTIFIED BY 'exampass';
  GRANT ALL PRIVILEGES ON examdb.* TO 'exam'@'localhost';
  FLUSH PRIVILEGES;
  EXIT;
```

**选项 A2：Docker 中只运行 MySQL**
```bash
docker run -d \
  --name exam-db \
  -e MYSQL_ROOT_PASSWORD=rootpass \
  -e MYSQL_DATABASE=examdb \
  -e MYSQL_USER=exam \
  -e MYSQL_PASSWORD=exampass \
  -p 3306:3306 \
  mysql:8.0
```

#### 步骤 2：构建后端 (Spring Boot)

```bash
cd backend

# 清理、编译、打包
mvn clean package -DskipTests

# 运行（使用本地 MySQL）
java -jar target/backend-0.0.1-SNAPSHOT.jar
```

后端将在 `http://localhost:8080` 启动，自动初始化数据库表和示例数据。

#### 步骤 3：启动前端 (Vue 3 + Vite)

在新终端：
```bash
cd frontend

# 安装依赖
npm install

# 开发服务器（带热重载）
npm run dev
```

前端将在 `http://localhost:5173` 启动，并自动代理 `/api` 请求到后端。

#### 测试系统

1. 打开浏览器：http://localhost:5173
2. 登录（示例账号）：
   - 用户名：`admin`
   - 密码：`admin`
3. 查看示例考试并开始作答

---

### 方案 B：Docker Compose（完整容器化）

#### 前置条件
- **Docker Desktop** 或 **Docker Server**
- **网络连接正常** （需连接 Docker Hub 拉取镜像）

#### 启动
```bash
# 在项目根目录
docker compose up --build
```

此命令将：
1. 构建后端镜像（Maven 多阶段构建）
2. 构建前端镜像
3. 拉取 MySQL 8 镜像
4. 启动所有服务

#### 访问
- 前端：http://localhost:5173
- 后端 API：http://localhost:8080
- MySQL：localhost:3306 （用户：exam，密码：exampass）

#### 停止
```bash
docker compose down
```

#### 清理（含数据卷）
```bash
docker compose down -v
```

---

## 初始化数据说明

系统自动初始化以下数据（来自 `backend/src/main/resources/data.sql`）：

### 用户表
| username | password | role  |
|----------|----------|-------|
| admin    | admin    | ADMIN |

### 示例考试
- 名称：示例考试
- 时长：30 分钟

### 示例题目（3 道）
1. 下列哪个是 Java 的输入输出包？（5 分，正确答案：A）
2. HTML 的全称是？（5 分，正确答案：A）
3. CSS 用于？（5 分，正确答案：B）

### 数据库持久化
- **Docker Compose**：数据存储在 `db_data` 卷中，容器重启后数据保留
- **本地 MySQL**：数据存储在本地 MySQL 数据目录

---

## API 文档（核心端点）

### 用户认证
- **POST** `/api/login`
  - Body: `{ "username": "admin", "password": "admin" }`
  - Response: `{ "status": "ok", "user": {...} }`

### 考试管理
- **GET** `/api/exams`
  - Response: 所有考试列表

- **GET** `/api/exams/{id}/questions`
  - Response: 考试题目列表

- **POST** `/api/submitAnswers`
  - Body: `{ "userId": 1, "examId": 1, "answers": { "1": "A", "2": "B", "3": "A" } }`
  - Response: `{ "total": 10, "details": [...], "scoreId": ... }`

---

## 文件结构

```
.
├── backend/
│   ├── pom.xml                          # Maven 配置
│   ├── Dockerfile                       # 后端多阶段构建镜像
│   ├── src/main/java/com/exam/
│   │   ├── ExamApplication.java         # 启动类
│   │   ├── controller/
│   │   │   ├── AuthController.java      # 登录接口
│   │   │   └── ExamController.java      # 考试/提交接口
│   │   ├── model/                       # JPA 实体
│   │   │   ├── User.java
│   │   │   ├── Question.java
│   │   │   ├── Exam.java
│   │   │   └── Score.java
│   │   └── repo/                        # Spring Data JPA Repository
│   ├── src/main/resources/
│   │   ├── application.properties       # 数据库配置
│   │   ├── schema.sql                   # 表结构
│   │   └── data.sql                     # 初始化数据
│
├── frontend/
│   ├── package.json                     # NPM 依赖
│   ├── vite.config.js                   # Vite 配置和代理
│   ├── Dockerfile                       # 前端开发服务器镜像
│   ├── index.html                       # 主入口
│   └── src/
│       ├── main.js                      # Vue 应用入口
│       ├── App.vue                      # 根组件
│       └── pages/
│           ├── Login.vue                # 登录页
│           ├── ExamList.vue             # 考试列表与答题
│           └── ExamTaking.vue           # 答题界面（倒计时、提交、结果）
│
├── docker-compose.yml                   # 容器编排配置
├── .gitignore                           # Git 忽略文件
└── README.md                            # 项目概述
```

---

## 常见问题

### Q1：Docker Compose 构建失败（网络错误）
**A**：Docker Hub 连接受限。解决方案：
- 检查网络连接
- 使用本地开发方案（方案 A）
- 在网络正常的环境中重新尝试

### Q2：后端无法连接数据库
**A**：检查：
1. MySQL 是否正常运行（本地或容器中）
2. `application.properties` 中的数据库 URL、用户名、密码是否正确
3. 运行 `docker exec exam-db mysql -u exam -p -e "SHOW DATABASES;"` 验证容器数据库

### Q3：前端无法调用后端接口（CORS 错误）
**A**：
- 确保后端正在运行（http://localhost:8080 可访问）
- 前端开发服务器已配置 `/api` 代理（vite.config.js）

### Q4：如何修改初始化数据？
**A**：编辑 `backend/src/main/resources/data.sql`，然后重新运行后端。

---

## 后续开发建议

1. **安全认证** - 实现 Spring Security + JWT（现在是明文密码）
2. **题卷关联** - 完善题目与考试的关联关系
3. **防作弊** - 题目顺序随机、禁止重复提交
4. **数据统计** - 添加后台成绩管理与统计页面
5. **单元测试** - 为核心业务逻辑添加测试
6. **CI/CD** - 使用 GitHub Actions 自动化构建与测试

---

## 快速命令参考

```bash
# 本地开发
cd backend && mvn clean package -DskipTests && java -jar target/backend-0.0.1-SNAPSHOT.jar
cd frontend && npm install && npm run dev

# Docker Compose
docker compose up --build      # 启动
docker compose down            # 停止
docker compose logs -f         # 查看日志
docker compose ps              # 查看容器状态

# 本地 MySQL（Docker 中）
docker run -d --name exam-db -e MYSQL_ROOT_PASSWORD=rootpass -e MYSQL_DATABASE=examdb -e MYSQL_USER=exam -e MYSQL_PASSWORD=exampass -p 3306:3306 mysql:8.0
```

---

**最后更新**：2026-06-04
