"""统一环境配置加载：始终从 src/.env 加载，与启动目录无关"""
from pathlib import Path

from dotenv import load_dotenv

ENV_FILE = Path(__file__).resolve().parent / ".env"


def load_env() -> None:
    load_dotenv(ENV_FILE, override=True)
