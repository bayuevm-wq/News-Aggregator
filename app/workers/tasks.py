import logging
from datetime import datetime, date
from typing import Optional
from sqlalchemy.orm import Session
from app.workers.celery_app import celery_app
from app.core.database import get_sync_db
from app.core.config import settings
from app.models.country import Country
from app.models.event import EconomicEvent
from app.models.news import NewsArticle
from app.models.keyword import Keyword
from app.models.summary import DailySummary
from app.models.subscription import UserSubscription
from app.models.log import SchedulerLog
from app.scrapers.mock_scraper import MockEconomicScraper
from app.scrapers.dailyfx import DailyFXNewsScraper
from app.services.categorization import categorization_engine
from app.services.keyword_extractor import keyword_extractor
from app.services.summarizer import macro_summarizer
from app.services.email_service import email_service

logger = logging.getLogger("celery_tasks")


@celery_app.task(name="app.workers.tasks.scrape_economic_calendar")
def scrape_economic_calendar() -> str:
    """
    Background job that runs periodic scraping of the macroeconomic calendar.
    """
    logger.info("Starting economic calendar scraping background job.")
    start_time = datetime.utcnow()
    
    # Register job log entry in database
    with get_sync_db() as db:
        log_entry = SchedulerLog(
            job_name="economic_calendar_scrape",
            status="RUNNING",
            started_at=start_time,
            items_processed=0
        )
        db.add(log_entry)
        db.commit()
        log_id = log_entry.id

    try:
        # 1. Scrape events
        # We currently use MockEconomicScraper by default.
        # This can be expanded to include other custom scrapers.
        scraper = MockEconomicScraper()
        raw_events = scraper.scrape()
        
        events_inserted = 0
        with get_sync_db() as db:
            for item in raw_events:
                # Find matching country in DB
                country = db.query(Country).filter(Country.code == item["country_code"]).first()
                if not country:
                    logger.warning(f"Country with code {item['country_code']} not found in DB. Skipping event.")
                    continue

                # Run Categorization Engine to populate categorizations
                meta = categorization_engine.categorize_event(
                    title=item["title"],
                    country_code=item["country_code"],
                    existing_impact=item["impact_level"]
                )

                # Compute unique hash
                uhash = scraper.generate_unique_hash(item["title"], item["event_time"], item["country_code"])

                # Check for duplicates
                existing = db.query(EconomicEvent).filter(EconomicEvent.unique_hash == uhash).first()
                if not existing:
                    event_obj = EconomicEvent(
                        title=item["title"],
                        country_id=country.id,
                        currency=item["currency"],
                        event_time=item["event_time"],
                        forecast=item.get("forecast"),
                        previous=item.get("previous"),
                        actual=item.get("actual"),
                        impact_level=meta["impact_level"],
                        category=meta["category"],
                        central_bank=meta["central_bank"],
                        sector=meta["sector"],
                        asset_class=meta["asset_class"],
                        source_url=item.get("source_url"),
                        unique_hash=uhash
                    )
                    db.add(event_obj)
                    events_inserted += 1
                else:
                    # Update actual value if it was previously empty and is now populated
                    if not existing.actual and item.get("actual"):
                        existing.actual = item["actual"]
                        existing.updated_at = datetime.utcnow()
                        events_inserted += 1

            db.commit()

        # Update log status
        with get_sync_db() as db:
            log_db = db.query(SchedulerLog).filter(SchedulerLog.id == log_id).first()
            if log_db:
                log_db.status = "SUCCESS"
                log_db.completed_at = datetime.utcnow()
                log_db.items_processed = events_inserted
                db.commit()

        logger.info(f"Economic calendar scraping job completed. Hydrated {events_inserted} items.")
        return f"Successfully inserted/updated {events_inserted} events."

    except Exception as e:
        logger.error(f"Error executing economic calendar scraping: {e}", exc_info=True)
        # Update log to FAILED
        with get_sync_db() as db:
            log_db = db.query(SchedulerLog).filter(SchedulerLog.id == log_id).first()
            if log_db:
                log_db.status = "FAILED"
                log_db.completed_at = datetime.utcnow()
                log_db.error_message = str(e)
                db.commit()
        raise e


