from typing import Dict, List, Any
from app.schemas import TagDefinition


def validate_response(raw_data: Dict[str, Any], allowed_tags: List[TagDefinition], content: str) -> Dict[str, Any]:
    allowed_codes = {t.code for t in allowed_tags}

    # 1. posting 정제 (빈 문자열이나 "null" 문자열은 None으로 통일)
    raw_posting = raw_data.get("posting") or {}
    def clean_field(val: Any) -> Any:
        if val is None:
            return None
        text = str(val).strip()
        if not text or text.lower() == "null":
            return None
        return text

    posting = {
        "employmentType": clean_field(raw_posting.get("employmentType")),
        "location": clean_field(raw_posting.get("location")),
        "career": clean_field(raw_posting.get("career")),
    }

    # 2. tags 정제 (허용 목록 필터 + 중복 code 제거 + evidence 빈값 제거)
    seen = set()
    cleaned_tags = []
    for item in raw_data.get("tags") or []:
        code = item.get("code")
        evidence = str(item.get("evidence", "")).strip()

        if code not in allowed_codes:
            continue
        if code in seen:
            continue
        if not evidence:
            continue

        seen.add(code)
        cleaned_tags.append({
            "code": code,
            "evidence": evidence,
        })

    return {
        "posting": posting,
        "tags": cleaned_tags,
    }