from datetime import date, datetime
from typing import Any, Dict, Optional
from uuid import UUID
from pydantic import BaseModel, ConfigDict


class DailySummaryOut(BaseModel):
    id: UUID
    summary_date: date
    short_summary: str
    detailed_summary: str
    market_impact: str
    structured_json: Optional[Dict[str, Any]] = None
    created_at: datetime

    model_config = ConfigDict(from_attributes=True)
