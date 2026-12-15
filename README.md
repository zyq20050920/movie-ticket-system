# 电影票务管理系统

一个前后端分离的电影票务管理系统课程项目。当前处于**第一阶段：工程骨架**，只搭建前后端基础工程、健康检查接口和首页，不包含数据库、登录鉴权与票务业务。

## 技术栈

| 部分 | 技术 |
| --- | --- |
| 后端 | Spring Boot 4.1.1、Java 21、Maven、Spring MVC、Validation、Spring Data JPA、Flyway、Spring Security、JWT（JJWT）、MySQL 8 |
| 前端 | Vue 3、Vite、Element Plus、Pinia、Vue Router、Axios |

> 第一阶段已固定完整依赖，但数据库、JPA、Flyway 的自动配置已临时关闭，Spring Security 目前只公开健康检查接口。JWT 登录与业务鉴权留到后续阶段实现。

## 目录结构

```text
电影票务管理系统/
├── backend/                  # Spring Boot 后端（8080）
│   ├── pom.xml
│   └── src/
│       ├── main/java/com/movieticket/
│       ├── main/resources/application.yml
│       └── test/java/com/movieticket/
├── frontend/                 # Vue 3 前端（5173）
│   ├── public/
│   ├── src/
│   ├── index.html
│   ├── package.json
│   └── vite.config.js
├── sql/                      # 数据库脚本（后续阶段使用）
├── docs/                     # 项目文档（后续阶段使用）
├── .gitignore
├── README.md
└── RULES.md
```

## 环境要求

- JDK 21
- Maven 3.9+
- Node.js 20.19+（推荐 22）与 npm
- MySQL 8（第一阶段运行不需要启动数据库）
- Git

## 启动方式

### 1. 启动后端

在项目根目录执行：

```bash
cd backend
mvn spring-boot:run
```

后端监听 `http://localhost:8080`。验证健康检查：

```bash
curl http://localhost:8080/api/health
```

Windows PowerShell 也可以使用：

```powershell
Invoke-RestMethod http://localhost:8080/api/health
```

预期响应：

```json
{"code":0,"message":"ok"}
```

也可以打包后运行：

```bash
mvn clean package
java -jar target/backend-0.0.1-SNAPSHOT.jar
```

### 2. 启动前端

另开一个终端，在项目根目录执行：

```bash
cd frontend
npm install
npm run dev
```

浏览器打开 `http://localhost:5173` 查看首页。开发服务器会把 `/api` 请求代理到 `http://localhost:8080`，所以启动前端后再打开首页，就能看到后端健康检查状态。

前端生产构建：

```bash
npm run build
```

## 当前阶段范围

- [x] 建立 `backend/`、`frontend/`、`sql/`、`docs/` 目录
- [x] 建立根目录 `README.md`、`.gitignore`、`RULES.md`
- [x] Spring Boot 4.1.1 后端骨架，提供 `GET /api/health`
- [x] Vue 3 + Element Plus 前端首页骨架，接通 Health 接口
- [x] Git 仓库初始化、关联远程仓库并推送
- [ ] 数据库设计与 Flyway 迁移（后续阶段）
- [ ] 用户登录与 JWT 鉴权（后续阶段）
- [ ] 影片、影院、排片、选座、订单等业务（后续阶段）

## 接口约定

- 后端基础地址：`http://localhost:8080`
- 前端开发地址：`http://localhost:5173`
- API 统一前缀：`/api`
- 通用响应结构：`{"code": 0, "message": "ok"}`，后续业务接口按需增加 `data`
- 健康检查：`GET /api/health`

## 最终访问方式

开发阶段使用 `5173` 访问前端、`8080` 访问后端。项目最终会由 8080 端口统一托管前端构建产物（或通过同端口网关转发），实现直接访问 `http://localhost:8080`；该集成在后续阶段完成。

## 远程仓库

- GitHub：<https://github.com/zyq20050920/movie-ticket-system.git>
- 主分支：`main`

更多开发约束见 [RULES.md](./RULES.md)。
