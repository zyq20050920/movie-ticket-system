# 数据库设计说明

## 1. 概览

- 数据库名：`movie_ticket`
- 字符集：`utf8mb4`
- 排序规则：`utf8mb4_0900_ai_ci`
- 数据库版本：MySQL 8.0.40
- 迁移工具：Flyway，迁移文件位于 `backend/src/main/resources/db/migration/`
- 应用连接账号：`movie_ticket_app`，只拥有 `movie_ticket` 库的权限
- 本地连接配置：`backend/.env`（被 `.gitignore` 忽略，不提交到 Git）

数据库当前包含 6 张核心业务表，以及 Flyway 自动维护的 `flyway_schema_history` 表。

## 2. 表结构

### 2.1 `users` 用户表

| 字段 | 类型 | 约束 / 说明 |
| --- | --- | --- |
| `id` | BIGINT | 主键，自增 |
| `username` | VARCHAR(50) | 账号，非空，唯一 |
| `nickname` | VARCHAR(50) | 昵称，非空 |
| `password_hash` | VARCHAR(100) | BCrypt 密码哈希，非空 |
| `role` | ENUM('USER','ADMIN') | 角色，默认 `USER` |
| `status` | ENUM('ACTIVE','DISABLED') | 状态，默认 `ACTIVE` |
| `created_at` | DATETIME | 创建时间，默认当前时间 |

### 2.2 `movies` 电影表

| 字段 | 类型 | 约束 / 说明 |
| --- | --- | --- |
| `id` | BIGINT | 主键，自增 |
| `title` | VARCHAR(100) | 片名，非空 |
| `director` | VARCHAR(100) | 导演，非空 |
| `actors` | VARCHAR(500) | 主演，非空 |
| `genre` | VARCHAR(100) | 类型，非空 |
| `duration_minutes` | INT | 时长（分钟），必须大于 0 |
| `rating` | DECIMAL(3,1) | 评分，0.0 ~ 10.0 |
| `poster_url` | VARCHAR(500) | 海报地址，非空 |
| `description` | TEXT | 简介，非空 |
| `release_date` | DATE | 上映日期，非空 |
| `status` | ENUM('热映','即将上映','已下架') | 上映状态，默认 `即将上映` |

### 2.3 `halls` 影厅表

| 字段 | 类型 | 约束 / 说明 |
| --- | --- | --- |
| `id` | BIGINT | 主键，自增 |
| `name` | VARCHAR(50) | 影厅名，非空，唯一 |
| `type` | ENUM('普通','IMAX','杜比') | 影厅类型 |
| `row_count` | INT | 座位行数，必须大于 0 |
| `column_count` | INT | 座位列数，必须大于 0 |

### 2.4 `showtimes` 场次表

| 字段 | 类型 | 约束 / 说明 |
| --- | --- | --- |
| `id` | BIGINT | 主键，自增 |
| `movie_id` | BIGINT | 外键 → `movies.id` |
| `hall_id` | BIGINT | 外键 → `halls.id` |
| `start_time` | DATETIME | 开始时间，非空 |
| `end_time` | DATETIME | 结束时间，必须晚于开始时间 |
| `price` | DECIMAL(8,2) | 票价，必须大于等于 0 |
| `status` | ENUM('ON_SALE','SOLD_OUT','CANCELLED') | 场次状态，默认 `ON_SALE` |

约束补充：

- `UNIQUE (hall_id, start_time)`：同一影厅不能存在开始时间完全相同的场次。
- 外键删除策略为 `RESTRICT`，存在场次的电影或影厅不能被直接删除。

### 2.5 `orders` 订单表

| 字段 | 类型 | 约束 / 说明 |
| --- | --- | --- |
| `id` | BIGINT | 主键，自增 |
| `order_no` | VARCHAR(32) | 订单号，非空，唯一 |
| `user_id` | BIGINT | 外键 → `users.id` |
| `showtime_id` | BIGINT | 外键 → `showtimes.id` |
| `total_amount` | DECIMAL(10,2) | 订单总金额，必须大于等于 0 |
| `status` | ENUM('PENDING_PAYMENT','PAID','CANCELLED','REFUNDED') | 订单状态，默认 `PENDING_PAYMENT` |
| `pickup_code` | VARCHAR(20) | 取票码，可空，非空时唯一 |
| `created_at` | DATETIME | 创建时间，默认当前时间 |
| `paid_at` | DATETIME | 支付时间，待支付时为空 |
| `refunded_at` | DATETIME | 退款时间，未退款时为空 |

