import asyncio

from loguru import logger

from graph.state import OverAllState
from tools.weather import fetch_weather


def weather_node(state: OverAllState) -> OverAllState:
    requirement = state.get("requirement")

    if requirement is None or not requirement.destination:
        logger.warning("no destination, skip weather fetch")
        return {"weather": []}

    try:
        weather = asyncio.run(fetch_weather(requirement.destination))
    except Exception as e:
        logger.error(f"weather fetch failed: {e}")
        return {"weather": []}

    return {"weather": weather}
