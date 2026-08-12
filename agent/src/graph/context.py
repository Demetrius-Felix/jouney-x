import json

from schemas.itinerary import Itinerary
from schemas.rag import RAGContext
from schemas.requirement import TravelRequirement
from schemas.route import RouteInfo
from schemas.weather import WeatherInfo

NONE_TEXT = "（无）"


def format_requirement(requirement: TravelRequirement | None) -> str:
    if requirement is None:
        return NONE_TEXT
    return json.dumps(requirement.model_dump(), ensure_ascii=False)


def format_knowledge(rag_context: RAGContext | None) -> str:
    if rag_context is None or not rag_context.chunks:
        return "（无相关目的地知识）"
    return "\n".join(
        f"- {chunk.content}（来源：{chunk.source}）"
        for chunk in rag_context.chunks
    )


def format_pois(pois: list | None) -> str:
    if not pois:
        return "（无候选 POI）"
    return json.dumps(
        [poi.model_dump() for poi in pois],
        ensure_ascii=False,
    )


def format_weather(weather: list[WeatherInfo] | None) -> str:
    if not weather:
        return "（无天气信息）"
    return "\n".join(
        f"- {w.date}：{w.weather}，{w.temperature}"
        for w in weather
    )


def format_routes(routes: list[RouteInfo] | None) -> str:
    if not routes:
        return "（无交通线路信息）"
    return "\n".join(
        f"- {r.origin} → {r.destination}：{r.transport}，"
        f"约{r.duration}秒，{r.distance}米"
        for r in routes
    )


def format_itinerary(itinerary: Itinerary | None) -> str:
    if itinerary is None:
        return "（无行程）"
    return json.dumps(itinerary.model_dump(), ensure_ascii=False)
