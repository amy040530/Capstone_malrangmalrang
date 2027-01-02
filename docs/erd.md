# ERD (초안)

- 담당: 정재은
- 상태: 초안 (1/2 공고 URL 저장 칸 추가)
- DB: PostgreSQL / ORM: JPA
- 계산 방식은 [추천 계산식](./recommendation.md) 참고

## 다이어그램

```mermaid
erDiagram
    users ||--o{ swipes : "스와이프한다"
    users ||--o{ user_tag_avoidances : "현재 프로필"
    users ||--o{ explorations : "탐색 결과를 저장한다"
    users ||--o{ posting_analyses : "공고를 분석한다"

    situation_cards ||--|{ card_tags : "묻는 태그"
    tags ||--o{ card_tags : ""
    situation_cards ||--o{ swipes : ""

    jobs ||--|{ job_tag_intensities : "업무 특성"
    tags ||--o{ job_tag_intensities : ""

    tags ||--o{ user_tag_avoidances : ""

    explorations ||--|{ exploration_jobs : "저장된 TOP 3"
    jobs ||--o{ exploration_jobs : ""
    explorations ||--|{ exploration_avoidances : "저장 당시 기피도"
    tags ||--o{ exploration_avoidances : ""

    posting_analyses ||--o{ posting_analysis_tags : "태그별 결과"
    tags ||--o{ posting_analysis_tags : ""

    users {
        bigint id PK
        varchar email UK "로그인 아이디"
        varchar password "BCrypt 암호화, 8자 이상"
        varchar name "이름"
        timestamp created_at
    }

    tags {
        bigint id PK
        varchar code UK "시트의 tag_id, 예: WORK_REPEAT"
        varchar category "WORK, COMM, PACE, ENV"
        varchar name "화면 표시 이름, 예: 반복 업무"
        text include_criteria "정의 및 포함 기준"
        text exclude_criteria "제외·혼동 방지 기준"
        text example_phrases "공고 문구 예시, 구분자 |"
        varchar interview_question "공고에 없을 때 보여줄 면접 질문"
        int display_order
    }

    situation_cards {
        bigint id PK
        varchar content "카드 문장"
        varchar tradeoff_text "대가 문구, 없으면 NULL"
        int display_order "카드 순서"
        boolean is_active "사용 여부"
    }

    card_tags {
        bigint id PK
        bigint card_id FK "card_id와 tag_id 묶어서 UNIQUE"
        bigint tag_id FK
        int weight "보통 1, 대가 카드 2"
    }

    jobs {
        bigint id PK
        varchar name "예: 데이터 분석가"
        varchar category "직군"
        varchar summary "카드에 보여줄 한 줄 설명"
        boolean is_active "NULL 비율 초과 시 false"
    }

    job_tag_intensities {
        bigint id PK
        bigint job_id FK "job_id와 tag_id 묶어서 UNIQUE"
        bigint tag_id FK
        int intensity "0~3, NULL이면 정보 없음"
        varchar source "PUBLIC_DATA, TEAM, AI"
        varchar source_note "근거 출처 URL 또는 메모"
    }

    swipes {
        bigint id PK
        bigint user_id FK "user_id와 card_id 묶어서 UNIQUE"
        bigint card_id FK
        varchar direction "LEFT 또는 RIGHT"
        timestamp swiped_at
    }

    user_tag_avoidances {
        bigint id PK
        bigint user_id FK "user_id와 tag_id 묶어서 UNIQUE"
        bigint tag_id FK
        decimal score "기피도 0~1"
        timestamp updated_at
    }

    explorations {
        bigint id PK
        bigint user_id FK
        int overall_score "탐색 적합도, TOP 3 적합도 평균"
        varchar summary "피하고 싶은 조건 요약 문장"
        timestamp saved_at
    }

    exploration_jobs {
        bigint id PK
        bigint exploration_id FK "exploration_id와 ranking 묶어서 UNIQUE"
        int ranking "1~3"
        bigint job_id FK
        int fit_score "적합도 0~100"
        varchar reason "한 줄 추천 이유"
    }

    exploration_avoidances {
        bigint id PK
        bigint exploration_id FK "exploration_id와 tag_id 묶어서 UNIQUE"
        bigint tag_id FK
        decimal score "저장 당시 기피도 0~1"
    }

    posting_analyses {
        bigint id PK
        bigint user_id FK
        varchar company_name "사용자 입력, 선택"
        varchar job_title "사용자 입력, 선택"
        varchar source_url "사용자가 넣은 공고 URL, 없으면 NULL"
        varchar employment_type "AI 추출, 없으면 NULL"
        varchar location "AI 추출, 없으면 NULL"
        varchar career "AI 추출, 없으면 NULL"
        text content "공고 원문, 5000자 이하"
        int match_score "나와의 적합도 0~100, 태그 없으면 NULL"
        boolean is_saved "저장 버튼을 눌렀는지"
        timestamp created_at
        timestamp saved_at
    }

    posting_analysis_tags {
        bigint id PK
        bigint analysis_id FK
        bigint tag_id FK
        boolean mentioned "공고에 있음 true, 명시 없음 false"
        text evidence "근거 문장, 명시 없음이면 NULL"
        varchar match_level "LOW, HIGH, UNMENTIONED"
    }
```

