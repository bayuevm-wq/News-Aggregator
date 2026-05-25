import uuid
from sqlalchemy import Column, String, DateTime, ForeignKey, UUID, func
from sqlalchemy.orm import relationship
from app.core.database import Base


class EconomicEvent(Base):
    __tablename__ = "economic_events"

    id = Column(UUID(as_uuid=True), primary_key=True, default=uuid.uuid4)
    title = Column(String, nullable=False, index=True)
    country_id = Column(UUID(as_uuid=True), ForeignKey("countries.id", ondelete="CASCADE"), nullable=False)
    currency = Column(String, nullable=False, index=True)
    event_time = Column(DateTime, nullable=False, index=True)
    
    # Store numerical metrics as strings to capture unit symbols (%, B, K, etc.)
    forecast = Column(String, nullable=True)
    previous = Column(String, nullable=True)
    actual = Column(String, nullable=True)
    
    # LOW, MEDIUM, HIGH, CRITICAL
    impact_level = Column(String, nullable=False, index=True)
    
    # Category of the report (e.g. "inflation", "gdp", "employment", "interest_rate")
    category = Column(String, nullable=True, index=True)
    
    central_bank = Column(String, nullable=True, index=True) # e.g. "FRB", "ECB"
    sector = Column(String, nullable=True) # e.g. "housing", "manufacturing"
    asset_class = Column(String, nullable=True) # e.g. "forex", "bonds"
    
    source_url = Column(String, nullable=True)
    
    # MD5 hash of (title + event_time + country_id) to avoid duplicates
    unique_hash = Column(String, unique=True, nullable=False, index=True)
    
    created_at = Column(DateTime, server_default=func.now(), nullable=False)
    updated_at = Column(DateTime, server_default=func.now(), onupdate=func.now(), nullable=False)

    country = relationship("Country", back_populates="events")
