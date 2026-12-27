# API 목록 (초안)

- 담당: 정재은
- 상태: 초안 (12/27 태그 코드 반영). 방학 2주차에 Swagger(Springdoc)로 옮겨 확정
- 기본 주소: `/api`
- 인증: 로그인 후 받은 Access Token을 `Authorization: Bearer {토큰}` 헤더에 넣어 보낸다. 🔒 표시가 있는 API는 로그인이 필요하다.
- 데이터 형식: JSON, 필드 이름은 camelCase

## 전체 목록

| 기능 | 메서드 | 주소 | 🔒 | 설명 | 관련 TC |
| --- | --- | --- | --- | --- | --- |
| 회원 | POST | `/api/auth/signup` | | 회원가입 | |
| 회원 | POST | `/api/auth/login` | | 로그인, 토큰 발급 | |
| 회원 | POST | `/api/auth/reissue` | | Access Token 재발급 | |
| 회원 | POST | `/api/auth/logout` | 🔒 | 로그아웃 | |
| 회원 | GET | `/api/users/me` | 🔒 | 내 정보 | |
| 카드 (F1) | GET | `/api/cards` | 🔒 | 상황 카드 전체 목록 | |
| 카드 (F1, F5) | GET | `/api/swipes/me` | 🔒 | 내 스와이프 진행 상황 (이어 하기용) | TC-04 |
| 카드 (F1) | PUT | `/api/swipes/{cardId}` | 🔒 | 스와이프 저장 (다시 넘기면 덮어씀) | TC-01 ~ 03, TC-15 |
| 카드 (F1) | DELETE | `/api/swipes/me` | 🔒 | 처음부터 다시 하기 | |
| 추천 (F2) | GET | `/api/recommendations` | 🔒 | 소거 결과 프로필 + 직무 TOP 3 | TC-05 ~ 08, TC-16, TC-17 |
| 추천 (F4) | GET | `/api/recommendations/jobs/{jobId}` | 🔒 | 직무별 추천 근거 | TC-09 |
| 공고 (F3) | POST | `/api/postings/analyze` | 🔒 | 공고 분석 + 일치도 | TC-10 ~ 14, TC-16, TC-18 |
| 공고 (F3) | GET | `/api/postings` | 🔒 | 분석한 공고 목록 (일치도 순) | Should 후보 (A안) |
| 공고 (F3) | GET | `/api/postings/{postingId}` | 🔒 | 분석한 공고 다시 보기 | Should 후보 (A안) |
| 공고 (F3) | DELETE | `/api/postings/{postingId}` | 🔒 | 분석한 공고 삭제 | Should 후보 (A안) |

## 공통 에러 형식

```jsonc
{
  "code": "PROFILE_NOT_READY",
  "message": "먼저 상황 카드 스와이프를 완료해 주세요."
}
```

| HTTP | code | 언제 | 관련 TC |
| --- | --- | --- | --- |
| 400 | `INVALID_INPUT` | 요청 값이 형식에 맞지 않음 | |
| 400 | `POSTING_EMPTY` | 공고 텍스트가 비었거나 너무 짧음 (LLM 호출 안 함) | TC-12 |
| 400 | `POSTING_TOO_LONG` | 공고 텍스트가 5,000자 초과 (LLM 호출 안 함) | TC-18 |
| 401 | `UNAUTHORIZED` | 토큰 없음, 만료, 로그아웃된 토큰 | |
| 404 | `NOT_FOUND` | 없는 카드, 직무, 공고 | |
| 409 | `PROFILE_NOT_READY` | 카드 30장을 다 넘기지 않았는데 결과·공고 분석 요청 | TC-16 |
| 503 | `AI_UNAVAILABLE` | AI 서비스가 응답하지 않거나 오류 (스와이프 결과는 그대로 유지) | TC-13 |

## 상세

### 회원

**POST `/api/auth/signup`**

```jsonc
// 요청
{ "email": "user@example.com", "password": "password1234", "nickname": "원희" }
// 응답 201
{ "userId": 1 }
```

