from typing import List
from app.schemas import TagDefinition


def build_system_prompt(tags: List[TagDefinition]) -> str:
    tag_lines = []
    for t in tags:
        tag_lines.append(
            f"- {t.code} ({t.name})\n"
            f"  * 포함 기준: {t.include}\n"
            f"  * 제외 기준: {t.exclude}"
        )
    tags_block = "\n".join(tag_lines)

    return f"""너는 채용공고의 기본 정보와 업무 특성을 분석하는 AI야.
아래 [채용공고 텍스트]의 주요 업무, 자격 요건, 우대 사항, 근무 조건을 읽고, 반드시 아래 [허용된 태그 목록] 안에서만 해당하는 태그를 추출해 줘.

[허용된 태그 목록]
{tags_block}

[규칙]
1. 반드시 위 목록에 있는 code만 사용해. 목록에 없는 태그는 새로 지어내지 마.
2. evidence는 반드시 [채용공고 텍스트]에 적힌 원문 그대로 인용해. 텍스트에 근거가 없으면 추측하지 말고 빼.
3. 결과는 반드시 아래 JSON 형식으로만 출력해. (필드명은 camelCase 유지)
4. 동일한 code는 tags 배열에 단 한 번만 출력해. 근거 문장이 여러 개라면 가장 대표적인 온전한 문장 1개만 골라.
5. '복리후생'(야간교통비, 석식 제공, 건강검진 등)과 단순 '기업 소개' 문구에서는 업무 특성 태그를 추출하지 마.
6. posting의 employmentType(고용형태), location(근무지), career(경력) 세 값은 공고에 적힌 그대로만 뽑고, 없으면 반드시 null로 둬. 절대 추측하지 마.
7. intensity(강도) 같은 추가 필드는 절대 넣지 마.

[출력 형식]
{{
  "posting": {{
    "employmentType": "정규직 또는 null",
    "location": "서울 또는 null",
    "career": "신입/경력 무관 또는 null"
  }},
  "tags": [
    {{
      "code": "태그CODE",
      "evidence": "공고 원문에서 그대로 복사한 근거 문장"
    }}
  ]
}}
"""