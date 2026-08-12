from pydantic import BaseModel


class KnowledgeChunk(BaseModel):

    content:str

    source:str

    score:float



class RAGContext(BaseModel):

    chunks:list[KnowledgeChunk] = []