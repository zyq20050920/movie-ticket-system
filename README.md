# 电影票务管理系统

一个前后端分离的电影票务管理系统课程项目。当前已完成**第五阶段：在线选座、下单锁座、模拟支付出票与取消/退款交易闭环**：登录后可从电影广场进入选座页，锁定座位并下单，在我的订单中完成模拟支付、取消或退款；管理员可以查看全部订单。支付为课程项目中的模拟流程。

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
│       │   ├── movie/                    # 电影实体、查询分页、详情与管理接口
│       │   ├── hall/                     # 影厅实体与管理接口
│       │   ├── showtime/                 # 场次实体、排片管理与时间冲突校验
│       │   ├── order/                    # 座位图、订单、支付、取消、退款与管理订单接口
│       │   ├── admin/                    # 管理员 ping 预留接口
│       │   ├── common/                   # 统一响应、分页与异常处理
│       │   ├── config/                   # Spring Security 配置
│       │   └── health/
│       ├── main/resources/application.yml
│       ├── main/resources/db/migration/  # Flyway V1/V2/V3
│       └── test/java/com/movieticket/
├── frontend/                             # Vue 3 前端（5173）
│   ├── public/posters/                   # 种子数据使用的本地海报
│   ├── src/
│   │   ├── api/                          # Axios、auth、电影、订单与管理员接口封装
│   │   ├── components/                   # 海报及海报失败占位组件
│   │   ├── layouts/                      # AuthLayout、MainLayout
│   │   ├── router/                       # 路由与登录守卫
│   │   ├── stores/                       # auth、health 状态
│   │   ├── styles/                       # 全局、认证页与管理页样式
│   │   ├── utils/                        # 会话存储、401 事件桥、错误提示、日期与响应处理
│   │   └── views/                        # 登录注册、电影广场、电影详情、选座、订单与管理员页面
│   ├── index.html
│   ├── package.json
│   └── vite.config.js
├── sql/
│   ├── create_database.sql
│   └── verify_seed.sql
├── docs/
│   ├── AUTH.md                           # 认证接口、权限矩阵与验证说明
│   ├── DATABASE.md                       # 表结构、约束与验证说明
│   ├── MOVIES.md                         # 电影、影厅、场次接口、分页与校验说明
│   └── ORDERS.md                         # 选座、订单状态机、支付、取消退款与并发说明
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

首次启动（或数据库为空）时 Flyway 会自动执行 V1、V2、V3 迁移；再次启动不会重复导入种子数据。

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

浏览器打开 `http://localhost:5173`。未登录时会被路由守卫引导到 `/login`；登录成功后进入受保护的电影广场 `/`。

前端页面：

- `/login`：登录页
- `/register`：注册页
- `/`：电影广场，支持片名搜索、类型筛选、状态筛选、重置与分页（顶部显示昵称、账号、角色与退出登录）
- `/movies/:id`：电影详情与未来场次列表，可进入对应场次的选座页
- `/showtimes/:showtimeId/seats`：在线选座，展示座位图、图例、已选座位、总价与确认下单
- `/orders`：我的订单，支持继续支付、取消订单、模拟退款、取票码展示与状态筛选
- `/admin/movies`：管理员电影管理（仅 ADMIN 可见）
- `/admin/halls`：管理员影厅管理（仅 ADMIN 可见）
- `/admin/showtimes`：管理员场次管理（仅 ADMIN 可见）
- `/admin/orders`：管理员订单管理，可查看全部订单（仅 ADMIN 可见）

## 账号认证与权限

公开接口与资源：

- `GET /api/health`
- `POST /api/auth/register`
- `POST /api/auth/login`
- 静态资源路径（`/`、`/index.html`、`/assets/**`、`/posters/**`、`/uploads/**` 及根目录图标文件）

鉴权规则：

