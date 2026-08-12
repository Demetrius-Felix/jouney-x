from pydantic import BaseModel

from schemas.itinerary import Itinerary



class OptimizationResult(BaseModel):
    """优化结果"""

    optimized_plan:Itinerary


    changes:list[str]


    reasons:list[str]