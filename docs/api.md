# 行迹（JX）智能旅行服务平台 · 接口文档

> 版本：v1.0.0　|　适用后端：Spring Boot 3 + Spring Cloud Alibaba 微服务架构 + Python AI 智能体服务（agent-service，端口 8090）
> 在线调试：`http://localhost:8080/doc.html`（knife4j 聚合文档，各服务另有独立文档端口 8081~8089；AI 智能体接口见 7.5）

---

## 1. 接口约定

### 1.1 基础地址

| 环境 | 地址 |
| --- | --- |
| 本地联调 | `http://localhost:8080`（网关） |
| 生产 | 待部署（经 Nginx/DNS 转发至网关） |

所有业务接口统一走网关前缀 **`/api`**，网关按路径路由到各微服务并完成鉴权。AI 智能体接口（`/api/agent/**`）由网关直接路由至独立部署的 Python 服务（agent-service）。

### 1.2 统一响应结构

```json
{
  "code": 200,      // 业务码，200 成功
  "msg": "OK",      // 提示信息
  "data": {}        // 业务数据，可为对象/数组/null
}
```

### 1.3 错误码

| code | 含义 | 说明 |
| --- | --- | --- |
| 200 | 成功 | |
| 400 | 参数错误 | 参数校验失败 / 业务规则校验失败 |
| 401 | 未认证 | 未登录、令牌缺失/无效/过期 |
| 403 | 无权限 | 非管理员访问 `/api/admin/**` |
| 404 | 资源不存在 | 详情查询、越权访问他人资源 |
| 500 | 系统异常 | 服务端错误、远程服务调用失败 |

### 1.4 鉴权方式

- 请求头携带：`Authorization: Bearer <accessToken>`
- 登录/注册返回 `accessToken`（有效期 30 分钟）+ `refreshToken`（有效期 7 天）
- 令牌过期后调用 `POST /api/auth/refresh` 换取新令牌
- **公开接口**（见各节标注「公开」）无需登录；其余接口需登录
- **管理端接口**（路径前缀 `/api/admin/`）需管理员账号（`admin / admin123`）

### 1.5 分页参数（PageQuery，GET 请求公共参数）

| 参数 | 类型 | 默认 | 说明 |
| --- | --- | --- | --- |
| `page` | int | 1 | 页码，从 1 开始 |
| `pageSize` | int | 20 | 每页条数 |
| `sortBy` | string | 各接口默认 | 排序字段（各接口白名单） |
| `isAsc` | boolean | false | 是否升序 |

分页响应：

```json
{ "code": 200, "msg": "OK", "data": { "total": 128, "pages": 7, "list": [], "pageNum": 1, "pageSize": 20 } }
```

### 1.6 通用约定

- 请求/响应均为 `application/json;charset=UTF-8`
- 日期格式：`yyyy-MM-dd`；日期时间格式：`yyyy-MM-dd HH:mm:ss`
- 金额单位：元（`DECIMAL(10,2)`）
- 用户身份从网关透传请求头 `X-User-Id / X-Username / X-Role` 获得，前端**无需**关心

---

## 2. 认证授权 auth-service

### 2.1 发送验证码（公开）

`POST /api/auth/code`

```json
{ "target": "13800138000", "scene": "REGISTER", "channel": "SMS" }
```

| 参数 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| target | string | 是 | 手机号或邮箱 |
| scene | string | 是 | `REGISTER` / `LOGIN` / `RESET` |
| channel | string | 否 | `SMS` / `EMAIL`，默认 SMS |

> 开发环境 `jx.sms.mock-enabled=true`：验证码直接打印在服务日志并随 `data` 返回，便于联调；生产关闭后不返回。

### 2.2 注册（公开）

`POST /api/auth/register`

```json
{
  "username": "zhangsan",
  "password": "123456",
  "phone": "13800138000",
  "code": "123456",
  "nickname": "张三"
}
```

注册成功后自动在 user-service 同步创建用户资料（失败回滚账号），直接返回登录态。

### 2.3 登录（公开）

`POST /api/auth/login`

```json
{ "username": "zhangsan", "password": "123456" }
```

`username` 支持用户名或手机号。响应：

```json
{
  "code": 200, "msg": "OK",
  "data": {
    "userId": 2, "username": "zhangsan", "role": 0,
    "accessToken": "eyJhbGciOiJIUzI1NiJ9...",
    "refreshToken": "eyJhbGciOiJIUzI1NiJ9..."
  }
}
```