@celery_app.task(name="app.workers.tasks.scrape_news_feeds")
def scrape_news_feeds() -> str:
    """
    Background job that runs periodic scraping of financial news feeds.
    """
    logger.info("Starting news feeds scraping background job.")
    start_time = datetime.utcnow()
    
    with get_sync_db() as db:
        log_entry = SchedulerLog(
            job_name="news_scrape",
            status="RUNNING",
            started_at=start_time,
            items_processed=0
        )
        db.add(log_entry)
        db.commit()
        log_id = log_entry.id

    try:
        scraper = DailyFXNewsScraper()
        scraped_news = scraper.scrape()
        
        news_inserted = 0
        with get_sync_db() as db:
            for item in scraped_news:
                # Check duplicate by URL
                existing = db.query(NewsArticle).filter(NewsArticle.url == item["url"]).first()
                if not existing:
                    # Clean and match keywords from DB
                    matched_kws = keyword_extractor.extract_keywords_from_text(
                        db=db,
                        text=f"{item['title']} {item['content']}"
                    )

                    # Quick Rule-Based Sentiment Heuristic
                    combined_text = f"{item['title']} {item['content']}".lower()
                    pos_words = ["growth", "expansion", "hike", "strong", "higher", "rebound", "bullish", "recovery"]
                    neg_words = ["recession", "drop", "cut", "weak", "lower", "slowdown", "bearish", "contraction"]
                    
                    pos_count = sum(1 for w in pos_words if w in combined_text)
                    neg_count = sum(1 for w in neg_words if w in combined_text)
                    
                    if pos_count > neg_count:
                        sentiment = "positive"
                        sentiment_score = min(1.0, 0.1 * (pos_count - neg_count))
                    elif neg_count > pos_count:
                        sentiment = "negative"
                        sentiment_score = max(-1.0, -0.1 * (neg_count - pos_count))
                    else:
                        sentiment = "neutral"
                        sentiment_score = 0.0

                    article = NewsArticle(
                        title=item["title"],
                        content=item["content"],
                        source=item["source"],
                        url=item["url"],
                        published_at=item["published_at"],
                        sentiment=sentiment,
                        sentiment_score=sentiment_score,
                        summary=item["content"][:250] + "..." if len(item["content"]) > 250 else item["content"]
                    )
                    
                    # Associate keyword relationships
                    if matched_kws:
                        article.keywords.extend(matched_kws)

                    db.add(article)
                    news_inserted += 1
            
            db.commit()

        # Update log status
        with get_sync_db() as db:
            log_db = db.query(SchedulerLog).filter(SchedulerLog.id == log_id).first()
            if log_db:
                log_db.status = "SUCCESS"
                log_db.completed_at = datetime.utcnow()
                log_db.items_processed = news_inserted
                db.commit()

        logger.info(f"News scraping job completed. Hydrated {news_inserted} articles.")
        return f"Successfully inserted {news_inserted} news articles."

    except Exception as e:
        logger.error(f"Error executing news feeds scraping: {e}", exc_info=True)
        with get_sync_db() as db:
            log_db = db.query(SchedulerLog).filter(SchedulerLog.id == log_id).first()
            if log_db:
                log_db.status = "FAILED"
                log_db.completed_at = datetime.utcnow()
                log_db.error_message = str(e)
                db.commit()
        raise e


@celery_app.task(name="app.workers.tasks.generate_daily_summary_task")
def generate_daily_summary_task(target_date_str: Optional[str] = None) -> str:
    """
    Compiles database macroeconomic news/releases into an AI daily summary.
    """
    start_time = datetime.utcnow()
    
    if target_date_str:
        summary_date = datetime.strptime(target_date_str, "%Y-%m-%d").date()
    else:
        summary_date = datetime.utcnow().date()

    logger.info(f"Starting daily summary compilation task for {summary_date}.")

    with get_sync_db() as db:
        log_entry = SchedulerLog(
            job_name=f"daily_summary_{summary_date}",
            status="RUNNING",
            started_at=start_time,
            items_processed=0
        )
        db.add(log_entry)
        db.commit()
        log_id = log_entry.id

    try:
        with get_sync_db() as db:
            # 1. Fetch today's economic events
            # Filter where event_time matches target date
            start_dt = datetime(summary_date.year, summary_date.month, summary_date.day, 0, 0, 0)
            end_dt = datetime(summary_date.year, summary_date.month, summary_date.day, 23, 59, 59)
            
            events = db.query(EconomicEvent).filter(
                EconomicEvent.event_time >= start_dt,
                EconomicEvent.event_time <= end_dt
            ).all()

            # 2. Fetch today's news articles
            news = db.query(NewsArticle).filter(
                NewsArticle.published_at >= start_dt,
                NewsArticle.published_at <= end_dt
            ).all()

            logger.info(f"Summarizing {len(events)} events and {len(news)} articles.")
            
            # Generate summary via service
            summary_dict = macro_summarizer.generate_daily_summary(summary_date, events, news)

            # Check if summary already exists for this date
            existing_summary = db.query(DailySummary).filter(DailySummary.summary_date == summary_date).first()
            if existing_summary:
                existing_summary.short_summary = summary_dict["short_summary"]
                existing_summary.detailed_summary = summary_dict["detailed_summary"]
                existing_summary.market_impact = summary_dict["market_impact"]
                existing_summary.structured_json = summary_dict["structured_json"]
            else:
                new_summary = DailySummary(
                    summary_date=summary_date,
                    short_summary=summary_dict["short_summary"],
                    detailed_summary=summary_dict["detailed_summary"],
                    market_impact=summary_dict["market_impact"],
                    structured_json=summary_dict["structured_json"]
                )
                db.add(new_summary)
            
            db.commit()

        # Update log
        with get_sync_db() as db:
            log_db = db.query(SchedulerLog).filter(SchedulerLog.id == log_id).first()
            if log_db:
                log_db.status = "SUCCESS"
                log_db.completed_at = datetime.utcnow()
                log_db.items_processed = 1
                db.commit()

        logger.info(f"Daily summary compiled successfully for {summary_date}.")
        return f"Daily summary generated for {summary_date}."

    except Exception as e:
        logger.error(f"Error compiling daily summary: {e}", exc_info=True)
        with get_sync_db() as db:
            log_db = db.query(SchedulerLog).filter(SchedulerLog.id == log_id).first()
            if log_db:
                log_db.status = "FAILED"
                log_db.completed_at = datetime.utcnow()
                log_db.error_message = str(e)
                db.commit()
        raise e