### 2.6 `order_seats` 订单座位表

| 字段 | 类型 | 约束 / 说明 |
| --- | --- | --- |
| `id` | BIGINT | 主键，自增 |
| `order_id` | BIGINT | 外键 → `orders.id`，随订单级联删除 |
| `showtime_id` | BIGINT | 外键 → `showtimes.id` |
| `row_no` | INT | 座位行号，必须大于 0 |
| `col_no` | INT | 座位列号，必须大于 0 |
| `price` | DECIMAL(8,2) | 该座位票价，必须大于等于 0 |
| `occupancy_key` | VARCHAR(64) | 有效占用键，可空；有效占用时为 `showtimeId:rowNo:colNo`，释放后为 `NULL` |

**防重复售座约束：**

```sql
UNIQUE KEY uk_order_seats_active_seat (occupancy_key)
```

同一场次同一座位同时只能存在一条有效占用记录，从数据库层阻止重复售出。MySQL 唯一索引允许多个 `NULL`，因此取消或退款时把 `occupancy_key` 置空即可释放座位，同时保留订单座位历史记录。

辅助索引 `idx_order_seats_showtime_active (showtime_id, occupancy_key)` 用于快速查询场次的有效占用座位。

## 3. 表关系

```text
users 1 ─── N orders 1 ─── N order_seats N ─── 1 showtimes N ─── 1 movies
                                                        │
                                                        └─── 1 halls
```

- 一个用户可以有多个订单。
- 一个订单包含多个订单座位。
- 一个场次属于一部电影和一个影厅，并可以被多个订单和订单座位引用。
- `order_seats.showtime_id` 冗余保存场次，用于直接约束并索引座位占用。

## 4. Flyway 迁移

| 版本 | 文件 | 内容 |
| --- | --- | --- |
| V1 | `V1__create_core_tables.sql` | 创建 6 张核心表、索引、外键与检查约束 |
| V2 | `V2__seed_cinema_data.sql` | 写入默认账号、8 部电影、3 个影厅和 9 个未来场次 |
| V3 | `V3__order_ticket_workflow.sql` | 订单状态改为英文状态码，增加退款时间，增加订单座位占用键与唯一约束 |
| V4 | `V4__expand_cinema_data.sql` | 扩充至 16 部电影、12 个账号、12 个未来场次和 8 笔演示订单 |
| V5 | `V5__real_movie_posters.sql` | 将 16 部电影的 `poster_url` 更新为本地真实电影海报 JPG |

后端启动时会自动执行 `validate` 和 `migrate`。已执行过的迁移不能再修改；后续结构变更必须新增版本文件，例如 `V6__...sql`。

V4 仅进行数据扩充，V5 只更新海报地址，均不改变表结构；后台统计、订单监控与用户状态管理继续复用现有 `users`、`orders`、`order_seats` 等表及 V3 的唯一约束。

## 5. 种子数据

### 5.1 电影（16 部）

