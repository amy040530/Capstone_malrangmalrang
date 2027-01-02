from typing import List, Optional
from pydantic import BaseModel, Field


class TagDefinition(BaseModel):
    code: str
    name: str
    include: str
    exclude: str


class AnalyzeRequest(BaseModel):
    content: str = Field(..., description="채용공고 텍스트 원문")
    tags: List[TagDefinition] = Field(..., description="백엔드에서 전달하는 태그 목록(16개)")


class PostingInfo(BaseModel):
    employmentType: Optional[str] = None
    location: Optional[str] = None
    career: Optional[str] = None


class ExtractedTag(BaseModel):
    code: str
    evidence: str


class AnalyzeResponse(BaseModel):
    posting: PostingInfo
    tags: List[ExtractedTag]