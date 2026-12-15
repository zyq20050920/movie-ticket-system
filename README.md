# 电影票务管理系统

一个前后端分离的电影票务管理系统课程项目。当前已完成**第三阶段：注册登录、JWT 与角色权限**：可以注册账号、使用默认账号登录、查看当前登录用户，并在受路由守卫保护的首页中体验登录会话；电影、排片、选座和订单业务将在后续阶段实现。

## 技术栈

| 部分 | 技术 |
| --- | --- |
| 后端 | Spring Boot 4.1.1、Java 21、Maven、Spring MVC、Validation、Spring Data JPA、Flyway、Spring Security、JWT（JJWT 0.12.6）、MySQL 8 |
| 前端 | Vue 3、Vite、Element Plus、Pinia、Vue Router、Axios |

> 数据库密码与 JWT 签名密钥只保存在本地 `backend/.env`，该文件被 `.gitignore` 忽略；仓库只提交 `backend/.env.example` 模板。

## 目录结构

```text
电影票务管理系统/
├── backend/                              # Spring Boot 后端（8080）
│   ├── .env.example                      # 本地数据库与 JWT 配置模板
│   ├── pom.xml
│   └── src/
│       ├── main/java/com/movieticket/
│       │   ├── auth/                     # 注册、登录、当前用户
│       │   ├── security/                 # JWT、UserDetails、401/403 处理
│       │   ├── user/                     # User 实体与仓储
│       │   ├── admin/                    # 管理员预留接口
│       │   ├── common/                   # 统一响应与异常处理
│       │   ├── config/                   # Spring Security 配置
│       │   └── health/
│       ├── main/resources/application.yml
│       ├── main/resources/db/migration/  # Flyway V1/V2
│       └── test/java/com/movieticket/
├── frontend/                             # Vue 3 前端（5173）
│   ├── public/posters/                   # 种子数据使用的本地海报
│   ├── src/
│   │   ├── api/                          # Axios 与 auth 接口封装
│   │   ├── layouts/                      # AuthLayout、MainLayout
│   │   ├── router/                       # 路由与登录守卫
│   │   ├── stores/                       # auth、health 状态
│   │   ├── styles/                       # 全局与认证页样式
│   │   ├── utils/                        # 会话存储、401 事件桥、错误提示
│   │   └── views/                        # LoginView、RegisterView、HomeView
│   ├── index.html
│   ├── package.json
│   └── vite.config.js
├── sql/
│   ├── create_database.sql
│   └── verify_seed.sql
├── docs/
│   ├── AUTH.md                           # 认证接口、权限矩阵与验证说明
│   └── DATABASE.md                       # 表结构、约束与验证说明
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
  3. 复制 `backend/.env.example` 为 `backend/.env`，填写数据库密码与 JWT 配置。

### JWT 本地配置

`backend/.env` 中与认证相关的键：

```properties
JWT_SECRET=<Base64 编码的随机密钥>
JWT_EXPIRATION_MS=86400000
```

- `JWT_SECRET` 必须是至少 32 字节随机内容的 Base64 字符串；当前工作区已经生成并写入本地 `.env`，不会提交到 Git。
- 新环境生成密钥示例：

```powershell
node -e "console.log(require('crypto').randomBytes(48).toString('base64'))"
```

- 不要把真实密钥写入 `.env.example`、文档或提交记录。

## 默认账号

| 账号 | 昵称 | 角色 | 密码 |
| --- | --- | --- | --- |
| `admin01` | 票务管理员 | ADMIN | `Test@1234` |
| `2024001` | 林知夏 | USER | `Test@1234` |
| `2024002` | 周予安 | USER | `Test@1234` |
| `2024003` | 陈星野 | USER | `Test@1234` |

密码在数据库中只保存 BCrypt 哈希；以上密码仅用于课程演示。

## 启动方式

### 1. 启动后端

确认本地 MySQL 服务已启动，然后在 `backend/` 目录执行：

```bash
cd backend
mvn spring-boot:run
```

后端监听 `http://localhost:8080`。健康检查无需登录：

```bash
curl http://localhost:8080/api/health
```

预期响应：

```json
{"code":0,"message":"ok","data":null}
```

首次启动（或数据库为空）时 Flyway 会自动执行 V1、V2 迁移；再次启动不会重复导入种子数据。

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

浏览器打开 `http://localhost:5173`。未登录时会被路由守卫引导到 `/login`；登录成功后进入受保护的首页 `/`。

前端页面：

- `/login`：登录页
- `/register`：注册页
- `/`：登录后的首页（顶部显示昵称、账号、角色与退出登录）

## 账号认证与权限

公开接口与资源：

- `GET /api/health`
- `POST /api/auth/register`
- `POST /api/auth/login`
- 静态资源路径（`/`、`/index.html`、`/assets/**`、`/posters/**`、`/uploads/**` 及根目录图标文件）

鉴权规则：

- 其他接口必须携带 `Authorization: Bearer <token>`，否则返回 `401`。
- `/api/admin/**` 需要 `ADMIN` 角色；普通 `USER` 访问返回 `403`。
- JWT 认证为无状态：关闭 Session、表单登录与 HTTP Basic，不依赖服务器端会话。
- 统一响应结构为 `{ code, message, data }`；失败时 HTTP 状态码与 `code` 一致，`data` 为 `null`。
- 前端路由守卫负责页面访问体验，后端 Spring Security 负责最终鉴权。

