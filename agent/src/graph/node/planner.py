from loguru import logger

from graph.context import format_knowledge, format_pois, format_requirement, format_routes, format_weather
from graph.llm import structured_invoke
from graph.state import OverAllState
from prompts.planner import PLACEHOLDERS, PLANNER_PROMPT
from schemas.itinerary import Itinerary


def planner_node(state: OverAllState) -> OverAllState:
    requirement = state.get("requirement")

    if requirement is None:
        logger.warning("no requirement, skip planning")
        return {"itinerary": None}

    prompt = PLANNER_PROMPT.format(
        user_query=state.get("user_query") or PLACEHOLDERS["user_query"],
        requirement=format_requirement(requirement),
        knowledge=format_knowledge(state.get("rag_context")),
        pois=format_pois(state.get("pois")),
        weather=format_weather(state.get("weather")),
        routes=format_routes(state.get("routes")),
    )

    itinerary = structured_invoke(Itinerary, prompt)

    if itinerary is None:
        logger.error("itinerary generation failed, skip")
        return {"itinerary": None}

    return {"itinerary": itinerary}
