from app.scrapers.base import BaseScraper
from app.scrapers.dailyfx import DailyFXNewsScraper
from app.scrapers.mock_scraper import MockEconomicScraper

__all__ = [
    "BaseScraper",
    "DailyFXNewsScraper",
    "MockEconomicScraper",
]
