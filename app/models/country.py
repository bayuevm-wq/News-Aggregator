import uuid
from sqlalchemy import Column, String, UUID
from sqlalchemy.orm import relationship
from app.core.database import Base


class Country(Base):
    __tablename__ = "countries"

    id = Column(UUID(as_uuid=True), primary_key=True, default=uuid.uuid4)
    name = Column(String, unique=True, nullable=False, index=True)
    code = Column(String, unique=True, nullable=False, index=True) # e.g. "US", "EU"
    currency = Column(String, nullable=False, index=True) # e.g. "USD", "EUR"

    events = relationship("EconomicEvent", back_populates="country", cascade="all, delete-orphan")
