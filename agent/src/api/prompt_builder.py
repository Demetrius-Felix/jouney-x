from api.schemas import PlanRequest


def build_plan_prompt(req: PlanRequest) -> str:
    """将表单字段转换为自然语言需求提示词"""
    parts = [f"我想去{req.destination}旅行"]

    if req.origin:
        parts.append(f"从{req.origin}出发")

    parts.append(f"玩{req.days}天")

    if req.month:
        parts.append(f"出行月份是{req.month}")

    if req.travelers:
        parts.append(f"{req.travelers}出行")

    styles = "、".join(req.travel_styles)
    if styles:
        parts.append(f"关注{styles}")

    if req.hotel_preference:
        parts.append(f"最好住{req.hotel_preference}酒店")

    if req.transportation:
        parts.append(f"坐{req.transportation}过去")

    if req.budget is not None:
        parts.append(f"预算{req.budget:.0f}元左右")

    if req.special_requirements:
        parts.append("、".join(req.special_requirements))

    return "，".join(parts) + "。请帮我设计出行的详细行程。"
