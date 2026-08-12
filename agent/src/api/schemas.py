from pydantic import BaseModel, Field

from schemas.requirement import TravelRequirement
from schemas.response import TravelResponse
from schemas.review import ReviewResult


class PlanRequest(BaseModel):
    """智能行程规划请求：前端表单字段（自动转换为提示词）"""

    destination: str = Field(description="目的地，如 深圳")
    origin: str | None = Field(default=None, description="出发地，如 佛山")
    days: int = Field(default=2, ge=1, le=30, description="游玩天数")
    month: str | None = Field(default=None, description="出行月份，如 8月、2026-08")
    travelers: str | None = Field(default=None, description="出行人员，如 独自出行、情侣、亲子")
    travel_styles: list[str] = Field(default_factory=list, description="偏好标签，如 城市景观、自然风光、美食")
    hotel_preference: str | None = Field(default=None, description="住宿偏好，如 舒适型、经济型、高档、民宿")
    budget: float | None = Field(default=None, gt=0, description="预算（元）")
    transportation: str | None = Field(default=None, description="大交通偏好，如 高铁、飞机、自驾")
    special_requirements: list[str] = Field(default_factory=list, description="特殊需求，如 不要太赶、偏早出")
    user_query: str | None = Field(default=None, description="可选：直接传入需求文本，跳过表单转换")


class PlanData(BaseModel):
    """智能体规划结果"""

    response: TravelResponse | None
    requirement: TravelRequirement | None
    review: ReviewResult | None
    iteration: int


class PlanResponse(BaseModel):
    """统一响应结构，与后端 Result 约定一致（code/msg/data）"""

    code: int = 200
    msg: str = "OK"
    data: PlanData
