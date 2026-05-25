import uuid
from sqlalchemy import Column, String, DateTime, Text, Integer, UUID, func
from app.core.database import Base


class SchedulerLog(Base):
    __tablename__ = "scheduler_logs"

    id = Column(UUID(as_uuid=True), primary_key=True, default=uuid.uuid4)
    job_name = Column(String, nullable=False, index=True) # e.g. "economic_calendar_scrape", "news_scrape"
    
    # SUCCESS, RUNNING, FAILED
    status = Column(String, nullable=False, index=True)
    
    started_at = Column(DateTime, server_default=func.now(), nullable=False)
    completed_at = Column(DateTime, nullable=True)
    error_message = Column(Text, nullable=True)
    items_processed = Column(Integer, default=0, nullable=False)
