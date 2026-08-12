import os
from functools import lru_cache

from langchain_tavily import TavilySearch

from config import load_env
load_env()

@lru_cache
def web_search_tool():
    return TavilySearch(
        max_results=2,
        tavily_api_key=os.getenv("TAVILY_API_KEY")
    )