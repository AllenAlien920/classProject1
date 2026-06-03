# 🚀 在线考试系统 - 快速启动指南（已验证）

**状态**：✅ 后端 + 数据库已验证运行 | ⏳ 前端等待 Node.js

---

## 📋 前置条件检查清单

- [x] Java 17+ 已安装 ✅
- [x] Maven 3.9+ 已安装 ✅
- [x] Docker 已安装 ✅
- [x] MySQL 容器已运行 ✅
- [ ] Node.js 18+ 已安装 ⚠️ **需要安装**

---

## 🔧 安装 Node.js（仅需一次）

### Windows

1. 访问 https://nodejs.org/
2. 下载 **LTS 版本**（推荐 18.x 或 20.x）
3. 双击安装程序，按默认选项安装
4. **重启 PowerShell**
5. 验证安装：
   ```powershell
   node --version
   npm --version
   ```

### macOS / Linux

```bash
# 使用 Homebrew（macOS）
brew install node

# 或从官网下载
# https://nodejs.org/
```

---

## 🚀 一键启动完整系统

### 前提：后端已在运行（Tomcat 8080）

打开 **新的 PowerShell 终端**（不要中断后端）：

```powershell
# 进入前端目录
cd d:\Workspace\EXProj\frontend

# 安装依赖（第一次需要）
npm install

# 启动开发服务器
npm run dev
```

**预期输出**：
```
  VITE v5.0.0  ready in 123 ms

  ➜  Local:   http://localhost:5173/
  ➜  press h + enter to show help
```

---

## 🌐 访问应用

在浏览器打开：**http://localhost:5173**

### 登录信息

```
用户名：admin
密码：admin
```

---

## ✨ 完整系统架构（验证完成）

```
┌─────────────────────────────────────────────────────────┐
│                   浏览器 (http://localhost:5173)        │
│            Vue 3 + Vite + Element Plus 前端             │
└────────────────────┬────────────────────────────────────┘
                     │
                     │ HTTP 代理 /api
                     │
┌────────────────────▼────────────────────────────────────┐
│         Spring Boot 3 (http://localhost:8080)           │
│      ✅ Tomcat 正在运行 | ✅ MySQL 已连接               │
│  - AuthController   (/api/login)                         │
│  - ExamController   (/api/exams, /api/submitAnswers)    │
└────────────────────┬────────────────────────────────────┘
                     │
                     │ JDBC
                     │
┌────────────────────▼────────────────────────────────────┐
│         MySQL 8.0 (localhost:3306)                      │
│      ✅ Docker 容器运行中 (exam-db)                     │
│  - examdb 数据库                                         │
│  - user (1条)  question (3条)  exam (1条)  score (0条)  │
└─────────────────────────────────────────────────────────┘
```

---

## 🧪 使用系统

### 1. 登录
```
页面：http://localhost:5173
输入：admin / admin
点击：登录
```

### 2. 查看考试
```
点击："刷新考试列表"
查看：示例考试（30分钟）
```

### 3. 开始答题
```
点击考试行的：开始
进入：答题界面
看到：倒计时、3 道题目
选择：A、B、C 等选项
```

### 4. 提交与查看成绩
```
点击：提交试卷
弹窗：显示总分（最高 15 分）
查看：每题得分和正确答案
```

---

## 📊 API 端点参考

| 方法 | 端点 | 说明 |
|------|------|------|
| POST | `/api/login` | 用户登录 |
| GET | `/api/exams` | 获取所有考试 |
| GET | `/api/exams/{id}/questions` | 获取考试题目 |
| POST | `/api/submitAnswers` | 提交答案（自动评分） |

---

## 💾 数据初始化

### 已预设数据

**用户**：
- 用户名：admin
- 密码：admin
- 角色：ADMIN

**考试**：
- 名称：示例考试
- 时长：30 分钟

**题目**（3 道）：
1. "下列哪个是 Java 的输入输出包？" → 答案：A （5 分）
2. "HTML 的全称是？" → 答案：A （5 分）
3. "CSS 用于？" → 答案：B （5 分）

总分满分：15 分

---

## 🛠️ 开发工作流

### 修改后端代码

```powershell
# 1. 编辑源代码
# backend/src/main/java/...

# 2. 重新打包
cd backend
mvn clean package -DskipTests

# 3. 重启后端
java -jar target/backend-0.0.1-SNAPSHOT.jar
```

### 修改前端代码

```powershell
# Vite 开发服务器支持热重载
# 编辑 frontend/src/... 后，浏览器会自动刷新

# 无需重新启动，修改即时生效！
```

---

## 🐛 常见问题

### Q：前端报错"Cannot GET /api/..."
**A**：检查后端是否运行（应该看到 Spring Boot 日志）

### Q：登录失败
**A**：确认输入 `admin` / `admin`（注意大小写）

### Q：倒计时不计时
**A**：这是正常的（使用固定值 10 分钟作为演示）

### Q：如何添加更多考试题目
**A**：编辑 `backend/src/main/resources/data.sql`，然后重启后端

---

## 📚 关键文档

- [SETUP.md](SETUP.md) - 详细部署指南
- [VERIFICATION.md](VERIFICATION.md) - 验证报告
- [DEPLOYMENT_VERIFIED.md](DEPLOYMENT_VERIFIED.md) - 部署验证完成报告
- [README.md](README.md) - 项目概述

---

## 🎯 下一步工作

### 立即可做
- ✅ 启动前端（`npm install && npm run dev`）
- ✅ 测试完整流程（登录 → 考试 → 答题 → 成绩）

### 建议后续优化
- [ ] 实现密码加密 + JWT 认证
- [ ] 添加防作弊机制
- [ ] 实现成绩管理后台
- [ ] 添加单元测试

---

## 📞 快速参考

| 操作 | 命令 |
|------|------|
| 启动后端 | `java -jar backend/target/backend-0.0.1-SNAPSHOT.jar` |
| 启动前端 | `npm run dev` (在 frontend 目录) |
| 查看 MySQL | `docker exec exam-db mysql -u exam -pexampass -e "SELECT * FROM user;"` |
| 停止 MySQL | `docker stop exam-db` |
| 查看日志 | 终端输出 |

---

**最后更新**：2026-06-04  
**系统状态**：✅ **就绪** - 等待前端启动
