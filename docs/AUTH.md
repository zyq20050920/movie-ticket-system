# 账号认证与权限说明

## 1. 设计概览

- 认证方式：无状态 JWT（`Authorization: Bearer <token>`），不创建服务器 Session。
- 令牌库：JJWT 0.12.6；令牌包含 `sub`（账号）、`userId`、`role`、签发时间与过期时间。
- 密码存储：BCrypt（cost=10），数据库只保存 `password_hash`，不保存明文密码。
- 角色：`USER`、`ADMIN`；Spring Security 权限为 `ROLE_USER`、`ROLE_ADMIN`。
- 会话时长：默认 86400000 毫秒（24 小时），可通过本地 `.env` 的 `JWT_EXPIRATION_MS` 调整。
- 认证失败：返回 HTTP 401 与统一 JSON 响应；角色不足：返回 HTTP 403 与统一 JSON 响应。
- 认证过滤器：`JwtAuthenticationFilter` 只处理 `Bearer` 令牌，成功时加载 `UserDetails` 并写入 `SecurityContext`；非法、过期或对应用户被禁用的令牌不会建立认证。

## 2. 统一响应与异常

所有接口统一返回：

```json
{
  "code": 0,
  "message": "ok",
  "data": null
}
```

成功时 `code=0`；失败时 HTTP 状态码与响应体 `code` 一致，`data` 为 `null`，`message` 为中文提示。

| HTTP 状态 | 场景示例 | 响应 message 示例 |
| --- | --- | --- |
| 400 | 参数校验失败、两次密码不一致、请求格式错误 | 账号需为 4-20 位字母、数字或下划线 |
| 401 | 未登录、令牌无效或过期、账号或密码错误 | 未登录或登录已过期，请重新登录 / 账号或密码错误 |
| 403 | 角色权限不足、账号被禁用 | 无权限访问该资源 / 账号已被禁用，请联系管理员 |
| 404 | 已登录用户访问不存在的接口 | 请求的接口不存在 |
| 405 | 请求方法不支持 | 请求方法不支持 |
| 409 | 注册账号已存在、数据唯一约束冲突 | 账号已存在，请更换其他账号 |
| 500 | 未预期的服务器异常 | 服务器内部错误，请稍后重试 |

统一响应由 `com.movieticket.common.ApiResponse` 实现；控制器异常、参数校验和数据库异常由 `GlobalExceptionHandler` 统一处理；过滤器链的 401/403 由 `RestAuthenticationEntryPoint` 与 `RestAccessDeniedHandler` 写出相同结构的 JSON。

## 3. 接口说明

### 3.1 注册

`POST /api/auth/register`（公开）

请求体：

```json
{
  "username": "2024004",
  "nickname": "新用户",
  "password": "Test@1234",
  "confirmPassword": "Test@1234"
}
```

字段规则：

| 字段 | 规则 |
| --- | --- |
| `username` | 必填；4-20 位字母、数字或下划线；全局唯一（MySQL 排序规则不区分大小写） |
| `nickname` | 必填；去除首尾空格后 2-20 个字符 |
| `password` | 必填；6-32 位；不能包含空格；服务端使用 BCrypt 加密保存 |
| `confirmPassword` | 必填；必须与 `password` 一致 |

成功响应：

```json
{
  "code": 0,
  "message": "注册成功",
  "data": {
    "userId": 5,
    "username": "2024004",
    "nickname": "新用户",
    "role": "USER",
    "status": "ACTIVE"
  }
}
```

新注册用户固定为 `USER` / `ACTIVE`。重复账号返回 HTTP `409`，两次密码不一致返回 HTTP `400`。

### 3.2 登录

`POST /api/auth/login`（公开）

请求体：

```json
{
  "username": "admin01",
  "password": "Test@1234"
}
```

成功响应：

```json
{
  "code": 0,
  "message": "登录成功",
  "data": {
    "token": "<JWT>",
    "userId": 1,
    "username": "admin01",
    "nickname": "票务管理员",
    "role": "ADMIN"
  }
}
```

`data` 中包含 `token`、用户 ID、账号、昵称与角色。账号不存在或密码错误统一返回 HTTP 401 与“账号或密码错误”；账号被禁用返回 HTTP 403。

默认账号（密码均为 `Test@1234`，数据库中只保存 BCrypt 哈希）：

| 账号 | 昵称 | 角色 |
| --- | --- | --- |
| `admin01` | 票务管理员 | ADMIN |
| `admin02` | 运营管理员 | ADMIN |
| `2024001` | 林知夏 | USER |
| `2024002` | 周予安 | USER |
| `2024003` | 陈星野 | USER |
| `2024004` | 苏明月 | USER |
| `2024005` | 顾景行 | USER |
| `2024006` | 许嘉宁 | USER |
| `2024007` | 沈清和 | USER |
| `2024008` | 方若溪 | USER |
| `2024009` | 江予辰 | USER |
| `2024010` | 唐知遥 | USER |

