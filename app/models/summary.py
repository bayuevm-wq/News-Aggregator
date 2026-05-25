import uuid
from sqlalchemy import Column, Date, Text, DateTime, UUID, func
from sqlalchemy.dialects.postgresql import JSONB
from app.core.database import Base


class DailySummary(Base):
    __tablename__ = "daily_summaries"

    id = Column(UUID(as_uuid=True), primary_key=True, default=uuid.uuid4)
    summary_date = Column(Date, unique=True, nullable=False, index=True)
    short_summary = Column(Text, nullable=False)
    detailed_summary = Column(Text, nullable=False)
    market_impact = Column(Text, nullable=False)
    
    # Store dynamic structure such as lists of key releases, predictions, chart series, etc.
    structured_json = Column(JSONB, nullable=True)
    
    created_at = Column(DateTime, server_default=func.now(), nullable=False)
