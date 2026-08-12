import asyncio

from loguru import logger

from graph.state import OverAllState
from tools.route import fetch_route


def route_node(state: OverAllState) -> OverAllState:
    requirement = state.get("requirement")

    if requirement is None or not requirement.destination:
        logger.warning("no destination, skip route planning")
        return {"routes": []}

    if not requirement.origin:
        logger.warning("no origin, skip route planning")
        return {"routes": []}

    try:
        routes = asyncio.run(fetch_route(
            origin=requirement.origin,
            destination=requirement.destination,
            origin_city=requirement.origin,
            destination_city=requirement.destination,
            preference=requirement.transportation,
        ))
    except Exception as e:
        logger.error(f"route fetch failed: {e}")
        return {"routes": []}

    return {"routes": routes}
