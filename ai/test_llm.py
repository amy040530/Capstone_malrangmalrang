import os
import time
from dotenv import load_dotenv
from google import genai
from google.genai import types

load_dotenv()
client = genai.Client(api_key=os.getenv("GEMINI_API_KEY"))

# 규칙 4(중복 방지), 규칙 5(복리후생·기업소개 제외) 반영 최종 프롬프트
system_prompt = """
너는 채용공고의 업무 특성을 분석하는 AI야.
아래 [채용공고 텍스트]의 주요 업무, 자격 요건, 우대 사항, 근무 조건을 읽고, 반드시 [허용된 태그 목록] 안에서만 해당하는 태그를 추출해 줘.

[허용된 태그 목록]
- WORK_DOC (문서 작성): 기획안, 보고서, 매뉴얼, 리포트, 제안서 작성
- WORK_REPEAT (반복 업무): 정해진 프로세스·매뉴얼에 따른 주기적/반복 작업
- WORK_DATA (데이터·수치 분석): 엑셀, SQL, Python, BI 툴 활용 숫자 집계·분석
- WORK_MONITOR (장시간 PC·모니터 작업): 내근하며 PC 화면 앞에서 처리하는 직무
- WORK_PLAN (기획·아이디어 도출): 새로운 전략, 캠페인, 서비스, 콘텐츠 구상
- WORK_PROBLEM (문제 해결·트러블슈팅): 장애, 오류, 이슈 원인 진단 및 프로세스 개선
- COMM_TEAM (유관부서 협업): 다른 팀·직군과 수시로 조율·소통
- COMM_PRESENT (잦은 발표·설득): 회의, PT, 워크숍, 세미나 발표 및 설득
- COMM_EXT (외부·고객 응대): 고객, 거래처, 파트너사, 민원인 직접 소통
- PACE_DEADLINE (마감 압박·일정 준수): 명확한 납기, 배포일, 마감 기한 준수
- PACE_DYNAMIC (돌발·다변화 업무): 예측 어려운 이슈·빠른 트렌드 즉시 대응
- PACE_OVERTIME (야근·높은 업무 강도): 성수기/마감 시 초과 근무 가능성 명시·암시
- ENV_OUTSIDE (외근·출장): 사무실 밖 현장, 거래처, 지사 방문 업무
- ENV_SHIFT (교대·주말 근무): 교대, 야간, 주말 근무 포함
- ENV_INDIV (독립·개인 업무 중심): 개인 담당 과제를 독립적으로 수행
- ENV_ENG (외국어·글로벌 소통): 비즈니스 영어 등 외국어 필수 소통/문서 작성

[규칙]
1. 반드시 위 목록에 있는 tag_id만 사용해. 목록에 없는 태그를 새로 지어내지 마.
2. 근거 문장은 반드시 [채용공고 텍스트]에 적힌 원문 그대로 인용해. 텍스트에 근거가 없으면 억지로 추측하지 말고 빼.
3. 결과는 아래 JSON 형식으로만 출력해.
{
  "extracted_tags": [
    {
      "tag_id": "태그ID",
      "tag_name": "태그명",
      "evidence": "공고 원문에서 그대로 복사한 근거 문장",
      "intensity": 1~5 사이의 숫자 (비중 추정)
    }
  ]
}
4. 동일한 tag_id는 JSON 배열에 단 한 번만 출력해. 근거 문장이 여러 개라면 가장 대표적인 1개만 고르거나, 하나의 항목 안에 묶어서 작성해.
5. '복리후생'(야간교통비, 석식 제공, 건강검진 등)과 단순 '기업 소개' 문구에서는 업무 특성 태그를 추출하지 마. 반드시 '주요 업무', '자격 요건', '우대 사항', '근무 조건(근무시간/형태)'에서만 근거를 찾아.
"""

# 여기에 테스트할 공고 본문(주요 업무 + 자격 요건 + 우대 사항 + 근무 조건)을 붙여넣기
sample_posting = """

"""

start = time.perf_counter()
response = client.models.generate_content(
    model="gemini-3.5-flash-lite",
    contents=sample_posting,
    config=types.GenerateContentConfig(
        system_instruction=system_prompt,
        response_mime_type="application/json",
        temperature=0.0,
    ),
)
elapsed = time.perf_counter() - start

print(f"=== 응답 시간: {elapsed:.2f}초 ===")
print(response.text)