| ID | 片名 | 状态 | 导演 | 时长（分钟） | 评分 |
| --- | --- | --- | --- | --- | --- |
| 1 | 流浪地球2 | 热映 | 郭帆 | 173 | 8.3 |
| 2 | 肖申克的救赎 | 已下架 | 弗兰克·德拉邦特 | 142 | 9.7 |
| 3 | 星际穿越 | 即将上映 | 克里斯托弗·诺兰 | 169 | 9.4 |
| 4 | 奥本海默 | 即将上映 | 克里斯托弗·诺兰 | 180 | 8.8 |
| 5 | 哪吒之魔童闹海 | 热映 | 饺子 | 144 | 8.4 |
| 6 | 热辣滚烫 | 已下架 | 贾玲 | 129 | 7.5 |
| 7 | 封神第一部 | 热映 | 乌尔善 | 148 | 7.7 |
| 8 | 消失的她 | 热映 | 崔睿、刘翔 | 121 | 6.2 |
| 9 | 流浪地球 | 已下架 | 郭帆 | 125 | 7.9 |
| 10 | 满江红 | 热映 | 张艺谋 | 159 | 7.0 |
| 11 | 孤注一掷 | 热映 | 申奥 | 130 | 7.0 |
| 12 | 长安三万里 | 热映 | 谢君伟、邹靖 | 168 | 8.3 |
| 13 | 人生大事 | 已下架 | 刘江江 | 112 | 7.3 |
| 14 | 误杀 | 已下架 | 柯汶利 | 112 | 7.5 |
| 15 | 第二十条 | 热映 | 张艺谋 | 141 | 7.5 |
| 16 | 爱情神话 | 已下架 | 邵艺辉 | 112 | 8.1 |

16 部影片的展示海报为本地真实电影海报 JPG，文件位于 `frontend/public/posters/`，页面运行时不请求外网图片。海报来源、替换方式和版权说明见 [docs/POSTERS.md](./POSTERS.md)。

### 5.2 影厅（3 个）

| ID | 影厅 | 类型 | 座位布局 |
| --- | --- | --- | --- |
| 1 | 1号IMAX厅 | IMAX | 6 行 × 8 列，共 48 座 |
| 2 | 2号杜比厅 | 杜比 | 6 行 × 8 列，共 48 座 |
| 3 | 3号普通厅 | 普通 | 6 行 × 8 列，共 48 座 |

### 5.3 场次（21 个）

V2 以迁移执行日 `CURRENT_DATE` 为基准，在之后 1～4 天生成 9 个基础场次；V4 在之后 5～7 天追加 12 个场次，覆盖三个影厅和 8 部新扩充电影。票价 42～88 元，状态均为 `ON_SALE`，同一影厅没有时间重叠。全新数据库初始化时 21 个场次均在未来；当前演示库中有 18 个未来场次。

### 5.4 默认账号（12 个）

| 账号 | 昵称 | 角色 | 状态 | 密码 |
| --- | --- | --- | --- | --- |
| `admin01` | 票务管理员 | ADMIN | ACTIVE | `Test@1234` |
| `admin02` | 运营管理员 | ADMIN | ACTIVE | `Test@1234` |
| `2024001` | 林知夏 | USER | ACTIVE | `Test@1234` |
| `2024002` | 周予安 | USER | ACTIVE | `Test@1234` |
| `2024003` | 陈星野 | USER | ACTIVE | `Test@1234` |
| `2024004` | 苏明月 | USER | ACTIVE | `Test@1234` |
| `2024005` | 顾景行 | USER | ACTIVE | `Test@1234` |
| `2024006` | 许嘉宁 | USER | ACTIVE | `Test@1234` |
| `2024007` | 沈清和 | USER | ACTIVE | `Test@1234` |
| `2024008` | 方若溪 | USER | ACTIVE | `Test@1234` |
| `2024009` | 江予辰 | USER | ACTIVE | `Test@1234` |
| `2024010` | 唐知遥 | USER | ACTIVE | `Test@1234` |

12 个账号的密码在数据库中只保存 60 位 BCrypt 哈希（cost=10，前缀 `$2a$10$`），不保存明文。默认密码仅用于课程演示，不应作为生产环境密码。

### 5.5 订单与订单座位

`orders` 和 `order_seats` 表由 V4 预置 8 笔演示订单和 16 条订单座位记录：待支付 2 笔、已支付已出票 3 笔、已取消 2 笔、已退款 1 笔。待支付/已支付订单的 `occupancy_key` 非空，取消/退款订单的 `occupancy_key` 为 NULL；全部演示订单使用第 6 排 1、2 座，保留足够的空闲座位用于现场下单。交易接口与状态机说明见 [docs/ORDERS.md](./ORDERS.md)。

## 6. 本地数据库配置

