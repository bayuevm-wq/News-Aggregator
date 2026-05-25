from fastapi import APIRouter, Depends, Query, HTTPException, status
from sqlalchemy.ext.asyncio import AsyncSession
from sqlalchemy.future import select
from app.core.database import get_db
from app.models.subscription import UserSubscription
from app.schemas.subscription import SubscriptionCreate, SubscriptionOut

router = APIRouter()


@router.post("", response_model=SubscriptionOut, status_code=status.HTTP_201_CREATED)
async def create_subscription(
    payload: SubscriptionCreate,
    db: AsyncSession = Depends(get_db)
):
    """
    Subscribes a new email address or reactivates/updates an existing subscription with custom notification preferences.
    """
    # Check if subscription already exists
    stmt = select(UserSubscription).where(UserSubscription.email == payload.email.lower().strip())
    result = await db.execute(stmt)
    existing = result.scalar_one_or_none()

    preferences_dict = payload.preferences.dict() if payload.preferences else {"min_impact": "HIGH", "countries": [], "currencies": []}

    if existing:
        existing.is_active = True
        existing.preferences = preferences_dict
        await db.commit()
        await db.refresh(existing)
        return existing

    new_sub = UserSubscription(
        email=payload.email.lower().strip(),
        is_active=True,
        preferences=preferences_dict
    )
    db.add(new_sub)
    await db.commit()
    await db.refresh(new_sub)
    return new_sub


@router.delete("", status_code=status.HTTP_200_OK)
async def unsubscribe(
    email: str = Query(..., description="Email address to unsubscribe"),
    db: AsyncSession = Depends(get_db)
):
    """
    Deactivates a subscription (soft-delete), stopping daily newsletters.
    """
    stmt = select(UserSubscription).where(UserSubscription.email == email.lower().strip())
    result = await db.execute(stmt)
    subscription = result.scalar_one_or_none()

    if not subscription:
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND,
            detail=f"Subscription for email '{email}' not found"
        )

    if not subscription.is_active:
        return {"message": f"Email '{email}' is already unsubscribed"}

    subscription.is_active = False
    await db.commit()
    return {
        "message": f"Successfully unsubscribed email '{email}' from daily briefing alerts."
    }

