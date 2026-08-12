# 行迹（JX）智能旅行服务平台 · 后端

生产级微服务架构的在线旅行预订平台后端，涵盖 **门票 / 酒店 / 交通** 三大品类的一站式预订、行程规划、搜索与社区评价能力。

## 技术栈

| 组件 | 版本 |
| --- | --- |
| JDK | 17 |
| Spring Boot | 3.2.5 |
| Spring Cloud | 2023.0.1 |
| Spring Cloud Alibaba | 2023.0.1.0 |
| Nacos | 2.x（注册中心 + 配置中心） |
| MySQL | 8.0 |
| MyBatis-Plus | 3.5.5（spring-boot3 starter） |
| OpenFeign | 4.x（负载均衡） |
| JWT (jjwt) | 0.12.5（HMAC 双令牌：access + refresh） |
| knife4j | 4.4.0（OpenAPI3 接口文档） |
| hutool | 5.8.25 |

## 架构总览

```
                         ┌────────────────────────────────────────┐
 前端 / 第三方             │  jx-gateway (8080)                     │
───────────────────────▶ │  JWT鉴权 / 管理员校验 / 用户透传 / 跨域   │
                         │  静态路由 + Nacos动态路由                │
                         └────────────────────────────────────────┘
                                          │ lb:// (Nacos服务发现)
        ┌─────────┬──────────┬──────────┬─┴──────┬──────────┬─────────┐
        ▼         ▼          ▼          ▼        ▼          ▼         ▼
  auth-service user-service attraction hotel-    transport-  itinerary-
    (8081)      (8082)      service    service   service     service
                            (8083)     (8084)    (8085)      (8086)
        │            │         │          │        │            │
        │            │         │          │        │            │
        ▼            ▼         ▼          ▼        ▼            ▼
  order-service   review-     search-service (8089)
    (8087)        service
                  (8088)
```

- **服务间调用**：Feign + Nacos 服务发现，仅经 `/inner/**` 内部接口，不经过网关；Feign 统一错误解码 + 用户上下文透传
- **鉴权**：网关校验 JWT（`/api/admin/**` 额外校验管理员角色），向下游透传 `X-User-Id / X-Username / X-Role` 请求头，服务侧经拦截器写入 `UserContext`
- **数据**：每个服务独立数据库（`jx_*` 前缀），表结构见 `sql/` 目录

## 模块与端口

| 模块 | 端口 | 职责 | 数据库 |
| --- | --- | --- | --- |
| jx-gateway | 8080 | 路由、JWT 鉴权、跨域、动态路由 | - |
| auth-service | 8081 | 注册/登录、验证码、令牌签发与刷新 | jx_auth |
| user-service | 8082 | 用户资料、收货地址、常用旅客 | jx_user |
| attraction-service | 8083 | 景点、分类、门票 SKU、库存 | jx_attraction |
| hotel-service | 8084 | 酒店、房型、按日房态库存 | jx_hotel |
| transport-service | 8085 | 航班/火车班次、舱位库存 | jx_transport |
| itinerary-service | 8086 | 行程 CRUD、行程项、智能规划 | jx_itinerary |
| order-service | 8087 | 门票/酒店/交通统一订单、支付(模拟)、取消退款、超时关闭 | jx_order |
| review-service | 8088 | 收藏、评价、点赞、评分统计 | jx_review |
| search-service | 8089 | 综合搜索、联想、热搜、历史、索引同步 | jx_search |
| jx-common | - | 统一返回体/异常/分页/JWT/配置（公共依赖） | - |
| jx-api | - | Feign 客户端、DTO、全局 Feign 配置 | - |

## 快速启动

1. 中间件（已部署于虚拟机 `192.168.150.101`）：MySQL 8.0（3306，root/123）、Nacos 2.x（8848）
   - 本地联调可在启动时用环境变量覆盖：`NACOS_ADDR`、`JX_DB_HOST`、`JX_DB_USER`、`JX_DB_PASSWORD`
2. 初始化数据库：
   ```bash
   mysql -h192.168.150.101 -uroot -p123 < sql/jx_auth.sql
   mysql -h192.168.150.101 -uroot -p123 < sql/jx_user.sql
   mysql -h192.168.150.101 -uroot -p123 < sql/jx_attraction.sql
   mysql -h192.168.150.101 -uroot -p123 < sql/jx_hotel.sql
   mysql -h192.168.150.101 -uroot -p123 < sql/jx_transport.sql
   mysql -h192.168.150.101 -uroot -p123 < sql/jx_itinerary.sql
   mysql -h192.168.150.101 -uroot -p123 < sql/jx_order.sql
   mysql -h192.168.150.101 -uroot -p123 < sql/jx_review.sql
   mysql -h192.168.150.101 -uroot -p123 < sql/jx_search.sql
   ```