### 2.4 刷新令牌（公开）

`POST /api/auth/refresh`

```json
{ "refreshToken": "eyJhbGciOiJIUzI1NiJ9..." }
```

返回新的 `LoginVO`（双令牌同时续期）。

---

## 3. 用户 user-service

> 以下接口均需登录（管理端除外）。

### 3.1 我的资料

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | `/api/users/me` | 当前用户资料 |
| PUT | `/api/users/me` | 更新资料 |

`PUT /api/users/me` 请求体：

```json
{ "nickname": "旅行者小王", "avatar": "https://cdn.example.com/a.png", "gender": 1, "birthday": "1990-01-01", "city": "北京" }
```

`UserVO`：`{ id, nickname, avatar, gender(0未知/1男/2女), birthday, city, level(1-5), points }`

### 3.2 用户公开信息

`GET /api/users/{id}` → `UserVO`（需登录）

### 3.3 收货地址

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | `/api/users/me/addresses` | 地址列表（默认地址在前） |
| POST | `/api/users/me/addresses` | 新增地址 |
| PUT | `/api/users/me/addresses/{id}` | 修改地址 |
| DELETE | `/api/users/me/addresses/{id}` | 删除地址 |
| PUT | `/api/users/me/addresses/{id}/default` | 设为默认 |

`AddressDTO`：`{ receiver, phone, province, city, district, detail, isDefault }`

### 3.4 常用旅客

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | `/api/users/me/travelers` | 旅客列表 |
| POST | `/api/users/me/travelers` | 新增旅客 |
| PUT | `/api/users/me/travelers/{id}` | 修改旅客 |
| DELETE | `/api/users/me/travelers/{id}` | 删除旅客 |
| PUT | `/api/users/me/travelers/{id}/default` | 设为常用 |

`TravelerDTO`：`{ name, idCardType(0身份证/1护照), idCard, phone, isDefault }`

### 3.5 用户管理（管理员）

`GET /api/admin/users?page&pageSize&keyword&level` → 分页 `UserVO`

---

## 4. 景点 attraction-service

### 4.1 景点分页（公开）

`GET /api/attractions/page`

| 参数 | 说明 |
| --- | --- |
| `keyword` | 名称模糊搜索 |
| `city` | 城市精确匹配 |
| `categoryId` | 分类ID |
| `level` | 景区等级（如 5A） |
| `sortBy` | `score`（默认）/ `reviewCount` |

列表项 `AttractionVO`（详情字段含 `categoryName`、`minPrice`）：

```json
{
  "id": 1, "categoryId": 2, "categoryName": "人文古迹",
  "name": "故宫博物院", "city": "北京", "district": "东城区",
  "address": "北京市东城区景山前街4号", "level": "5A",
  "summary": "中国明清两代的皇家宫殿...", "coverImage": "https://cdn.example.com/attraction/gugong.jpg",
  "openTime": "08:30", "closeTime": "17:00", "avgPlayHour": 4.0,
  "score": 4.9, "reviewCount": 12800, "minPrice": 20.00
}
```

### 4.2 景点详情（公开）

`GET /api/attractions/{id}` → `AttractionVO`（含 `skus` 门票列表：`{ id, name, price, stock, sold, description, status }`）

### 4.3 景点分类（公开）

`GET /api/attractions/categories` → `[{ id, name, sort, status }]`

### 4.4 景点管理（管理员 `/api/admin/attractions`）

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | `/api/admin/attractions?page&keyword&status` | 全量分页（含下架） |
| POST | `/api/admin/attractions` | 新增景点 |
| PUT | `/api/admin/attractions/{id}` | 编辑景点 |
| PUT | `/api/admin/attractions/{id}/status` | 上/下架 `{ "status": 1 }` |
| POST | `/api/admin/attractions/{id}/skus` | 新增门票 |
| PUT | `/api/admin/attractions/skus/{skuId}` | 编辑门票 |
| PUT | `/api/admin/attractions/skus/{skuId}/status` | 门票上下架 |
| GET | `/api/admin/attractions/skus/{skuId}` | 门票详情 |
| GET/POST | `/api/admin/attractions/categories` | 分类列表/新增 |
| PUT | `/api/admin/attractions/categories/{id}` | 编辑分类 |
| PUT | `/api/admin/attractions/categories/{id}/status` | 分类启停用 |

