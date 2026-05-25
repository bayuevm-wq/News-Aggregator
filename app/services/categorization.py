import re
from typing import Any, Dict


class EventCategorizationEngine:
    @staticmethod
    def categorize_event(title: str, country_code: str, existing_impact: str = "LOW") -> Dict[str, Any]:
        """
        Processes event attributes and applies heuristic rules to classify central bank association,
        economic sectors, primary affected asset classes, and normalized urgency impact levels.
        """
        title_lower = title.lower().strip()
        country_upper = country_code.upper().strip()

        # Initialize defaults
        category = "growth"
        central_bank = None
        sector = "economic_activity"
        asset_class = "forex"
        impact_level = existing_impact.upper()

        # 1. Determine Central Bank
        if "rate decision" in title_lower or "monetary policy" in title_lower or "interest rate" in title_lower or "fomc" in title_lower:
            category = "interest_rate"
            sector = "monetary_policy"
            asset_class = "fixed_income"
            
            if country_upper == "US":
                central_bank = "FRB (Federal Reserve)"
            elif country_upper == "EU":
                central_bank = "ECB (European Central Bank)"
            elif country_upper == "GB":
                central_bank = "BoE (Bank of England)"
            elif country_upper == "JP":
                central_bank = "BoJ (Bank of Japan)"
            elif country_upper == "CA":
                central_bank = "BoC (Bank of Canada)"
            elif country_upper == "AU":
                central_bank = "RBA (Reserve Bank of Australia)"
            else:
                central_bank = f"{country_upper} Central Bank"

        # 2. Sector Classification
        if any(x in title_lower for x in ["cpi", "ppi", "inflation", "hicp"]):
            category = "inflation"
            sector = "price_index"
            asset_class = "fixed_income"
        elif any(x in title_lower for x in ["unemployment", "payrolls", "employment", "jobless"]):
            category = "employment"
            sector = "labor_market"
            asset_class = "equities"
        elif "gdp" in title_lower:
            category = "gdp"
            sector = "economic_growth"
            asset_class = "equities"
        elif any(x in title_lower for x in ["pmi", "retail sales", "factory orders", "housing"]):
            category = "growth"
            sector = "business_activity"
            asset_class = "equities"

        # 3. Urgency Override for major releases
        major_releases = [
            "interest rate", "rate decision", "fomc statement",
            "cpi", "non-farm payrolls", "gdp"
        ]
        if any(x in title_lower for x in major_releases):
            if "interest rate" in title_lower or "rate decision" in title_lower or "fomc statement" in title_lower:
                impact_level = "CRITICAL"
            elif impact_level in ["LOW", "MEDIUM"]:
                impact_level = "HIGH"

        return {
            "category": category,
            "central_bank": central_bank,
            "sector": sector,
            "asset_class": asset_class,
            "impact_level": impact_level
        }


categorization_engine = EventCategorizationEngine()

