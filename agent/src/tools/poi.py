import asyncio
import json
from typing import Any

from langchain_core.tools import BaseTool

from schemas.poi import POI
from schemas.requirement import TravelRequirement
from tools.mcp_client import load_tools

POI_TOOL_NAMES = {"maps_text_search", "maps_around_search", "maps_search_detail"}

DEFAULT_KEYWORDS = ["景点"]

STYLE_KEYWORDS = {
    "美食": ["美食", "餐厅"],
    "摄影": ["摄影", "观景"],
    "自然": ["自然风光", "公园"],
    "徒步": ["徒步", "爬山"],
    "购物": ["购物中心", "商圈"],
    "亲子": ["亲子乐园", "儿童乐园"],
    "网红打卡": ["网红打卡地"],
    "历史文化": ["历史古迹", "博物馆"],
    "博物馆": ["博物馆"],
    "夜景": ["夜景"],
    "演唱会": ["演唱会"],
    "度假": ["度假"],
    "小众": ["小众景点"],
    "自驾": ["自驾"],
    "休闲": ["公园", "休闲广场"],
    "户外运动": ["户外运动"],
}

CATEGORY_KEYWORDS = {
    "美食": "餐厅",
    "餐厅": "餐厅",
    "小吃": "餐厅",
    "咖啡馆": "餐厅",
    "购物": "购物",
    "商场": "购物",
    "商圈": "购物",
    "演唱会": "娱乐",
    "酒吧": "娱乐",
    "KTV": "娱乐",
}

ENRICH_LIMIT = 10

_poi_tools: list[BaseTool] | None = None
_poi_tools_lock = asyncio.Lock()


def get_poi_tools() -> list[BaseTool]:
    tools = asyncio.run(get_poi_tools_async())
    return list(tools.values())


async def get_poi_tools_async() -> dict[str, BaseTool]:
    global _poi_tools
    if _poi_tools is None:
        async with _poi_tools_lock:
            if _poi_tools is None:
                all_tools = await load_tools()
                _poi_tools = [t for t in all_tools if t.name in POI_TOOL_NAMES]
    return {t.name: t for t in _poi_tools}


def build_search_queries(requirement: TravelRequirement) -> list[str]:
    queries = list(DEFAULT_KEYWORDS)
    for style in requirement.travel_styles:
        for keyword in STYLE_KEYWORDS.get(style, []):
            if keyword not in queries:
                queries.append(keyword)
    if requirement.hotel_preference:
        queries.append("酒店")
    return queries


def _extract_text(content: Any) -> str:
    if isinstance(content, str):
        return content
    if isinstance(content, list):
        parts = []
        for block in content:
            if isinstance(block, dict):
                if block.get("type") == "text":
                    parts.append(block.get("text", ""))
            else:
                parts.append(str(block))
        return "\n".join(parts)
    return str(content)


def _load_json(content: Any) -> dict | None:
    try:
        data = json.loads(_extract_text(content))
    except (json.JSONDecodeError, TypeError, ValueError):
        return None
    return data if isinstance(data, dict) else None


def _parse_location(location: Any) -> tuple[float | None, float | None]:
    if not location or "," not in str(location):
        return None, None
    try:
        lng, lat = str(location).split(",", 1)
        return float(lng), float(lat)
    except (TypeError, ValueError):
        return None, None


def _category_from_query(query: str) -> str:
    for keyword, category in CATEGORY_KEYWORDS.items():
        if keyword in query:
            return category
    return "景点"


def _parse_poi(item: dict, category: str) -> POI | None:
    poi_id = str(item.get("id") or "")
    name = str(item.get("name") or "")
    if not poi_id or not name:
        return None

    longitude, latitude = _parse_location(item.get("location"))

    rating = None
    try:
        rating = float(item["rating"])
    except (KeyError, TypeError, ValueError):
        pass

    tags = [t.strip() for t in str(item.get("type") or "").split(";") if t.strip()]

    return POI(
        id=poi_id,
        name=name,
        category=category,
        address=str(item.get("address") or ""),
        latitude=latitude,
        longitude=longitude,
        rating=rating,
        tags=tags,
    )


async def search_pois(
    tools: dict[str, BaseTool],
    keyword: str,
    destination: str,
    category: str,
) -> list[POI]:
    tool = tools.get("maps_text_search")
    if tool is None:
        return []

    result = await tool.ainvoke({
        "keywords": keyword,
        "city": destination,
    })

    data = _load_json(result)
    if not data:
        return []

    pois = []
    for item in data.get("pois") or []:
        if not isinstance(item, dict):
            continue
        poi = _parse_poi(item, category)
        if poi is not None:
            pois.append(poi)

    return pois


async def enrich_poi(tools: dict[str, BaseTool], poi: POI) -> None:
    tool = tools.get("maps_search_detail")
    if tool is None:
        return

    result = await tool.ainvoke({"id": poi.id})

    data = _load_json(result)
    if not data:
        return

    detail = data.get("poi") or data
    if not isinstance(detail, dict):
        return

    longitude, latitude = _parse_location(detail.get("location"))
    if poi.longitude is None:
        poi.longitude = longitude
    if poi.latitude is None:
        poi.latitude = latitude

    if not poi.address and detail.get("address"):
        poi.address = str(detail.get("address"))

    if poi.rating is None:
        try:
            poi.rating = float(detail["rating"])
        except (KeyError, TypeError, ValueError):
            pass

    description = detail.get("intro") or detail.get("description")
    if description:
        poi.description = str(description)

    # 高德官方图片（权威图源，优先于 Tavily 检索图）
    if poi.image is None and detail.get("photo"):
        poi.image = str(detail["photo"])