`AttractionFormDTO`：

```json
{
  "categoryId": 2, "name": "故宫博物院", "city": "北京", "district": "东城区",
  "address": "北京市东城区景山前街4号", "longitude": 116.397, "latitude": 39.916,
  "level": "5A", "summary": "简介", "detail": "详情", "coverImage": "https://...",
  "images": "https://...,https://...", "openTime": "08:30", "closeTime": "17:00",
  "avgPlayHour": 4.0
}
```

---

## 5. 酒店 hotel-service

### 5.1 酒店分页（公开）

`GET /api/hotels/page`

| 参数 | 说明 |
| --- | --- |
| `keyword` | 名称模糊搜索 |
| `city` | 城市精确匹配 |
| `starLevel` | 星级 3-5 |
| `sortBy` | `score`（默认）/ `reviewCount` |

列表项 `HotelVO`（含 `minPrice` 最低房价）：`{ id, name, city, district, address, starLevel, phone, coverImage, description, facilities, score, reviewCount, minPrice }`

### 5.2 酒店详情（公开）

`GET /api/hotels/{id}` → `HotelVO`（含 `roomTypes`：`{ id, name, bedType, area, capacity, price, breakfast, windows, stock, status }`）

### 5.3 可预订城市（公开）

`GET /api/hotels/cities` → `["北京","杭州","成都","上海"]`

### 5.4 酒店管理（管理员 `/api/admin/hotels`）

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | `/api/admin/hotels?page&keyword&status` | 全量分页 |
| POST | `/api/admin/hotels` | 新增酒店 |
| PUT | `/api/admin/hotels/{id}` | 编辑酒店 |
| PUT | `/api/admin/hotels/{id}/status` | 营业/停业 |
| GET | `/api/admin/hotels/{id}/room-types` | 房型列表 |
| POST | `/api/admin/hotels/{id}/room-types` | 新增房型 |
| PUT | `/api/admin/hotels/room-types/{roomTypeId}` | 编辑房型 |
| PUT | `/api/admin/hotels/room-types/{roomTypeId}/status` | 房型上下架 |
| GET | `/api/admin/hotels/room-types/{roomTypeId}` | 房型详情 |

---

## 6. 交通 transport-service

### 6.1 班次分页（公开）

`GET /api/transports/page`

| 参数 | 说明 |
| --- | --- |
| `type` | 1 航班 / 2 火车 |
| `fromCity` | 出发城市 |
| `toCity` | 到达城市 |
| `departDate` | 出发日期 `yyyy-MM-dd` |
| `sortBy` | `departTime`（默认）/ `price` |

列表项 `TransportVO`：`{ id, type, typeDesc("航班"/"火车"), code, fromCity, toCity, fromStation, toStation, departTime, arriveTime, durationMin, carrier, minPrice }`

### 6.2 班次详情（公开）

`GET /api/transports/{id}` → `TransportVO`（含 `seats`：`{ id, seatType, price, totalStock, remainStock, status }`）

### 6.3 班次管理（管理员 `/api/admin/transports`）

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | `/api/admin/transports?page&type&status` | 全量分页 |
| POST | `/api/admin/transports` | 新增班次 |
| PUT | `/api/admin/transports/{id}` | 编辑班次 |
| PUT | `/api/admin/transports/{id}/status` | 上下架 |
| GET | `/api/admin/transports/{id}/seats` | 舱位列表 |
| POST | `/api/admin/transports/{id}/seats` | 新增舱位 |
| PUT | `/api/admin/transports/seats/{seatId}` | 编辑舱位 |
| PUT | `/api/admin/transports/seats/{seatId}/status` | 舱位上下架 |
| GET | `/api/admin/transports/seats/{seatId}` | 舱位详情 |

---

## 7. 行程 itinerary-service

### 7.1 我的行程

`GET /api/itineraries/page?page&pageSize&status`（status：1 草稿 / 2 已发布）

### 7.2 公开行程（公开）

`GET /api/itineraries/shared?page&pageSize` → 已发布且公开分享的行程

### 7.3 行程 CRUD

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| POST | `/api/itineraries` | 创建行程（自动计算天数） |
| GET | `/api/itineraries/{id}` | 详情（含行程项；他人行程仅公开可见） |
| PUT | `/api/itineraries/{id}` | 编辑 |
| DELETE | `/api/itineraries/{id}` | 删除（级联删除行程项） |
| PUT | `/api/itineraries/{id}/publish` | 发布 |

