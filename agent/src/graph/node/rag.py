from loguru import logger

from graph.state import OverAllState
from rag.retriever import get_retriever
from schemas.rag import KnowledgeChunk, RAGContext


def rag_node(state: OverAllState) -> OverAllState:
    requirement = state["requirement"]
    destination = requirement.destination

    if not destination:
        logger.warning("no destination, skip RAG retrieval")
        return {"rag_context": RAGContext()}

    try:
        retriever = get_retriever()
        hits = retriever.retrieve(destination)
    except Exception as e:
        logger.error(f"RAG retrieval failed: {e}")
        return {"rag_context": RAGContext()}

    chunks = []

    for hit in hits:
        source = hit.entity["source"]
        if isinstance(source, dict):
            source = str(source.get("source") or "")
        chunks.append(
            KnowledgeChunk(
                content=hit.entity["text"],
                source=str(source),
                score=hit.distance
            )
        )

    rag_context = RAGContext(
        chunks=chunks
    )

    return {"rag_context": rag_context}
