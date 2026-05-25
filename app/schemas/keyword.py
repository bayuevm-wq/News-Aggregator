from datetime import datetime
from uuid import UUID
from pydantic import BaseModel, ConfigDict


class KeywordCreate(BaseModel):
    word: str
    category: str


class KeywordOut(BaseModel):
    id: UUID
    word: str
    category: str
    is_active: bool
    created_at: datetime

    model_config = ConfigDict(from_attributes=True)
