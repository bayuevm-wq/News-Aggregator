from datetime import date, datetime, time
from typing import List, Optional
from uuid import UUID
from fastapi import APIRouter, Depends, Query, HTTPException, status
from sqlalchemy.ext.asyncio import AsyncSession
from sqlalchemy.future import select
from sqlalchemy.orm import selectinload
from app.core.database import get_db
from app.core.security import verify_admin_key
from app.models.event import EconomicEvent
from app.models.country import Country
from app.schemas.event import EconomicEventOut
from app.workers.tasks import scrape_economic_calendar

router = APIRouter()


@router.get("", response_model=List[EconomicEventOut])
async def list_events(
    start_date: Optional[date] = Query(None, description="Start date (YYYY-MM-DD)"),
    end_date: Optional[date] = Query(None, description="End date (YYYY-MM-DD)"),
    country: Optional[str] = Query(None, description="Country code (e.g. US, EU)"),
    impact_level: Optional[str] = Query(None, description="LOW, MEDIUM, HIGH, or CRITICAL"),
    category: Optional[str] = Query(None, description="Event category (e.g. inflation)"),
    limit: int = Query(50, ge=1, le=100),
    offset: int = Query(0, ge=0),
    db: AsyncSession = Depends(get_db)
):
    """
    Retrieves macroeconomic calendar events with date filters, country, impact level, and category.
    """
    stmt = select(EconomicEvent).options(selectinload(EconomicEvent.country))
    
    # Apply filters
    if start_date:
        start_dt = datetime.combine(start_date, time.min)
        stmt = stmt.where(EconomicEvent.event_time >= start_dt)
    if end_date:
        end_dt = datetime.combine(end_date, time.max)
        stmt = stmt.where(EconomicEvent.event_time <= end_dt)
        
    if country:
        stmt = stmt.join(EconomicEvent.country).where(Country.code == country.upper())
        
    if impact_level:
        stmt = stmt.where(EconomicEvent.impact_level == impact_level.upper())
        
    if category:
        stmt = stmt.where(EconomicEvent.category == category.lower())

    # Sort and paginate
    stmt = stmt.order_by(EconomicEvent.event_time.desc()).limit(limit).offset(offset)
    
    result = await db.execute(stmt)
    events = result.scalars().all()
    return events


@router.get("/{id}", response_model=EconomicEventOut)
async def get_event(id: UUID, db: AsyncSession = Depends(get_db)):
    """
    Retrieves details of a single macroeconomic event.
    """
    stmt = select(EconomicEvent).options(selectinload(EconomicEvent.country)).where(EconomicEvent.id == id)
    result = await db.execute(stmt)
    event = result.scalar_one_or_none()
    
    if not event:
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND,
            detail=f"Economic event with ID {id} not found"
        )
    return event


@router.post("/trigger-scrape", status_code=status.HTTP_202_ACCEPTED)
async def trigger_scrape(
    api_key: str = Depends(verify_admin_key)
):
    """
    Manually triggers the background Celery task to scrape the economic calendar.
    Requires header: X-API-Key: <ADMIN_API_KEY>
    """
    task = scrape_economic_calendar.delay()
    return {
        "message": "Economic calendar scraping task successfully dispatched to workers",
        "task_id": task.id
    }

