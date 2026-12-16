# 电影票务管理系统

一个前后端分离的电影票务管理系统课程项目，已完成全部六个阶段，并完成数据与界面扩充。系统支持注册登录、电影搜索与筛选、在线选座、下单锁座、模拟支付出票、取消/退款，以及管理员对电影、影厅、场次、订单、用户和统计看板的管理。当前扩展至 **16 部真实电影、16 张本地真实电影海报、12 个演示账号、21 个场次和 8 笔演示订单**。支付为课程项目中的模拟流程，不接入真实支付渠道。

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
│       │   ├── user/                     # User 实体、仓储与管理员用户启用/禁用
│       │   ├── movie/                    # 电影实体、查询分页、详情与管理接口
│       │   ├── hall/                     # 影厅实体与管理接口
│       │   ├── showtime/                 # 场次实体、排片管理与时间冲突校验
│       │   ├── order/                    # 座位图、订单、支付、取消、退款与管理订单接口
│       │   ├── admin/                    # 管理员 ping 与统计看板服务
│       │   ├── common/                   # 统一响应、分页与异常处理
│       │   ├── config/                   # Spring Security、8080 前端托管与 SPA 回退
│       │   └── health/
│       ├── main/resources/application.yml
│       ├── main/resources/db/migration/  # Flyway V1–V5
│       └── test/java/com/movieticket/
├── frontend/                             # Vue 3 前端（5173）
│   ├── public/posters/                   # 本地真实电影海报 JPG
│   ├── src/
│   │   ├── api/                          # Axios、auth、电影、订单与管理员接口封装
│   │   ├── components/                   # 海报及海报失败占位组件
│   │   ├── layouts/                      # AuthLayout、MainLayout、AdminLayout
│   │   ├── router/                       # 路由与登录守卫
│   │   ├── stores/                       # auth、health 状态
│   │   ├── styles/                       # 全局、认证页与管理页样式
│   │   ├── utils/                        # 会话存储、401 事件桥、错误提示、日期与响应处理
│   │   └── views/                        # 登录注册、电影广场、电影详情、选座、订单与后台管理页面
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
│   ├── ORDERS.md                         # 选座、订单状态机、支付、取消退款与并发说明
│   ├── ADMIN.md                          # 后台管理、用户管理、统计看板与 8080 统一入口说明
│   └── POSTERS.md                        # 真实电影海报来源、替换方式与版权说明
├── .gitignore
├── CHANGELOG.md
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
| `admin02` | 运营管理员 | ADMIN | `Test@1234` |
| `2024001` | 林知夏 | USER | `Test@1234` |
| `2024002` | 周予安 | USER | `Test@1234` |
| `2024003` | 陈星野 | USER | `Test@1234` |
| `2024004` | 苏明月 | USER | `Test@1234` |
| `2024005` | 顾景行 | USER | `Test@1234` |
| `2024006` | 许嘉宁 | USER | `Test@1234` |
| `2024007` | 沈清和 | USER | `Test@1234` |
| `2024008` | 方若溪 | USER | `Test@1234` |
| `2024009` | 江予辰 | USER | `Test@1234` |
| `2024010` | 唐知遥 | USER | `Test@1234` |

密码在数据库中只保存 BCrypt 哈希；以上密码仅用于课程演示。

## 演示数据与海报

- 电影：16 部，覆盖科幻、动画、喜剧、悬疑、动作、爱情、历史、犯罪等类型；热映 8 部、即将上映 2 部、已下架 6 部。
- 影厅：3 个（IMAX、杜比、普通），均为 6 行 × 8 列。
- 场次：V2 写入 9 个基础场次，V4 追加 12 个未来场次，共 21 个；新增场次全部覆盖三个影厅。全新初始化时 21 场均在未来；当前演示库中 18 个未来场次。
- 演示订单：8 笔，分别为待支付 2 笔、已支付已出票 3 笔、已取消 2 笔、已退款 1 笔，共 16 条订单座位记录；待支付和已支付订单占用座位，取消/退款座位已释放。
- 统计口径对应：已支付订单 3 笔、已出票 6 张、票房收入 ¥396.00，电影票房排行包含《长安三万里》《满江红》《孤注一掷》。
- 海报：16 张真实电影海报 JPG 位于 `frontend/public/posters/`，全部保存到本地、离线可用，运行时不再请求外网图片；`poster_url` 字段仍然保留，管理员可以修改海报地址。海报来源、替换方式和版权说明见 [docs/POSTERS.md](./docs/POSTERS.md)。

## 核心购票流程

