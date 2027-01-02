import json
import os
from typing import List, Dict, Any
from dotenv import load_dotenv
from google import genai
from google.genai import types
from app.schemas import TagDefinition
from app.prompt import build_system_prompt

load_dotenv()

api_key = os.getenv("GEMINI_API_KEY")
if not api_key:
    raise ValueError(".env 파일에 GEMINI_API_KEY가 없습니다!")

client = genai.Client(api_key=api_key)
MODEL_NAME = "gemini-3.5-flash-lite"


def extract_posting_and_tags(content: str, tags: List[TagDefinition]) -> Dict[str, Any]:
    system_prompt = build_system_prompt(tags)
    user_content = f"[채용공고 텍스트]\n{content}"

    response = client.models.generate_content(
        model=MODEL_NAME,
        contents=user_content,
        config=types.GenerateContentConfig(
            system_instruction=system_prompt,
            response_mime_type="application/json",
            temperature=0.0,
        ),
    )

    return json.loads(response.text)