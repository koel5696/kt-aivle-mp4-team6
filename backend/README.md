# 작가의 산책 — Backend

Spring Boot 백엔드입니다. 서비스 소개, ERD, API 명세, 실행 방법은 [루트 README](../README.md)를 보세요.

## 빠른 실행

```bash
cp .env.example .env          # Windows PowerShell: Copy-Item .env.example .env
./gradlew bootRun             # Windows: .\gradlew.bat bootRun
```

- API: `http://localhost:8080`
- H2 콘솔: `http://localhost:8080/h2-console` (JDBC URL · 계정은 `.env` 값)
- 테스트 · 빌드: `./gradlew build` (PR에서 CI가 같은 명령을 실행)

## 패키지 구조

```
com.aivle.bookapp
├── BookappApplication.java
├── domain/                    # 엔티티 (Book, 이후 User · BookLike)
├── repository/                # JpaRepository (BookRepository …)
├── service/                   # 비즈니스 로직 (추가 예정)
├── controller/                # REST API (추가 예정)
├── dto/                       # 요청 · 응답 객체 (추가 예정)
└── global/                    # 모든 기능이 같이 쓰는 코드
    ├── config/                # WebConfig(CORS) · SecurityConfig · JpaConfig(@EnableJpaAuditing)
    ├── entity/                # BaseEntity — createdAt · updatedAt 자동 기록
    ├── exception/             # ErrorCode 인터페이스 · CommonErrorCode
    └── logging/               # RequestLoggingFilter — 요청마다 requestId를 로그에 붙임
```

## 환경변수 (`.env`)

| 변수 | 기본값 | 설명 |
|---|---|---|
| `DB_URL` | `jdbc:h2:file:./data/bookdb` | H2 파일 DB 위치 (`backend/data/`) |
| `DB_USERNAME` · `DB_PASSWORD` | `.env.example` 참고 | H2 계정. DB 파일을 처음 만들 때 계정으로 고정되므로, 바꾸면 `data/`를 지우고 다시 실행 |
| `FRONTEND_ORIGIN` | `http://localhost:5173` | CORS 허용 주소, 쉼표로 여러 개 |

- `.env`는 커밋하지 않습니다. 새 변수를 추가하면 `.env.example`도 같이 고칩니다.
- `.env`에 `KEY=`처럼 값을 비워 두면 기본값 대신 빈 값이 들어갑니다. 안 쓰는 변수는 줄을 지우세요.

## 규칙

- **응답**: 성공은 데이터를 그대로 반환합니다. JSON 필드 이름은 프론트와 같게(`coverImageUrl`, `createdAt` …) 맞춥니다.
- **오류**: Problem Details(`application/problem+json`) 형식이며 `code`를 추가로 담습니다. 도메인별 오류는 `ErrorCode`를 구현한 enum(예: `BookErrorCode`)으로 만듭니다.
- **날짜**: `Instant`(UTC). 엔티티는 `BaseEntity`를 상속하면 등록일 · 수정일이 자동으로 채워집니다.
- **트랜잭션**: Service 클래스에 `@Transactional(readOnly = true)`, 등록 · 수정 · 삭제 메서드에만 `@Transactional`.
- **DB 스키마**: `ddl-auto: update`라 엔티티를 고치면 테이블이 따라 바뀝니다. 컬럼 이름 · 타입을 바꾸다 꼬이면 `data/` 폴더를 지우고 다시 실행하세요.
- **보안**: 로그인 기능 전까지는 모든 요청을 허용합니다(`SecurityConfig`의 TODO). 로그인 완료 후 인증이 필요한 API를 막습니다.
