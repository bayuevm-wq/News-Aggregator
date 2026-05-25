import hashlib
from abc import ABC, abstractmethod
from datetime import datetime
from typing import Any, Dict, List


class BaseScraper(ABC):
    @abstractmethod
    def scrape(self, *args, **kwargs) -> List[Dict[str, Any]]:
        """
        Executes scraping and returns a list of dictionaries representing the scraped data:
        [
            {
                "title": "CPI MoM",
                "country_code": "US",
                "currency": "USD",
                "event_time": datetime(...),
                "forecast": "0.3%",
                "previous": "0.2%",
                "actual": "0.4%",
                "impact_level": "HIGH",
                "source_url": "https://..."
            }
        ]
        """
        pass

    @staticmethod
    def generate_unique_hash(title: str, event_time: datetime, country_code: str) -> str:
        """
        Generates a stable unique hash (MD5) for an event to prevent duplicates.
        """
        time_str = event_time.strftime("%Y-%m-%d %H:%M:%S")
        raw_str = f"{title.strip().lower()}|{time_str}|{country_code.strip().upper()}"
        return hashlib.md5(raw_str.encode("utf-8")).hexdigest()
