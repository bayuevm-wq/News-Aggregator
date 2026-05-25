import re
from typing import List, Set
from sqlalchemy.orm import Session
from app.models.keyword import Keyword


class KeywordExtractorService:
    @staticmethod
    def clean_text(text: str) -> str:
        """
        Cleans and normalizes raw text for keyword extraction.
        """
        if not text:
            return ""
        # Convert to lowercase and strip special characters except basic punctuation
        text = text.lower().strip()
        # Replace multiple spaces with a single space
        text = re.sub(r"\s+", " ", text)
        return text

    def extract_keywords_from_text(self, db: Session, text: str) -> List[Keyword]:
        """
        Scans normalized text for hits against active keywords in the DB.
        """
        if not text:
            return []

        cleaned_text = self.clean_text(text)
        
        # Load all active keywords from the database
        active_keywords = db.query(Keyword).filter(Keyword.is_active == True).all()
        matched_keywords = []

        for kw in active_keywords:
            word_lower = kw.word.lower().strip()
            
            # Use boundary matching for words to prevent partial matching (e.g. matching "cpi" in "recipient")
            # If the keyword contains multiple words (like "federal reserve"), we search directly
            if " " in word_lower:
                pattern = re.compile(rf"\b{re.escape(word_lower)}\b")
            else:
                pattern = re.compile(rf"\b{re.escape(word_lower)}\b")

            if pattern.search(cleaned_text):
                matched_keywords.append(kw)

        return matched_keywords


keyword_extractor = KeywordExtractorService()
