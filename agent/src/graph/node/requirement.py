from loguru import logger

from graph.llm import get_llm, structured_invoke
from graph.state import OverAllState
from prompts.requirement import REQUIREMENT_PROMPT
from schemas.requirement import TravelRequirement


def requirement_node(state: OverAllState) -> OverAllState:
    user_query = state["user_query"]

    prompt = REQUIREMENT_PROMPT + user_query

    requirement = structured_invoke(TravelRequirement, prompt)

    if requirement is None:
        logger.error("requirement extraction failed, skip")
        return {"requirement": None}

    return {"requirement": requirement}