## 테이블 설명

### 기준 데이터 (팀이 미리 넣는 데이터)

| 테이블 | 내용 | 비고 |
| --- | --- | --- |
| `tags` | 업무 특성 태그 16개 (카테고리 4개) | 초기 데이터: [`seed/tags.sql`](./seed/tags.sql). 원본은 가영 님 Google 시트이고, **시트의 `tag_id` = 이 테이블의 `code`**. `interview_question`은 공고 분석 결과의 "다음으로 확인해볼 것"에 쓰는 질문 |
| `situation_cards` | 상황 카드 30장 | 대가 카드는 `tradeoff_text`에 대가 문구를 넣음 |
| `card_tags` | 카드가 어떤 태그를 묻는지 | 카드 하나에 태그 여러 개 가능. 모든 태그는 카드 1장 이상에 붙어야 함 |
| `jobs` | 추천 대상 직무 20 ~ 30개 | `summary`는 TOP 3 카드의 한 줄 설명 (예: "서버·데이터 구조를 설계하는 직무") |
| `job_tag_intensities` | 직무별 태그 강도 (0 ~ 3) | **NULL = 정보 없음.** 값마다 출처(`source`, `source_note`)를 남겨 근거를 보여줄 수 있게 함 |

### 사용자 데이터

| 테이블 | 내용 | 비고 |
| --- | --- | --- |
| `users` | 회원 | 회원가입 화면 기준으로 이름·이메일·비밀번호. JWT 로그인 |
| `swipes` | 카드별 스와이프 결과 | **(user_id, card_id) UNIQUE.** 같은 카드를 다시 넘기면 덮어씀 → 뒤로가기(TC-15)가 간단해짐 |
| `user_tag_avoidances` | **현재** 태그별 기피도 (= 소거 결과 프로필) | 30장을 다 넘기면 계산해서 저장. 공고 분석 때 꺼내 씀 |
| `explorations` | 저장한 직무 탐색 기록 | **"이 직무 저장하기" 버튼을 누를 때만** 1줄 생김. 저장 화면의 "직무 탐색 기록" 목록 |
| `exploration_jobs` | 저장 당시의 TOP 3 | 순위, 직무, 적합도, 추천 이유를 그대로 복사해 둠 |
| `exploration_avoidances` | 저장 당시의 기피도 | 나중에 스와이프를 다시 해도, 예전 탐색 결과의 추천 근거를 그때 기준으로 다시 볼 수 있게 함 |
| `posting_analyses` | 공고 분석 기록 | 분석할 때마다 1줄 생기고, **"이 분석 저장하기"를 누르면 `is_saved = true`**. URL로 분석했으면 `source_url`에 주소를 남긴다. 저장 화면의 "공고 분석 내역"은 저장한 것만 보여줌 |
| `posting_analysis_tags` | 공고 분석 결과의 태그별 행 | 공고에서 찾은 태그(`mentioned = true`, 근거 문장 있음) + 내가 싫어하는데 공고에 없는 태그(`mentioned = false`)를 함께 저장. 저장한 분석을 나중에 열어도 그때 결과 그대로 보임 |

## 설계 메모

- **연결 테이블의 기본키:** 두 칸을 묶은 복합키 대신 `id`를 기본키로 두고, 두 칸 묶음에 UNIQUE를 걸었다. JPA 코드가 단순해지고 하는 일은 같다.
- **`ranking`:** `rank`는 일부 DB에서 예약어와 겹칠 수 있어서 `ranking`으로 썼다.
- **현재 프로필과 저장 기록을 나눈 이유:** `user_tag_avoidances`는 지금 내 상태(스와이프를 다시 하면 바뀜)이고, `explorations` 쪽은 저장한 순간의 사진이다. 그래서 탐색 기록을 열면 그때의 TOP 3와 추천 근거가 그대로 나온다.
- **스와이프 다시 하기:** 해당 사용자의 `swipes`와 `user_tag_avoidances`만 지운다. 저장한 탐색 기록은 남는다.
- **저장하지 않은 공고 분석:** 일단 저장해 두고 목록에서만 숨긴다(`is_saved = false`). 오래된 미저장 기록을 지울지는 나중에 정한다.
- **로그인 토큰:** 리프레시 토큰, 로그아웃 토큰 블랙리스트 저장 방식은 구현하면서 정한다 (DB 테이블 또는 Redis).
- **enum 값:** `direction`(LEFT, RIGHT), `source`(PUBLIC_DATA, TEAM, AI), `category`(WORK, COMM, PACE, ENV), `match_level`(LOW, HIGH, UNMENTIONED)은 DB에는 문자열로, 자바에서는 enum으로 다룬다.

## 정해야 할 것

- [x] 태그 목록 확정 후 `tags` 초기 데이터 (`seed/tags.sql`)
- [ ] 태그가 바뀔 때 시트와 DB를 어떻게 맞출지 (지금은 시트 수정 → `tags.sql` 다시 만들기)
- [ ] `interview_question` 16개 확정 (초안은 `tags.sql`에 있음, 가영 님 시트에 열 추가)
- [ ] 직무 분류(`category`)를 어떻게 나눌지
- [ ] 저장하지 않은 공고 분석을 언제 지울지
