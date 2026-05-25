import uuid
from sqlalchemy import Column, String, Text, Float, DateTime, Table, ForeignKey, UUID, func
from sqlalchemy.orm import relationship
from app.core.database import Base

# Many-to-many association table between NewsArticle and Keyword
news_keywords = Table(
    "news_keywords",
    Base.metadata,
    Column("news_id", UUID(as_uuid=True), ForeignKey("news_articles.id", ondelete="CASCADE"), primary_key=True),
    Column("keyword_id", UUID(as_uuid=True), ForeignKey("keywords.id", ondelete="CASCADE"), primary_key=True)
)


class NewsArticle(Base):
    __tablename__ = "news_articles"

    id = Column(UUID(as_uuid=True), primary_key=True, default=uuid.uuid4)
    title = Column(String, nullable=False, index=True)
    content = Column(Text, nullable=False)
    source = Column(String, nullable=False, index=True) # e.g. "Yahoo Finance", "Bloomberg"
    url = Column(String, unique=True, nullable=False, index=True)
    published_at = Column(DateTime, nullable=False, index=True)
    
    # Sentiment values
    sentiment = Column(String, nullable=True, index=True) # e.g. "positive", "negative", "neutral"
    sentiment_score = Column(Float, nullable=True) # e.g. -1.0 to +1.0
    
    summary = Column(Text, nullable=True)
    
    created_at = Column(DateTime, server_default=func.now(), nullable=False)

    # Relationships
    keywords = relationship("Keyword", secondary=news_keywords, back_populates="articles")