3. 构建并启动（先编译安装公共模块，再逐个启动服务，或直接在 IDEA 中运行）：
   ```bash
   mvn clean install -DskipTests
   mvn -pl jx-gateway spring-boot:run   # 以及各业务服务
   ```
4. 访问接口文档：`http://localhost:8080/doc.html`（网关路由 knife4j；各服务 `http://localhost:{port}/doc.html`）

> 管理员账号：应用启动时自动初始化 `admin / admin123`（auth-service 日志可见）。

## 核心业务说明

### 鉴权（auth-service + 网关）
- 双令牌：access token（30 分钟）+ refresh token（7 天），`POST /api/auth/refresh` 刷新
- 验证码：`POST /api/auth/code` 发送（`jx.sms.mock-enabled=true` 时验证码直接返回，便于联调）
- 注册时同步调用 user-service 创建用户资料，失败自动回滚账号

### 下单与库存（order-service）
- 统一订单模型：类型 1门票 / 2酒店 / 3交通，明细保存 SKU 快照
- 下单流程：先远程扣减供应方库存（乐观锁 `stock >= qty` 原子更新）→ 本地落库；任一环节失败自动**补偿释放**已扣库存
- 状态机：待支付 → 已支付 → 已完成；待支付 → 已取消；已支付 → 已退款
- 定时任务：30 分钟未支付自动关闭并释放库存；支付 7 天后自动完成
- 支付为**模拟支付**（`POST /api/orders/{id}/pay`），生产可对接微信/支付宝支付服务

### 房态库存（hotel-service）
- 按 `房型 + 营业日期` 记录当日可售/已订（`hotel_room_inventory`），首次预订自动初始化当日库存，防止超卖

### 智能行程规划（itinerary-service）
- `GET /api/itineraries/plan?city=北京&days=3&preference=2`：按城市拉取景点，按评分降序、建议游玩时长与偏好（休闲/紧凑/深度）生成逐日安排

### 搜索（search-service）
- 自建索引表（`search_doc`），从各供应服务 Feign 全量同步（`POST /api/admin/search/sync`，每日 3 点自动同步）
- 支持关键词/城市/品类过滤、评分/价格/评价数排序、联想词、热搜榜、搜索历史
- 预留平滑迁移 Elasticsearch 的接口抽象

### 评价联动（review-service）
- 发表评价后异步增量更新供应方评分与评价数（加权平均重算，失败不影响主流程）

## 主要 API 清单（网关前缀 `/api`）

| 服务 | 公开 | 需登录 | 需管理员 |
| --- | --- | --- | --- |
| auth | POST /auth/login、/auth/register、/auth/code、/auth/refresh | - | - |
| user | - | /users/me、/users/me/addresses、/users/me/travelers | /admin/users |
| attraction | /attractions/page、/{id}、/categories | - | /admin/attractions/** |
| hotel | /hotels/page、/{id}、/cities | - | /admin/hotels/** |
| transport | /transports/page、/{id} | - | /admin/transports/** |
| itinerary | /itineraries/shared | /itineraries/**（CRUD/发布/行程项） | - |
| order | - | /orders/**（下单/支付/取消/退款/查询） | /admin/orders |
| review | /reviews/page、/reviews/stats | /favorites/**、/reviews（发表/点赞/删除/我的） | /admin/reviews |
| search | /search、/search/suggest、/search/hot | /search/history（可选登录） | /admin/search/sync |

## 生产化待完善项

- [ ] 分布式事务：下单跨服务扣库存场景引入 Seata（AT 模式）或 MQ 最终一致性方案
- [ ] 支付服务：独立 pay-service，对接微信/支付宝，回调验签、对账、退款
- [ ] 搜索升级：索引迁移 Elasticsearch（ik 分词、高亮、聚合）
- [ ] 缓存：热点数据（景点/酒店详情、热搜）引入 Redis/Caffeine 二级缓存
- [ ] 消息队列：注册/订单事件异步解耦（RabbitMQ/Kafka）
- [ ] 可观测性：SkyWalking/Prometheus 监控、链路追踪（Sleuth/Micrometer）
- [ ] 部署：Docker Compose / K8s、CI/CD 流水线、配置中心集中管理（Nacos Config）