### 3.3 获取当前用户

`GET /api/auth/me`（需要登录）

请求头：

```text
Authorization: Bearer <JWT>
```

成功响应：

```json
{
  "code": 0,
  "message": "ok",
  "data": {
    "userId": 2,
    "username": "2024001",
    "nickname": "林知夏",
    "role": "USER",
    "status": "ACTIVE"
  }
}
```

未携带令牌、令牌非法或过期返回 HTTP 401。

### 3.4 管理员角色验证（ping）

`GET /api/admin/ping`（需要 ADMIN）

管理员访问返回 HTTP 200：

```json
{
  "code": 0,
  "message": "ok",
  "data": {
    "scope": "ADMIN",
    "message": "管理员权限校验通过"
  }
}
```

普通用户访问返回 HTTP 403：

```json
{
  "code": 403,
  "message": "无权限访问该资源",
  "data": null
}
```

未登录访问返回 HTTP 401。该接口用于快速验证管理员的角色权限，不包含具体业务。

### 3.5 健康检查

`GET /api/health`（公开）

```json
{
  "code": 0,
  "message": "ok",
  "data": null
}
```

## 4. 权限矩阵

| 路径 | 方法 | 访问要求 |
| --- | --- | --- |
| `/api/health` | GET | 公开 |
| `/api/auth/login` | POST | 公开 |
| `/api/auth/register` | POST | 公开 |
| `/api/auth/me` | GET | 登录（USER 或 ADMIN） |
| `/api/showtimes/{showtimeId}/seats` | GET | 登录（USER 或 ADMIN） |
| `/api/orders/**` | 任意 | 登录（USER 或 ADMIN）；普通用户仅可访问本人订单，管理员查看全部订单使用 `/api/admin/orders` |
| `/api/admin/**` | 任意 | 登录且角色为 ADMIN |
| 其他 `/api/**` | 任意 | 登录（USER 或 ADMIN） |
| `/`、`/index.html`、`/favicon.svg`、`/assets/**`、`/posters/**`、`/uploads/**`、根目录图标文件 | GET 等 | 公开的静态资源路径 |
| `/login`、`/register`、`/orders`、`/movies/**`、`/showtimes/**`、`/admin/**` | GET | 公开的 SPA 页面外壳；实际页面数据仍通过后端接口鉴权 |
| 预检请求 | OPTIONS | 公开 |

管理员权限控制通过 `SecurityConfig` 中 `.requestMatchers("/api/admin/**").hasRole("ADMIN")` 实现，当前已保护管理员 ping、电影、影厅、场次、订单监控、用户管理与统计接口；新增管理员接口放在 `/api/admin/**` 下即可自动受 ADMIN 角色保护。

## 5. 后端实现

| 组件 | 职责 |
| --- | --- |
| `com.movieticket.user.User` / `UserRepository` | 映射 `users` 表，按账号查询与判断账号是否存在 |
| `AuthController` / `AuthService` | 注册、登录、当前用户查询 |
| `JwtService` | 生成、解析 JWT，校验令牌与用户名 |
| `JwtAuthenticationFilter` | 读取 Bearer Token、加载用户、写入 SecurityContext |
| `CustomUserDetailsService` | 按账号加载用户、角色与启用状态 |
| `SecurityConfig` | 无状态策略、公开路径、管理员角色限制、异常处理器 |
| `RestAuthenticationEntryPoint` / `RestAccessDeniedHandler` | 将过滤器链的 401/403 写成统一响应 |
| `GlobalExceptionHandler` | 处理参数校验、业务异常、404/405/409/500 等 |

认证请求处理顺序：

1. `JwtAuthenticationFilter` 读取 `Authorization` 头；
2. 取出 `Bearer` 后的 JWT，验证签名与有效期；
3. 按令牌中的账号加载用户和角色，检查用户是否启用；
4. 校验通过后写入 `SecurityContext`；
5. `AuthorizationFilter` 根据公开路径与 `ADMIN` 规则决定是否放行；
6. 未登录由 `RestAuthenticationEntryPoint` 返回 401，无权限由 `RestAccessDeniedHandler` 返回 403。

## 6. 前端认证流程

### 6.1 路由

| 路径 | 页面 | 访问控制 |
| --- | --- | --- |
| `/login` | 登录页 | 已登录时重定向首页 |
| `/register` | 注册页 | 已登录时重定向首页 |
| `/` | 主布局 + 电影广场 | 未登录时重定向 `/login`，并携带 `redirect` |
| `/movies/:id` | 电影详情 | 登录 |
| `/showtimes/:showtimeId/seats` | 选座页 | 登录 |
| `/orders` | 我的订单 | 登录 |
| `/admin`、`/admin/movies`、`/admin/halls`、`/admin/showtimes`、`/admin/orders`、`/admin/users` | 管理后台页面（统计看板、电影、影厅、场次、订单监控、用户管理） | 登录且角色为 ADMIN |

