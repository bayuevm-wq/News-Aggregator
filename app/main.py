import logging
from contextlib import asynccontextmanager
from datetime import datetime
from fastapi import FastAPI, Depends, status
from fastapi.middleware.cors import CORSMiddleware
from fastapi.responses import JSONResponse
from sqlalchemy.ext.asyncio import AsyncSession
from sqlalchemy.future import select
import redis
from app.core.config import settings
from app.core.logging import setup_logging
from app.core.database import get_db
from app.api.v1 import v1_router

# Setup structured logging
setup_logging()
logger = logging.getLogger("news_aggregator_main")


@asynccontextmanager
async def lifespan(app: FastAPI):
    # Startup actions
    logger.info(f"Starting up {settings.APP_NAME} in environment: {settings.ENV}")
    yield
    # Shutdown actions
    logger.info(f"Shutting down {settings.APP_NAME}")


app = FastAPI(
    title=settings.APP_NAME,
    description="Macroeconomic calendar scraping, keyword indexing, AI summarization, and email notifications system.",
    version="1.0.0",
    lifespan=lifespan,
    docs_url="/docs",
    redoc_url="/redoc"
)

# Configure CORS for dashboard integration
app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"], # Adapt in production
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

# Include API v1 routes
app.include_router(v1_router, prefix=settings.API_V1_STR)


@app.get("/health", tags=["system"])
async def health_check(db: AsyncSession = Depends(get_db)):
    """
    Checks the status of downstream PostgreSQL and Redis services.
    Returns 200 OK if both are connected, otherwise 503 Service Unavailable.
    """
    db_status = "healthy"
    redis_status = "healthy"
    
    # 1. Test PostgreSQL connection
    try:
        await db.execute(select(1))
    except Exception as e:
        db_status = f"unhealthy: {str(e)}"
        logger.error(f"Health check PostgreSQL connection failure: {e}")

    # 2. Test Redis connection
    try:
        r = redis.Redis.from_url(settings.REDIS_URL, socket_timeout=3)
        r.ping()
    except Exception as e:
        redis_status = f"unhealthy: {str(e)}"
        logger.error(f"Health check Redis connection failure: {e}")

    # Determine code
    is_healthy = db_status == "healthy" and redis_status == "healthy"
    status_code = status.HTTP_200_OK if is_healthy else status.HTTP_503_SERVICE_UNAVAILABLE

    return JSONResponse(
        status_code=status_code,
        content={
            "status": "healthy" if is_healthy else "unhealthy",
            "services": {
                "database": db_status,
                "redis": redis_status
            },
            "timestamp": datetime.utcnow().isoformat()
        }
    )
