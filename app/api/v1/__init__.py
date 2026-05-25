from fastapi import APIRouter
from app.api.v1.events import router as events_router
from app.api.v1.news import router as news_router
from app.api.v1.summaries import router as summaries_router
from app.api.v1.subscriptions import router as subscriptions_router
from app.api.v1.keywords import router as keywords_router

v1_router = APIRouter()
v1_router.include_router(events_router, prefix="/events", tags=["events"])
v1_router.include_router(news_router, prefix="/news", tags=["news"])
v1_router.include_router(summaries_router, prefix="/summaries", tags=["summaries"])
v1_router.include_router(subscriptions_router, prefix="/subscriptions", tags=["subscriptions"])
v1_router.include_router(keywords_router, prefix="/keywords", tags=["keywords"])
