# Backend

- 담당: 정재은
- 기술: Java 17, Spring Boot 3.5, Spring Security (JWT), JPA, PostgreSQL (Supabase)

## 실행 방법

### 1. 바로 실행 (설치 없이, H2 메모리 DB)

IntelliJ에서 `CareerTinderApplication`을 실행하면 `local` 프로필로 켜진다.
서버를 끄면 데이터가 사라진다. 켤 때마다 태그 16개와 상황 카드 30장이 자동으로 들어간다.

- Swagger: http://localhost:8080/swagger-ui.html

### 2. Supabase(PostgreSQL)로 실행

IntelliJ 실행 설정(Run → Edit Configurations)의 **Environment variables**에 아래 값을 넣는다.
값은 코드나 GitHub에 올리지 않는다.

```
SPRING_PROFILES_ACTIVE=supabase
DB_URL=jdbc:postgresql://{Supabase 호스트}:5432/postgres?sslmode=require
DB_USERNAME={Supabase 사용자 이름}
DB_PASSWORD={Supabase 비밀번호}
JWT_SECRET={32자 이상 아무 문자열}
```

## 폴더 구조

```
src/main/java/com/malrang/careertinder
├── domain        # 기능별 코드 (엔티티, 저장소, 서비스, 컨트롤러)
│   ├── user      # 회원가입·로그인·내 정보
│   ├── tag       # 업무 특성 태그
│   ├── card      # 상황 카드
│   ├── job       # 직무, 직무별 태그 강도
│   ├── swipe     # 스와이프, 현재 기피도
│   ├── exploration  # 저장한 탐색 기록
│   └── posting   # 공고 분석
└── global        # 공통 설정 (보안, JWT, Swagger, 에러 처리, 초기 데이터)
```

## 지금 되는 API

| 메서드 | 주소 | 로그인 |
| --- | --- | --- |
| POST | `/api/auth/signup` | |
| POST | `/api/auth/login` | |
| POST | `/api/auth/reissue` | |
| POST | `/api/auth/logout` | 필요 |
| GET | `/api/users/me` | 필요 |
| PATCH | `/api/users/me` | 필요 |
| GET | `/api/cards` | 필요 |

## 남은 일

- [ ] 로그아웃 토큰 블랙리스트를 DB 또는 Redis로 옮기기 (지금은 메모리)
- [ ] 직무·직무 강도 초기 데이터 (`seed/jobs.sql`)
- [ ] 스와이프 API, 추천 API (3주차)
