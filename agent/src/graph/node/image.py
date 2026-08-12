import asyncio

from loguru import logger

from graph.state import OverAllState
from tools.image import search_image_url

IMAGE_LIMIT = 15


def image_fetch_node(state: OverAllState) -> OverAllState:
    """为评分最高的景点并行检索配图（Tavily），与 planner 并行执行以隐藏耗时"""
    requirement = state.get("requirement")
    pois = state.get("pois") or []

    if requirement is None or not requirement.destination:
        return {"poi_images": {}}

    # 跳过已有官方图的 POI（高德 enrich 已填充），Tavily 只补空缺
    targets = [
        p for p in pois
        if p.category == "景点" and not p.image
    ][:IMAGE_LIMIT]
    if not targets:
        return {"poi_images": {}}

    try:
        urls = asyncio.run(_fetch_all(targets, requirement.destination))
    except Exception as e:
        logger.error(f"image fetch failed: {e}")
        return {"poi_images": {}}

    poi_images = {
        poi.id: url
        for poi, url in zip(targets, urls)
        if url and poi.id
    }

    return {"poi_images": poi_images}


async def _fetch_all(targets: list, destination: str) -> list[str | None]:
    return await asyncio.gather(
        *(search_image_url(poi.name, destination) for poi in targets)
    )


def image_apply_node(state: OverAllState) -> OverAllState:
    """将检索到的图片按 POI id 回填到最终行程（optimizer 输出的 optimized_plan 优先）"""
    poi_images = state.get("poi_images") or {}
    if not poi_images:
        return {}

    optimization = state.get("optimization")
    itinerary = (
        optimization.optimized_plan
        if optimization is not None else state.get("itinerary")
    )

    if itinerary is None:
        return {}

    for day in itinerary.days:
        for item in day.items:
            poi = item.poi
            if poi and poi.id and poi.id in poi_images:
                poi.image = poi_images[poi.id]

    return {"itinerary": itinerary, "optimization": optimization}
