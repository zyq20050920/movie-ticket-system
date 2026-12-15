# 电影票务管理系统

一个前后端分离的电影票务管理系统课程项目。当前已完成**第二阶段：数据库设计与种子数据**：前后端基础骨架、MySQL 核心表、Flyway 迁移与默认数据均已就绪；登录鉴权、选座购票等业务功能后续实现。

## 技术栈

| 部分 | 技术 |
| --- | --- |
| 后端 | Spring Boot 4.1.1、Java 21、Maven、Spring MVC、Validation、Spring Data JPA、Flyway、Spring Security、JWT（JJWT）、MySQL 8 |
| 前端 | Vue 3、Vite、Element Plus、Pinia、Vue Router、Axios |

> 后端启动时会连接本地 MySQL 8，并由 Flyway 自动建表、写入种子数据。真实数据库凭据只放在本地 `backend/.env`，该文件不会提交到 Git。

## 目录结构

```text
电影票务管理系统/
├── backend/                          # Spring Boot 后端（8080）
│   ├── .env.example                  # 本地数据库配置模板（真实 .env 不提交）
│   ├── pom.xml
│   └── src/
│       ├── main/java/com/movieticket/
│       ├── main/resources/application.yml
│       ├── main/resources/db/migration/
│       │   ├── V1__create_core_tables.sql
│       │   └── V2__seed_cinema_data.sql
│       └── test/java/com/movieticket/
├── frontend/                         # Vue 3 前端（5173）
│   ├── public/posters/               # 种子数据使用的本地海报
│   ├── src/
│   ├── index.html
│   ├── package.json
│   └── vite.config.js
├── sql/
│   ├── create_database.sql           # 创建独立数据库 movie_ticket
│   └── verify_seed.sql               # 只读验证脚本
├── docs/
│   └── DATABASE.md                   # 表结构、约束与验证说明
├── .gitignore
├── README.md
└── RULES.md
```

## 环境要求

- JDK 21
- Maven 3.9+
- Node.js 20.19+（推荐 22）与 npm
- MySQL 8（运行后端前需启动 MySQL 服务）
- Git

## 数据库与本地配置

- 数据库名：`movie_ticket`，字符集 `utf8mb4`，排序规则 `utf8mb4_0900_ai_ci`。
- 应用连接账号：`movie_ticket_app`，只拥有 `movie_ticket` 库的权限。
- 当前工作区已经创建好数据库与本地 `backend/.env`；真实密码只保存在该本地文件中。
- 新环境的初始化步骤：
  1. 使用 MySQL 管理员执行 `sql/create_database.sql`；
  2. 按 [docs/DATABASE.md](./docs/DATABASE.md) 创建 `movie_ticket_app` 并授权；
  3. 复制 `backend/.env.example` 为 `backend/.env`，填写本地数据库密码。
- 后端启动时 Flyway 自动校验并执行 `V1__create_core_tables.sql` 与 `V2__seed_cinema_data.sql`，无需手工建表。

## 默认账号

| 账号 | 角色 | 密码 |
| --- | --- | --- |
| `admin01` | ADMIN | `Test@1234` |
| `2024001` | USER | `Test@1234` |
| `2024002` | USER | `Test@1234` |
| `2024003` | USER | `Test@1234` |

数据库只保存 BCrypt 哈希；以上密码仅用于课程演示。

## 启动方式

### 1. 启动后端

先确认本地 MySQL 服务已启动，然后执行：

```bash
cd backend
mvn spring-boot:run
```

首次启动（或数据库为空时）日志应包含：

```text
Successfully applied 2 migrations to schema `movie_ticket`, now at version v2
```

后端监听 `http://localhost:8080`。验证健康检查：

```bash
curl http://localhost:8080/api/health
```

预期响应：

```json
{"code":0,"message":"ok"}
```

也可以打包后运行（需在 `backend/` 目录下运行，确保读到 `.env`）：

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

浏览器打开 `http://localhost:5173` 查看首页。开发服务器会把 `/api` 请求代理到 `http://localhost:8080`。

前端生产构建：

```bash
npm run build
```

## 验证数据库

`sql/verify_seed.sql` 是只读验证脚本，覆盖字符集、表数量、Flyway 记录、种子数据行数、未来场次、账号哈希格式和订单座位唯一索引。进入项目根目录后，PowerShell 可执行：

```powershell
[Console]::OutputEncoding = [System.Text.Encoding]::UTF8
& "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" `
  --default-character-set=utf8mb4 --protocol=TCP -h 127.0.0.1 -P 3306 `
  -u movie_ticket_app -p --table movie_ticket -e "source sql/verify_seed.sql"
```

按提示输入 `backend/.env` 中的 `DB_PASSWORD`。期望看到：

- 6 张核心业务表、Flyway V1/V2 均成功；
- `users=4`、`movies=8`、`halls=3`、`showtimes=9`、`orders=0`、`order_seats=0`；
- 未来场次数量为 9（要求不少于 6）；
- 唯一索引 `uk_order_seats_showtime_seat` 的列顺序为 `showtime_id, row_no, col_no`；
- 重复座位与同厅重叠场次检查均为 0。

更详细的表结构、约束与种子说明见 [docs/DATABASE.md](./docs/DATABASE.md)。

## 当前阶段范围

- [x] 建立 `backend/`、`frontend/`、`sql/`、`docs/` 目录
- [x] 建立根目录 `README.md`、`.gitignore`、`RULES.md`
- [x] Spring Boot 4.1.1 后端骨架，提供 `GET /api/health`
- [x] Vue 3 + Element Plus 前端首页骨架，接通 Health 接口
- [x] Git 仓库初始化、关联远程仓库并推送
- [x] 创建独立数据库 `movie_ticket`（utf8mb4）与专用应用账号
- [x] 设计 6 张核心表，`order_seats` 建立 `(showtime_id, row_no, col_no)` 唯一约束
- [x] Flyway V1/V2 自动建表与真实种子数据（电影、影厅、未来场次、默认账号）
- [x] 8 幅本地主题海报，供种子数据 `poster_url` 使用
- [ ] 用户登录与 JWT 鉴权（后续阶段）
- [ ] 影片、影院、排片、选座、订单等业务页面（后续阶段）

## 接口约定

- 后端基础地址：`http://localhost:8080`
- 前端开发地址：`http://localhost:5173`
- API 统一前缀：`/api`
- 通用响应结构：`{"code": 0, "message": "ok"}`，后续业务接口按需增加 `data`
- 健康检查：`GET /api/health`（唯一公开接口，其余路径当前返回 403）

## 最终访问方式

开发阶段使用 `5173` 访问前端、`8080` 访问后端。项目最终会由 8080 端口统一托管前端构建产物（或通过同端口网关转发），实现直接访问 `http://localhost:8080`；该集成在后续阶段完成。

## 远程仓库

- GitHub：<https://github.com/zyq20050920/movie-ticket-system.git>
- 主分支：`main`

更多开发约束见 [RULES.md](./RULES.md)。
