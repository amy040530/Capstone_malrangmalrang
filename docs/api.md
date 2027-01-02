# API 목록 (초안)

- 담당: 정재은
- 상태: 초안 (1/2 공고 URL 입력 반영). 방학 2주차에 Swagger(Springdoc)로 옮겨 확정
- 기본 주소: `/api`
- 인증: 로그인 후 받은 Access Token을 `Authorization: Bearer {토큰}` 헤더에 넣어 보낸다. 🔒 표시가 있는 API는 로그인이 필요하다.
- 데이터 형식: JSON, 필드 이름은 camelCase

## 전체 목록

| 기능 | 메서드 | 주소 | 🔒 | 설명 | 화면 | 관련 TC |
| --- | --- | --- | --- | --- | --- | --- |
| 회원 | POST | `/api/auth/signup` | | 회원가입 | 02 회원가입 | |
| 회원 | POST | `/api/auth/login` | | 로그인, 토큰 발급 | 01 로그인 | |
| 회원 | POST | `/api/auth/reissue` | | Access Token 재발급 | | |
| 회원 | POST | `/api/auth/logout` | 🔒 | 로그아웃 | 마이페이지 | |
| 회원 | GET | `/api/users/me` | 🔒 | 내 정보 | 마이페이지 | |
| 회원 | PATCH | `/api/users/me` | 🔒 | 내 정보 수정 (이름) | 마이페이지 | |
| 카드 (F1) | GET | `/api/cards` | 🔒 | 상황 카드 전체 목록 | 04 스와이프 | |
| 카드 (F1, F5) | GET | `/api/swipes/me` | 🔒 | 내 스와이프 진행 상황 (이어 하기용) | 04 스와이프 | TC-04 |
| 카드 (F1) | PUT | `/api/swipes/{cardId}` | 🔒 | 스와이프 저장 (다시 넘기면 덮어씀) | 04 스와이프 | TC-01 ~ 03, TC-15 |
| 카드 (F1) | DELETE | `/api/swipes/me` | 🔒 | 처음부터 다시 하기 | | |
| 추천 (F2) | GET | `/api/recommendations` | 🔒 | 현재 프로필 + 직무 TOP 3 | 05 TOP 3 | TC-05 ~ 08, TC-16, TC-17 |
| 추천 (F4) | GET | `/api/recommendations/jobs/{jobId}` | 🔒 | 직무별 추천 근거 | 06 추천 근거 | TC-09 |
| 탐색 기록 | POST | `/api/explorations` | 🔒 | 지금 결과 저장 ("이 직무 저장하기") | 05 TOP 3 | |
| 탐색 기록 | GET | `/api/explorations` | 🔒 | 저장한 탐색 기록 목록 (최근 저장순) | 10 저장, 03 홈 | |
| 탐색 기록 | GET | `/api/explorations/{explorationId}` | 🔒 | 저장한 결과 다시 보기 | 11 직무 탐색 기록 | |
| 탐색 기록 | GET | `/api/explorations/{explorationId}/jobs/{jobId}` | 🔒 | 저장한 결과의 추천 근거 | 06 추천 근거 | |
| 탐색 기록 | DELETE | `/api/explorations/{explorationId}` | 🔒 | 탐색 기록 삭제 | 11 직무 탐색 기록 | |
| 공고 (F3) | POST | `/api/postings/analyze` | 🔒 | 공고 분석 + 일치도 (본문 붙여넣기 또는 URL) | 07 → 08 | TC-10 ~ 14, TC-16, TC-18 |
| 공고 (F3) | PATCH | `/api/postings/{postingId}/save` | 🔒 | 분석 결과 저장 ("이 분석 저장하기") | 08 공고 분석 결과 | |
| 공고 (F3) | GET | `/api/postings` | 🔒 | 저장한 공고 분석 목록 | 12 공고 분석 기록 | |
| 공고 (F3) | GET | `/api/postings/{postingId}` | 🔒 | 저장한 공고 분석 다시 보기 | 08 공고 분석 결과 | |
| 공고 (F3) | DELETE | `/api/postings/{postingId}` | 🔒 | 공고 분석 삭제 | 12 공고 분석 기록 | |

