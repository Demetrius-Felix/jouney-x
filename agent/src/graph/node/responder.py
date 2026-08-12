from loguru import logger

from graph.context import format_itinerary, format_requirement, format_routes, format_weather
from graph.llm import structured_invoke
from graph.state import OverAllState
from prompts.responder import PLACEHOLDERS, RESPONDER_PROMPT
from schemas.response import TravelResponse


def responder_node(state: OverAllState) -> OverAllState:
    optimization = state.get("optimization")
    itinerary = (
        optimization.optimized_plan
        if optimization is not None else state.get("itinerary")
    )

    if itinerary is None:
        logger.warning("no itinerary, skip response generation")
        return {"response": None}

    optimization_text = PLACEHOLDERS["optimization"]
    if optimization is not None:
        optimization_text = optimization.model_dump_json(ensure_ascii=False)

    prompt = RESPONDER_PROMPT.format(
        user_query=state.get("user_query") or PLACEHOLDERS["user_query"],
        requirement=format_requirement(state.get("requirement")),
        itinerary=format_itinerary(itinerary),
        weather=format_weather(state.get("weather")),
        routes=format_routes(state.get("routes")),
        optimization=optimization_text,
    )

    response = structured_invoke(TravelResponse, prompt)

    if response is None:
        logger.error("response generation failed, skip")
        return {"response": None}

    return {"response": response}
