# 电影、影厅与场次模块

本文件说明电影广场、电影详情，以及管理员对电影、影厅和场次的管理接口。选座、下单、支付、取消与退款接口见 [docs/ORDERS.md](./ORDERS.md)。

## 1. 范围与页面

- 用户端页面：
  - `/`：电影广场，支持片名关键字搜索、类型筛选、上映状态筛选、重置和分页；
  - `/movies/:id`：电影详情，展示海报、导演、主演、类型、时长、评分、上映日期、简介与未来场次；
  - 详情页的“选择场次”按钮会进入该场次的选座页，具体流程见 [docs/ORDERS.md](./ORDERS.md)。
- 管理员页面：
  - `/admin/movies`：电影管理，支持新增、编辑、状态切换、搜索、状态筛选与分页；
  - `/admin/halls`：影厅管理，支持新增、编辑与分页；
  - `/admin/showtimes`：场次管理，支持新增、编辑、删除确认与分页。
- 顶部导航仅向 ADMIN 显示三个管理员入口；普通用户直接访问管理员路由会被重定向到电影广场。
- 电影与场次读取接口需要登录；所有 `/api/admin/**` 接口需要 ADMIN 角色，普通用户调用返回 `403`。

## 2. 数据字段与枚举

### 2.1 电影

接口字段：`id`、`title`、`director`、`actors`、`genre`、`durationMinutes`、`rating`、`posterUrl`、`description`、`releaseDate`、`status`。

- `genre` 以斜杠分隔保存多个类型，例如 `科幻/冒险/灾难`。
- 上映状态 `status` 的接口值：`热映`、`即将上映`、`已下架`。
- 类型筛选项由所有电影的类型拆分去重后返回。

### 2.2 影厅

接口字段：`id`、`name`、`type`、`rowCount`、`columnCount`。

- 影厅类型 `type` 的接口值：`普通`、`IMAX`、`杜比`。
- 影厅名称在数据库中唯一。

### 2.3 场次

接口字段：`id`、`movieId`、`hallId`、`startTime`、`endTime`、`price`，以及返回时附带的电影名、影厅名和影厅类型。

- 场次状态：`ON_SALE`（页面显示为“售票中”）、`SOLD_OUT`（“已售罄”）、`CANCELLED`（“已取消”）。
- 当前阶段新增场次默认状态为 `ON_SALE`；场次表单维护电影、影厅、开始时间、结束时间与票价。

## 3. 统一分页结构

电影和场次列表均使用真实分页，请求参数：

- `page`：页码，从 `1` 开始；
- `pageSize`：每页数量，范围为 `1-100`。

响应中的 `data` 结构：

```json
{
  "items": [],
  "total": 8,
  "page": 1,
  "pageSize": 6,
  "totalPages": 2
}
```

- `/api/movies` 的 `pageSize` 默认值为 `12`，电影广场前端固定每页请求 `6` 条；
- `/api/admin/movies` 的 `pageSize` 默认值为 `8`；
- 影厅和场次管理列表的 `pageSize` 默认值为 `10`。
- 非法 `page`、`pageSize` 返回 `400`，`pageSize` 超出范围返回 `400`。

## 4. 用户端接口

以下接口均需要携带 `Authorization: Bearer <token>`。

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | `/api/movies` | 分页列表；参数为 `page`、`pageSize`、`keyword`、`genre`、`status` |
| GET | `/api/movies/genres` | 返回去重后的电影类型数组 |
| GET | `/api/movies/{id}` | 返回电影信息与未来场次 |

### 4.1 搜索与筛选

- `keyword` 对片名做模糊匹配，前后空白会被去掉，最长 100 个字符；
- `genre` 对保存的类型字符串做包含匹配，因此可匹配斜杠分隔后的单个类型，最长 50 个字符；
- `status` 精确匹配 `热映`、`即将上映` 或 `已下架`；
- 三个条件可以组合使用，结果同时应用分页；
- 电影列表按上映日期倒序、ID 倒序排列。

请求示例：

```text
GET /api/movies?page=1&pageSize=6&keyword=地球&genre=科幻&status=热映
```

### 4.2 电影详情与未来场次

电影详情使用扁平结构，在电影字段后附带 `showtimes` 数组：

```json
{
  "code": 0,
  "message": "ok",
  "data": {
    "id": 1,
    "title": "流浪地球2",
    "director": "郭帆",
    "actors": "吴京、刘德华、李雪健、沙溢、宁理、王智、朱颜曼滋",
    "genre": "科幻/冒险/灾难",
    "durationMinutes": 173,
    "rating": 8.3,
    "posterUrl": "/posters/the-wandering-earth-2.jpg",
    "description": "太阳危机全面爆发后，人类启动移山计划，建造上万台行星发动机推动地球寻找新家园。中国航天员与科研人员再次肩负起拯救地球的使命。",
    "releaseDate": "2023-01-22",
    "status": "热映",
    "showtimes": [
      {
        "id": 1,
        "hallId": 1,
        "hallName": "1号IMAX厅",
        "hallType": "IMAX",
        "startTime": "2026-12-16T10:00:00",
        "endTime": "2026-12-16T12:53:00",
        "price": 78.00,
        "status": "ON_SALE"
      }
    ]
  }
}
```

- `showtimes` 只返回 `startTime` 晚于当前时间的场次；
- 按开始时间正序排列；
- 时间字段使用 `LocalDateTime` 的 ISO 本地时间格式，例如 `2026-12-16T10:00:00`；
- 电影不存在时返回 `404`。

## 5. 管理员接口

以下接口均位于 `/api/admin/**`，需要 `ADMIN` 角色。电影管理列表、影厅列表和场次列表均返回统一分页结构。