1. 打开系统，在登录页使用演示账号登录；也可以在注册页创建新的普通用户账号；
2. 在电影广场浏览电影，按片名搜索、按影片类型或上映状态筛选，并通过分页查看更多电影；
3. 进入电影详情页查看影片信息与未来场次，选择场次进入选座页；
4. 在座位图中选择座位，确认下单后进入“我的订单”，订单为“待支付”，对应座位被锁定；
5. 在“我的订单”点击“继续支付”并二次确认，订单变为“已支付 · 已出票”，展示 12 位取票码；
6. 未支付订单可以取消，已支付订单可以申请模拟退款；取消或退款成功后，对应座位立即释放，可以重新购买。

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

首次启动（或数据库为空）时 Flyway 会自动执行 V1、V2、V3、V4、V5 迁移；再次启动不会重复导入种子数据。

如果 `frontend/dist` 已构建，8080 端口会同时托管前端页面；未构建时仍可作为纯 API 服务启动。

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
- `/admin`：管理后台默认页，统计看板（仅 ADMIN 可见）
- `/admin/movies`：管理员电影管理（仅 ADMIN 可见）
- `/admin/halls`：管理员影厅管理（仅 ADMIN 可见）
- `/admin/showtimes`：管理员场次管理（仅 ADMIN 可见）
- `/admin/orders`：管理员订单监控，可查看全部订单并按状态、订单号、用户、电影关键字筛选（仅 ADMIN 可见）
- `/admin/users`：管理员用户管理，可启用/禁用普通用户（仅 ADMIN 可见）

管理员登录后，顶部只显示“电影广场 / 我的订单 / 管理后台”，六个后台模块通过管理后台二级导航进入。

### 3. 统一入口（推荐用于最终演示）

先构建前端，再启动后端，即可只访问一个端口：

```bash
cd frontend
npm install
npm run build
cd ../backend
mvn spring-boot:run
```

浏览器打开 `http://localhost:8080`。此时：

- `/assets/**`、`/posters/**` 等资源由后端从 `frontend/dist` 提供；
- `/login`、`/orders`、`/movies/1`、`/admin/users` 等前端深链刷新时会回退到 `index.html`；
- `/api/**` 仍由 Spring MVC 接口处理，鉴权规则不变；
- 前端构建目录默认是 `../frontend/dist`（相对于 `backend/` 工作目录），可通过环境变量 `FRONTEND_DIST` 覆盖；
- `frontend/dist` 是构建产物，不提交到 Git，新环境首次运行前需要先执行 `npm run build`。

## 账号认证与权限

公开接口与资源：

- `GET /api/health`
- `POST /api/auth/register`
- `POST /api/auth/login`
- 静态资源路径（`/`、`/index.html`、`/assets/**`、`/posters/**`、`/uploads/**` 及根目录图标文件）
- 前端 SPA 路由（`/login`、`/register`、`/orders`、`/movies/**`、`/showtimes/**`、`/admin/**`）：仅用于返回前端页面外壳，页面和按钮权限由前端路由守卫与后端接口共同控制

鉴权规则：

- 其他接口必须携带 `Authorization: Bearer <token>`，否则返回 `401`。
- `/api/admin/**` 需要 `ADMIN` 角色；普通 `USER` 访问返回 `403`。
- 管理员用户管理中只能修改普通用户状态；当前登录管理员与其他管理员账号受保护，修改返回 `403`。
- 禁用用户后无法重新登录，已有 JWT 在后续请求中失效；重新启用后可恢复登录。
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
| GET | `/api/admin/orders`、`/api/admin/orders/{id}` | ADMIN | 订单监控：查看全部订单与任意订单详情；列表支持 `status`、`keyword` 筛选与分页 |
| GET | `/api/admin/users` | ADMIN | 用户管理：按关键字、角色、状态分页查询 |
| PATCH | `/api/admin/users/{id}/status` | ADMIN | 启用/禁用普通用户；管理员与当前账号受保护 |
| GET | `/api/admin/stats` | ADMIN | 统计看板：核心指标、订单状态占比与电影票房排行 |
| GET | `/api/admin/ping` | ADMIN | 管理员角色验证接口 |
| GET | `/api/health` | 公开 | 健康检查 |

注册字段规则：账号为 4-20 位字母、数字或下划线；昵称 2-20 个字符；密码 6-32 位且不能包含空格；两次密码必须一致。详细信息、请求示例与权限矩阵见 [docs/AUTH.md](./docs/AUTH.md)。

电影与场次管理接口详见 [docs/MOVIES.md](./docs/MOVIES.md)；选座、订单状态机、支付、取消退款与并发防重复售座说明详见 [docs/ORDERS.md](./docs/ORDERS.md)；后台管理、用户管理与统计口径详见 [docs/ADMIN.md](./docs/ADMIN.md)。

