from datetime import datetime
from typing import List, Optional
from uuid import UUID
from pydantic import BaseModel, EmailStr, ConfigDict, Field


class SubscriptionPreferences(BaseModel):
    min_impact: str = Field(default="HIGH", description="LOW, MEDIUM, HIGH, or CRITICAL")
    countries: List[str] = Field(default_factory=list, description="List of country codes, e.g., ['US', 'EU']")
    currencies: List[str] = Field(default_factory=list, description="List of currency codes, e.g., ['USD', 'EUR']")


class SubscriptionCreate(BaseModel):
    email: EmailStr
    preferences: Optional[SubscriptionPreferences] = None


class SubscriptionOut(BaseModel):
    id: UUID
    email: EmailStr
    is_active: bool
    preferences: SubscriptionPreferences
    created_at: datetime
    updated_at: datetime

    model_config = ConfigDict(from_attributes=True)
