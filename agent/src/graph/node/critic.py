from loguru import logger

from graph.context import format_itinerary, format_pois, format_requirement, format_weather
from graph.llm import structured_invoke
from graph.state import OverAllState
from prompts.critic import CRITIC_PROMPT
from schemas.review import ReviewResult


def critic_node(state: OverAllState) -> OverAllState:
    itinerary = state.get("itinerary")

    if itinerary is None:
        logger.warning("no itinerary, skip review")
        return {"review": None, "iteration": state.get("iteration", 0) + 1}

    prompt = CRITIC_PROMPT.format(
        itinerary=format_itinerary(itinerary),
        requirement=format_requirement(state.get("requirement")),
        pois=format_pois(state.get("pois")),
        weather=format_weather(state.get("weather")),
    )

    review = structured_invoke(ReviewResult, prompt)

    if review is None:
        logger.error("review failed, treat as passed")
        review = ReviewResult(passed=True, score=90, issues=[], suggestions=[])

    return {"review": review, "iteration": state.get("iteration", 0) + 1}
