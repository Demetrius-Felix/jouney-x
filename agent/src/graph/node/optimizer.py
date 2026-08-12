from loguru import logger

from graph.context import format_itinerary, format_pois, format_requirement, format_routes, format_weather
from graph.llm import structured_invoke
from graph.state import OverAllState
from prompts.optimizer import PLACEHOLDERS, OPTIMIZER_PROMPT
from schemas.optimization import OptimizationResult


def optimizer_node(state: OverAllState) -> OverAllState:
    itinerary = state.get("itinerary")

    if itinerary is None:
        logger.warning("no itinerary, skip optimization")
        return {"optimization": None}

    review = state.get("review")
    review_text = (
        review.model_dump_json(ensure_ascii=False)
        if review is not None else PLACEHOLDERS["review"]
    )

    prompt = OPTIMIZER_PROMPT.format(
        itinerary=format_itinerary(itinerary),
        requirement=format_requirement(state.get("requirement")),
        pois=format_pois(state.get("pois")),
        review=review_text,
        weather=format_weather(state.get("weather")),
        routes=format_routes(state.get("routes")),
    )

    result = structured_invoke(OptimizationResult, prompt)

    if result is None:
        logger.error("optimization failed, skip")
        return {"optimization": None}

    return {"optimization": result}
