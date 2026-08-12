import asyncio
import os
from langchain_core.tools import BaseTool
from langchain_mcp_adapters.client import MultiServerMCPClient

from config import load_env
load_env()

client = MultiServerMCPClient(
    {
        "amap": {
            "url": f"https://mcp.amap.com/mcp?key={os.getenv('AMAP_API_KEY')}",
            "transport": "streamable_http"
        }
    }
)

async def load_tools() -> list[BaseTool]:

    tools = await client.get_tools()

    for tool in tools:
        print(tool.name)

    return tools

if __name__ == '__main__':
    asyncio.run(load_tools())