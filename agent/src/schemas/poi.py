from pydantic import BaseModel, Field


class POI(BaseModel):

    id: str

    name: str

    category: str
    # 景点/餐厅/酒店

    address: str

    latitude: float | None = None

    longitude: float | None = None

    rating: float | None = None

    description: str | None = None

    duration: int | None = Field(
        default=None,
        description="推荐游玩分钟数"
    )

    image: str | None = Field(
        default=None,
        description="景点图片 URL（网络检索）"
    )

    tags: list[str] = Field(
        default_factory=list
    )