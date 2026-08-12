import os

import httpx
from loguru import logger

from config import load_env
load_env()

TAVILY_IMAGE_URL = "https://api.tavily.com/search"
_IMAGE_CACHE: dict[str, str | None] = {}


def _tavily_key() -> str:
    return os.getenv("TAVILY_API_KEY", "")


async def search_image_url(name: str, city: str | None = None) -> str | None:
    """通过 Tavily 检索景点图片 URL，带进程内缓存；失败返回 None"""
    query = f"{name} {city or ''}".strip()
    cached = _IMAGE_CACHE.get(query)
    if cached is not None or query in _IMAGE_CACHE:
        return cached

    key = _tavily_key()
    if not key:
        return None

    try:
        async with httpx.AsyncClient(timeout=20) as client:
            resp = await client.post(
                TAVILY_IMAGE_URL,
                headers={"Authorization": f"Bearer {key}"},
                json={
                    "query": query,
                    "search_depth": "basic",
                    "include_images": True,
                    "max_results": 3,
                },
            )
            resp.raise_for_status()
            data = resp.json()
    except Exception as e:
        logger.warning(f"tavily image search failed for {query}: {e}")
        return None

    images = data.get("images") or []
    url = None
    for item in images:
        if isinstance(item, str) and item.startswith(("http://", "https://")):
            url = item
            break

    _IMAGE_CACHE[query] = url
    return url