@celery_app.task(name="app.workers.tasks.send_daily_briefing_task")
def send_daily_briefing_task(target_date_str: Optional[str] = None) -> str:
    """
    Sends out daily newsletters to active email subscriptions containing the AI Daily Summary.
    """
    start_time = datetime.utcnow()
    
    if target_date_str:
        summary_date = datetime.strptime(target_date_str, "%Y-%m-%d").date()
    else:
        summary_date = datetime.utcnow().date()

    logger.info(f"Starting email distribution brief job for {summary_date}.")

    with get_sync_db() as db:
        log_entry = SchedulerLog(
            job_name=f"email_distribution_{summary_date}",
            status="RUNNING",
            started_at=start_time,
            items_processed=0
        )
        db.add(log_entry)
        db.commit()
        log_id = log_entry.id

    try:
        emails_sent = 0
        with get_sync_db() as db:
            # 1. Fetch the daily summary
            summary = db.query(DailySummary).filter(DailySummary.summary_date == summary_date).first()
            
            # If no summary exists, generate it first
            if not summary:
                logger.info(f"No summary found for {summary_date}. Compiling it now...")
                # Run the generation inline
                generate_daily_summary_task(summary_date.strftime("%Y-%m-%d"))
                summary = db.query(DailySummary).filter(DailySummary.summary_date == summary_date).first()

            # 2. Fetch all events to display in the email
            start_dt = datetime(summary_date.year, summary_date.month, summary_date.day, 0, 0, 0)
            end_dt = datetime(summary_date.year, summary_date.month, summary_date.day, 23, 59, 59)
            events = db.query(EconomicEvent).filter(
                EconomicEvent.event_time >= start_dt,
                EconomicEvent.event_time <= end_dt
            ).all()

            # 3. Fetch active subscribers
            subscribers = db.query(UserSubscription).filter(UserSubscription.is_active == True).all()

            if not summary:
                logger.warning(f"Could not retrieve or build summary for {summary_date}. Aborting email run.")
                raise Exception("Missing daily summary.")

            summary_data = {
                "short_summary": summary.short_summary,
                "detailed_summary": summary.detailed_summary,
                "market_impact": summary.market_impact,
                "structured_json": summary.structured_json
            }

            for sub in subscribers:
                # Apply preferences filter: e.g. min_impact
                pref = sub.preferences or {}
                min_impact = pref.get("min_impact", "LOW")
                impact_hierarchy = {"LOW": 0, "MEDIUM": 1, "HIGH": 2, "CRITICAL": 3}
                min_val = impact_hierarchy.get(min_impact, 0)

                filtered_events = []
                for ev in events:
                    ev_val = impact_hierarchy.get(ev.impact_level, 0)
                    if ev_val >= min_val:
                        # Check country filter
                        pref_countries = pref.get("countries", [])
                        if pref_countries and ev.country.code not in pref_countries:
                            continue
                        filtered_events.append(ev)

                # Send email
                status = email_service.send_daily_brief(
                    recipient_email=sub.email,
                    summary_date=summary_date,
                    summary=summary_data,
                    events=filtered_events
                )
                if status:
                    emails_sent += 1

            db.commit()

        # Update log
        with get_sync_db() as db:
            log_db = db.query(SchedulerLog).filter(SchedulerLog.id == log_id).first()
            if log_db:
                log_db.status = "SUCCESS"
                log_db.completed_at = datetime.utcnow()
                log_db.items_processed = emails_sent
                db.commit()

        logger.info(f"Email briefing dispatch completed. Successfully sent to {emails_sent} subscribers.")
        return f"Dispatched newsletter briefing to {emails_sent} accounts."

    except Exception as e:
        logger.error(f"Error dispatching email briefings: {e}", exc_info=True)
        with get_sync_db() as db:
            log_db = db.query(SchedulerLog).filter(SchedulerLog.id == log_id).first()
            if log_db:
                log_db.status = "FAILED"
                log_db.completed_at = datetime.utcnow()
                log_db.error_message = str(e)
                db.commit()
        raise e
