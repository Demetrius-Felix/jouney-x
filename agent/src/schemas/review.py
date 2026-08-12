from pydantic import BaseModel


class ReviewResult(BaseModel):
    """Critic审核模型"""
    passed:bool


    score:int


    issues:list[str]


    suggestions:list[str]