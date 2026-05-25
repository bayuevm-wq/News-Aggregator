from datetime import date, datetime, time
from typing import List, Optional
from uuid import UUID
from fastapi import APIRouter, Depends, Query, HTTPException, status
from sqlalchemy.ext.asyncio import AsyncSession
from sqlalchemy.future import select
from sqlalchemy.orm import selectinload
from app.core.database import get_db
from app.core.security import verify_admin_key
from app.models.news import NewsArticle
from app.models.keyword import Keyword
from app.schemas.news import NewsArticleOut
from app.workers.tasks import scrape_news_feeds

router = APIRouter()


@router.get("", response_model=List[NewsArticleOut])
async def list_news(
    start_date: Optional[date] = Query(None, description="Start date (YYYY-MM-DD)"),
    end_date: Optional[date] = Query(None, description="End date (YYYY-MM-DD)"),
    keyword: Optional[str] = Query(None, description="Keyword word to match (e.g. CPI)"),
    sentiment: Optional[str] = Query(None, description="positive, negative, or neutral"),
    limit: int = Query(25, ge=1, le=100),
    offset: int = Query(0, ge=0),
    db: AsyncSession = Depends(get_db)
):
    """
    Retrieves global news articles with date filters, keyword tags, and sentiment matches.
    """
    stmt = select(NewsArticle).options(selectinload(NewsArticle.keywords))
    
    # Filters
    if start_date:
        start_dt = datetime.combine(start_date, time.min)
        stmt = stmt.where(NewsArticle.published_at >= start_dt)
    if end_date:
        end_dt = datetime.combine(end_date, time.max)
        stmt = stmt.where(NewsArticle.published_at <= end_dt)
        
    if sentiment:
        stmt = stmt.where(NewsArticle.sentiment == sentiment.lower())
        
    if keyword:
        # Join to keywords table and filter on the word field
        stmt = stmt.join(NewsArticle.keywords).where(Keyword.word == keyword.lower().strip())

    # Sort & Paginate
    stmt = stmt.order_by(NewsArticle.published_at.desc()).limit(limit).offset(offset)
    
    result = await db.execute(stmt)
    articles = result.scalars().all()
    return articles


@router.get("/{id}", response_model=NewsArticleOut)
async def get_news_article(id: UUID, db: AsyncSession = Depends(get_db)):
    """
    Retrieves details of a single news article.
    """
    stmt = select(NewsArticle).options(selectinload(NewsArticle.keywords)).where(NewsArticle.id == id)
    result = await db.execute(stmt)
    article = result.scalar_one_or_none()
    
    if not article:
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND,
            detail=f"News article with ID {id} not found"
        )
    return article


@router.post("/trigger-scrape", status_code=status.HTTP_202_ACCEPTED)
async def trigger_news_scrape(
    api_key: str = Depends(verify_admin_key)
):
    """
    Manually triggers news scraping worker tasks.
    Requires header: X-API-Key: <ADMIN_API_KEY>
    """
    task = scrape_news_feeds.delay()
    return {
        "message": "News scraping task successfully dispatched to workers",
        "task_id": task.id
    }