真实密码只保存在本地的 `backend/.env`，该文件被 `.gitignore` 忽略。仓库中的 `backend/.env.example` 仅为模板。

首次初始化可参考以下步骤（需要 MySQL 管理员权限）：

```sql
CREATE DATABASE IF NOT EXISTS movie_ticket
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_0900_ai_ci;

CREATE USER IF NOT EXISTS 'movie_ticket_app'@'localhost' IDENTIFIED BY '请替换为本地强密码';
GRANT SELECT, INSERT, UPDATE, DELETE, CREATE, ALTER, DROP, INDEX, REFERENCES
    ON movie_ticket.* TO 'movie_ticket_app'@'localhost';
FLUSH PRIVILEGES;
```

然后复制 `backend/.env.example` 为 `backend/.env`，填写 `DB_PASSWORD`。启动后端时 Flyway 会自动建表并导入种子数据：

```bash
cd backend
mvn spring-boot:run
```

## 7. 验证方式

### 7.1 自动验证

启动后端后，日志中应出现：

V5 迁移完成后的启动日志应包含版本 v5；例如已有 V1–V4 的数据库会显示：

```text
Successfully applied 1 migration to schema `movie_ticket`, now at version v5
```

全新数据库首次启动则会一次性应用 V1、V2、V3、V4、V5 五条迁移，最终版本同样为 v5。

健康检查仍应返回：

```text
GET http://localhost:8080/api/health
{"code":0,"message":"ok","data":null}
```

第三阶段完成后，健康检查也使用统一的 `{ code, message, data }` 响应结构；`users` 表同时承载账号认证数据，密码哈希仍只以 BCrypt 形式保存。

### 7.2 通过 MySQL 验证

在具备 `mysql` 命令的终端中，进入项目根目录并执行只读验证脚本（按提示输入 `backend/.env` 中 `DB_PASSWORD` 对应的密码）：

```bash
mysql --default-character-set=utf8mb4 -h 127.0.0.1 -P 3306 -u movie_ticket_app -p movie_ticket < sql/verify_seed.sql
```

PowerShell 可使用：

```powershell
[Console]::OutputEncoding = [System.Text.Encoding]::UTF8
& "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" `
  --default-character-set=utf8mb4 --protocol=TCP -h 127.0.0.1 -P 3306 `
  -u movie_ticket_app -p --table movie_ticket -e "source sql/verify_seed.sql"
```

以上 PowerShell 命令需在项目根目录执行，并按提示输入 `backend/.env` 中的数据库密码。

脚本会输出并检查：

- 数据库字符集为 `utf8mb4`，6 张核心业务表存在；
- Flyway 版本 V1、V2、V3、V4、V5 均执行成功；
- 行数：users=12、movies=16、halls=3、showtimes=21、orders=8、order_seats=16；
- 16 部电影的 `poster_url` 均为 `/posters/*.jpg`，本地真实海报文件存在；
- 未来场次数量不少于 12（全新初始化时为 21，当前演示库为 18）；
- 12 个账号的哈希均为 60 位、`$2a$10$` 前缀；
- 演示订单状态分布为：待支付 2 笔、已支付已出票 3 笔、已取消 2 笔、已退款 1 笔；已支付订单 3 笔、已出票 6 张、票房收入 396.00 元；
- 订单座位存在唯一索引 `uk_order_seats_active_seat (occupancy_key)` 与索引 `idx_order_seats_showtime_active (showtime_id, occupancy_key)`；
- 不存在重复有效占用座位、同厅重叠场次。

也可以直接执行以下 SQL 快速核对：

```sql
USE movie_ticket;
SELECT COUNT(*) FROM movies;
SELECT COUNT(*) FROM halls;
SELECT COUNT(*) FROM showtimes WHERE start_time > NOW();
SELECT username, role, status FROM users ORDER BY id;
SELECT status, COUNT(*) FROM orders GROUP BY status;
SELECT COUNT(*) FROM order_seats WHERE occupancy_key IS NOT NULL;
SHOW INDEX FROM order_seats WHERE Key_name = 'uk_order_seats_active_seat';
```
