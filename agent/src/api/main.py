import asyncio
import json
import time

import uvicorn
from fastapi import FastAPI, HTTPException
from fastapi.middleware.cors import CORSMiddleware
from fastapi.responses import StreamingResponse
from loguru import logger

from api.prompt_builder import build_plan_prompt
from api.schemas import PlanData, PlanRequest, PlanResponse
from graph.graph import travel_graph

app = FastAPI(
    title="尚途旅行 AI 智能体服务（agent-service）",
    description="基于 LangGraph 的 AI 旅行规划工作流：需求提取 → 并行检索（RAG/POI/天气/交通/配图）→ 规划 → 优化 → 审核 → 成稿",
    version="1.1.0",
)

app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=False,
    allow_methods=["*"],
    allow_headers=["*"],
)

NODE_LABELS = {
    "start": "已收到您的需求，开始规划",
    "requirement": "解析出行需求",
    "rag": "检索目的地旅行知识",
    "poi": "搜索景点、酒店与美食",
    "weather": "获取当地天气",
    "route": "规划交通线路",
    "planner": "生成行程草案",
    "image_fetch": "检索景点配图",
    "image_apply": "整理行程",
    "optimizer": "优化行程",
    "critic": "审核行程质量",
    "responder": "生成出行建议",
}


def _sse(event: str, data: dict) -> str:
    return f"event: {event}\ndata: {json.dumps(data, ensure_ascii=False)}\n\n"


def _node_detail(node: str, update: dict) -> str:
    if node == "requirement":
        requirement = update.get("requirement")
        if requirement:
            return f"已识别目的地：{requirement.destination or '待确认'}，共 {requirement.days or '若干'} 天"
    elif node == "rag":
        context = update.get("rag_context")
        return f"已检索 {len(context.chunks) if context else 0} 条目的地知识"
    elif node == "poi":
        return f"已找到 {len(update.get('pois') or [])} 个候选地点"
    elif node == "weather":
        return f"已获取 {len(update.get('weather') or [])} 天天气信息"
    elif node == "route":
        return f"已整理 {len(update.get('routes') or [])} 种交通方案"
    elif node == "planner":
        itinerary = update.get("itinerary")
        return f"已生成 {len(itinerary.days) if itinerary else 0} 天行程草案"
    elif node == "image_fetch":
        return f"已匹配 {len(update.get('poi_images') or {})} 张景点图片"
    elif node == "optimizer":
        optimization = update.get("optimization")
        return f"已完成行程优化，调整 {len(optimization.changes) if optimization else 0} 项"
    elif node == "critic":
        review = update.get("review")
        if review:
            return f"审核评分 {review.score} 分，{'通过' if review.passed else '继续优化'}"
    elif node == "image_apply":
        return "已将景点图片回填到行程卡片"
    elif node == "responder":
        return "已生成完整旅行方案和出行提示"
    return "这一步已经完成"


@app.get("/health")
async def health():
    return {"status": "ok", "service": "agent-service"}


def _build_input(req: PlanRequest) -> dict:
    user_query = req.user_query or build_plan_prompt(req)
    logger.info(f"plan request: {user_query}")
    return {"user_query": user_query, "iteration": 0}


def _to_plan_data(state: dict) -> PlanData:
    return PlanData(
        response=state.get("response"),
        requirement=state.get("requirement"),
        review=state.get("review"),
        iteration=state.get("iteration", 0),
    )


@app.post("/agent/plan", response_model=PlanResponse)
async def plan(req: PlanRequest):
    """智能行程规划（阻塞式）：表单字段 → 提示词 → LangGraph 工作流 → 完整行程方案"""
    start = time.time()

    try:
        result = await travel_graph.ainvoke(_build_input(req))
    except Exception as e:
        logger.exception("agent planning failed")
        raise HTTPException(status_code=500, detail=f"智能体规划失败: {e}")

    if result.get("response") is None:
        raise HTTPException(status_code=502, detail="智能体未生成有效行程，请稍后重试")

    logger.info(f"plan done in {round(time.time() - start, 1)}s, iteration={result.get('iteration', 0)}")

    return PlanResponse(code=200, msg="OK", data=_to_plan_data(result))


@app.post("/agent/plan/stream")
async def plan_stream(req: PlanRequest):
    """智能行程规划（SSE 流式）：实时推送各节点进度，完成时推送完整方案"""
    async def gen():
        yield _sse("status", {"node": "start", "label": NODE_LABELS["start"]})

        requirement = None
        review = None
        iteration = 0
        response = None

        try:
            async for event in travel_graph.astream(
                _build_input(req),
                stream_mode="updates",
            ):
                for node, update in event.items():
                    if node == "requirement":
                        requirement = update.get("requirement")
                    elif node == "critic":
                        review = update.get("review")
                        iteration = update.get("iteration", iteration)
                    elif node == "responder":
                        response = update.get("response")

                    yield _sse("status", {
                        "node": node,
                        "label": NODE_LABELS.get(node, node),
                        "detail": _node_detail(node, update),
                    })
        except Exception as e:
            logger.exception("agent streaming failed")
            yield _sse("error", {"detail": f"智能体规划失败: {e}"})
            return

        if response is None:
            yield _sse("error", {"detail": "智能体未生成有效行程，请稍后重试"})
            return

        yield _sse("done", {
            "response": response.model_dump(mode="json"),
            "requirement": requirement.model_dump(mode="json") if requirement else None,
            "review": review.model_dump(mode="json") if review else None,
            "iteration": iteration,
        })

    return StreamingResponse(gen(), media_type="text/event-stream")


if __name__ == "__main__":
    uvicorn.run("api.main:app", host="0.0.0.0", port=8090, reload=False)
