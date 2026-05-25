import json
import logging
import re
from datetime import date
from typing import Any, Dict, List
import google.generativeai as genai
from app.core.config import settings
from app.models.event import EconomicEvent
from app.models.news import NewsArticle

logger = logging.getLogger("summarizer_service")


class MacroSummarizerService:
    def __init__(self):
        self.api_key_configured = False
        if settings.GEMINI_API_KEY:
            try:
                genai.configure(api_key=settings.GEMINI_API_KEY)
                self.api_key_configured = True
                logger.info("Gemini AI API configured successfully.")
            except Exception as e:
                logger.error(f"Error configuring Gemini API: {e}")

    def generate_daily_summary(
        self, summary_date: date, events: List[EconomicEvent], news: List[NewsArticle]
    ) -> Dict[str, Any]:
        """
        Generates structured daily summary based on list of events and news articles.
        Uses Gemini if configured, otherwise falls back to a rule-based generator.
        """
        if not events and not news:
            return self._generate_empty_summary(summary_date)

        if self.api_key_configured:
            try:
                return self._generate_gemini_summary(summary_date, events, news)
            except Exception as e:
                logger.error(f"Gemini generation failed: {e}. Falling back to rule-based summary.")

        return self._generate_rule_based_summary(summary_date, events, news)

    def _generate_gemini_summary(
        self, summary_date: date, events: List[EconomicEvent], news: List[NewsArticle]
    ) -> Dict[str, Any]:
        # Formulate prompt from events and news
        events_str = ""
        for ev in events:
            actual = ev.actual if ev.actual else "Pending"
            forecast = ev.forecast if ev.forecast else "N/A"
            prev = ev.previous if ev.previous else "N/A"
            events_str += (
                f"- [{ev.country.code}] {ev.title} (Impact: {ev.impact_level}) | "
                f"Actual: {actual}, Forecast: {forecast}, Previous: {prev}\n"
            )

        news_str = ""
        for n in news:
            news_str += f"- [{n.source}] {n.title}: {n.content[:200]}...\n"

        prompt = f"""
You are a Senior Macroeconomic Strategist and Financial Analyst.
Analyze the following macroeconomic calendar events and news articles for {summary_date.strftime("%B %d, %Y")}:

MACROECONOMIC EVENTS:
{events_str if events_str else "No major economic events reported."}

NEWS DEVELOPMENTS:
{news_str if news_str else "No major news reports fetched."}

Based on this data, provide a comprehensive daily brief. You MUST return your response in raw JSON format matching this schema exactly:
{{
  "short_summary": "A concise 2-sentence summary of today's key macroeconomic story.",
  "detailed_summary": "A detailed analysis (2-3 paragraphs) outlining the key releases, data trends, and central bank developments.",
  "market_impact": "An evaluation of how this data affects Forex, bond yields, equities, and interest rate expectations.",
  "structured_json": {{
    "key_takeaways": ["Takeaway 1", "Takeaway 2"],
    "market_sentiment": "BULLISH/BEARISH/NEUTRAL",
    "key_metrics_table": [
      {{"event": "Event Name", "country": "US", "importance": "HIGH", "actual": "5.2%", "forecast": "5.1%", "deviancy": "Higher than forecast"}}
    ]
  }}
}}
Return ONLY the raw JSON document. Do not include markdown codeblocks like ```json.
"""
        model = genai.GenerativeModel("gemini-1.5-flash")
        response = model.generate_content(prompt)
        text_response = response.text.strip()
        
        # Clean markdown code blocks if the LLM wraps it
        if text_response.startswith("```"):
            # Remove start block
            text_response = re.sub(r"^```(?:json)?", "", text_response)
            # Remove end block
            text_response = re.sub(r"```$", "", text_response)
            text_response = text_response.strip()

        # Parse JSON
        parsed_data = json.loads(text_response)
        return {
            "summary_date": summary_date,
            "short_summary": parsed_data.get("short_summary", "No summary generated."),
            "detailed_summary": parsed_data.get("detailed_summary", "No detailed summary generated."),
            "market_impact": parsed_data.get("market_impact", "No market impact generated."),
            "structured_json": parsed_data.get("structured_json", {})
        }

    def _generate_rule_based_summary(
        self, summary_date: date, events: List[EconomicEvent], news: List[NewsArticle]
    ) -> Dict[str, Any]:
        """
        Rule-based algorithmic summarizer used in local development or if Gemini API fails/is unconfigured.
        """
        # Sort events by impact
        critical_or_high = [e for e in events if e.impact_level in ["CRITICAL", "HIGH"]]
        medium_or_low = [e for e in events if e.impact_level in ["MEDIUM", "LOW"]]
        
        takeaways = []
        key_metrics = []

        for ev in critical_or_high:
            act = ev.actual if ev.actual else "N/A"
            fc = ev.forecast if ev.forecast else "N/A"
            takeaways.append(f"High impact event: {ev.title} for {ev.country.code} was released with actual: {act} (Forecast: {fc}).")
            
            key_metrics.append({
                "event": ev.title,
                "country": ev.country.code,
                "importance": ev.impact_level,
                "actual": act,
                "forecast": fc,
                "deviancy": "Released" if ev.actual else "Pending"
            })

        if not takeaways:
            takeaways.append("No critical or high impact economic data releases today.")

        sentiment = "NEUTRAL"
        # Dummy sentiment heuristic
        cpi_highs = [e for e in critical_or_high if "cpi" in e.title.lower()]
        for cpi in cpi_highs:
            if cpi.actual and cpi.forecast:
                try:
                    act_num = float(cpi.actual.replace("%", ""))
                    fc_num = float(cpi.forecast.replace("%", ""))
                    if act_num > fc_num:
                        sentiment = "BEARISH" # Higher inflation -> Rate hikes -> Bearish for equities
                    else:
                        sentiment = "BULLISH"
                except Exception:
                    pass

        short_sum = f"Today's macro diary lists {len(events)} total releases. Markets processed key prints including {', '.join([e.title for e in critical_or_high[:2]]) if critical_or_high else 'minor indicators'}."
        
        detailed_sum = (
            f"During today's trading session on {summary_date.strftime('%Y-%m-%d')}, the calendar reported "
            f"{len(critical_or_high)} high-impact releases and {len(medium_or_low)} lower-impact indicators. "
            f"News channels published {len(news)} updates. "
        )
        if critical_or_high:
            detailed_sum += f"Active focus was dominated by releases in {', '.join(set([e.country.code for e in critical_or_high]))}."
        else:
            detailed_sum += "Market volume remained consolidated due to the lack of top-tier economic inputs."

        market_impact = (
            f"Based on today's releases, the overall short-term market bias sits at {sentiment}. "
            "High impact releases usually trigger volatility in the Forex major pairs (EUR/USD, GBP/USD, USD/JPY) "
            "and government bond auctions. Traders should monitor next-day follow-through sentiment."
        )

        structured_json = {
            "key_takeaways": takeaways,
            "market_sentiment": sentiment,
            "key_metrics_table": key_metrics
        }

        return {
            "summary_date": summary_date,
            "short_summary": short_sum,
            "detailed_summary": detailed_sum,
            "market_impact": market_impact,
            "structured_json": structured_json
        }

    def _generate_empty_summary(self, summary_date: date) -> Dict[str, Any]:
        return {
            "summary_date": summary_date,
            "short_summary": "No macroeconomic activity or news recorded today.",
            "detailed_summary": "The economic calendar and financial news feeds were empty for this period.",
            "market_impact": "No market volatility or asset class fluctuations expected due to lack of economic reports.",
            "structured_json": {
                "key_takeaways": ["Quiet economic calendar"],
                "market_sentiment": "NEUTRAL",
                "key_metrics_table": []
            }
        }


macro_summarizer = MacroSummarizerService()
