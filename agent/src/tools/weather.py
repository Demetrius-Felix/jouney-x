import asyncio
import json
from typing import Any

from langchain_core.tools import BaseTool

from schemas.weather import WeatherInfo
from tools.mcp_client import load_tools

WEATHER_TOOL_NAME = "maps_weather"

_weather_tools: dict[str, BaseTool] | None = None
_weather_tools_lock = asyncio.Lock()


async def get_weather_tools_async() -> dict[str, BaseTool]:
    global _weather_tools
    if _weather_tools is None:
        async with _weather_tools_lock:
            if _weather_tools is None:
                all_tools = await load_tools()
                _weather_tools = {t.name: t for t in all_tools if t.name == WEATHER_TOOL_NAME}
    return _weather_tools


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


async def fetch_weather(city: str) -> list[WeatherInfo]:
    tools = await get_weather_tools_async()
    tool = tools.get(WEATHER_TOOL_NAME)
    if tool is None:
        return []

    result = await tool.ainvoke({"city": city})

    data = _load_json(result)
    if not data:
        return []

    items = data.get("forecasts") or []

    weather_list = []
    for cast in items:
        if not isinstance(cast, dict):
            continue
        weather_list.append(WeatherInfo(
            date=str(cast.get("date") or ""),
            weather=str(cast.get("dayweather") or ""),
            temperature=(
                f"{cast.get('nighttemp', '')}℃~{cast.get('daytemp', '')}℃"
                if cast.get("daytemp") is not None
                else f"{cast.get('nighttemp', '')}℃"
            ),
            suggestion=str(cast.get("wind") or ""),
        ))

    return weather_list


if __name__ == "__main__":
    print(asyncio.run(fetch_weather("深圳")))