### 5.1 电影管理

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | `/api/admin/movies` | 分页列表，查询参数与 `/api/movies` 相同 |
| POST | `/api/admin/movies` | 新增电影 |
| PUT | `/api/admin/movies/{id}` | 编辑电影 |
| PATCH | `/api/admin/movies/{id}/status` | 仅切换上映状态，请求体为 `{ "status": "热映" }` |

电影请求体字段：

```json
{
  "title": "片名",
  "director": "导演",
  "actors": "主演",
  "genre": "科幻/冒险/灾难",
  "durationMinutes": 120,
  "rating": 8.5,
  "posterUrl": "/posters/interstellar.jpg",
  "description": "影片简介",
  "releaseDate": "2027-01-15",
  "status": "即将上映"
}
```

### 5.2 影厅管理

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | `/api/admin/halls` | 分页列表，参数为 `page`、`pageSize` |
| POST | `/api/admin/halls` | 新增影厅 |
| PUT | `/api/admin/halls/{id}` | 编辑影厅 |

影厅请求体字段：`name`、`type`、`rowCount`、`columnCount`。

### 5.3 场次管理

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | `/api/admin/showtimes` | 分页列表，按开始时间正序排列 |
| POST | `/api/admin/showtimes` | 新增场次 |
| PUT | `/api/admin/showtimes/{id}` | 编辑场次 |
| DELETE | `/api/admin/showtimes/{id}` | 删除场次 |

场次请求体字段：

```json
{
  "movieId": 1,
  "hallId": 3,
  "startTime": "2027-01-20T10:00:00",
  "endTime": "2027-01-20T12:53:00",
  "price": 69.50
}
```

管理员场次列表返回字段：`id`、`movieId`、`movieTitle`、`hallId`、`hallName`、`hallType`、`startTime`、`endTime`、`price`、`status`。

## 6. 校验与业务规则

### 6.1 电影

- `title`、`director`、`actors`、`genre`、`posterUrl`、`description` 必填；
- `title`、`director` 最长 100 个字符；`actors` 最长 500 个字符；`genre` 最长 100 个字符；`posterUrl` 最长 500 个字符；`description` 最长 5000 个字符；
- `durationMinutes` 必填，范围 `1-600`；
- `rating` 必填，范围 `0-10`，最多保留 1 位小数；
- `releaseDate` 必填，格式为 `yyyy-MM-dd`；
- `status` 必填，只能为 `热映`、`即将上映`、`已下架`。

### 6.2 影厅

- `name` 必填，最长 50 个字符；名称重复返回 `409`；
- `type` 必填，只能为 `普通`、`IMAX`、`杜比`；
- `rowCount`、`columnCount` 必填，范围均为 `1-50`。

### 6.3 场次

- `movieId`、`hallId` 必填，对应电影或影厅不存在时返回 `404`；
- `startTime`、`endTime` 必填；结束时间必须晚于开始时间，开始时间必须晚于当前时间；
- `price` 必填，必须大于等于 `0.01`，最多保留 2 位小数；
- 同一影厅的场次时间不能重叠。冲突判断条件为：

```text
existing.start_time < 新场次.end_time
且
existing.end_time > 新场次.start_time
```

- 编辑场次时排除当前场次自身，因此只调整票价、且时间不变时不会被误判为冲突；
- 时间冲突返回 `409`，前端会显示后端返回的中文提示；
- 删除场次前前端会进行二次确认；如果订单已经引用该场次，删除会返回 `409`。

### 6.4 错误码

| HTTP 状态 | 场景 |
| --- | --- |
| `400` | 请求体字段校验失败、非法筛选值、非法分页参数、结束时间不晚于开始时间、开始时间不在未来等 |
| `401` | 未登录或登录已过期 |
| `403` | 普通用户访问管理员接口 |
| `404` | 电影、影厅、场次不存在 |
| `409` | 影厅名称重复、场次时间冲突、场次被订单引用无法删除等 |

所有错误响应仍统一为 `{ code, message, data: null }`，其中 `code` 等于 HTTP 状态码；参数校验错误会返回第一条中文校验提示。

## 7. 种子数据检查

数据与界面扩充完成后，数据库应保持以下种子规模：

- 电影 16 部（热映 8 部、即将上映 2 部、已下架 6 部）；
- 影厅 3 个（IMAX、杜比、普通各一个）；
- 场次 21 个，未来场次不少于 12 个（全新初始化时 21 个均为未来场次，当前演示库为 18 个）；
- 默认账号 12 个（2 个 ADMIN、10 个 USER）；
- 演示订单 8 笔（待支付 2、已支付已出票 3、已取消 2、已退款 1）。

可运行只读脚本 [sql/verify_seed.sql](../sql/verify_seed.sql) 进行检查，表结构说明见 [docs/DATABASE.md](./DATABASE.md)。

## 8. 接口验证要点

1. 未登录访问 `/api/movies` 返回 `401`；
2. 普通用户访问 `/api/movies`、`/api/movies/genres`、`/api/movies/{id}` 返回 `200`；
3. 普通用户调用 `/api/admin/movies`、`/api/admin/halls`、`/api/admin/showtimes` 的新增、编辑、删除或状态接口返回 `403`；
4. 电影列表使用 `page=1&pageSize=3`、`page=2&pageSize=3` 时，应分别返回 3 条且不重复；
5. 搜索、类型筛选、状态筛选及其组合应返回正确总数；
6. 管理员新增电影、影厅、未来场次后，电影列表与详情应能读取到新增数据；
7. 同一影厅新增重叠时间段场次应返回 `409`，编辑当前场次时不排除自身会导致误判，因此 API 已自动排除自身；
8. 删除新增场次后，场次总数不应少于原有数量；当前种子数据共 21 个场次，交付时未来场次为 18 个。