- 其他接口必须携带 `Authorization: Bearer <token>`，否则返回 `401`。
- `/api/admin/**` 需要 `ADMIN` 角色；普通 `USER` 访问返回 `403`。
- 订单查询与操作会校验订单归属：普通用户只能访问和操作本人订单，管理员通过 `/api/admin/orders` 查看全部订单；支付、取消、退款只允许订单本人执行。
- JWT 认证为无状态：关闭 Session、表单登录与 HTTP Basic，不依赖服务器端会话。
- 统一响应结构为 `{ code, message, data }`；失败时 HTTP 状态码与 `code` 一致，`data` 为 `null`。
- 前端路由守卫负责页面访问体验，后端 Spring Security 负责最终鉴权。

接口概览：

| 方法 | 路径 | 权限 | 说明 |
| --- | --- | --- | --- |
| POST | `/api/auth/register` | 公开 | 账号、昵称、密码、确认密码注册，默认角色 USER |
| POST | `/api/auth/login` | 公开 | 校验账号密码，签发 JWT 并返回用户信息 |
| GET | `/api/auth/me` | 登录 | 获取当前登录用户 |
| GET | `/api/movies` | 登录 | 电影分页列表，支持片名关键字、类型、上映状态筛选 |
| GET | `/api/movies/genres` | 登录 | 获取电影类型筛选项 |
| GET | `/api/movies/{id}` | 登录 | 电影详情与未来场次列表 |
| GET | `/api/showtimes/{showtimeId}/seats` | 登录 | 场次座位图，返回行列、票价与座位状态 |
| GET | `/api/orders`、`/api/orders/my` | 登录 | 当前用户的订单分页列表，可按状态筛选 |
| GET | `/api/orders/{id}` | 登录 | 当前用户的订单详情（仅本人） |
| POST | `/api/orders` | 登录 | 创建订单并锁定座位 |
| POST | `/api/orders/{id}/pay` | 登录 | 模拟支付并生成取票码（仅本人） |
| POST | `/api/orders/{id}/cancel` | 登录 | 取消未支付订单并释放座位（仅本人） |
| POST | `/api/orders/{id}/refund` | 登录 | 模拟退款并释放座位（仅本人） |
| GET | `/api/admin/movies` | ADMIN | 管理员电影分页列表 |
| POST / PUT / PATCH | `/api/admin/movies`、`/api/admin/movies/{id}`、`/api/admin/movies/{id}/status` | ADMIN | 新增、编辑电影与切换上映状态 |
| GET / POST / PUT | `/api/admin/halls`、`/api/admin/halls/{id}` | ADMIN | 影厅分页列表、新增、编辑 |
| GET / POST / PUT / DELETE | `/api/admin/showtimes`、`/api/admin/showtimes/{id}` | ADMIN | 场次分页列表、新增、编辑、删除 |
| GET | `/api/admin/orders`、`/api/admin/orders/{id}` | ADMIN | 查看全部订单与任意订单详情 |
| GET | `/api/admin/ping` | ADMIN | 管理员角色预留验证接口 |
| GET | `/api/health` | 公开 | 健康检查 |

注册字段规则：账号为 4-20 位字母、数字或下划线；昵称 2-20 个字符；密码 6-32 位且不能包含空格；两次密码必须一致。详细信息、请求示例与权限矩阵见 [docs/AUTH.md](./docs/AUTH.md)。

电影与场次管理接口详见 [docs/MOVIES.md](./docs/MOVIES.md)；选座、订单状态机、支付、取消退款与并发防重复售座说明详见 [docs/ORDERS.md](./docs/ORDERS.md)。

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

### 3. 电影业务与管理员页面验证

启动前后端后：

1. 用 `2024001 / Test@1234` 登录，首页应进入电影广场：8 部电影每页展示 6 部，可搜索片名、按类型与状态筛选、重置筛选和翻页；
2. 点击电影卡片进入详情页，应显示导演、主演、类型、时长、评分、简介和未来场次；点击“选择场次”应进入该场次的选座页；
3. 普通用户顶部导航不显示管理员入口，直接访问 `/admin/movies` 会被路由守卫送回电影广场；
4. 用 `admin01 / Test@1234` 登录，顶部应出现电影管理、影厅管理和场次管理，可完成电影新增/编辑/状态切换、影厅新增/编辑、场次新增/编辑/删除，以及列表分页、表单校验和失败提示；
5. 管理员接口的 401/403、筛选分页、场次时间冲突和参数校验说明见 [docs/MOVIES.md](./docs/MOVIES.md)。