前端认证流程：

- 请求拦截器自动添加 `Authorization: Bearer <token>`。
- 响应为 401 时自动清理 local storage、Pinia 会话并跳回登录页。
- 未登录访问首页会被路由守卫引导到登录页；已登录访问登录/注册页会回到首页。
- 退出登录清理本地会话并返回登录页。

## 防超卖设计

座位唯一占用是交易闭环的核心约束：

1. `order_seats` 保存 `showtime_id`、`row_no`、`col_no`，并维护 `occupancy_key`（格式为 `showtimeId:rowNo:colNo`）。已锁定、已售出的座位写入占用键；取消或退款时将对应占用键置为 `NULL`，保留订单座位历史。
2. 数据库对 `occupancy_key` 建立唯一索引（`uk_order_seats_active_seat`）。即使两个请求在同一瞬间通过应用层预检查，也只有一个请求能成功写入，另一个会触发数据库唯一约束异常并返回冲突，不会产生重复售座。
3. 创建订单在一个事务中完成：校验场次与座位、检查座位是否可售、计算金额、写入订单和订单座位；任一步失败都会整体回滚，不会留下半成品订单或部分座位锁定。
4. 支付、取消、退款会先用悲观锁锁定订单行，再校验订单状态并更新状态与座位占用，避免同一订单被并发支付或重复退款。
5. 支付成功后生成唯一取票码；取票码、支付时间、退款时间均随订单状态持久化。

具体实体、约束与状态机说明见 [docs/ORDERS.md](./docs/ORDERS.md) 与 [docs/DATABASE.md](./docs/DATABASE.md)。

## 验证登录

### 1. 浏览器验证

访问 `http://localhost:8080`（先构建前端并启动后端）或 `http://localhost:5173`（Vite 开发服务）：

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

未登录或伪造 token 访问 `/api/auth/me` 返回 `401`；普通用户访问 `/api/admin/ping` 返回 `403`，管理员访问返回 `200`。

登录失败、权限不足、异常处理与 401/403 响应的详细验证见 [docs/AUTH.md](./docs/AUTH.md)。数据库种子数据验证仍可使用只读脚本 [sql/verify_seed.sql](./sql/verify_seed.sql)，说明见 [docs/DATABASE.md](./docs/DATABASE.md)。

### 3. 电影业务与管理员页面验证

启动前后端后：

1. 用 `2024001 / Test@1234` 登录，首页应进入电影广场：16 部电影每页展示 6 部，可搜索片名、按类型与状态筛选、重置筛选和翻页；
2. 点击电影卡片进入详情页，应显示导演、主演、类型、时长、评分、简介和未来场次；点击“选择场次”应进入该场次的选座页；
3. 普通用户顶部导航不显示管理员入口，直接访问 `/admin/movies` 会被路由守卫送回电影广场；
4. 用 `admin01 / Test@1234` 登录，顶部出现“管理后台”；进入后台后通过二级导航使用电影管理、影厅管理、场次管理、订单监控、用户管理和统计看板，可完成电影新增/编辑/状态切换、影厅新增/编辑、场次新增/编辑/删除，以及列表分页、表单校验和失败提示；
5. 管理员接口的 401/403、筛选分页、场次时间冲突和参数校验说明见 [docs/MOVIES.md](./docs/MOVIES.md)。

### 4. 选座、支付与订单验证

启动前后端后，建议分别用两个浏览器会话登录 `2024001`（用户一）和 `2024002`（用户二）：

1. 用户一从电影详情页选择场次进入选座页，按图例选择多个座位，右侧应实时显示已选座位与合计；确认下单后进入“我的订单”，订单状态为“待支付”，所选座位在选座页显示为“已锁定”；
2. 用户二查看同一场次，已锁定座位不可选择；用户二“我的订单”应为空，顶部不显示管理后台入口；
3. 用户一在“我的订单”点击“继续支付”并确认，状态变为“已支付 · 已出票”，页面显示 12 位取票码，对应座位状态变为“已售出”；
4. 用户一点击“模拟退款”并确认，状态变为“已退款”，取票码显示为已失效，对应座位恢复为“可选”；
5. 用户一再次下单并取消未支付订单，确认后订单变为“已取消”，对应座位立即恢复为“可选”；
6. 用 `admin01 / Test@1234` 登录，进入“管理后台 → 订单监控”，可查看全部订单并按状态、订单号、用户、电影关键字筛选；
7. 接口并发与越权验证要点见 [docs/ORDERS.md](./docs/ORDERS.md)，认证权限矩阵见 [docs/AUTH.md](./docs/AUTH.md)。

### 5. 后台管理、统计看板与统一入口验证