## 공통 에러 형식

```jsonc
{
  "code": "PROFILE_NOT_READY",
  "message": "먼저 상황 카드 스와이프를 완료해 주세요."
}
```

| HTTP | code | 언제 | 관련 TC |
| --- | --- | --- | --- |
| 400 | `INVALID_INPUT` | 요청 값이 형식에 맞지 않음 (예: 비밀번호 8자 미만) | |
| 400 | `POSTING_EMPTY` | 공고 텍스트가 비었거나 너무 짧음 (LLM 호출 안 함) | TC-12 |
| 400 | `POSTING_TOO_LONG` | 공고 텍스트가 5,000자 초과 (LLM 호출 안 함) | TC-18 |
| 400 | `POSTING_URL_INVALID` | http/https가 아닌 주소, 내부 주소 | |
| 422 | `POSTING_URL_FAILED` | URL에서 공고 본문을 가져오지 못함 → 화면에서 붙여넣기 안내 | |
| 401 | `UNAUTHORIZED` | 토큰 없음, 만료, 로그아웃된 토큰 | |
| 401 | `LOGIN_FAILED` | 이메일 또는 비밀번호가 맞지 않음 | |
| 404 | `NOT_FOUND` | 없는 카드, 직무, 탐색 기록, 공고 | |
| 409 | `EMAIL_DUPLICATED` | 이미 가입된 이메일 | |
| 409 | `PROFILE_NOT_READY` | 카드 30장을 다 넘기지 않았는데 결과·저장·공고 분석 요청 | TC-16 |
| 503 | `AI_UNAVAILABLE` | AI 서비스가 응답하지 않거나 오류 (스와이프 결과는 그대로 유지) | TC-13 |

## 상세

### 회원

**POST `/api/auth/signup`**

```jsonc
// 요청
{ "name": "원희", "email": "user@example.com", "password": "password1234" }
// 응답 201
{ "userId": 1 }
```

- 비밀번호는 8자 이상. 비밀번호 확인 칸은 화면에서만 비교한다.

**POST `/api/auth/login`**

```jsonc
// 요청
{ "email": "user@example.com", "password": "password1234" }
// 응답 200
{ "accessToken": "...", "refreshToken": "..." }
```

**POST `/api/auth/reissue`**: `{ "refreshToken": "..." }` → `{ "accessToken": "...", "refreshToken": "..." }`

**POST `/api/auth/logout`**: 응답 204. 현재 Access Token을 블랙리스트에 넣는다.

**GET `/api/users/me`**: `{ "userId": 1, "email": "...", "name": "원희" }`

**PATCH `/api/users/me`**: `{ "name": "새 이름" }` → 응답 200, 바뀐 내 정보

### 상황 카드와 스와이프 (F1, F5)

**GET `/api/cards`**

```jsonc
{
  "total": 30,
  "cards": [
    { "cardId": 1, "order": 1, "category": "PACE", "content": "성수기 한두 달 동안은 매일 밤 10시까지 야근하기", "tradeoffText": "대신 비수기에는 정시 퇴근하고 휴가도 길게 쓸 수 있다" },
    { "cardId": 2, "order": 2, "category": "WORK", "content": "매주 월요일마다 지난주 업무 성과를 정리한 주간 보고서 작성하기", "tradeoffText": null }
  ]
}
```