创建/编辑请求体：

```json
{
  "title": "北京经典三日游",
  "city": "北京",
  "startDate": "2026-08-15",
  "endDate": "2026-08-17",
  "coverImage": "https://cdn.example.com/cover.jpg",
  "shared": 1
}
```

### 7.4 行程项

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | `/api/itineraries/{id}/items` | 行程项列表 |
| POST | `/api/itineraries/{id}/items` | 新增行程项（自动排序） |
| PUT | `/api/itineraries/{id}/items/{itemId}` | 编辑行程项 |
| DELETE | `/api/itineraries/{id}/items/{itemId}` | 删除行程项 |

`ItemCreateDTO`：

```json
{
  "dayNo": 1, "itemType": 1, "refId": 1,
  "name": "故宫博物院", "address": "北京市东城区景山前街4号",
  "coverImage": "https://...", "startTime": "09:00",
  "durationMin": 240, "remark": "提前7天预约门票"
}
```

`itemType`：1 景点 / 2 酒店 / 3 交通 / 4 餐饮

### 7.5 AI 智能行程规划（agent-service）

> 由独立部署的 Python 智能体服务（LangGraph 工作流）提供，网关将 `/api/agent/**` 路由至 agent-service（默认 `http://127.0.0.1:8090`，可通过环境变量 `AGENT_SERVICE_URI` 覆盖）。
> 工作流：需求结构化 → 并行检索（RAG 知识库 / 高德 POI / 天气 / 交通）→ 生成行程 → 优化 → 质量审核（不通过自动回炉，最多 2 轮）→ 成稿。
> 生成耗时约 1-2 分钟，前端请求超时需放宽至 300s（网关已配置 `httpclient.response-timeout: 300s`）。

`POST /api/agent/plan`（阻塞式，返回完整方案）　｜　`POST /api/agent/plan/stream`（SSE 流式，实时推送进度）

流式端点事件协议（`text/event-stream`）：

| event | data | 说明 |
| --- | --- | --- |
| `status` | `{"node":"planner","label":"生成行程草案"}` | 每完成一个节点推送一次 |
| `done` | 与阻塞式 `data` 相同 | 全部完成，携带完整方案 |
| `error` | `{"detail":"..."}` | 失败 |

`done`/`error` 事件后流关闭。节点顺序：`requirement → (rag/poi/weather/route 并行) → (planner ∥ image_fetch) → optimizer → critic → image_apply → responder`，其中 `optimizer → critic` 审核不通过会回炉（最多 2 轮）。

`POST /api/agent/plan`

请求体（JSON）：

| 参数 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| `destination` | string | 是 | 目的地，如"深圳" |
| `origin` | string | 否 | 出发地，如"佛山" |
| `days` | int | 否 | 游玩天数 1-30，默认 2 |
| `month` | string | 否 | 出行月份，如"8月" |
| `travelers` | string | 否 | 出行人员，如"独自出行 / 情侣出行 / 亲子出行" |
| `travel_styles` | string[] | 否 | 旅行主题标签，如`["城市景观","自然风光"]` |
| `hotel_preference` | string | 否 | 住宿偏好，如"舒适型 / 经济型 / 高档 / 精品民宿" |
| `budget` | number | 否 | 预算（元） |
| `transportation` | string | 否 | 大交通偏好，如"高铁 / 飞机 / 自驾" |
| `special_requirements` | string[] | 否 | 特殊需求，如`["节奏宽松","偏早出"]` |
| `user_query` | string | 否 | 直接传入自然语言需求，跳过表单→提示词转换 |

响应（统一 `Result` 结构）：

```json
{
  "code": 200, "msg": "OK",
  "data": {
    "response": {
      "title": "深圳绿意繁华两日漫游",
      "summary": "从佛山出发……",
      "itinerary": {
        "days": [
          {
            "day": 1, "date": "2026-08-05",
            "items": [
              {
                "time": "09:00",
                "poi": { "id": "B000A8UIN8", "name": "莲花山公园", "category": "景点",
                         "address": "深圳市福田区红荔路6030号", "latitude": 22.55, "longitude": 114.06,
                         "rating": 4.6, "description": "……", "duration": 150, "tags": ["公园"] },
                "duration": 150,
                "activity": "登山俯瞰福田CBD城市天际线"
              }
            ]
          }
        ],
        "estimated_cost": 1500.0
      },
      "tips": ["8月深圳炎热潮湿，注意防晒补水……"]
    },
    "requirement": { "origin": "佛山", "destination": "深圳", "days": 2, "month": "8月",
                     "travelers": "独自出行", "travel_styles": ["城市景观", "自然风光"],
                     "hotel_preference": "舒适型酒店", "special_requirements": ["节奏宽松", "偏早出"] },
    "review": { "passed": true, "score": 92, "issues": [], "suggestions": [] },
    "iteration": 1
  }
}
```