**POST `/api/auth/login`**

```jsonc
// 요청
{ "email": "user@example.com", "password": "password1234" }
// 응답 200
{ "accessToken": "...", "refreshToken": "..." }
```

**POST `/api/auth/reissue`**: `{ "refreshToken": "..." }` → `{ "accessToken": "...", "refreshToken": "..." }`

**POST `/api/auth/logout`**: 응답 204. 현재 Access Token을 블랙리스트에 넣는다.

**GET `/api/users/me`**: `{ "userId": 1, "email": "...", "nickname": "원희" }`

### 상황 카드와 스와이프 (F1, F5)

**GET `/api/cards`**

```jsonc
{
  "total": 30,
  "cards": [
    { "cardId": 1, "order": 1, "content": "마감 전주에는 매일 밤 9시까지 일하기", "tradeoffText": null },
    { "cardId": 2, "order": 2, "content": "야근이 잦지만", "tradeoffText": "프로젝트가 끝나면 2주 휴가" }
  ]
}
```

- 카드에 붙은 태그는 화면에 보여주지 않으므로 응답에 넣지 않는다.

**GET `/api/swipes/me`**: 다른 기기에서 이어 하기, 진행률 표시에 쓴다.

```jsonc
{
  "total": 30,
  "answered": 12,
  "completed": false,
  "swipes": [ { "cardId": 1, "direction": "LEFT" }, { "cardId": 2, "direction": "RIGHT" } ]
}
```

**PUT `/api/swipes/{cardId}`**

```jsonc
// 요청
{ "direction": "LEFT" }   // LEFT = 싫음, RIGHT = 견딜 만함 (✕ / ✓ 버튼도 같은 값)
// 응답 200
{ "answered": 13, "total": 30, "completed": false }
```

- 같은 카드를 다시 보내면 덮어쓴다. **뒤로가기(TC-15)는 프론트에서 이전 카드를 다시 보여주고, 사용자가 다시 넘기면 이 API를 다시 호출**하면 된다.
- 30장째를 저장해 `completed`가 `true`가 되면, 서버가 태그별 기피도를 계산해 프로필로 저장한다.

**DELETE `/api/swipes/me`**: 응답 204. 스와이프와 프로필을 모두 지운다.

### 추천 (F2, F4)

**GET `/api/recommendations`**: 30장을 다 넘기지 않았으면 `409 PROFILE_NOT_READY` (TC-16).

```jsonc
{
  "profile": {
    "leftCount": 25,
    "total": 30,
    "notice": "대부분 힘들다고 하셨어요. 그중 가장 덜 부담스러운 직무예요.",
    "avoidedTags": [
      { "tagCode": "COMM_PRESENT", "tagName": "잦은 발표·설득", "score": 1.0 },
      { "tagCode": "PACE_OVERTIME", "tagName": "야근·높은 업무 강도", "score": 0.33 }
    ]
  },
  "top3": [
    { "rank": 1, "jobId": 12, "jobName": "직무 다", "fitScore": 75 },
    { "rank": 2, "jobId": 3, "jobName": "직무 가", "fitScore": 58 },
    { "rank": 3, "jobId": 7, "jobName": "직무 나", "fitScore": 17 }
  ]
}
```

- `notice`: 왼쪽 80% 이상(TC-06)이나 0장(TC-07)일 때만 값이 있고, 아니면 `null`
- `avoidedTags`: 기피도가 0보다 큰 태그만, 높은 순
- 정렬과 동점 처리는 [추천 계산식](./recommendation.md) 4번 (TC-17)

**GET `/api/recommendations/jobs/{jobId}`**

```jsonc
{
  "jobId": 12,
  "jobName": "직무 다",
  "fitScore": 75,
  "avoidable": [ { "tagName": "잦은 발표·설득", "message": "싫다고 한 발표·설득이 거의 없는 직무예요" } ],
  "caution":   [ { "tagName": "야근·높은 업무 강도", "message": "야근이 자주 있는 편이니 확인해 보세요" } ],
  "unknown":   [],
  "sources":   [ { "tagName": "야근·높은 업무 강도", "source": "PUBLIC_DATA", "note": "출처 메모" } ]
}
```

