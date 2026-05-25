from celery import Celery
from celery.schedules import crontab
from app.core.config import settings

celery_app = Celery(
    "macro_aggregator",
    broker=settings.CELERY_BROKER_URL,
    backend=settings.CELERY_RESULT_BACKEND
)

celery_app.conf.update(
    task_serializer="json",
    accept_content=["json"],
    result_serializer="json",
    timezone="UTC",
    enable_utc=True,
    imports=["app.workers.tasks"],
)

# Configure Celery Beat schedules
celery_app.conf.beat_schedule = {
    # Scrape macroeconomic calendar events every X minutes
    "scrape-calendar-events-periodic": {
        "task": "app.workers.tasks.scrape_economic_calendar",
        "schedule": settings.SCRAPE_INTERVAL_MINUTES * 60.0,
    },
    # Scrape global financial news feeds every X minutes
    "scrape-news-feeds-periodic": {
        "task": "app.workers.tasks.scrape_news_feeds",
        "schedule": settings.SCRAPE_INTERVAL_MINUTES * 60.0,
    },
    # Auto-compile AI Daily Summary every night at 21:00 UTC
    "compile-daily-summary-cron": {
        "task": "app.workers.tasks.generate_daily_summary_task",
        "schedule": crontab(hour="21", minute="0"),
    },
    # Auto-dispatch daily briefings to subscribers every night at 22:00 UTC
    "dispatch-daily-briefings-cron": {
        "task": "app.workers.tasks.send_daily_briefing_task",
        "schedule": crontab(hour="22", minute="0"),
    },
}
