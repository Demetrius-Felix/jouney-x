import json
import re
from functools import lru_cache

from loguru import logger
from langchain_deepseek import ChatDeepSeek
from pydantic import BaseModel

DEFAULT_RETRIES = 2


@lru_cache
def get_llm():
    return ChatDeepSeek(
        model="deepseek-v4-flash",
        extra_body={"thinking": {"type": "disabled"}}
    )


def _extract_json(text: str) -> dict | None:
    """从模型输出中提取 JSON（兼容 markdown 代码块和前后杂讯）"""
    stripped = re.sub(r"^```(?:json)?\s*", "", text.strip(), flags=re.IGNORECASE)
    stripped = re.sub(r"\s*```$", "", stripped)

    start = stripped.find("{")
    end = stripped.rfind("}")
    if start == -1 or end == -1 or end <= start:
        return None

    try:
        data = json.loads(stripped[start:end + 1])
    except json.JSONDecodeError as e:
        logger.warning(f"json parse failed: {e}")
        return None

    return data if isinstance(data, dict) else None


def structured_invoke(schema: type[BaseModel], prompt: str, retries: int = DEFAULT_RETRIES) -> BaseModel | None:
    """LLM 结构化输出：优先 tool-calling，失败/空结果时回退到内容 JSON 解析，最终失败返回 None"""
    llm = get_llm()
    structured = llm.with_structured_output(schema)

    for attempt in range(retries + 1):
        result = None

        try:
            result = structured.invoke(prompt)
        except Exception as e:
            logger.warning(f"tool-call output failed (attempt {attempt + 1}/{retries + 1}): {e}")

        if result is None:
            result = _invoke_json_fallback(llm, schema, prompt)

        if result is not None:
            return result

        logger.warning(f"structured output empty (attempt {attempt + 1}/{retries + 1})")

    logger.error(f"structured output failed after {retries + 1} attempts")
    return None


def _invoke_json_fallback(llm, schema: type[BaseModel], prompt: str) -> BaseModel | None:
    try:
        raw = llm.invoke(prompt)
        text = raw.content if isinstance(raw.content, str) else str(raw.content)

        data = _extract_json(text)
        if data is None:
            return None

        return schema.model_validate(data)
    except Exception as e:
        logger.warning(f"json fallback failed: {e}")
        return None
