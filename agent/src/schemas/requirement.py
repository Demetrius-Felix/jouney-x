from pydantic import BaseModel, Field
from typing import Optional


class TravelRequirement(BaseModel):
    """
    用户旅行需求模型。
    用于从自然语言中提取用户的目的地、时间、预算、偏好等旅行约束信息。
    """

    origin: Optional[str] = Field(
        default=None,
        description="旅行出发地，例如佛山、广州等城市"
    )

    destination: Optional[str] = Field(
        default=None,
        description="旅行目的地，例如北京、杭州、成都等城市或地区"
    )

    start_date: Optional[str] = Field(
        default=None,
        description="旅行开始日期，格式建议为 YYYY-MM-DD"
    )

    end_date: Optional[str] = Field(
        default=None,
        description="旅行结束日期，格式建议为 YYYY-MM-DD"
    )

    days: Optional[int] = Field(
        default=None,
        description="旅行持续天数，例如3天、5天"
    )

    travelers: Optional[str] = Field(
        default=None,
        description="游客类型，例如情侣、家庭、朋友、独自旅行、商务出行等"
    )

    budget: Optional[float] = Field(
        default=None,
        description="旅行预算金额，单位为人民币"
    )

    travel_styles: list[str] = Field(
        default_factory=list,
        description=(
            "旅行偏好标签，例如美食、摄影、自然风光、历史文化、"
            "亲子、购物、休闲、户外运动等"
        )
    )

    transportation: Optional[str] = Field(
        default=None,
        description=(
            "交通偏好，例如飞机、高铁、自驾、公共交通，"
            "用于规划出行方式"
        )
    )

    hotel_preference: Optional[str] = Field(
        default=None,
        description=(
            "住宿偏好，例如经济型酒店、星级酒店、民宿、"
            "靠近景区、靠近地铁等"
        )
    )

    special_requirements: list[str] = Field(
        default_factory=list,
        description=(
            "特殊需求，例如不要太赶、老人适合、带孩子、"
            "避开人群、必须看日出等"
        )
    )