说明：

- `poi.id` 为高德 POI ID；`poi.id="none"` 表示活动项（午餐/自由活动等），无真实景点。
- `requirement` 为智能体提取的结构化需求；`review` 为质量审核结果；`iteration` 为审核回炉轮数。
- 保存为行程：前端可按 `poi.category` 映射 `itemType`（景点 1 / 酒店 2 / 交通 3 / 餐饮 4），调用 7.3/7.4 落库。

---

## 8. 订单 order-service

> 统一订单模型：type 1 门票 / 2 酒店 / 3 交通。下单时服务端远程扣减供应方库存，失败自动补偿释放。

### 8.1 创建订单

`POST /api/orders`

门票示例：

```json
{
  "type": 1, "supplierId": 1,
  "contactName": "张三", "contactPhone": "13800138000",
  "remark": "请尽快出票",
  "items": [{ "skuId": 1, "quantity": 2 }]
}
```

酒店示例（必须指定入住日期）：

```json
{
  "type": 2, "supplierId": 1,
  "contactName": "张三", "contactPhone": "13800138000",
  "items": [{ "skuId": 1, "quantity": 1, "useDate": "2026-08-15" }]
}
```

交通示例：

```json
{ "type": 3, "supplierId": 3, "contactName": "张三", "contactPhone": "13800138000",
  "items": [{ "skuId": 5, "quantity": 2 }] }
```

`skuId` 含义随 type 变化：门票=门票ID、酒店=房型ID、交通=舱位ID；`supplierId`=景点/酒店/班次ID。

响应 `OrderVO`：

```json
{
  "id": 187000000000000001, "orderNo": "A202608042030000001", "userId": 2,
  "type": 1, "typeDesc": "门票", "supplierId": 1, "supplierName": "故宫博物院",
  "title": "故宫博物院-成人票", "totalAmount": 120.00, "payAmount": 120.00,
  "status": 1, "statusDesc": "待支付", "contactName": "张三", "contactPhone": "13800138000",
  "remark": "请尽快出票", "createTime": "2026-08-04 20:30:00",
  "details": [{ "skuId": 1, "skuName": "成人票", "skuPrice": 60.00, "quantity": 2, "subTotal": 120.00, "useDate": null }]
}
```

### 8.2 订单查询

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | `/api/orders/page?page&status` | 我的订单分页 |
| GET | `/api/orders/{id}` | 订单详情 |

### 8.3 支付（模拟）

`POST /api/orders/{id}/pay`

> 当前为模拟支付（直接置为已支付）；生产环境由支付服务完成真实扣款后回调。

### 8.4 取消 / 退款

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| POST | `/api/orders/{id}/cancel` | 取消（仅待支付，释放库存） |
| POST | `/api/orders/{id}/refund` | 退款（仅已支付，释放库存） |

### 8.5 订单管理（管理员）

`GET /api/admin/orders?page&userId&type&status`

### 8.6 订单状态字典

| status | 说明 | 流转 |
| --- | --- | --- |
| 1 | 待支付 | 30 分钟未支付自动关闭（定时任务） |
| 2 | 已支付 | 支付 7 天后自动完成 |
| 3 | 已完成 | |
| 4 | 已取消 | 释放库存 |
| 5 | 已退款 | 释放库存 |

---

## 9. 收藏评价 review-service

### 9.1 收藏

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| POST | `/api/favorites` | 收藏（重复收藏幂等） |
| DELETE | `/api/favorites?targetType=1&targetId=1` | 取消收藏 |
| GET | `/api/favorites/check?targetType=1&targetId=1` | 是否已收藏 → `true/false` |
| GET | `/api/favorites/page?page&targetType` | 我的收藏分页 |

收藏请求体：`{ "targetType": 1, "targetId": 1, "targetName": "故宫博物院", "coverImage": "https://..." }`

