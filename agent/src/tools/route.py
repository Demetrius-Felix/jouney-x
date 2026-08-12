import asyncio
import json
from typing import Any

from langchain_core.tools import BaseTool

from schemas.route import RouteInfo
from tools.mcp_client import load_tools

GEO_TOOL_NAME = "maps_geo"
DIRECTION_TOOL_NAMES = {
    "maps_direction_transit_integrated": "公共交通",
    "maps_direction_driving": "驾车",
    "maps_direction_walking": "步行",
    "maps_direction_bicycling": "骑行",
}

_route_tools: dict[str, BaseTool] | None = None
_route_tools_lock = asyncio.Lock()


async def get_route_tools_async() -> dict[str, BaseTool]:
    global _route_tools
    if _route_tools is None:
        async with _route_tools_lock:
            if _route_tools is None:
                all_tools = await load_tools()
                _route_tools = {t.name: t for t in all_tools if t.name in DIRECTION_TOOL_NAMES or t.name == GEO_TOOL_NAME}
    return _route_tools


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


async def geocode(address: str, city: str | None = None) -> str | None:
    """将城市/地址转为 '经度,纬度'，失败返回 None"""
    tools = await get_route_tools_async()
    tool = tools.get(GEO_TOOL_NAME)
    if tool is None:
        return None

    args = {"address": address}
    if city:
        args["city"] = city

    result = await tool.ainvoke(args)

    data = _load_json(result)
    if not data:
        return None

    geocodes = data.get("results") or data.get("geocodes") or []
    for geocode in geocodes:
        if isinstance(geocode, dict) and geocode.get("location"):
            return str(geocode["location"])

    return None


def _parse_route(data: dict, transport: str) -> RouteInfo | None:
    path = data.get("route")
    if not isinstance(path, dict):
        return None

    distance = None
    duration = None
    try:
        distance = float(path.get("distance") or 0)
        duration = int(path.get("duration") or 0)
    except (TypeError, ValueError):
        pass

    if distance is None and duration is None:
        return None

    return RouteInfo(
        origin=str(data.get("origin") or ""),
        destination=str(data.get("destination") or ""),
        distance=distance,
        duration=duration,
        transport=transport,
    )


def _pick_best_routes(data: dict) -> list[dict]:
    transits = data.get("transits")
    if isinstance(transits, list):
        return transits

    route = data.get("route")
    if not isinstance(route, dict):
        return []

    for key in ("transits", "paths", "steps"):
        item = route.get(key)
        if isinstance(item, list):
            return item

    return []


def _estimate_from_transit(transit: dict, fallback_distance: float | None = None) -> tuple[float | None, int | None]:
    duration = None
    try:
        duration = int(transit.get("duration") or 0)
    except (TypeError, ValueError):
        duration = None

    distance = fallback_distance
    segments = transit.get("segments") or []
    total_distance = 0.0
    has_distance = False
    for segment in segments:
        if not isinstance(segment, dict):
            continue
        for part_key in ("walking", "bus", "railway", "metro"):
            part = segment.get(part_key)
            if not isinstance(part, dict):
                continue
            part_distance = part.get("distance")
            if part_distance is not None:
                try:
                    total_distance += float(part_distance)
                    has_distance = True
                except (TypeError, ValueError):
                    pass

    if has_distance:
        distance = total_distance

    return distance, duration


async def fetch_route(
    origin: str,
    destination: str,
    origin_city: str | None = None,
    destination_city: str | None = None,
    preference: str | None = None,
) -> list[RouteInfo]:
    tools = await get_route_tools_async()

    origin_loc = await geocode(origin, origin_city)
    dest_loc = await geocode(destination, destination_city)

    if not origin_loc or not dest_loc:
        return []

    tool_names = [preference] if preference in DIRECTION_TOOL_NAMES else list(DIRECTION_TOOL_NAMES)

    routes: list[RouteInfo] = []

    for name in tool_names:
        tool = tools.get(name)
        if tool is None:
            continue

        args: dict[str, Any] = {
            "origin": origin_loc,
            "destination": dest_loc,
        }

        if name == "maps_direction_transit_integrated":
            args["city"] = origin_city or origin
            args["cityd"] = destination_city or destination

        try:
            result = await tool.ainvoke(args)
        except Exception:
            continue

        data = _load_json(result)
        if not data:
            continue

        if name == "maps_direction_transit_integrated":
            fallback_distance = None
            try:
                fallback_distance = float(data.get("distance") or 0)
            except (TypeError, ValueError):
                pass

            for transit in _pick_best_routes(data):
                distance, duration = _estimate_from_transit(transit, fallback_distance)
                if distance is None and duration is None:
                    continue
                routes.append(RouteInfo(
                    origin=origin,
                    destination=destination,
                    distance=distance or 0.0,
                    duration=duration or 0,
                    transport="公共交通",
                ))
                break
        else:
            route_info = _parse_route(data, DIRECTION_TOOL_NAMES[name])
            if route_info is not None:
                routes.append(route_info)

    return routes


if __name__ == "__main__":
    print(asyncio.run(fetch_route("佛山", "深圳", "佛山", "深圳", "公共交通")))
