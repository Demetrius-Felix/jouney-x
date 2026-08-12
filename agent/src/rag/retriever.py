import glob
import os
from functools import lru_cache
from loguru import logger
from langchain_community.document_loaders import TextLoader
from langchain_community.embeddings import DashScopeEmbeddings
from langchain_core.documents import Document
from langchain_core.embeddings import Embeddings
from langchain_core.language_models import BaseChatModel
from langchain_deepseek import ChatDeepSeek
from langchain_text_splitters import RecursiveCharacterTextSplitter, TextSplitter
from pymilvus import MilvusClient

from graph.llm import get_llm

from config import load_env
load_env()

MILVUS_URI = os.getenv("MILVUS_URI")
DB_NAME = os.getenv("MILVUS_DB_NAME")
COLLECTION = os.getenv("MILVUS_COLLECTION")
DIM = int(os.getenv("EMBEDDING_DIM"))
KNOWLEDGE_FILE = os.getenv("KNOWLEDGE_TXT_FILE")

@lru_cache
def get_client() -> MilvusClient:
    # 创建数据库
    client = MilvusClient(MILVUS_URI)
    existing_dbs = client.list_databases()
    if DB_NAME not in existing_dbs:
        client.create_database(DB_NAME)

    client.use_database(db_name=DB_NAME)

    # 创建collection
    if not client.has_collection(COLLECTION):
        client.create_collection(
            collection_name=COLLECTION,
            dimension=DIM,
            metric_type="COSINE"
        )

    return client

@lru_cache
def get_embeddings() -> Embeddings:
    return DashScopeEmbeddings(
        model="text-embedding-v4",
        dashscope_api_key=os.getenv("DASHSCOPE_API_KEY")
    )

@lru_cache
def get_splitter() -> TextSplitter:
    return RecursiveCharacterTextSplitter(
        chunk_size=220,
        chunk_overlap=80,
        separators=[
            "\n==============================\n",
            "\n\n",
            "\n",
            "。",
            "，",
            " ",
            ""
        ]
    )


class RAGService:

    def __init__(self):
        self.embeddings = get_embeddings()

        self.milvus_client = get_client()

        self.llm = get_llm()

    def split_docs(self) -> list[Document]:
        splitter = get_splitter()

        documents = []

        paths: list[str] = []
        if os.path.isdir(KNOWLEDGE_FILE):
            paths = sorted(glob.glob(os.path.join(KNOWLEDGE_FILE, "**", "*.txt"), recursive=True))
        elif "*" in KNOWLEDGE_FILE:
            paths = sorted(glob.glob(KNOWLEDGE_FILE, recursive=True))
        elif os.path.isfile(KNOWLEDGE_FILE):
            paths = [KNOWLEDGE_FILE]

        for path in paths:
            loader = TextLoader(path, encoding="utf-8")
            documents.extend(loader.load())

        if not documents:
            logger.warning(f"no knowledge docs found under: {KNOWLEDGE_FILE}")

        chunks = splitter.split_documents(documents)
        return chunks

    def ingest(self) -> None:
        """将文档写入向量库"""
        client = self.milvus_client
        chunks = self.split_docs()
        vectors = self.embeddings.embed_documents([chunk.page_content for chunk in chunks])

        data = [
            {
                "id": i,  # 主键 ID
                "vector": vectors[i],  # 对应的特征向量
                "text": chunks[i].page_content,  # 原始文本内容（召回时用来做上下文）
                "source": str(chunks[i].metadata.get("source") or ""),  # 元数据：来源文件
                "chunk_id": i,  # 元数据：切块序号
            } for i in range(len(vectors))
        ]

        insert_res = client.upsert(
            collection_name=COLLECTION,
            data=data
        )
        logger.info(f"insert result: {insert_res}")

        client.flush(collection_name=COLLECTION)

        stats = client.get_collection_stats(collection_name=COLLECTION)
        logger.info(f"{stats}")

    def retrieve(self, question: str, k: int = 5):
        """
        输入用户问题，通过向量相似度从 Milvus 召回最相关的 K 个文本片段
        """
        query_vector = self.embeddings.embed_query(question)

        results = self.milvus_client.search(
            collection_name=COLLECTION,
            data=[query_vector],
            limit=k,
            output_fields=["text", "source", "chunk_id"]
        )
        return results[0]

@lru_cache
def get_retriever() -> RAGService:
    return RAGService()


if __name__ == '__main__':
    retriever = get_retriever()
    retriever.ingest()