### 9.2 评价

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | `/api/reviews/page?targetType=1&targetId=1&sortBy=like` | 目标评价分页（公开，sortBy 可选 `like`） |
| GET | `/api/reviews/stats?targetType=1&targetId=1` | 评分统计（公开）→ `{ avgRating, count }` |
| GET | `/api/reviews/mine?page` | 我的评价 |
| POST | `/api/reviews` | 发表评价（自动联动更新供应方评分） |
| POST | `/api/reviews/{id}/like` | 点赞/取消点赞 → 是否已点赞 |
| DELETE | `/api/reviews/{id}` | 删除（本人或管理员） |

评价请求体：

```json
{ "targetType": 1, "targetId": 1, "targetName": "故宫博物院", "rating": 5, "content": "非常震撼！", "images": "https://...,https://..." }
```

`ReviewVO`：`{ id, userId, userNickname, userAvatar, targetType, targetId, targetName, rating(1-5), content, images, likeCount, liked, createTime }`

### 9.3 评价审核（管理员）

`PUT /api/admin/reviews/{id}/status`　`{ "status": 0 }`（0 隐藏 / 1 显示）

---

## 10. 搜索 search-service

### 10.1 综合搜索（公开）

`GET /api/search?q=故宫&city=北京&type=1&page=1&pageSize=20`

| 参数 | 说明 |
| --- | --- |
| `q` | 关键词（标题/副标题/标签模糊匹配） |
| `city` | 城市过滤 |
| `type` | 1 景点 / 2 酒店 / 3 交通 |
| `sortBy` | `score`（默认）/ `reviewCount` / `price`（配合 `isAsc` 升/降序） |

响应项 `DocVO`：

```json
{
  "docType": 1, "docTypeDesc": "景点", "refId": 1,
  "title": "故宫博物院", "subTitle": "北京 · 5A",
  "city": "北京", "coverImage": "https://...",
  "price": 20.00, "score": 4.9, "reviewCount": 12800, "tags": "5A"
}
```

> `refId` + `docType` 可拼出详情页地址（如景点 `/api/attractions/{refId}`）。
> 搜索会累计热搜词，登录用户自动记录搜索历史。

### 10.2 联想词（公开）

`GET /api/search/suggest?q=故&limit=10` → `["故宫博物院"]`

### 10.3 热搜榜（公开）

`GET /api/search/hot` → `[{ "word": "故宫", "searchCount": 1200 }]`（Top 20）

### 10.4 搜索历史

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | `/api/search/history` | 我的历史（Top 20） |
| DELETE | `/api/search/history` | 清空历史 |

### 10.5 索引同步（管理员）

`POST /api/admin/search/sync?type=1`（type 不传为全量；每日 3 点自动同步）

---

## 11. 典型调用流程

```text
1. 注册/登录   → POST /api/auth/register | /api/auth/login → 得到 accessToken
2. 浏览       → GET /api/search?q=北京 → 获取景点/酒店/交通 refId
3. 详情       → GET /api/attractions/{refId}（或 hotels/transports）→ 选 SKU
4. 下单       → POST /api/orders → 返回订单（status=1 待支付）
5. 支付       → POST /api/orders/{id}/pay（模拟支付）
6. 规划行程   → POST /api/agent/plan（AI 智能体，表单字段→行程方案）→ POST /api/itineraries 落库
7. 评价/收藏  → POST /api/reviews | /api/favorites
8. 订单超时   → 30 分钟未支付由定时任务自动取消并释放库存
```

## 12. 内部接口说明（非前端调用）

以下 `/inner/**` 接口仅用于服务间 Feign 调用（不经过网关、不做 JWT 校验），前端不应直接调用：

- `user-service`：`POST /inner/users`（注册建号）、`GET /inner/users/{id}`
- `attraction-service`：`GET /inner/attractions/{id} | /list-all`、`GET /inner/skus/{id}`、`PUT /inner/skus/{id}/deduct|release`、`POST /inner/attractions/{id}/stats`
- `hotel-service`：`GET /inner/hotels/{id} | /list-all`、`GET /inner/room-types/{id}`、`PUT /inner/room-types/{id}/deduct|release`、`POST /inner/hotels/{id}/stats`
- `transport-service`：`GET /inner/transports/{id} | /list-all`、`GET /inner/seats/{id}`、`PUT /inner/seats/{id}/deduct|release`
