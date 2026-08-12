from pydantic import BaseModel

from schemas.poi import POI


class ScheduleItem(BaseModel):

    time:str


    poi:POI


    duration:int


    activity:str



class DailyPlan(BaseModel):

    day:int


    date:str | None=None


    items:list[ScheduleItem]



class Itinerary(BaseModel):

    days:list[DailyPlan]


    estimated_cost:float | None=None