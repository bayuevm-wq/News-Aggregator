import logging
from app.core.database import Base, sync_engine, get_sync_db
from app.models.country import Country
from app.models.keyword import Keyword

logging.basicConfig(level=logging.INFO)
logger = logging.getLogger("db_seeder")


def seed_database():
    logger.info("Initializing database tables...")
    # Creates tables in database if they do not exist
    Base.metadata.create_all(bind=sync_engine)
    logger.info("Database tables initialized.")

    # Seeding Countries
    default_countries = [
        {"name": "United States", "code": "US", "currency": "USD"},
        {"name": "Eurozone", "code": "EU", "currency": "EUR"},
        {"name": "United Kingdom", "code": "GB", "currency": "GBP"},
        {"name": "Japan", "code": "JP", "currency": "JPY"},
        {"name": "Canada", "code": "CA", "currency": "CAD"},
        {"name": "Australia", "code": "AU", "currency": "AUD"},
        {"name": "Switzerland", "code": "CH", "currency": "CHF"},
        {"name": "New Zealand", "code": "NZ", "currency": "NZD"},
    ]

    # Seeding Keywords
    default_keywords = [
        {"word": "cpi", "category": "inflation"},
        {"word": "inflation", "category": "inflation"},
        {"word": "federal reserve", "category": "central_bank"},
        {"word": "fomc", "category": "central_bank"},
        {"word": "ecb", "category": "central_bank"},
        {"word": "interest rate", "category": "central_bank"},
        {"word": "gdp", "category": "gdp"},
        {"word": "unemployment", "category": "employment"},
        {"word": "non-farm payrolls", "category": "employment"},
        {"word": "recession", "category": "growth"},
        {"word": "quantitative tightening", "category": "central_bank"},
        {"word": "quantitative easing", "category": "central_bank"},
        {"word": "ppi", "category": "inflation"},
        {"word": "retail sales", "category": "growth"},
    ]

    with get_sync_db() as db:
        # Seed Countries
        logger.info("Checking and seeding default countries...")
        countries_seeded = 0
        for c in default_countries:
            existing = db.query(Country).filter(Country.code == c["code"]).first()
            if not existing:
                country_obj = Country(name=c["name"], code=c["code"], currency=c["currency"])
                db.add(country_obj)
                countries_seeded += 1
        
        # Seed Keywords
        logger.info("Checking and seeding default keywords...")
        keywords_seeded = 0
        for k in default_keywords:
            # Match case insensitively or exact
            existing = db.query(Keyword).filter(Keyword.word == k["word"]).first()
            if not existing:
                keyword_obj = Keyword(word=k["word"], category=k["category"], is_active=True)
                db.add(keyword_obj)
                keywords_seeded += 1

        db.commit()
        logger.info(f"Seeding completed. Added {countries_seeded} countries and {keywords_seeded} keywords.")


if __name__ == "__main__":
    seed_database()
