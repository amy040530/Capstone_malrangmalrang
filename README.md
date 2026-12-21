# 커리어 틴더 (Career Tinder)

> 좋아하는 건 몰라도 싫은 건 확실하니까

컴퓨터공학과 졸업프로젝트 15조 **말랑말랑**의 저장소입니다.
상황 카드를 스와이프해 "피하고 싶은 업무 조건"을 고르면, 그 조건을 최대한 피할 수 있는 직무 TOP 3를 추천합니다.
채용공고를 붙여넣으면 AI가 업무 특성을 뽑아 내 기피 조건과 얼마나 맞는지 보여줍니다.

## 팀

| 이름 | 파트 | 폴더 |
| --- | --- | --- |
| 김민혜 | 프론트엔드 | `frontend/` |
| 정재은 | 백엔드 | `backend/` |
| 도가영 | AI | `ai/` |

## 폴더 구조

```
Capstone_malrangmalrang/
├── frontend/   # React + TypeScript (반응형 웹)
├── backend/    # Spring Boot (Java 17), PostgreSQL
├── ai/         # FastAPI (Python), LLM API
├── docs/       # ERD, API 명세, 추천 계산식, 태그 목록 등 설계 문서
└── .github/    # PR 템플릿
```

각자 **자기 파트 폴더 안에서만** 작업하는 것을 기본으로 합니다.
다른 파트 폴더를 수정해야 하면 카톡으로 먼저 알려 주세요.

## 기술 스택

| 영역 | 기술 |
| --- | --- |
| 프론트엔드 | TypeScript, React |
| 백엔드 | Java 17, Spring Boot, Spring Security (JWT), JPA |
| AI | Python, FastAPI, LLM API |
| DB | PostgreSQL |

## 브랜치 규칙

`main` 브랜치에는 **직접 push하지 않습니다.** 작업은 항상 새 브랜치에서 하고, Pull Request(PR)로 합칩니다.

| 브랜치 | 용도 | 예시 |
| --- | --- | --- |
| `main` | 항상 실행 가능한 최신 코드 | |
| `feat/파트-기능` | 새 기능 개발 | `feat/be-login`, `feat/fe-swipe`, `feat/ai-tag-prompt` |
| `fix/파트-내용` | 버그 수정 | `fix/be-jwt-expire` |
| `docs/내용` | 문서 작업 | `docs/erd` |

파트 이름: `fe` (프론트엔드), `be` (백엔드), `ai` (AI)

### 작업 순서

1. `main`을 최신으로 받기: `git checkout main` → `git pull`
2. 새 브랜치 만들기: `git checkout -b feat/be-login`
3. 작업하고 커밋하기 (아래 커밋 규칙 참고)
4. GitHub에 올리기: `git push -u origin feat/be-login`
5. GitHub에서 **Pull Request** 만들기
6. 팀원 1명 이상이 확인하면 `main`에 합치기(Merge)
7. 합친 브랜치는 삭제

## 커밋 메시지 규칙

```
타입(파트): 무엇을 했는지 한 줄로
```

| 타입 | 언제 쓰나 |
| --- | --- |
| `feat` | 새 기능 추가 |
| `fix` | 버그 수정 |
| `docs` | 문서 수정 (README, 설계 문서) |
| `style` | 코드 동작은 그대로, 포맷·세미콜론 등만 수정 |
| `refactor` | 동작은 그대로, 코드 구조 개선 |
| `test` | 테스트 코드 추가·수정 |
| `chore` | 설정, 패키지, 빌드 등 기타 작업 |

예시:

```
feat(be): JWT 로그인 API 구현
feat(fe): 상황 카드 스와이프 화면 추가
fix(ai): 목록 밖 태그가 반환되는 문제 수정
docs: ERD 초안 추가
chore: 프로젝트 초기 구조 설정
```

## 주의할 것

- **비밀번호, API 키, DB 접속 정보는 절대 커밋하지 않습니다.** `.env`, `application-secret.yml` 같은 파일에 넣고, 이 파일들은 `.gitignore`로 제외돼 있습니다. 필요한 값은 카톡으로 따로 공유합니다.
- 실행 방법은 각 파트 폴더의 README에 적습니다.
