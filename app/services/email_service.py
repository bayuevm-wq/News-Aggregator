import logging
import os
import smtplib
from datetime import date
from email.mime.multipart import MIMEMultipart
from email.mime.text import MIMEText
from typing import Any, Dict, List
from jinja2 import Environment, FileSystemLoader
from app.core.config import settings
from app.models.event import EconomicEvent

logger = logging.getLogger("email_service")


class EmailDeliveryService:
    def __init__(self):
        # Set template directory path
        template_dir = os.path.join(
            os.path.dirname(os.path.dirname(os.path.abspath(__file__))), "templates"
        )
        self.jinja_env = Environment(loader=FileSystemLoader(template_dir))

    def render_brief_html(
        self, summary_date: date, summary: Dict[str, Any], events: List[EconomicEvent], recipient_email: str
    ) -> str:
        """
        Loads and renders the daily_brief.html Jinja2 template with the day's reports.
        """
        try:
            template = self.jinja_env.get_template("daily_brief.html")
            
            # Formulate unsubscribe link
            # For local testing, we mock this URL pointing to our API server
            unsubscribe_link = f"http://localhost:8000{settings.API_V1_STR}/subscriptions?email={recipient_email}"
            
            date_str = summary_date.strftime("%B %d, %Y")
            
            return template.render(
                date_str=date_str,
                summary=summary,
                events=events,
                unsubscribe_link=unsubscribe_link
            )
        except Exception as e:
            logger.error(f"Failed to render email template: {e}")
            raise

    def send_daily_brief(
        self, recipient_email: str, summary_date: date, summary: Dict[str, Any], events: List[EconomicEvent]
    ) -> bool:
        """
        Compiles the HTML template and dispatches the email via SMTP to the recipient.
        """
        logger.info(f"Preparing daily macroeconomic brief email for: {recipient_email}")
        
        try:
            html_content = self.render_brief_html(summary_date, summary, events, recipient_email)
            
            # Setup MIME message
            msg = MIMEMultipart("alternative")
            msg["Subject"] = f"Daily Macroeconomic Briefing - {summary_date.strftime('%b %d, %Y')}"
            msg["From"] = f"{settings.SMTP_FROM_NAME} <{settings.SMTP_FROM_EMAIL}>"
            msg["To"] = recipient_email
            
            # Attach HTML part
            msg.attach(MIMEText(html_content, "html"))

            # Dispatch SMTP
            logger.info(f"Connecting to SMTP server at {settings.SMTP_HOST}:{settings.SMTP_PORT}")
            
            # Use SSL/TLS or Standard connection depending on port
            if settings.SMTP_PORT == 465:
                server = smtplib.SMTP_SSL(settings.SMTP_HOST, settings.SMTP_PORT, timeout=10)
            else:
                server = smtplib.SMTP(settings.SMTP_HOST, settings.SMTP_PORT, timeout=10)
                # Upgrade to TLS if available and supported
                if settings.SMTP_PORT == 587:
                    server.starttls()
            
            # Log in if auth variables are set
            if settings.SMTP_USER and settings.SMTP_PASSWORD:
                logger.info("Authenticating with SMTP server...")
                server.login(settings.SMTP_USER, settings.SMTP_PASSWORD)
                
            server.sendmail(settings.SMTP_FROM_EMAIL, [recipient_email], msg.as_string())
            server.quit()
            logger.info(f"Email successfully sent to {recipient_email}.")
            return True

        except smtplib.SMTPException as e:
            logger.error(f"SMTP error sending email to {recipient_email}: {e}")
        except Exception as e:
            logger.error(f"Unexpected error sending email to {recipient_email}: {e}")
            
        return False


email_service = EmailDeliveryService()
