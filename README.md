# 行迹（JX）智能旅行服务平台

一站式在线旅行预订平台：覆盖 **门票 / 酒店 / 交通** 三大品类的搜索、下单与行程管理，并内置基于 **LangGraph + 大模型** 的 AI 智能行程规划 Agent。

## 项目结构

```
├── frontend/          # 用户端（Vue 3 + Vite + Element Plus + Pinia）
├── admin-frontend/    # 管理端（Vue 3 + Vite + Element Plus + Pinia）
├── backend/           # 后端（Spring Cloud 微服务，10+ 服务，详见 backend/README.md）
├── agent/             # AI 智能体服务（Python，LangChain/LangGraph + FastAPI）
└── docs/              # 接口文档等
```

## 功能概览

- **三大品类预订**：景点门票（SKU 库存）、酒店（按日房态库存）、航班/火车（舱位库存），统一订单模型 + 超时自动关闭 + 模拟支付
- **AI 智能行程规划**：输入目的地/天数/偏好，Agent 自动完成需求解析 → 并行检索（RAG 知识 / POI / 天气 / 交通 / 配图）→ 规划 → 优化 → 审核 → 成稿
- **社区能力**：景点评价、点赞、收藏、评分统计联动
- **综合搜索**：多品类全文检索、联想词、热搜榜、搜索历史
- **权限体系**：JWT 双令牌（access + refresh）、网关统一鉴权、管理员角色

## 快速开始

### 1. 后端（backend）

Spring Boot 3.2 / Spring Cloud Alibaba / Nacos / MySQL 8：

```bash
cd backend
mysql -h192.168.150.101 -uroot -p123 < sql/jx_auth.sql   # 依次导入全部 jx_*.sql
mvn clean install -DskipTests
mvn -pl jx-gateway spring-boot:run                        # 以及各业务服务
```

详见 [backend/README.md](backend/README.md)。

### 2. 用户端 / 管理端（frontend、admin-frontend）

```bash
cd frontend
npm install
npm run dev        # 默认 http://localhost:5173
```

管理端同理（`cd admin-frontend && npm install && npm run dev`）。

### 3. AI 智能体（agent）

```bash
cd agent/src
pip install -r requirements_full.txt
uvicorn api.main:app --reload --port 8100
```

**密钥配置**：首次使用请复制 `src/.env.example`（若存在）或创建 `src/.env`，填入 `DEEPSEEK_API_KEY`、`DASHSCOPE_API_KEY`、`TAVILY_API_KEY`、`AMAP_API_KEY` 等。`src/.env` 已被 `.gitignore` 排除，**请勿提交任何 API 密钥**。

Agent 工作流（LangGraph 状态图）：

```
需求提取 → 并行检索（RAG 知识 / POI / 天气 / 交通 + 图片） → 规划 → 优化 → 审核(可回炉重试) → 配图 → 出行建议
```

通过 FastAPI + SSE 向用户端流式推送各节点进度（NODE_LABELS）。

## 端口一览

| 服务 | 端口 |
| --- | --- |
| jx-gateway | 8080 |
| auth / user / attraction / hotel / transport / itinerary / order / review / search | 8081 ~ 8089 |
| agent（FastAPI） | 8100 |
| 用户端 / 管理端（Vite dev） | 5173 / 5174 |

## 文档

- 后端接口文档：`http://localhost:8080/doc.html`（knife4j）
- API 说明：[docs/api.md](docs/api.md)
