import logging
import xml.etree.ElementTree as ET
from datetime import datetime
from typing import Any, Dict, List
import httpx
from bs4 import BeautifulSoup
from app.scrapers.base import BaseScraper

logger = logging.getLogger("dailyfx_scraper")


class DailyFXNewsScraper(BaseScraper):
    """
    Scrapes macroeconomic news and calendar events from the DailyFX feeds.
    """
    RSS_FEED_URL = "https://www.dailyfx.com/feeds/forex-market-news"

    def scrape(self, *args, **kwargs) -> List[Dict[str, Any]]:
        """
        Fetches and parses the DailyFX Forex Market News RSS feed.
        Returns a list of parsed article dictionaries.
        """
        logger.info(f"Fetching DailyFX RSS Feed: {self.RSS_FEED_URL}")
        try:
            # Add browser headers to avoid simple bot blockers
            headers = {
                "User-Agent": (
                    "Mozilla/5.0 (Windows NT 10.0; Win64; x64) "
                    "AppleWebKit/537.36 (KHTML, like Gecko) "
                    "Chrome/124.0.0.0 Safari/537.36"
                ),
                "Accept": "application/xhtml+xml,application/xml;q=0.9,image/webp,*/*;q=0.8",
                "Accept-Language": "en-US,en;q=0.5"
            }
            response = httpx.get(self.RSS_FEED_URL, headers=headers, timeout=15.0)
            response.raise_for_status()
            
            # Parse XML feed
            root = ET.fromstring(response.content)
            channel = root.find("channel")
            if channel is None:
                logger.error("Invalid RSS format: channel element not found.")
                return []

            articles = []
            for item in channel.findall("item"):
                title = item.find("title")
                link = item.find("link")
                pub_date = item.find("pubDate")
                description = item.find("description")

                title_text = title.text.strip() if title is not None and title.text else "No Title"
                url_text = link.text.strip() if link is not None and link.text else ""
                
                # Parse pubDate (format: "Mon, 25 May 2026 15:30:00 GMT" or equivalent)
                published_dt = datetime.utcnow()
                if pub_date is not None and pub_date.text:
                    try:
                        # Attempt standard RFC 822 format parsing
                        published_dt = datetime.strptime(pub_date.text.strip()[:25], "%a, %d %b %Y %H:%M:%S")
                    except Exception as e:
                        logger.debug(f"Failed parsing pubdate string '{pub_date.text}': {e}. Using current time.")

                # Extract plain text content from RSS description using BeautifulSoup
                desc_html = description.text if description is not None and description.text else ""
                soup = BeautifulSoup(desc_html, "html.parser")
                content_text = soup.get_text().strip()

                articles.append({
                    "title": title_text,
                    "content": content_text,
                    "source": "DailyFX",
                    "url": url_text,
                    "published_at": published_dt
                })

            logger.info(f"Successfully scraped {len(articles)} articles from DailyFX RSS.")
            return articles

        except httpx.HTTPError as e:
            logger.error(f"HTTP error scraping DailyFX News: {e}")
        except Exception as e:
            logger.error(f"Unexpected error parsing DailyFX RSS feed: {e}")
        
        return []
