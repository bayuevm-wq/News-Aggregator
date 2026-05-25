from datetime import datetime
from typing import Optional
from uuid import UUID
from pydantic import BaseModel, ConfigDict


class CountryBase(BaseModel):
    name: str
    code: str
    currency: str


class CountryOut(CountryBase):
    id: UUID

    model_config = ConfigDict(from_attributes=True)


class EconomicEventBase(BaseModel):
    title: str
    currency: str
    event_time: datetime
    forecast: Optional[str] = None
    previous: Optional[str] = None
    actual: Optional[str] = None
    impact_level: str
    category: Optional[str] = None
    central_bank: Optional[str] = None
    sector: Optional[str] = None
    asset_class: Optional[str] = None
    source_url: Optional[str] = None


class EconomicEventOut(EconomicEventBase):
    id: UUID
    country: CountryOut
    created_at: datetime
    updated_at: datetime

    model_config = ConfigDict(from_attributes=True)

