from datetime import datetime
from typing import List, Optional
from uuid import UUID
from pydantic import BaseModel, ConfigDict


class KeywordOut(BaseModel):
    id: UUID
    word: str
    category: str
    is_active: bool

    model_config = ConfigDict(from_attributes=True)


class NewsArticleBase(BaseModel):
    title: str
    content: str
    source: str
    url: str
    published_at: datetime
    sentiment: Optional[str] = None
    sentiment_score: Optional[float] = None
    summary: Optional[str] = None


class NewsArticleOut(NewsArticleBase):
    id: UUID
    created_at: datetime
    keywords: List[KeywordOut] = []

    model_config = ConfigDict(from_attributes=True)
