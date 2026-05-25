import uuid
from sqlalchemy import Column, String, Boolean, DateTime, UUID, func
from sqlalchemy.dialects.postgresql import JSONB
from app.core.database import Base


class UserSubscription(Base):
    __tablename__ = "user_subscriptions"

    id = Column(UUID(as_uuid=True), primary_key=True, default=uuid.uuid4)
    email = Column(String, unique=True, nullable=False, index=True)
    is_active = Column(Boolean, default=True, nullable=False, index=True)
    
    # Store settings: e.g. {"min_impact": "HIGH", "countries": ["US", "EU"], "currencies": ["USD", "EUR"]}
    preferences = Column(JSONB, nullable=False, server_default='{"min_impact": "HIGH", "countries": []}')
    
    created_at = Column(DateTime, server_default=func.now(), nullable=False)
    updated_at = Column(DateTime, server_default=func.now(), onupdate=func.now(), nullable=False)