- `category`: 카드 위 작은 라벨용 (WORK 업무 방식 / COMM 대인·소통 / PACE 업무 강도·일정 / ENV 근무 환경). 카드에 붙은 태그 자체는 보여주지 않는다.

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
{ "direction": "LEFT" }   // LEFT = 싫어요, RIGHT = 괜찮아요 (✕ / ✓ 버튼도 같은 값)
// 응답 200
{ "answered": 13, "total": 30, "completed": false }
```

- 같은 카드를 다시 보내면 덮어쓴다. **뒤로가기(TC-15)는 프론트에서 이전 카드를 다시 보여주고, 사용자가 다시 넘기면 이 API를 다시 호출**하면 된다.
- 30장째를 저장해 `completed`가 `true`가 되면, 서버가 태그별 기피도를 계산해 현재 프로필로 저장한다.

**DELETE `/api/swipes/me`**: 응답 204. 스와이프와 현재 프로필을 지운다. 저장한 탐색 기록은 남는다.

### 추천 (F2, F4)

**GET `/api/recommendations`**: 30장을 다 넘기지 않았으면 `409 PROFILE_NOT_READY` (TC-16).

```jsonc
{
  "profile": {
    "leftCount": 25,
    "total": 30,
    "notice": "대부분 힘들다고 하셨어요. 그중 가장 덜 부담스러운 직무예요.",
    "summary": "피하고 싶은 조건: 잦은 발표·설득, 야근·높은 업무 강도",
    "avoidedTags": [
      { "tagCode": "COMM_PRESENT", "tagName": "잦은 발표·설득", "score": 1.0 },
      { "tagCode": "PACE_OVERTIME", "tagName": "야근·높은 업무 강도", "score": 0.33 }
    ]
  },
  "overallScore": 50,
  "top3": [
    { "rank": 1, "jobId": 12, "jobName": "직무 다", "summary": "직무 한 줄 설명", "reason": "피할 수 있는 조건: 잦은 발표·설득", "fitScore": 75 },
    { "rank": 2, "jobId": 3, "jobName": "직무 가", "summary": "직무 한 줄 설명", "reason": "피할 수 있는 조건: 잦은 발표·설득", "fitScore": 58 },
    { "rank": 3, "jobId": 7, "jobName": "직무 나", "summary": "직무 한 줄 설명", "reason": "싫다고 한 조건이 비교적 적은 직무예요", "fitScore": 17 }
  ]
}
```

- `notice`: 왼쪽 80% 이상(TC-06)이나 0장(TC-07)일 때만 값이 있고, 아니면 `null`
- `summary`, `reason`, `overallScore` 만드는 규칙은 [추천 계산식](./recommendation.md) 9번
- `avoidedTags`: 기피도가 0보다 큰 태그만, 높은 순
- 정렬과 동점 처리는 [추천 계산식](./recommendation.md) 4번 (TC-17)

**GET `/api/recommendations/jobs/{jobId}`**

```jsonc
{
  "jobId": 12,
  "jobName": "직무 다",
  "summary": "직무 한 줄 설명",
  "fitScore": 75,
  "avoidable": [ { "tagName": "잦은 발표·설득", "message": "싫다고 한 발표·설득이 거의 없는 직무예요" } ],
  "caution":   [ { "tagName": "야근·높은 업무 강도", "message": "야근이 자주 있는 편이니 확인해 보세요" } ],
  "unknown":   [],
  "sources":   [ { "tagName": "야근·높은 업무 강도", "source": "PUBLIC_DATA", "note": "출처 메모" } ]
}
```

### 탐색 기록

**POST `/api/explorations`**: 요청 본문 없음. 서버가 현재 프로필로 TOP 3를 다시 계산해 그대로 저장한다. 프로필이 없으면 `409 PROFILE_NOT_READY`.

```jsonc
// 응답 201
{ "explorationId": 4, "savedAt": "2026-12-18T14:03:00" }
```

**GET `/api/explorations`**: 최근 저장순. 홈 화면의 "최근 탐색"은 이 목록의 첫 번째를 쓴다.

```jsonc
{
  "explorations": [
    {
      "explorationId": 4,
      "savedAt": "2026-12-18T14:03:00",
      "jobNames": ["서비스 기획자", "데이터 분석가", "UX 리서처"],
      "summary": "피하고 싶은 조건: 외근·출장, 교대·주말 근무",
      "overallScore": 92
    }
  ]
}
```

**GET `/api/explorations/{explorationId}`**: `GET /api/recommendations`와 같은 형식 + `explorationId`, `savedAt`. 저장 당시 값 그대로 보여준다.

**GET `/api/explorations/{explorationId}/jobs/{jobId}`**: `GET /api/recommendations/jobs/{jobId}`와 같은 형식. 저장 당시 기피도로 계산한다.

**DELETE `/api/explorations/{explorationId}`**: 응답 204

### 공고 분석 (F3)

**POST `/api/postings/analyze`**

```jsonc
// 요청
{
  "companyName": "브라이트랩",                          // 선택
  "jobTitle": "서비스 기획자 (신입)",                   // 선택
  "url": "https://www.example.com/recruit/12345",      // url과 content 중 하나는 필수
  "content": "채용공고 텍스트 ..."                      // 5,000자 이하
}
// 응답 200
{
  "postingId": 5,
  "posting": {
    "sourceUrl": "https://www.example.com/recruit/12345",
    "companyName": "브라이트랩",
    "jobTitle": "서비스 기획자 (신입)",
    "employmentType": "정규직",
    "location": "서울",
    "career": "신입/경력 무관"
  },
  "matchScore": 82,
  "message": "피하고 싶은 조건이 적은 공고예요.",
  "tags": [
    { "tagCode": "COMM_TEAM", "tagName": "유관부서 협업", "mentioned": true, "evidence": "유관 부서와 긴밀히 협업하며 일정을 조율합니다", "match": "HIGH", "label": "괜찮다고 한 조건", "bar": 100 },
    { "tagCode": "COMM_EXT", "tagName": "외부·고객 응대", "mentioned": true, "evidence": "고객 인터뷰 및 VOC 분석", "match": "HIGH", "label": "괜찮다고 한 조건", "bar": 67 },
    { "tagCode": "PACE_OVERTIME", "tagName": "야근·높은 업무 강도", "mentioned": false, "evidence": null, "match": "UNMENTIONED", "label": "추가 확인 필요", "bar": null }
  ],
  "interviewQuestions": [ "평균적인 야근 빈도는 어느 정도인가요?" ],
  "saved": false
}
```

처리 순서:

1. 프로필이 없으면 `409 PROFILE_NOT_READY` (TC-16)
2. **`content`가 있으면 `content`로 분석한다.** `content`가 없고 `url`만 있으면 URL에서 본문을 가져온다 (아래 "URL 입력" 참고)
   - 가져오기에 실패하면 `422 POSTING_URL_FAILED`. 화면은 "이 공고는 주소로 가져올 수 없어요. 공고 본문을 복사해서 붙여넣어 주세요."를 보여주고 붙여넣기 칸을 연다
3. 비었거나 너무 짧으면 `400 POSTING_EMPTY`, 5,000자를 넘으면 `400 POSTING_TOO_LONG`. **AI를 호출하지 않는다** (TC-12, TC-18)
3. AI 서비스에 분석 요청. 응답이 없거나 오류면 `503 AI_UNAVAILABLE` (TC-13)
4. 받은 태그 중 **`tags` 테이블에 없는 코드는 버린다** (TC-14)
5. 내가 싫어하는데(기피도 0.5 이상) 공고에 없는 태그를 `mentioned: false`로 추가하고, 그 태그의 면접 질문을 `interviewQuestions`에 넣는다
6. 일치도 계산 후 저장(`saved: false` 상태)하고 반환. 공고에서 찾은 태그가 하나도 없으면 `matchScore`는 `null`

- `sourceUrl`: 사용자가 URL을 넣었으면 그 주소 (응답의 `posting` 안에 포함, 없으면 `null`)
- `posting`: 회사·직무 이름은 사용자가 입력한 값. 고용 형태·지역·경력은 AI가 공고에 적힌 그대로 뽑은 값이고, 없으면 `null`
- `tags`의 `evidence`: **AI가 요약한 문장이 아니라 공고 원문에 있는 문장**이다. 화면의 행 설명 칸에 그대로 보여준다
- `match`: `LOW`(피하고 싶은 조건) / `HIGH`(괜찮다고 한 조건) / `UNMENTIONED`(추가 확인 필요). `match`·`label`·`message` 규칙은 [추천 계산식](./recommendation.md) 7번

**PATCH `/api/postings/{postingId}/save`**: 응답 200 `{ "postingId": 5, "saved": true, "savedAt": "..." }`

**GET `/api/postings`**: 저장한 것만, 최근 저장순

```jsonc
{
  "postings": [
    { "postingId": 5, "companyName": "브라이트랩", "jobTitle": "서비스 기획자 (신입)", "matchScore": 82, "savedAt": "..." }
  ]
}
```

**GET `/api/postings/{postingId}`**: 분석 응답과 같은 형식 + `content`. 저장 당시 결과 그대로 보여준다.

**DELETE `/api/postings/{postingId}`**: 응답 204

### URL 입력 (1/2 팀 결정: 되는 사이트만 가져오고, 실패하면 붙여넣기 안내)

- **범위:** 사용자가 넣은 URL 1건만 그때 한 번 가져온다. 가져온 페이지는 저장하거나 모으지 않고, 뽑은 본문 글자만 분석에 쓴다
- **가져오기 규칙**
  - `http`, `https` 주소만 허용. 내부 주소(`localhost`, `127.0.0.1`, `10.*`, `192.168.*` 등)는 `400 POSTING_URL_INVALID`
  - 응답 시간 10초, 크기 2MB까지. 넘으면 실패 처리
  - HTML에서 본문 글자만 뽑는다. 뽑은 글자가 너무 짧으면(예: 100자 미만) 실패로 본다 (이미지형 공고, 스크립트로 본문을 불러오는 페이지)
  - 뽑은 본문이 5,000자를 넘으면 앞 5,000자만 분석하고 화면에 "공고가 길어서 앞부분만 분석했어요"를 보여준다 (제안)
- **누가 가져올지:** 백엔드(자바, Jsoup) 또는 AI 서비스(파이썬) 중 가영 님과 정한다
- **일정:** 붙여넣기 분석이 먼저 완성된 뒤 7주차쯤 붙인다
- **보고서:** "채용공고는 크롤링하지 않고 사용자가 직접 붙여넣은 텍스트만 다룬다" → "채용공고는 사용자가 붙여넣은 텍스트 또는 사용자가 입력한 URL 1건에서 가져온 본문만 다루며, 여러 공고를 모으는 크롤링은 하지 않는다"로 수정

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
  "posting": { "employmentType": "정규직", "location": "서울", "career": "신입/경력 무관" },
  "tags": [
    { "code": "COMM_TEAM", "evidence": "유관 부서와 긴밀히 협업하며 일정을 조율합니다" }
  ]
}
```

- 태그 목록(포함·제외 기준까지)을 백엔드가 매번 보내면, 태그가 바뀌어도 AI 쪽 코드를 고칠 필요가 없다. Few-shot 예시(공고 문구 예시)는 프롬프트에 맞게 AI 쪽에서 관리할지 가영 님과 정한다.
- `posting`의 세 값은 **공고에 적힌 그대로**만 뽑고, 없으면 `null`. 추측하지 않는다.
- `evidence`는 공고 원문에 실제로 있는 문장이어야 한다. 백엔드에서 원문에 포함되는지 한 번 더 확인할지 정한다.
- 목표 응답 시간 5초, 타임아웃 **15초** (넘으면 `503 AI_UNAVAILABLE`)

## 정해야 할 것

- [ ] 공고 텍스트 "너무 짧음" 기준 (예: 50자 미만)
- [ ] 결과 API를 30장 완료 전에도 열어 줄지 (지금은 완료해야만 열림)
- [ ] AI 내부 API 형식 (가영 님과)
- [ ] URL 본문 가져오기를 백엔드와 AI 서비스 중 어디서 할지 (가영 님과)
- [ ] 비밀번호 규칙: 8자 이상 외에 영문·숫자 조합도 요구할지