### 4. 选座、支付与订单验证

启动前后端后，建议分别用两个浏览器会话登录 `2024001`（学生一）和 `2024002`（学生二）：

1. 学生一从电影详情页选择场次进入选座页，按图例选择多个座位，右侧应实时显示已选座位与合计；确认下单后进入“我的订单”，订单状态为“待支付”，所选座位在选座页显示为“已锁定”；
2. 学生二查看同一场次，已锁定座位不可选择；学生二“我的订单”应为空，顶部不显示管理员入口；
3. 学生一在“我的订单”点击“继续支付”并确认，状态变为“已支付 · 已出票”，页面显示 12 位取票码，对应座位状态变为“已售出”；
4. 学生一点击“模拟退款”并确认，状态变为“已退款”，取票码显示为已失效，对应座位恢复为“可选”；
5. 学生一再次下单并取消未支付订单，确认后订单变为“已取消”，对应座位立即恢复为“可选”；
6. 用 `admin01 / Test@1234` 登录，顶部应出现“订单管理”，可查看全部订单并按状态筛选；
7. 接口并发与越权验证要点见 [docs/ORDERS.md](./docs/ORDERS.md)，认证权限矩阵见 [docs/AUTH.md](./docs/AUTH.md)。

## 当前阶段范围

- [x] 建立 `backend/`、`frontend/`、`sql/`、`docs/` 目录
- [x] 建立根目录 `README.md`、`.gitignore`、`RULES.md`
- [x] Spring Boot 4.1.1 后端骨架，提供 `GET /api/health`
- [x] Vue 3 + Element Plus 前端首页骨架
- [x] Git 仓库初始化、关联远程仓库并推送
- [x] 创建独立数据库 `movie_ticket`（utf8mb4）与专用应用账号
- [x] 设计 6 张核心表，订单座位通过占用唯一键约束同一场次同一座位的有效占用
- [x] Flyway V1/V2/V3 自动建表、迁移与真实种子数据（电影、影厅、未来场次、默认账号）
- [x] 本地主题海报，供种子数据 `poster_url` 使用
- [x] 注册接口、默认角色 USER、BCrypt 加密与账号唯一校验
- [x] 登录接口、JWT 签发、当前用户接口
- [x] Spring Security 无状态 JWT、401/403 处理与统一异常响应
- [x] 管理员接口角色权限预留
- [x] 前端登录页、注册页、主布局、退出登录
- [x] Axios 自动携带 Bearer Token、401 清理会话并跳转、路由守卫
- [x] 电影、影厅、场次实体、查询分页与统一分页响应
- [x] 电影广场：片名搜索、类型筛选、状态筛选、重置与真实分页
- [x] 电影详情页：影片信息与未来场次展示，选择场次可进入选座页
- [x] 管理员电影、影厅、场次管理页面：表单校验、状态切换、分页与删除确认
- [x] 管理员路由守卫与接口权限；普通用户仅可读电影和场次
- [x] V3 交易闭环迁移：订单状态码、退款时间、座位占用唯一键
- [x] 在线选座页：按影厅行列展示座位、图例、多选、实时总价与防重复提交
- [x] 下单锁座：事务校验、订单号生成、金额计算、数据库唯一约束与并发拦截
- [x] 模拟支付出票：订单状态流转、唯一取票码、支付时间
- [x] 取消未支付订单与模拟退款：释放座位、记录退款时间
- [x] 我的订单页：状态筛选、继续支付、取消、退款、取票码与空/加载/错误状态
- [x] 管理员订单管理页：查看全部订单、按状态筛选与分页
- [x] 订单归属校验与越权 403/401 控制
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