### 6.2 状态与存储

- `src/stores/auth.js`：保存 `token` 与 `user`，提供 `login`、`register`、`fetchCurrentUser`、`logout`、`clearSession`。
- `src/utils/authStorage.js`：localStorage 键为 `movie_ticket_token`、`movie_ticket_user`。
- 进入主布局时通过 `GET /api/auth/me` 刷新当前用户信息；若会话失效，401 响应会触发统一处理。
- 登录成功后进入电影广场；注册成功后跳回登录页并通过查询参数预填账号。

### 6.3 Axios 拦截器

- 请求拦截器：从 localStorage 读取 token，存在时自动设置 `Authorization: Bearer <token>`。
- 响应拦截器：当 HTTP 状态为 401 时，清理本地会话（`clearAuthStorage`），通过 `authBridge` 通知已注册的处理器清理 Pinia 状态并跳回登录页；已位于登录页时不重复跳转。
- 登录页的错误提示显示在表单上方的 `.auth-error` 区域；表单校验错误显示在对应输入框下方。

### 6.4 页面

- 登录页与注册页使用统一的 `AuthLayout`：左侧展示电影票务品牌与安全特性，右侧为深色表单卡片。
- 主布局 `MainLayout` 顶部显示品牌、导航、当前用户昵称、账号、角色标签与“退出登录”按钮；管理员登录后顶部显示“管理后台”，六个后台模块通过 `AdminLayout` 二级导航进入。
- `HomeView` 为电影广场，支持搜索、筛选与分页；`MovieDetailView` 展示电影信息与未来场次；`SeatSelectionView` 提供选座与下单；`MyOrdersView` 展示本人订单并支持支付、取消与退款。
- 管理员页面提供统计看板、电影、影厅、场次、订单监控与用户管理；普通用户访问管理员路由会被路由守卫送回电影广场。

## 7. 本地配置

在 `backend/.env` 中提供以下配置（不要提交）：

```properties
JWT_SECRET=<至少 32 字节随机内容的 Base64 字符串>
JWT_EXPIRATION_MS=86400000
```

生成密钥的示例命令：

```powershell
node -e "console.log(require('crypto').randomBytes(48).toString('base64'))"
```

`JwtService` 在启动时校验密钥；缺失、无法解码或长度不足会导致应用启动失败并提示检查 `JWT_SECRET`。仓库中的 `backend/.env.example` 只包含占位值。

## 8. 验证参考

### 8.1 接口验证

```powershell
# 1. 管理员登录
$body = @{ username = 'admin01'; password = 'Test@1234' } | ConvertTo-Json
$login = Invoke-RestMethod -Method Post -Uri 'http://localhost:8080/api/auth/login' `
  -ContentType 'application/json' -Body $body
$login.code
$login.data.role

# 2. 携带 token 获取当前用户
$me = Invoke-RestMethod -Uri 'http://localhost:8080/api/auth/me' `
  -Headers @{ Authorization = "Bearer $($login.data.token)" }
$me.data

# 3. 未登录访问受保护接口
try {
  Invoke-RestMethod -Uri 'http://localhost:8080/api/auth/me'
} catch {
  $_.Exception.Response.StatusCode.value__
}

# 4. 错误密码
$wrong = @{ username = 'admin01'; password = 'WrongPass@123' } | ConvertTo-Json
try {
  Invoke-RestMethod -Method Post -Uri 'http://localhost:8080/api/auth/login' `
    -ContentType 'application/json' -Body $wrong
} catch {
  $_.Exception.Response.StatusCode.value__
}
```

预期结果：登录 `code=0`、角色为 `ADMIN`；`/api/auth/me` 返回当前用户；未登录请求返回 `401`；错误密码返回 `401` 且提示“账号或密码错误”。

普通用户访问 `GET /api/admin/ping` 应返回 `403`，管理员同接口返回 `200`。

被禁用用户登录返回 `403`，其已有 Token 访问受保护接口返回 `401`；重新启用后可再次登录。用户管理接口 `GET /api/admin/users`、`PATCH /api/admin/users/{id}/status` 与统计接口 `GET /api/admin/stats` 同样仅 ADMIN 可访问，且管理员不能修改自己或管理员账号的状态。

### 8.2 浏览器验证

1. 访问 `http://localhost:8080`（需先构建前端）或 `http://localhost:5173`，未登录时应跳转到登录页；
2. 输入错误密码，页面应显示“账号或密码错误”；
3. 使用任一默认账号登录，应进入首页，顶部显示昵称与角色；
4. 点击“退出登录”，应回到登录页；
5. 进入注册页，验证空表单提示、重复账号提示、两次密码不一致提示，并完成一次新用户注册；
6. 使用新用户登录；退出后访问首页，应再次被引导到登录页。

本项目已在真实浏览器中完成上述登录、注册、退出、401 自动清理并跳转、管理员角色显示等端到端验证。
