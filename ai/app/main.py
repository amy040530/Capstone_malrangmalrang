import asyncio
from fastapi import FastAPI, HTTPException
from fastapi.responses import JSONResponse
from app.schemas import AnalyzeRequest, AnalyzeResponse
from app.llm_service import extract_posting_and_tags
from app.validator import validate_response

app = FastAPI(title="MalrangMalrang AI Service")

LLM_TIMEOUT_SECONDS = 15.0


@app.get("/health")
def health_check():
    return {"status": "ok"}


@app.post("/analyze", response_model=AnalyzeResponse)
async def analyze_posting(req: AnalyzeRequest):
    content = req.content.strip()

    if not content:
        raise HTTPException(status_code=400, detail="채용공고 텍스트를 입력해 주세요.")
    if len(content) > 5000:
        raise HTTPException(status_code=400, detail="채용공고 텍스트는 5,000자 이내로 입력해 주세요.")
    if not req.tags:
        raise HTTPException(status_code=400, detail="tags 목록이 비어 있습니다.")

    try:
        # 동기 SDK 호출을 스레드로 감싸고 15초 타임아웃 적용
        raw_result = await asyncio.wait_for(
            asyncio.to_thread(extract_posting_and_tags, content, req.tags),
            timeout=LLM_TIMEOUT_SECONDS,
        )
        cleaned = validate_response(raw_result, req.tags, content)
        return cleaned

    except asyncio.TimeoutError:
        return JSONResponse(
            status_code=503,
            content={"error": "AI_UNAVAILABLE", "detail": "AI 응답 시간이 15초를 초과했습니다."},
        )
    except Exception as e:
        return JSONResponse(
            status_code=503,
            content={"error": "AI_UNAVAILABLE", "detail": f"AI 분석 중 오류 발생: {str(e)}"},
        )