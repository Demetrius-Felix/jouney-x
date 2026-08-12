import asyncio

from loguru import logger

from graph.state import OverAllState
from schemas.poi import POI
from tools.poi import (
    ENRICH_LIMIT,
    build_search_queries,
    enrich_poi,
    get_poi_tools_async,
    search_pois,
)


def poi_node(state: OverAllState) -> OverAllState:
    requirement = state["requirement"]

    destination = requirement.destination
    if not destination:
        logger.warning("requirement has no destination, skip POI search")
        return {"pois": []}

    pois = asyncio.run(_search_all(destination, build_search_queries(requirement)))

    return {"pois": pois}


async def _search_all(destination: str, queries: list[str]) -> list[POI]:
    tools = await get_poi_tools_async()

    pois: dict[str, POI] = {}

    for query in queries:
        category = "景点"
        if query in ("美食", "餐厅"):
            category = "餐厅"
        elif query in ("购物中心", "商圈"):
            category = "购物"
        elif query == "酒店":
            category = "酒店"

        try:
            results = await search_pois(tools, query, destination, category)
        except Exception as e:
            logger.error(f"POI search failed for query={query}: {e}")
            continue

        for poi in results:
            pois.setdefault(poi.id, poi)

    poi_list = list(pois.values())
    poi_list.sort(key=lambda p: p.rating or 0.0, reverse=True)

    # 详情补全：串行 + 限流退避重试（高德 MCP 按账号限 QPS，并发调用会触发 CUQPS 超限）
    targets = poi_list[:ENRICH_LIMIT]

    for poi in targets:
        for attempt in range(3):
            try:
                await enrich_poi(tools, poi)
                break
            except Exception as e:
                if _is_rate_limit(e) and attempt < 2:
                    await asyncio.sleep(0.6 * (attempt + 1))
                    continue
                logger.warning(f"POI enrich failed for {poi.name}: {e}")
                break

    return poi_list


def _is_rate_limit(e: Exception) -> bool:
    text = str(e)
    return "CUQPS" in text or "EXCEEDED" in text or "限流" in text
