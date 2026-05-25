import uuid
from sqlalchemy import Column, String, Boolean, DateTime, UUID, func
from sqlalchemy.orm import relationship
from app.core.database import Base
from app.models.news import news_keywords


class Keyword(Base):
    __tablename__ = "keywords"

    id = Column(UUID(as_uuid=True), primary_key=True, default=uuid.uuid4)
    word = Column(String, unique=True, nullable=False, index=True) # e.g. "inflation", "non-farm payrolls"
    category = Column(String, nullable=False, index=True) # e.g. "inflation", "gdp"
    is_active = Column(Boolean, default=True, nullable=False)
    created_at = Column(DateTime, server_default=func.now(), nullable=False)

    # Relationships
    articles = relationship("NewsArticle", secondary=news_keywords, back_populates="keywords")
