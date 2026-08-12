from langgraph.graph import END, START, StateGraph

from graph.node import critic, image, optimizer, planner, poi, rag, requirement, responder, route, weather
from graph.state import OverAllState

MAX_ITERATIONS = 2


def route_after_review(state: OverAllState) -> str:
    """critic 审核通过进入输出；不通过且未超过最大迭代次数则回炉优化"""
    review = state.get("review")

    if (
        review is not None
        and not review.passed
        and state.get("iteration", 0) < MAX_ITERATIONS
    ):
        return "retry"

    return "pass"


def build_graph():
    graph = StateGraph(OverAllState)

    # 节点
    graph.add_node("requirement", requirement.requirement_node)
    graph.add_node("rag", rag.rag_node)
    graph.add_node("poi", poi.poi_node)
    graph.add_node("weather", weather.weather_node)
    graph.add_node("route", route.route_node)
    graph.add_node("planner", planner.planner_node)
    graph.add_node("image_fetch", image.image_fetch_node)
    graph.add_node("image_apply", image.image_apply_node)
    graph.add_node("optimizer", optimizer.optimizer_node)
    graph.add_node("critic", critic.critic_node)
    graph.add_node("responder", responder.responder_node)

    # 入口
    graph.add_edge(START, "requirement")

    # 需求提取后并行检索（RAG / POI / 天气 / 交通）
    graph.add_edge("requirement", "rag")
    graph.add_edge("requirement", "poi")
    graph.add_edge("requirement", "weather")
    graph.add_edge("requirement", "route")

    # 规划与图片检索并行（图片检索耗时长，隐藏在 LLM 生成之后）
    graph.add_edge("rag", "planner")
    graph.add_edge("poi", "planner")
    graph.add_edge("weather", "planner")
    graph.add_edge("route", "planner")
    graph.add_edge("poi", "image_fetch")

    # 规划 → 优化 → 审核
    graph.add_edge("planner", "optimizer")
    graph.add_edge("optimizer", "critic")

    # 审核条件路由：通过 → 回填图片后输出；不通过 → 回炉优化（带审核意见）
    graph.add_conditional_edges(
        "critic",
        route_after_review,
        {
            "pass": "image_apply",
            "retry": "optimizer",
        },
    )

    graph.add_edge("image_apply", "responder")
    graph.add_edge("responder", END)

    return graph.compile()


travel_graph = build_graph()
