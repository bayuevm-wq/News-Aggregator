from datetime import date, datetime
from typing import Optional
from fastapi import APIRouter, Depends, Query, HTTPException, status
from sqlalchemy.ext.asyncio import AsyncSession
from sqlalchemy.future import select
from app.core.database import get_db
from app.core.security import verify_admin_key
from app.models.summary import DailySummary
from app.schemas.summary import DailySummaryOut
from app.workers.tasks import generate_daily_summary_task

router = APIRouter()


@router.get("/daily", response_model=DailySummaryOut)
async def get_daily_summary(
    summary_date: Optional[date] = Query(None, description="Target date (defaults to today)"),
    db: AsyncSession = Depends(get_db)
):
    """
    Retrieves the compiled AI summary for a specific date (defaults to today's UTC date).
    """
    target_date = summary_date or datetime.utcnow().date()
    
    stmt = select(DailySummary).where(DailySummary.summary_date == target_date)
    result = await db.execute(stmt)
    summary = result.scalar_one_or_none()
    
    if not summary:
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND,
            detail=f"Daily summary not found for date {target_date}"
        )
    return summary


@router.post("/generate", status_code=status.HTTP_202_ACCEPTED)
async def trigger_summary_generation(
    summary_date: Optional[date] = Query(None, description="Target date to compile"),
    api_key: str = Depends(verify_admin_key)
):
    """
    Manually schedules a Celery worker to compile the daily summary for a date.
    Requires header: X-API-Key: <ADMIN_API_KEY>
    """
    target = summary_date or datetime.utcnow().date()
    target_str = target.strftime("%Y-%m-%d")
    
    task = generate_daily_summary_task.delay(target_str)
    return {
        "message": f"Daily summary generation scheduled for {target_str}",
        "task_id": task.id
    }
