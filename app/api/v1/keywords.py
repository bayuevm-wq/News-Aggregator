from typing import List
from uuid import UUID
from fastapi import APIRouter, Depends, HTTPException, status
from sqlalchemy.ext.asyncio import AsyncSession
from sqlalchemy.future import select
from app.core.database import get_db
from app.core.security import verify_admin_key
from app.models.keyword import Keyword
from app.schemas.news import KeywordOut
from app.schemas.keyword import KeywordCreate

router = APIRouter()


@router.get("", response_model=List[KeywordOut])
async def list_keywords(db: AsyncSession = Depends(get_db)):
    """
    Retrieves all registered macroeconomic keywords in the database.
    """
    stmt = select(Keyword).order_by(Keyword.word.asc())
    result = await db.execute(stmt)
    keywords = result.scalars().all()
    return keywords


@router.post("", response_model=KeywordOut, status_code=status.HTTP_201_CREATED)
async def create_keyword(
    payload: KeywordCreate,
    db: AsyncSession = Depends(get_db),
    api_key: str = Depends(verify_admin_key)
):
    """
    Registers a new search keyword for background news parsing.
    Requires header: X-API-Key: <ADMIN_API_KEY>
    """
    # Check if keyword already exists
    word_clean = payload.word.lower().strip()
    stmt = select(Keyword).where(Keyword.word == word_clean)
    result = await db.execute(stmt)
    existing = result.scalar_one_or_none()
    
    if existing:
        if not existing.is_active:
            existing.is_active = True
            existing.category = payload.category.lower().strip()
            await db.commit()
            await db.refresh(existing)
            return existing
        raise HTTPException(
            status_code=status.HTTP_400_BAD_REQUEST,
            detail=f"Keyword '{payload.word}' is already registered and active."
        )

    new_keyword = Keyword(
        word=word_clean,
        category=payload.category.lower().strip(),
        is_active=True
    )
    db.add(new_keyword)
    await db.commit()
    await db.refresh(new_keyword)
    return new_keyword


@router.delete("/{id}", status_code=status.HTTP_200_OK)
async def delete_keyword(
    id: UUID,
    db: AsyncSession = Depends(get_db),
    api_key: str = Depends(verify_admin_key)
):
    """
    Deactivates (soft-deletes) a registered search keyword.
    Requires header: X-API-Key: <ADMIN_API_KEY>
    """
    stmt = select(Keyword).where(Keyword.id == id)
    result = await db.execute(stmt)
    keyword = result.scalar_one_or_none()
    
    if not keyword:
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND,
            detail=f"Keyword with ID {id} not found"
        )
        
    if not keyword.is_active:
        return {"message": f"Keyword '{keyword.word}' is already inactive"}
        
    keyword.is_active = False
    await db.commit()
    return {"message": f"Successfully deactivated keyword '{keyword.word}'"}
