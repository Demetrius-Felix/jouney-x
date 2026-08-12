from pydantic import BaseModel


class WeatherInfo(BaseModel):

    date:str

    weather:str

    temperature:str

    suggestion:str | None=None