from pydantic import BaseModel


class RouteInfo(BaseModel):

    origin:str

    destination:str


    distance:float


    duration:int


    transport:str