接口概览：

| 方法 | 路径 | 权限 | 说明 |
| --- | --- | --- | --- |
| POST | `/api/auth/register` | 公开 | 账号、昵称、密码、确认密码注册，默认角色 USER |
| POST | `/api/auth/login` | 公开 | 校验账号密码，签发 JWT 并返回用户信息 |
| GET | `/api/auth/me` | 登录 | 获取当前登录用户 |
| GET | `/api/admin/ping` | ADMIN | 管理员角色预留验证接口 |
| GET | `/api/health` | 公开 | 健康检查 |

注册字段规则：账号为 4-20 位字母、数字或下划线；昵称 2-20 个字符；密码 6-32 位且不能包含空格；两次密码必须一致。详细信息、请求示例与权限矩阵见 [docs/AUTH.md](./docs/AUTH.md)。

前端认证流程：

- 请求拦截器自动添加 `Authorization: Bearer <token>`。
- 响应为 401 时自动清理 local storage、Pinia 会话并跳回登录页。
- 未登录访问首页会被路由守卫引导到登录页；已登录访问登录/注册页会回到首页。
- 退出登录清理本地会话并返回登录页。

## 验证登录

### 1. 浏览器验证

启动前后端后访问 `http://localhost:5173`：

1. 未登录访问首页，应跳转到登录页；
2. 用 `admin01 / Test@1234` 或 `2024001 / Test@1234` 登录，应进入首页，顶部显示昵称与角色；
3. 点击“退出登录”应回到登录页；
4. 进入注册页，填写账号、昵称、密码、确认密码并注册，成功后回到登录页并自动预填账号，新账号应可登录；
5. 输入错误密码应停留在登录页并显示“账号或密码错误”。

### 2. PowerShell API 验证

```powershell
$body = @{ username = 'admin01'; password = 'Test@1234' } | ConvertTo-Json
$login = Invoke-RestMethod -Method Post -Uri 'http://localhost:8080/api/auth/login' `
  -ContentType 'application/json' -Body $body
$login.code
$login.data.role
$login.data.token.Length
```

成功时应看到 `code=0`、`role=ADMIN`，并返回三段式 JWT。携带 token 获取当前用户：

```powershell
Invoke-RestMethod -Uri 'http://localhost:8080/api/auth/me' `
  -Headers @{ Authorization = "Bearer $($login.data.token)" }
```

未登录或伪造 token 访问 `/api/auth/me` 返回 `401`；学生账号访问 `/api/admin/ping` 返回 `403`，管理员访问返回 `200`。

登录失败、权限不足、异常处理与 401/403 响应的详细验证见 [docs/AUTH.md](./docs/AUTH.md)。数据库种子数据验证仍可使用只读脚本 [sql/verify_seed.sql](./sql/verify_seed.sql)，说明见 [docs/DATABASE.md](./docs/DATABASE.md)。

## 当前阶段范围

- [x] 建立 `backend/`、`frontend/`、`sql/`、`docs/` 目录
- [x] 建立根目录 `README.md`、`.gitignore`、`RULES.md`
- [x] Spring Boot 4.1.1 后端骨架，提供 `GET /api/health`
- [x] Vue 3 + Element Plus 前端首页骨架
- [x] Git 仓库初始化、关联远程仓库并推送
- [x] 创建独立数据库 `movie_ticket`（utf8mb4）与专用应用账号
- [x] 设计 6 张核心表，`order_seats` 建立 `(showtime_id, row_no, col_no)` 唯一约束
- [x] Flyway V1/V2 自动建表与真实种子数据（电影、影厅、未来场次、默认账号）
- [x] 本地主题海报，供种子数据 `poster_url` 使用
- [x] 注册接口、默认角色 USER、BCrypt 加密与账号唯一校验
- [x] 登录接口、JWT 签发、当前用户接口
- [x] Spring Security 无状态 JWT、401/403 处理与统一异常响应
- [x] 管理员接口角色权限预留
- [x] 前端登录页、注册页、主布局、退出登录
- [x] Axios 自动携带 Bearer Token、401 清理会话并跳转、路由守卫
- [ ] 影片、影院、排片、选座、订单等业务页面（后续阶段）
- [ ] 通过 `http://localhost:8080` 统一托管前端（后续集成阶段）

## 服务地址与接口约定

- 后端基础地址：`http://localhost:8080`
- 前端开发地址：`http://localhost:5173`
- API 统一前缀：`/api`
- 统一响应：`{"code": 0, "message": "ok", "data": ...}`
- 未登录：HTTP `401`；无权限：HTTP `403`

## 最终访问方式

开发阶段使用 `5173` 访问前端、`8080` 访问后端。项目最终会由 8080 端口统一托管前端构建产物（或通过同端口网关转发），实现直接访问 `http://localhost:8080`；该集成在后续阶段完成。

## 远程仓库

- GitHub：<https://github.com/zyq20050920/movie-ticket-system.git>
- 主分支：`main`

更多开发约束见 [RULES.md](./RULES.md)。
