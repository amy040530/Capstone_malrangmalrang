# ERD (초안)

- 담당: 정재은
- 상태: 초안 (12/27 태그 목록 16개 반영, 방학 2주차까지 확정)
- DB: PostgreSQL / ORM: JPA
- 계산 방식은 [추천 계산식](./recommendation.md) 참고

## 다이어그램

```mermaid
erDiagram
    users ||--o{ swipes : "스와이프한다"
    users ||--o{ user_tag_avoidances : "프로필"
    users ||--o{ posting_analyses : "공고를 분석한다"

    situation_cards ||--|{ card_tags : "묻는 태그"
    tags ||--o{ card_tags : ""
    situation_cards ||--o{ swipes : ""

    jobs ||--|{ job_tag_intensities : "업무 특성"
    tags ||--o{ job_tag_intensities : ""

    tags ||--o{ user_tag_avoidances : ""

    posting_analyses ||--o{ posting_analysis_tags : "추출된 태그"
    tags ||--o{ posting_analysis_tags : ""

    users {
        bigint id PK
        varchar email UK "로그인 아이디"
        varchar password "BCrypt 암호화"
        varchar nickname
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
        bigint card_id PK, FK
        bigint tag_id PK, FK
        int weight "보통 1, 대가 카드 2"
    }

    jobs {
        bigint id PK
        varchar name "예: 데이터 분석가"
        varchar category "직군"
        text description "직무 설명"
        boolean is_active "NULL 비율 초과 시 false"
    }

    job_tag_intensities {
        bigint job_id PK, FK
        bigint tag_id PK, FK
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
        bigint user_id PK, FK
        bigint tag_id PK, FK
        decimal score "기피도 0~1"
        timestamp updated_at
    }

    posting_analyses {
        bigint id PK
        bigint user_id FK
        varchar title "사용자가 붙인 이름, 선택"
        text content "공고 원문, 5000자 이하"
        int match_score "전체 일치도 0~100, 태그 없으면 NULL"
        timestamp created_at
    }

    posting_analysis_tags {
        bigint id PK
        bigint analysis_id FK
        bigint tag_id FK
        text evidence "근거 문장"
    }
```

## 테이블 설명

### 기준 데이터 (팀이 미리 넣는 데이터)

| 테이블 | 내용 | 비고 |
| --- | --- | --- |
| `tags` | 업무 특성 태그 16개 (카테고리 4개) | 초기 데이터: [`seed/tags.sql`](./seed/tags.sql). 원본은 가영 님 Google 시트이고, **시트의 `tag_id` = 이 테이블의 `code`**. AI가 공고에서 고를 수 있는 태그도 이 목록과 같음 |
| `situation_cards` | 상황 카드 30장 | 대가 카드는 `tradeoff_text`에 대가 문구를 넣음 |
| `card_tags` | 카드가 어떤 태그를 묻는지 | 카드 하나에 태그 여러 개 가능. 모든 태그는 카드 1장 이상에 붙어야 함 |
| `jobs` | 추천 대상 직무 20 ~ 30개 | |
| `job_tag_intensities` | 직무별 태그 강도 (0 ~ 3) | **NULL = 정보 없음.** 값마다 출처(`source`, `source_note`)를 남겨 근거를 보여줄 수 있게 함 |

### 사용자 데이터

| 테이블 | 내용 | 비고 |
| --- | --- | --- |
| `users` | 회원 | JWT 로그인. 모바일에서 만든 프로필을 PC에서 이어 쓰기 위함 |
| `swipes` | 카드별 스와이프 결과 | **(user_id, card_id) UNIQUE.** 같은 카드를 다시 넘기면 덮어씀 → 뒤로가기(TC-15)가 간단해짐 |
| `user_tag_avoidances` | 태그별 기피도 (= 소거 결과 프로필) | 30장을 다 넘기면 계산해서 저장. 공고 분석 때 그대로 꺼내 씀 |
| `posting_analyses` | 공고 분석 기록 | 분석할 때마다 1줄. A안 "분석한 공고 저장·비교 목록"을 하게 되면 이 테이블을 그대로 쓰면 됨 |
| `posting_analysis_tags` | 공고에서 뽑은 태그와 근거 문장 | 목록 안의 태그만 저장 (목록 밖은 저장 전에 버림, TC-14) |

## 설계 메모

- **프로필을 따로 저장하는 이유:** 스와이프 30개로 매번 다시 계산해도 빠르지만, 보고서에 "프로필로 저장"한다고 적었고 공고 분석 때도 같은 값을 써야 해서 저장해 둔다. 스와이프가 바뀌면 다시 계산한다.
- **스와이프 다시 하기:** 해당 사용자의 `swipes`와 `user_tag_avoidances`를 지우고 처음부터 시작한다.
- **추천 결과는 저장하지 않는다:** `user_tag_avoidances`와 `job_tag_intensities`만 있으면 언제든 같은 결과가 나온다 (TC-08).
- **로그인 토큰:** 리프레시 토큰, 로그아웃 토큰 블랙리스트 저장 방식은 구현하면서 정한다 (DB 테이블 또는 Redis).
- **enum 값:** `direction`(LEFT, RIGHT), `source`(PUBLIC_DATA, TEAM, AI), `category`(WORK, COMM, PACE, ENV)는 DB에는 문자열로, 자바에서는 enum으로 다룬다.

## 정해야 할 것

- [x] 태그 목록 확정 후 `tags` 초기 데이터 (`seed/tags.sql`)
- [ ] 태그가 바뀔 때 시트와 DB를 어떻게 맞출지 (지금은 시트 수정 → `tags.sql` 다시 만들기)
- [ ] 직무 분류(`category`)를 어떻게 나눌지
- [ ] 회원가입 때 이메일 외에 받을 정보가 있는지 (닉네임 등)
- [ ] 공고 원문(`content`)을 저장해도 되는지. 개인정보는 없지만, 저장하지 않으면 다시 보기 기능이 안 됨