1. 在 `frontend/` 执行 `npm run build`，在 `backend/` 启动后端，访问 `http://localhost:8080`；未登录访问 `/orders` 应进入登录页，刷新 `/login`、`/movies/1`、`/admin/users` 等前端深链应正常加载页面而不是返回 404；
2. 用 `admin01 / Test@1234` 登录后点击顶部“管理后台”，二级导航应包含统计看板、电影管理、影厅管理、场次管理、订单监控、用户管理六个模块；
3. 统计看板：无有效订单时主要交易指标为 0；完成支付后已出票张数、已支付/已出票订单数与票房收入增加；退款后相应减少，取消与退款订单不计入票房；
4. 订单监控：分别用订单号、用户账号/昵称、电影关键字搜索，并与状态筛选组合；分页和重置应正常，订单行展示创建与支付时间、座位、金额、状态和取票码；
5. 用户管理：查看分页列表并搜索普通用户；管理员账号、当前登录账号显示为受保护，不能禁用；禁用普通用户后该账号无法登录，重新启用后可恢复；
6. 权限验证：普通用户不显示管理后台，直接访问 `/admin/movies` 或 `/admin/users` 会被送回电影广场；未登录调用 `/api/admin/**` 返回 `401`，普通用户调用返回 `403`；
7. 验收时只清理临时注册账号和额外测试订单，保留 12 个默认账号（`admin01`、`admin02` 与 `2024001`～`2024010`）、16 部电影、3 个影厅、21 个场次和 8 笔演示订单。

## 当前阶段范围

- [x] 建立 `backend/`、`frontend/`、`sql/`、`docs/` 目录
- [x] 建立根目录 `README.md`、`.gitignore`、`RULES.md`
- [x] Spring Boot 4.1.1 后端骨架，提供 `GET /api/health`
- [x] Vue 3 + Element Plus 前端首页骨架
- [x] Git 仓库初始化、关联远程仓库并推送
- [x] 创建独立数据库 `movie_ticket`（utf8mb4）与专用应用账号
- [x] 设计 6 张核心表，订单座位通过占用唯一键约束同一场次同一座位的有效占用
- [x] Flyway V1–V5 自动建表、迁移与真实种子数据（电影、影厅、未来场次、默认账号）
- [x] 本地真实电影海报，供种子数据 `poster_url` 使用
- [x] 注册接口、默认角色 USER、BCrypt 加密与账号唯一校验
- [x] 登录接口、JWT 签发、当前用户接口
- [x] Spring Security 无状态 JWT、401/403 处理与统一异常响应
- [x] 管理员接口角色权限与后台统一子导航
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
- [x] 管理员订单监控页：查看全部订单、按状态筛选与分页
- [x] 订单归属校验与越权 403/401 控制
- [x] 订单监控关键字搜索：订单号、用户账号/昵称、电影名称，可与状态组合筛选
- [x] 用户管理：分页、筛选、启用/禁用普通用户、管理员与当前账号保护
- [x] 统计看板：核心指标、订单状态占比、电影票房排行与本地 CSS 图表
- [x] 管理后台统一二级导航与桌面/移动端页面适配
- [x] 通过 `http://localhost:8080` 统一托管前端构建产物与 SPA 深链回退
- [x] README、CHANGELOG 与后台管理说明文档收尾
- [x] V4 数据扩充迁移：16 部电影、12 个账号、12 个未来场次与 8 笔演示订单
- [x] V5 海报迁移：16 部电影切换为本地真实电影封面 JPG（来源见 `docs/POSTERS.md`）
- [x] 电影广场主视觉与海报卡片、电影详情场次分组、选座图例计数、我的订单电子票卡片
- [x] 统计看板订单状态占比环形图与电影票房排行
- [x] 数据扩充与界面升级全流程回归

## 服务地址与接口约定

- 后端基础地址：`http://localhost:8080`
- 前端开发地址：`http://localhost:5173`
- API 统一前缀：`/api`
- 统一响应：`{"code": 0, "message": "ok", "data": ...}`
- 未登录：HTTP `401`；无权限：HTTP `403`

## 最终访问方式

开发模式仍然可以使用 Vite 的 `http://localhost:5173` 访问前端、`8080` 访问后端。最终演示请先在 `frontend/` 执行 `npm run build`，再在 `backend/` 启动后端，直接访问 `http://localhost:8080`；前端深链和静态资源由 8080 统一提供。

更新记录见 [CHANGELOG.md](./CHANGELOG.md)。

## 远程仓库

- GitHub：<https://github.com/zyq20050920/movie-ticket-system.git>
- 主分支：`main`

更多开发约束见 [RULES.md](./RULES.md)。
