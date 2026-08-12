from typing import TypedDict

from langgraph.graph import MessagesState

from schemas.itinerary import Itinerary
from schemas.optimization import OptimizationResult
from schemas.rag import RAGContext
from schemas.requirement import TravelRequirement
from schemas.poi import POI
from schemas.response import TravelResponse
from schemas.review import ReviewResult
from schemas.route import RouteInfo
from schemas.weather import WeatherInfo


class OverAllState(MessagesState, total=False):
    # 用户输入
    user_query: str

    # 迭代计数（critic 未通过时回炉优化，防止死循环）
    iteration: int

    # Requirement
    requirement: TravelRequirement

    # RAG
    rag_context: RAGContext

    # POI
    pois: list[POI]

    # 图片（POI id → 图片 URL，与 planner 并行检索，responder 前回填）
    poi_images: dict[str, str]

    # MCP
    weather: list[WeatherInfo]
    routes: list[RouteInfo]

    # Planner
    itinerary: Itinerary

    # Optimize
    optimization: OptimizationResult

    # Critic
    review: ReviewResult

    # Output
    response: TravelResponse
