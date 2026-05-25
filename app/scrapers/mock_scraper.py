import random
from datetime import datetime, timedelta
from typing import Any, Dict, List
from app.scrapers.base import BaseScraper


class MockEconomicScraper(BaseScraper):
    def scrape(self, *args, **kwargs) -> List[Dict[str, Any]]:
        """
        Generates simulated macroeconomic events for yesterday, today, and the next 2 days.
        """
        events_pool = [
            # US Events
            {
                "title": "Core CPI (MoM)",
                "country_code": "US",
                "currency": "USD",
                "impact_level": "HIGH",
                "category": "inflation",
                "forecast": "0.3%",
                "previous": "0.4%",
                "actual_choices": ["0.2%", "0.3%", "0.4%"],
                "source_url": "https://www.bls.gov/cpi/"
            },
            {
                "title": "Fed Interest Rate Decision",
                "country_code": "US",
                "currency": "USD",
                "impact_level": "CRITICAL",
                "category": "interest_rate",
                "forecast": "5.25%",
                "previous": "5.25%",
                "actual_choices": ["5.25%", "5.50%"],
                "source_url": "https://www.federalreserve.gov/"
            },
            {
                "title": "Non-Farm Payrolls",
                "country_code": "US",
                "currency": "USD",
                "impact_level": "HIGH",
                "category": "employment",
                "forecast": "180K",
                "previous": "165K",
                "actual_choices": ["150K", "175K", "210K"],
                "source_url": "https://www.bls.gov/ces/"
            },
            # EU Events
            {
                "title": "ECB Interest Rate Decision",
                "country_code": "EU",
                "currency": "EUR",
                "impact_level": "CRITICAL",
                "category": "interest_rate",
                "forecast": "4.00%",
                "previous": "4.00%",
                "actual_choices": ["3.75%", "4.00%"],
                "source_url": "https://www.ecb.europa.eu/"
            },
            {
                "title": "HICP Inflation Rate (YoY)",
                "country_code": "EU",
                "currency": "EUR",
                "impact_level": "HIGH",
                "category": "inflation",
                "forecast": "2.4%",
                "previous": "2.6%",
                "actual_choices": ["2.3%", "2.4%", "2.5%"],
                "source_url": "https://ec.europa.eu/eurostat"
            },
            # GB Events
            {
                "title": "BoE Interest Rate Decision",
                "country_code": "GB",
                "currency": "GBP",
                "impact_level": "CRITICAL",
                "category": "interest_rate",
                "forecast": "5.00%",
                "previous": "5.25%",
                "actual_choices": ["5.00%", "5.25%"],
                "source_url": "https://www.bankofengland.co.uk/"
            },
            {
                "title": "GDP Growth Rate (YoY)",
                "country_code": "GB",
                "currency": "GBP",
                "impact_level": "HIGH",
                "category": "gdp",
                "forecast": "0.1%",
                "previous": "-0.2%",
                "actual_choices": ["0.0%", "0.1%", "0.2%"],
                "source_url": "https://www.ons.gov.uk/"
            },
            # JP Events
            {
                "title": "BoJ Interest Rate Decision",
                "country_code": "JP",
                "currency": "JPY",
                "impact_level": "HIGH",
                "category": "interest_rate",
                "forecast": "0.10%",
                "previous": "0.00%",
                "actual_choices": ["0.00%", "0.10%"],
                "source_url": "https://www.boj.or.jp/"
            },
            # Low/Medium Impact Events
            {
                "title": "Existing Home Sales (MoM)",
                "country_code": "US",
                "currency": "USD",
                "impact_level": "LOW",
                "category": "growth",
                "forecast": "1.2%",
                "previous": "0.8%",
                "actual_choices": ["1.0%", "1.5%"],
                "source_url": "https://www.nar.realtor/"
            },
            {
                "title": "S&P Global Manufacturing PMI",
                "country_code": "EU",
                "currency": "EUR",
                "impact_level": "MEDIUM",
                "category": "growth",
                "forecast": "48.2",
                "previous": "47.8",
                "actual_choices": ["47.5", "48.0", "48.9"],
                "source_url": "https://www.spglobal.com/"
            }
        ]

        scraped_data = []
        base_time = datetime.utcnow()

        # Generate events for yesterday, today, and tomorrow
        days_to_generate = [-1, 0, 1, 2]

        for day in days_to_generate:
            # Pick a subset of events for each day
            day_events = random.sample(events_pool, k=random.randint(3, 5))
            
            for event in day_events:
                # Random time of day
                hour = random.randint(7, 18)
                minute = random.choice([0, 15, 30, 45])
                event_date = base_time.date() + timedelta(days=day)
                event_time = datetime(event_date.year, event_date.month, event_date.day, hour, minute)

                # Actual value is empty if event is in the future
                is_future = event_time > base_time
                actual_val = None if is_future else random.choice(event["actual_choices"])

                event_dict = {
                    "title": event["title"],
                    "country_code": event["country_code"],
                    "currency": event["currency"],
                    "event_time": event_time,
                    "forecast": event["forecast"],
                    "previous": event["previous"],
                    "actual": actual_val,
                    "impact_level": event["impact_level"],
                    "category": event["category"],
                    "source_url": event["source_url"]
                }
                scraped_data.append(event_dict)

        return scraped_data