### 공고 분석 (F3)

**POST `/api/postings/analyze`**

```jsonc
// 요청
{ "content": "채용공고 텍스트 ...", "title": "○○회사 데이터 분석" }   // title은 선택
// 응답 200
{
  "postingId": 5,
  "matchScore": 83,
  "tags": [
    { "tagCode": "PACE_OVERTIME", "tagName": "야근·높은 업무 강도", "evidence": "성수기/마감 시 집중 근무", "match": "MEDIUM", "bar": 67 },
    { "tagCode": "WORK_REPEAT", "tagName": "반복 업무", "evidence": "일일 지표 모니터링", "match": "HIGH", "bar": 100 }
  ]
}
```

처리 순서:

1. 프로필이 없으면 `409 PROFILE_NOT_READY` (TC-16)
2. 비었거나 너무 짧으면 `400 POSTING_EMPTY`, 5,000자를 넘으면 `400 POSTING_TOO_LONG`. **AI를 호출하지 않는다** (TC-12, TC-18)
3. AI 서비스에 분석 요청. 응답이 없거나 오류면 `503 AI_UNAVAILABLE` (TC-13)
4. 받은 태그 중 **`tags` 테이블에 없는 코드는 버린다** (TC-14)
5. 일치도 계산 후 저장하고 반환. 태그가 하나도 없으면 `matchScore`는 `null`, `tags`는 빈 배열

- `match`: `LOW`(기피도 0.5 이상) / `MEDIUM`(0 초과 0.5 미만) / `HIGH`(0)
- `bar`: 막대 그래프 길이 0 ~ 100

**GET `/api/postings`** (Should 후보): `[ { "postingId": 5, "title": "...", "matchScore": 83, "createdAt": "..." } ]` 일치도 높은 순

**GET `/api/postings/{postingId}`**: 분석 응답과 같은 형식 + `content`

## 백엔드 → AI 서비스 (내부 API, 가영 님과 합의 필요)

화면에서는 부르지 않고, 백엔드만 호출한다.

**POST `{AI 서비스 주소}/analyze`**

```jsonc
// 요청 (백엔드 → AI)
{
  "content": "채용공고 텍스트 ...",
  "tags": [
    {
      "code": "WORK_REPEAT",
      "name": "반복 업무",
      "include": "정해진 프로세스·매뉴얼에 따라 동일하거나 유사한 작업을 주기적으로 수행하는 경우",
      "exclude": "매번 새로운 전략을 짜는 기획, 비정형 문제 해결"
    }
    // ... 16개 전부
  ]
}
// 응답 (AI → 백엔드)
{
  "tags": [
    { "code": "PACE_OVERTIME", "evidence": "성수기/마감 시 집중 근무" }
  ]
}
```

- 태그 목록(포함·제외 기준까지)을 백엔드가 매번 보내면, 태그가 바뀌어도 AI 쪽 코드를 고칠 필요가 없다. Few-shot 예시(공고 문구 예시)는 프롬프트에 맞게 AI 쪽에서 관리할지 가영 님과 정한다.
- `evidence`는 공고 원문에 실제로 있는 문장이어야 한다. 백엔드에서 원문에 포함되는지 한 번 더 확인할지 정한다.
- 응답 시간 제한(타임아웃): 일단 **15초**로 두고 테스트 후 조정

## 정해야 할 것

- [ ] 공고 텍스트 "너무 짧음" 기준 (예: 50자 미만)
- [ ] 결과 API를 30장 완료 전에도 열어 줄지 (지금은 완료해야만 열림)
- [ ] AI 내부 API 형식 (가영 님과)
- [ ] 비밀번호 규칙 (길이, 영문·숫자 조합)
