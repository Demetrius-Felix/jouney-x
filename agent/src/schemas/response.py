from pydantic import BaseModel

from schemas.itinerary import Itinerary


class TravelResponse(BaseModel):

    title:str


    summary:str


    itinerary:Itinerary


    tips:list[str]