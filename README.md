# 📚 작가의 산책 — AI 표지 생성 도서관리 시스템

> KT AIVLE School AI 트랙 02반 6조 · 미니프로젝트 4차(Frontend) + 5차(Backend)

## 📌 프로젝트 개요

도서를 등록·조회·수정·삭제하고, OpenAI GPT Image로 도서 내용에 어울리는 표지를 자동 생성하는 웹 서비스입니다.

- **4차**: React 화면 + json-server(Mock API)로 도서 CRUD와 AI 표지 생성 구현
- **5차**: json-server를 **Spring Boot + JPA + H2** 백엔드로 교체하고, 세션 로그인 · 권한 · 좋아요 · 마이페이지로 확장한 뒤 배포
- **배포 주소**: https://kt-aivle-mp4-team6.vercel.app (프론트 Vercel · 백엔드 Render)

<br>

## 👥 R&R (팀원 및 역할)

### 5차 (Backend)

| 이름 | 역할 | 담당 |
|---|---|---|
| 오승현 | 조장 · 백엔드 개발(1) | 과제 총괄, 저장소 관리, 백엔드 개발 |
| 윤민수 | PM · 발표 | 프로젝트 초기 설정, ERD · API 명세, README, 발표 |
| 김윤기 | 서기 · 통합 / 예외 처리 | 전역 예외 처리, 프론트 · 백엔드 통합 |
| 강태영 | 백엔드 개발(2) · PPT | 백엔드 개발, PPT 제작 |
| 박시온 | 백엔드 개발(3) · PPT | 백엔드 개발, PPT 제작 |
| 정유정 | AI / Frontend 연동 · PPT | 프론트 연동, OpenAI 표지 흐름, PPT 제작 |

<details>
<summary>4차 (Frontend) 역할</summary>

| 이름 | 역할 | 담당 |
|---|---|---|
| 오승현 | PM · 기획 (조장) | 과제 총괄, 요구사항 정의, 저장소 관리, 등록/수정 폼 |
| 정유정 | UI · 레이아웃 | 페이지 구조 설계, 라우팅, 공통 컴포넌트, PPT 제작 |
| 김윤기 | CRUD 연동 | json-server 세팅, 목록/상세/등록/수정/삭제 API 연동, 서기 |
| 강태영 | OpenAI 연동 | GPT Image API 호출, API Key UI, 표지 저장, PPT 제작 |
| 박시온 | 스타일링 · QA | CSS, 로딩/에러 상태 UI, E2E 테스트, 코드 리뷰 |
| 윤민수 | 발표 · 문서 | README 작성, UI 디자인 개선 · 코드 리팩토링, 데모 시연 |

</details>

<br>

## 🛠 기술 스택

| 구분 | 기술 |
|---|---|
| Frontend | React 19, Vite, React Router, fetch API |
| Backend | Java 17, Spring Boot 4.2, Spring MVC, Spring Data JPA, Spring Security(세션), Validation, Lombok |
| Database | H2 (로컬: 파일 모드 / 배포: 컨테이너 안 파일, 재시작 시 초기화) |
| AI | OpenAI API — GPT Image 2 표지 생성(프론트에서 직접 호출), 도서 추천 챗봇(Vercel 함수) |
| 협업 | GitHub (이슈 · PR 템플릿), GitHub Actions CI (프론트: lint → build / 백엔드: Gradle build · test) |
| 배포 | Vercel (프론트엔드 · 챗봇 함수), Render (백엔드, Docker) — `main` 머지 시 자동 배포 |

<br>

## 🏗 서비스 구성도

```
[React App :5173] ──fetch GET/POST/PATCH/DELETE (세션 쿠키)──▶ [Spring Boot :8080] ──JPA──▶ [H2 DB]
        │                                                    Controller → Service → Repository
        │
        └──fetch POST (API Key + prompt)──▶ [OpenAI GPT Image]
                 ◀── b64_json 응답 ──┘
        b64_json → Data URL 변환 → PATCH /books/{id} (coverImageUrl)
```

- OpenAI는 **프론트에서 직접 호출**하고, 백엔드는 생성된 표지(Data URL)를 저장만 합니다. 백엔드는 API Key를 다루지 않습니다.
- 프론트(5173)와 백엔드(8080)는 주소가 달라 **CORS**를 허용합니다 (`WebConfig`).

**배포 구성**
```
[브라우저] ──▶ https://kt-aivle-mp4-team6.vercel.app (Vercel)
                 ├─ /                → React 화면 (index.html)
                 ├─ /api/book-chat   → 챗봇 함수 (사용자가 입력한 API Key로 OpenAI 호출)
                 └─ /backend/*       → rewrite 프록시 ──▶ https://kt-aivle-mp4-team6.onrender.com (Render · Spring Boot · H2)
```
- 프론트는 `VITE_API_BASE=/backend`로 **같은 도메인**에 요청하고, Vercel이 Render로 넘겨 줍니다. 브라우저 입장에서는 같은 사이트라 `SameSite=Lax` 세션 쿠키가 그대로 전송됩니다.
- Render 무료 플랜이라 **15분 동안 요청이 없으면 서버가 잠들고**, 깨어나거나 백엔드가 다시 배포되면 H2 데이터가 초기화됩니다. 잠든 뒤 첫 요청은 30초~1분 정도 걸립니다.

<br>

## ✨ 주요 기능

### 핵심 기능 (필수)

#### 도서 목록 조회
- 등록된 도서를 책장 카드로 한눈에 확인
- 카드에 **표지 · 제목 · 저자 · 등록일 · 좋아요 수** 표시 (표지가 없으면 제목·저자가 적힌 기본 표지)
- 카드 클릭 시 상세 페이지로 이동

#### 도서 상세 조회
- **표지(없으면 기본 표지) · 제목 · 지은이 · 등록일 · 수정일(내용이 바뀐 경우만) · 책 소개** 표시
- `[커버 이미지 다운로드]` `[수정하기]` `[삭제]`와 **AI 표지 만들기** 패널 제공

#### 신규 도서 등록
- `[신규 등록]` 버튼 → 제목 · 저자 · 내용 입력 폼 + AI 표지 만들기 (표지는 선택, 나중에 상세 · 수정에서도 생성 가능)
- 제목·저자·내용이 비어 있으면 **"제목, 저자, 내용을 모두 입력하세요."** 안내 후 저장 막음
- 등록일 · 수정일은 서버가 자동 기록
- 저장하면 목록 페이지로 이동하고, 새 도서가 목록에 바로 추가됨

#### 도서 수정
- `[수정하기]` 클릭 시 기존 제목 · 저자 · 내용 · 표지가 폼에 자동으로 채워짐
- 바뀐 필드만 `PATCH`로 보내고, 저장 시 수정일 갱신
- 저장 완료 후 상세 페이지로 이동

#### 도서 삭제
- `[삭제]` 클릭 시 **"「제목」을(를) 삭제할까요?"** 확인창 표시
- 확인하면 목록에서 즉시 사라짐

#### AI 표지 이미지 생성
- 상세 · 등록 · 수정 화면의 **AI 표지 만들기**에서 OpenAI API Key 입력 (password 타입, 코드에 저장하지 않음)
- 제목 · 저자 · 내용을 키워드로 프롬프트를 구성해 GPT Image API를 호출하고, `b64_json`을 Data URL로 변환
- **상세 페이지**에서는 생성 즉시 `coverImageUrl`을 `PATCH`로 저장하고 화면에 바로 반영
- **등록 · 수정 폼**에서는 미리보기만 붙이고, 저장 버튼을 눌러야 반영됨 (저장하지 않고 나가면 새 표지는 사라짐)
- 표지를 다시 만들려면 `[AI 표지 다시 만들기]`

### 확장 기능 (5차)

| 기능 | 설명 | 상태 |
|---|---|---|
| 회원가입 · 로그인 · 로그아웃 | 이메일 · 비밀번호(BCrypt), Spring Security 세션 로그인. 로그인은 헤더의 로그인 창, 새로고침해도 로그인 유지 | 완료 |
| 권한 | 도서 등록·좋아요는 로그인한 회원만. 수정·삭제는 등록한 본인 또는 관리자만(아니면 `403`), 상세의 `editable`로 버튼 표시 여부 결정 | 완료 |
| 관리자 | 서버 시작 시 환경변수(`ADMIN_EMAIL`, `ADMIN_PASSWORD`)로 관리자 계정 자동 생성, 모든 도서 수정·삭제 가능 | 완료 |
| 좋아요 | 로그인한 회원만, 책마다 한 번씩 누르고 취소. 목록 카드 · 상세에 좋아요 수 표시 | 완료 |
| 내 정보 | 내 정보, 내가 등록한 책, 내가 좋아요한 책 (`/mypage`) | 완료 |
| AI 도서 챗봇 | 목록 화면에서 등록된 도서를 바탕으로 추천·질문 답변 (사용자 API Key 사용, Vercel 함수) | 완료 |
| 배포 | 프론트 Vercel + 백엔드 Render, Vercel 프록시로 세션 쿠키 유지 | 완료 |

### 공통 · 부가 기능

| 기능 | 설명 |
|---|---|
| 공통 레이아웃 | 헤더(로고) + 네비게이션(목록 / 신규 등록), 책 펼침 효과 켜기/끄기 |
| 생성 옵션 | 화질(Low / Medium / High / Auto) 선택, 생성 시 비용 발생 안내(토스트에 대략 비용 표시) |
| 표지 다운로드 | 상세 페이지에서 표지가 있는 도서의 `[커버 이미지 다운로드]` |
| 페이지네이션 | 목록을 페이지 단위로 나눠 표시 |
| 🔥 검색 · 필터 | 제목 또는 저자 검색, 표지 유무 필터 |
| 🔥 유효성 강화 | 길이 제한(제목 50 · 저자 20 · 내용 1000자) 및 입력 에러 메시지 표시 |

<br>

## 🗂 ERD (H2)

```
users 1 ──── N books        (회원이 도서를 등록)
users 1 ──── N book_likes N ──── 1 books   (회원이 도서에 좋아요)
```

| 테이블 | 컬럼 | 제약조건 |
|---|---|---|
| **users** | `id` BIGINT PK, `email` VARCHAR(50), `password` VARCHAR(100) — BCrypt, `name` VARCHAR(20), `role` ENUM(`USER`, `ADMIN`), `created_at`, `updated_at` (UTC) | `email` UNIQUE, 전부 NOT NULL. 회원가입은 서버에서 항상 `USER`로 저장 |
| **books** | `id` BIGINT PK, `user_id` FK(NULL 허용), `title` VARCHAR(50), `author` VARCHAR(20), `content` VARCHAR(1000), `cover_image_url` CLOB(NULL 허용, Data URL), `created_at`, `updated_at` | `user_id`·`cover_image_url` 외 NOT NULL. 등록자가 없는 도서는 관리자만 수정·삭제 |
| **book_likes** | `id` BIGINT PK, `user_id` FK, `book_id` FK, `created_at` | 전부 NOT NULL. `(user_id, book_id)` UNIQUE로 중복 좋아요 방지 |

- `cover_image_url`은 `@Column(columnDefinition = "TEXT")`로 지정했고, H2는 TEXT를 CLOB으로 만듭니다.
- 도서를 삭제하면 `BookService`가 그 도서의 좋아요를 먼저 지운 뒤 도서를 지웁니다 (`@Transactional`). 회원 탈퇴 기능은 없어 회원 삭제 규칙(`ON DELETE`)은 두지 않았습니다.
- 인덱스는 따로 지정하지 않았고, H2가 FK 컬럼과 UNIQUE 제약에 자동으로 만듭니다.

<br>

## 🔌 API 명세

- **Base URL**: 로컬 `http://localhost:8080` / 배포 `https://kt-aivle-mp4-team6.vercel.app/backend` (Vercel 프록시 → Render)
- **데이터 형식**: JSON (`Content-Type: application/json`)
- **인증**: 세션 로그인. 로그인하면 서버 세션에 회원 id(`LOGIN_USER_ID`)를 저장하고, 브라우저는 세션 쿠키(`JSESSIONID`)를 요청마다 함께 보낸다 (프론트 `credentials: 'include'`, 백엔드 CORS `allowCredentials(true)`)
- **성공 응답**: 데이터를 감싸지 않고 그대로 반환
- **실패 응답**: HTTP 상태 코드 + 오류 본문 `{ status, code, message }`
- **인증 필요 표시**: ❌ 누구나 / ⭕ 로그인한 회원만

### 1. 도서 (Book)

| No | 기능명 | Method | URL | 인증 필요 | 요청 파라미터 | 응답 | 비고 |
| --- | --- | --- | --- | --- | --- | --- | --- |
| B-01 | 도서 목록 조회 | GET | `/books` | ❌ | Query: `page`, `limit` (선택) | `200` 도서 배열 (요약: `id`, `title`, `author`, `coverImageUrl`, `likeCount`, `createdAt`) | `page` 없으면 **전체**를 최신순으로 반환 (프론트가 검색·정렬·페이지 처리). `page` 있으면 `limit`(기본 8)권씩, 1 미만이면 `400` |
| B-02 | 도서 상세 조회 | GET | `/books/{id}` | ❌ | Path: `id` | `200` 도서 객체 + `likeCount`, `liked`, `editable` | 없으면 `404`. `editable`은 수정·삭제 가능 여부(작성자 또는 관리자). 로그인 안 했으면 `liked`·`editable`은 `false` |
| B-03 | 도서 등록 | POST | `/books` | ⭕ | Body: `title`, `author`, `content`, `coverImageUrl`(선택) | `201` 저장된 도서 객체 | 로그인 안 했으면 `401`, `@Valid` 검증 실패 시 `400`. 등록일·수정일·등록 회원은 서버가 기록 |
| B-04 | 도서 수정 (부분) | PATCH | `/books/{id}` | ⭕ | Path: `id` / Body: 바꿀 필드만 (`title`, `author`, `content`, `coverImageUrl`) | `200` 수정된 도서 객체 | **null이 아닌 값만 반영.** 본인 책이 아니면 `403`(관리자는 허용), 없으면 `404`, 검증 실패 `400` |
| B-05 | 도서 삭제 | DELETE | `/books/{id}` | ⭕ | Path: `id` | `204` 본문 없음 | 본인 책이 아니면 `403`(관리자는 허용), 없으면 `404`. 좋아요도 함께 삭제 |

### 2. AI 표지 (Cover)

| No | 기능명 | Method | URL | 인증 필요 | 요청 파라미터 | 응답 | 비고 |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C-01 | AI 표지 저장 | PATCH | `/books/{id}` | ⭕ | Path: `id` / Body: `coverImageUrl` (Data URL) | `200` 수정된 도서 객체 | **B-04와 같은 API.** 별도 엔드포인트 없음. `data:image/(png\|jpeg\|webp);base64,...` 형식만, 최대 200만 자(약 2MB). 빈 값은 표지 없음 |
| C-02 | AI 표지 생성 | POST | OpenAI ¹ | API Key | Body: `model`, `prompt`, `n`, `size`, `quality`, `output_format` | `data[0].b64_json` | **프론트에서 직접 호출.** 백엔드는 API 키를 다루지 않음 |

¹ `https://api.openai.com/v1/images/generations` (API Key는 사용자가 화면에 입력)

### 3. 인증 (Auth)

| No | 기능명 | Method | URL | 인증 필요 | 요청 파라미터 | 응답 | 비고 |
| --- | --- | --- | --- | --- | --- | --- | --- |
| A-01 | 회원가입 | POST | `/auth/signup` | ❌ | Body: `email`, `password`, `passwordConfirm`, `name` | `201` 회원 정보 (`id`, `email`, `name`, `role`, `createdAt`) | 이메일 중복 시 `409`, 검증 실패·비밀번호 불일치 시 `400`. 비밀번호는 BCrypt 암호화 저장. `role`은 요청으로 받지 않고 항상 `USER` |
| A-02 | 로그인 | POST | `/auth/signin` | ❌ | Body: `email`, `password` | `200` 회원 정보 + 세션 쿠키 | 이메일이 없거나 비밀번호가 틀리면 같은 `401 LOGIN_FAILED` (가입 여부 노출 방지) |
| A-03 | 로그아웃 | POST | `/auth/signout` | ⭕ | - | `204` 본문 없음 | 세션 무효화, 쿠키 제거 |

### 4. 좋아요 (Like)

| No | 기능명 | Method | URL | 인증 필요 | 요청 파라미터 | 응답 | 비고 |
| --- | --- | --- | --- | --- | --- | --- | --- |
| L-01 | 좋아요 | POST | `/books/{id}/likes` | ⭕ | Path: `id` | `201` 본문 없음 | 책마다 한 번만. 이미 눌렀으면 `409`, 도서 없으면 `404` |
| L-02 | 좋아요 취소 | DELETE | `/books/{id}/likes` | ⭕ | Path: `id` | `204` 본문 없음 | 누른 적 없으면 `404` |

### 5. 내 정보 (User)

| No | 기능명 | Method | URL | 인증 필요 | 요청 파라미터 | 응답 | 비고 |
| --- | --- | --- | --- | --- | --- | --- | --- |
| U-01 | 로그인한 사용자 정보 | GET | `/users/me` | ⭕ | - | `200` `id`, `email`, `name`, `role`, `createdAt` | 로그인 안 했으면 `401`. 새로고침 후 로그인 상태 확인용 |
| U-02 | 내가 등록한 도서 | GET | `/users/me/books` | ⭕ | - | `200` 도서 배열 (B-01과 같은 요약 형식) | 최신 등록순 |
| U-03 | 내가 좋아요한 도서 | GET | `/users/me/liked-books` | ⭕ | - | `200` 도서 배열 (B-01과 같은 요약 형식) | 최근 좋아요순 |

### 6. 오류 응답

| 상황 | 상태 코드 | code | message 예시 |
| --- | --- | --- | --- |
| 입력값 검증 실패 · 비밀번호 확인 불일치 | `400` | `INVALID_INPUT` | 입력값을 다시 확인해 주세요. (검증 실패는 첫 번째 필드의 메시지) |
| JSON 형식 오류 | `400` | `INVALID_JSON` | 요청 형식이 올바르지 않아요. |
| 로그인 필요 / 로그인 실패 | `401` | `UNAUTHORIZED`/`LOGIN_FAILED`| 로그인이 필요해요. / 로그인 실패, 이메일 또는 비밀번호가 올바르지 않아요. |
| 권한 없음 (남의 도서 수정·삭제, 관리자는 허용) | `403` | `BOOK_FORBIDDEN` | 해당 도서를 관리할 권한이 없습니다. |
| 도서 없음 · 좋아요 없음 | `404` | `BOOK_NOT_FOUND` / `LIKE_NOT_FOUND` | 요청하신 책을 찾을 수 없어요. / 좋아요를 찾을 수 없어요. |
| 없는 주소 · 지원하지 않는 Method | `404` / `405` | `RESOURCE_NOT_FOUND` / `METHOD_NOT_ALLOWED` | 요청한 대상을 찾을 수 없어요. / 지원하지 않는 요청 방식이에요. |
| 중복 (이메일, 좋아요) | `409` | `DUPLICATE_EMAIL` / `ALREADY_LIKED` | 이미 사용 중인 이메일이에요. / 이미 좋아요를 눌렀습니다. |
| DB 관계가 존재하는 도서 삭제 시도 |`409`| `BOOK_DELETE_FAILED`|도서 삭제 실패, 다시 시도해 주세요.|
| 이미 삭제된 도서 다시 삭제 시도 | `410` |`BOOK_DELETE_GONE`| 도서가 이미 삭제되었습니다.|
| 서버 오류 | `500` | `INTERNAL_SERVER_ERROR` | 서버에 문제가 생겼어요. 잠시 후 다시 시도해 주세요. |

### 응답 예시

```json
// 성공 — 도서 객체
{
  "id": 1,
  "title": "바다를 건너는 고양이",
  "author": "김하늘",
  "content": "항구 마을에 사는 고양이가 먼 섬으로 떠나는 모험 동화",
  "coverImageUrl": "data:image/webp;base64,...",
  "likeCount": 3,
  "liked": false,
  "editable": true,
  "createdAt": "2026-12-04T01:00:00Z",
  "updatedAt": "2026-12-04T01:00:00Z"
}

// 실패 — 404
{ "status": 404, "code": "BOOK_NOT_FOUND", "message": "요청하신 책을 찾을 수 없어요." }
```

<br>

## ⚠️ 예외 처리 (프론트 화면)

| 상황 | 화면 처리 |
|---|---|
| 서버가 꺼져 있음 | 목록에 **"서버에 연결할 수 없습니다"** 표시. 상세·수정은 **"서버에 연결할 수 없어요"** 안내 + `[목록으로 돌아가기]` |
| 등록된 도서가 없음 | **"아직 등록된 도서가 없어요"** 빈 목록 화면 + `[새 도서 등록]` 버튼 |
| 데이터 불러오는 중 | **"불러오는 중…"** 표시 |
| API Key가 없거나 틀림 (401) | 표지 생성을 막고 **"API 키가 올바르지 않아요. 키를 다시 확인해 주세요."** 안내 |
| 이미지 생성 중 · 실패 (429, 네트워크 오류 등) | 생성 중에는 버튼 비활성화 + **"표지 그리는 중…"** 표시, 실패 시 오류 문구를 보여주고 같은 버튼으로 다시 시도 |
| 없는 id의 상세 페이지 접근 (404) | **"도서를 찾을 수 없어요"** + `[목록으로 돌아가기]` 버튼 |
| 없는 경로 접근 | **"길을 잃으셨나요?"** + `[목록으로 돌아가기]` 버튼 |

<br>

## 🖥 화면 구성

| 경로 | 화면 | 설명 |
|---|---|---|
| `/` | 도서 목록 | 책장 카드(좋아요 수), 검색·필터, 페이지네이션, `[신규 등록]`, AI 도서 챗봇 |
| `/books/new` | 도서 등록 | 제목 · 저자 · 내용 폼 + AI 표지 만들기 (로그인 필요) |
| `/books/:id` | 도서 상세 | 도서 정보, 좋아요, 다운로드 · 수정 · 삭제(권한 있을 때만), AI 표지 만들기(생성 즉시 저장) |
| `/books/:id/edit` | 도서 수정 | 기존 값이 채워진 수정 폼 + AI 표지 만들기 |
| `/signup` | 회원가입 | 이메일 · 비밀번호 · 비밀번호 확인 · 이름 (로그인한 상태면 접근 불가) |
| `/mypage` | 내 정보 | 내 정보, 내가 등록한 책, 내가 좋아요한 책 (로그인 필요) |
| (헤더) | 로그인 창 | 헤더의 `[로그인]`으로 여는 모달. 로그인 상태면 이름 · `[로그아웃]` 표시 |
| 그 외 | 404 · 403 | 잘못된 경로 안내, 로그인 필요 · 권한 없음 안내 |

**화면 흐름**
```
목록 ──카드 클릭──▶ 상세 ──[수정하기]──▶ 수정 ──저장──▶ 상세
 │                  ├──[삭제]──▶ "「제목」을(를) 삭제할까요?" ──확인──▶ 목록
 │                  └──[AI 표지 만들기]──▶ 생성 즉시 PATCH 저장 ──▶ 상세
 └──[신규 등록]──▶ 등록(제목·저자·내용 + 표지 생성) ──저장──▶ 목록
```

<br>

## 🖼 주요 구현 결과

| 구분 | 결과 |
|---|---|
| 교안 필수 | 도서 목록 · 상세 · 등록 · 부분 수정 · 삭제 API, `@Valid` 검증, 도메인 예외 + 전역 예외 처리, `@Transactional`, CORS, AI 표지 생성 · 재생성 · 저장까지 프론트와 연동 완료 |
| 확장 | 세션 로그인 · 회원가입, 본인 · 관리자만 수정 · 삭제(403), 좋아요, 마이페이지, AI 도서 챗봇 |
| 배포 | Vercel(프론트) + Render(백엔드, Docker), `main` 머지 시 자동 배포, GitHub Actions CI |
| 표지 용량 | WebP 압축으로 High 화질 표지도 등록 요청 약 116KB (서버 제한 약 2MB의 6%) |

### 도서 목록 (`/`)

![도서 목록](docs/screenshots/list.webp)

등록된 도서를 책장 카드로 한눈에 보고, 제목·저자 검색과 표지 유무 필터, 페이지네이션으로 찾아볼 수 있어요.

### 도서 상세 (`/books/:id`)

![도서 상세](docs/screenshots/detail.webp)

표지 · 제목 · 지은이 · 등록일 · 수정일(내용이 바뀐 경우) · 책 소개를 확인해요. [커버 이미지 다운로드] · [수정하기] · [삭제]와, 아래 **AI 표지 만들기** 패널에서 표지를 바로 만들어 저장할 수 있어요.

### 도서 등록 (`/books/new`)

![도서 등록](docs/screenshots/create.webp)

제목 · 저자 · 내용을 입력하고, 왼쪽 **AI 표지 만들기**에서 OpenAI API 키와 화질을 선택한 뒤 표지를 생성해 저장해요.

### 도서 수정 (`/books/:id/edit`)

![도서 수정](docs/screenshots/edit.webp)

기존 제목 · 저자 · 내용 · 표지가 폼에 채워지고, 같은 AI 표지 만들기로 표지를 다시 만들 수 있어요. 새로 만든 표지만 저장해야 반영돼요.

### 없는 도서 · 잘못된 경로 · 서버 연결 실패

| 없는 도서 | 잘못된 경로 | 서버 연결 실패 |
|---|---|---|
| ![없는 도서](docs/screenshots/not-found.webp) | ![잘못된 경로](docs/screenshots/page-not-found.webp) | ![서버 연결 실패](docs/screenshots/server-error.webp) |

<br>

## 🔄 사용자 시나리오

> 김작가가 「새벽 3시의 편의점」을 등록하고 AI 표지를 만드는 흐름

| 단계 | 시나리오 | API |
|---|---|---|
| 1. 목록 확인 | 웹에 접속하면 등록된 도서들이 책장 카드로 보이고, 각 카드에 표지 · 제목 · 저자 · 등록일 · 좋아요 수가 표시된다. | `GET /books` |
| 2. 로그인 | 헤더의 `[로그인]`으로 로그인한다 (처음이면 `[회원가입]`). 새로고침해도 로그인이 유지된다. | `POST /auth/signin` · `GET /users/me` |
| 3. 신규 등록 | `[신규 등록]`을 누르고 제목 · 저자 · 내용을 입력해 저장한다. 입력이 비어 있으면 저장되지 않는다. 표지는 선택이다. | `POST /books` |
| 4. 상세 조회 | 카드를 클릭하면 상세 페이지로 이동한다. | `GET /books/{id}` |
| 5. AI 표지 생성 | 상세의 **AI 표지 만들기**에 API Key를 입력하고 표지를 만든다. 상세에서는 바로 저장되어 화면에 반영된다. | OpenAI Image API → `PATCH /books/{id}` |
| 6. 재생성 | 마음에 안 들면 `[AI 표지 다시 만들기]`를 누른다. | `PATCH /books/{id}` |
| 7. 좋아요 | 상세에서 좋아요를 누르면 목록 카드의 좋아요 수도 늘어난다. 내가 누른 책은 마이페이지에서 모아 본다. | `POST /books/{id}/likes` · `GET /users/me/liked-books` |
| 8. 수정 | `[수정하기]`를 누르면 기존 값이 폼에 채워진다. 고쳐 저장하면 수정일이 갱신된다. (본인 책 또는 관리자만) | `PATCH /books/{id}` |
| 9. 삭제 | `[삭제]`를 누르고 확인하면 목록에서 즉시 사라진다. (본인 책 또는 관리자만) | `DELETE /books/{id}` |

<br>

## 🚀 실행 방법

**1. 백엔드** (`backend/`, JDK 17)

```bash
cd backend
cp .env.example .env      # Windows: Copy-Item .env.example .env
./gradlew bootRun         # Windows: .\gradlew.bat bootRun  → http://localhost:8080
```

- IntelliJ에서는 `backend` 폴더를 열고 `BookappApplication`을 실행해도 됩니다.
- H2 콘솔: `http://localhost:8080/h2-console` (JDBC URL · 계정은 `.env` 값). 배포 환경에서 공개되지 않도록 기본은 꺼져 있어, 로컬은 `.env`에 `H2_CONSOLE_ENABLED=true`가 필요합니다.
- 관리자 계정: `backend/.env`에 `ADMIN_EMAIL`, `ADMIN_PASSWORD`를 넣으면 서버 시작 시 자동 생성됩니다 (이미 있으면 건너뜀, 비워 두면 생성 안 함). 관리자는 모든 도서를 수정·삭제할 수 있습니다.

**2. 프론트엔드** (저장소 루트, Node.js 22)

```bash
npm install
npm run dev               # → http://localhost:5173
```

- 백엔드 주소는 `VITE_API_BASE` 환경변수로 정합니다. 없으면 `http://localhost:8080`을 씁니다 (배포는 `/backend`).
- OpenAI API Key는 화면의 AI 표지 만들기 칸에 직접 입력합니다. (코드 · GitHub에 올리지 않음)

<br>

## 📁 폴더 구조

```
kt-aivle-mp4-team6/
├── .github/                  # 이슈 · PR 템플릿, CI (ci-frontend.yml · ci-backend.yml)
├── docs/screenshots/         # README 주요 화면 스크린샷
│
├── backend/                  # ── 백엔드 (Spring Boot) · 개발 규칙은 backend/README.md ──
│   ├── build.gradle
│   ├── Dockerfile            # Render 배포용 (JDK로 빌드 → JRE로 실행)
│   ├── .env.example          # 환경변수 예시 (.env는 커밋 X)
│   └── src/main/
│       ├── java/com/aivle/bookapp/
│       │   ├── BookappApplication.java
│       │   ├── controller/      # Book, BookLike, Auth, User
│       │   ├── service/         # BookService, BookLikeService, AuthService, UserService
│       │   ├── repository/      # Book, BookLike, User
│       │   ├── domain/          # 엔티티 Book, User, BookLike, Role(USER · ADMIN)
│       │   ├── dto/             # request(등록 · 수정 · 회원가입 · 로그인) / response(Book, BookSummary, User)
│       │   ├── exception/       # 도메인별 예외 + ErrorCode (Book, BookLike, User)
│       │   ├── admin/initializer/  # AdminInitializer (서버 시작 시 관리자 계정 생성)
│       │   └── global/
│       │       ├── config/      # WebConfig(CORS), SecurityConfig(세션 인증), JpaConfig
│       │       ├── entity/      # BaseEntity (등록일 · 수정일)
│       │       ├── exception/   # ErrorCode, CommonErrorCode, ErrorResponse, GlobalExceptionHandler
│       │       ├── session/     # SessionConst (세션 키 상수)
│       │       └── logging/     # RequestLoggingFilter
│       └── resources/application.yaml
│
├── api/book-chat.js          # ── Vercel 함수: AI 도서 챗봇 ──
├── index.html                # ── 프론트엔드 (React) ──
├── package.json
├── vite.config.js
├── vercel.json               # SPA rewrite + /backend → Render 프록시
├── public/                   # 파비콘, 로고
└── src/
    ├── App.jsx · main.jsx · index.css
    ├── features/             # 기능별 폴더 (api · components · hooks · pages · styles)
    │   ├── books/            # 목록 · 상세 · 등록 · 수정, 좋아요, 챗봇
    │   ├── cover/            # AI 표지 만들기 (OpenAI 호출, 이미지 변환)
    │   ├── auth/             # 회원가입 페이지, 로그인 모달
    │   ├── mypage/           # 내 정보 · 내가 등록한 책 · 좋아요한 책
    │   └── api/              # authApi (로그인 · 회원가입 · 로그아웃 · 내 정보)
    └── shared/               # 공통: 레이아웃(Header · Footer), AuthProvider · 권한 라우트, Toast, Pagination, 404 · 403 페이지
```

<br>

## 🧩 미션별 구현 내용

| 일차 | 미션 | 구현 내용 |
|---|---|---|
| 1일차 | 1. 기획 · 설계 | 4차 프론트의 `db.json` · fetch 호출 분석 → ERD · API 명세(5개 엔드포인트) · R&R |
| | 2. 환경설정 · 골격 | `com.aivle.bookapp` 생성, Entity → Repository → Service → Controller 골격, CORS · 설정 파일 |
| 2일차 | 3. 조회 API | `GET /books`(전체 · 선택적 페이지) · `GET /books/{id}`, 생성자 주입, H2 콘솔 · Postman 확인 |
| | 4. 등록 · 수정 · 삭제 | 요청 DTO + `@Valid` 검증, `POST`(201) · `PATCH`(부분 수정) · `DELETE`(204) |
| 3일차 | 5. 예외 · 트랜잭션 | 도서 없음 예외, CUD `@Transactional`, 조회 `@Transactional(readOnly = true)` |
| | 6. 전역 예외 처리 | `@RestControllerAdvice`로 404 · 400 · 500을 같은 형식(`status` · `code` · `message`)으로 응답 |
| 4일차 | 7. AI 표지 흐름 | React → OpenAI → React → `PATCH /books/{id}`로 `coverImageUrl`(Data URL) 저장 |

<details>
<summary><b>1일차 · 미션 1 — 기획 · 설계</b></summary>

<br>

**1) 기존 프론트 분석** (4차 `db.json` + fetch 호출)

| 프론트 호출 | 쓰는 필드 | → 백엔드 설계 |
|---|---|---|
| 목록 · 상세 조회 (`GET`) | `id`, `title`, `author`, `content`, `coverImageUrl`, `createdAt`, `updatedAt` | `Book` 엔티티 필드로 그대로 사용 |
| 등록 (`POST`) | `title`, `author`, `content`, `coverImageUrl` | 등록 요청 DTO |
| 수정 · 표지 저장 (`PATCH`) | 바뀐 필드만 (표지 저장은 `coverImageUrl`만) | 부분 수정 요청 DTO |
| 삭제 (`DELETE`) | — | `204 No Content` |

**2) ERD** → [🗂 ERD](#-erd-h2) 참고. 입력 길이는 프론트 폼 제한과 맞춤 (제목 50 · 저자 20 · 내용 1000).

**3) API 정의서** → [🔌 API 명세](#-api-명세) 참고. 교안의 5개 엔드포인트를 프론트 호출 방식에 맞춰 설계.

**4) R&R** → [👥 R&R (팀원 및 역할)](#-rr-팀원-및-역할) 참고.

</details>

<details>
<summary><b>1일차 · 미션 2 — 환경설정 · 모든 계층 골격</b></summary>

<br>

```
backend/src/main/java/com/aivle/bookapp
├── domain/        Book (엔티티)
├── repository/    BookRepository (JpaRepository<Book, Long>)
├── service/       BookService
├── controller/    BookController (@RestController, /books)
└── global/
    ├── config/    WebConfig (CORS), SecurityConfig, JpaConfig (등록일 · 수정일 자동 기록)
    ├── entity/    BaseEntity (createdAt · updatedAt)
    └── exception/ 공통 오류 코드 · 전역 예외 처리
```

- **설정 파일** (`application.yaml`): H2 파일 모드, `ddl-auto: update`, 포트 `8080`. 로컬 값은 `.env`에서 읽음 (`.env.example` 제공).
- **CORS** (`WebConfig`): 프론트 주소(`FRONTEND_ORIGIN`, 기본 `http://localhost:5173`)에서 `GET · POST · PATCH · DELETE` 허용 → 2일차 연동 대비.
- **Git**: 모든 계층 컴파일 통과 확인 후 초기 커밋. 이후 PR마다 GitHub Actions로 백엔드 빌드 · 테스트 실행.

</details>

<details>
<summary><b>2일차 · 미션 3 — Repository + Service + 조회 API</b></summary>

<br>

```java
// BookService — 생성자 주입(@RequiredArgsConstructor), 최신 등록순 페이지 조회
public Page<Book> getPage(int page, int size, String sortBy) {
    Pageable pageable = PageRequest.of(page, size, Sort.by(sortBy).descending());
    return bookRepository.findAll(pageable);
}
```

```java
// BookController — page가 없으면 전체(프론트가 검색·정렬·페이지 처리), 있으면 해당 페이지
@GetMapping
public ResponseEntity<List<BookSummaryResponse>> getBooks(
        @RequestParam(required = false) @Min(1) Integer page,
        @RequestParam(defaultValue = "8") @Min(1) int limit) {
    List<Book> books = (page == null)
            ? bookService.findAll()
            : bookService.getPage(page - 1, limit, "id").getContent();
    Map<Long, Long> likeCounts = bookLikeService.countLikesByBook();   // 좋아요 수를 한 번에 집계
    return ResponseEntity.ok(books.stream().map(book -> BookSummaryResponse.from(book, likeCounts)).toList());
}

@GetMapping("/{id}")
public ResponseEntity<BookResponse> getBook(@PathVariable Long id) {
    return ResponseEntity.ok(BookResponse.from(bookService.findById(id)));
}
```

- **응답 DTO**: 목록은 `BookSummaryResponse`(내용 제외), 상세는 `BookResponse`. 엔티티를 그대로 내보내지 않아 지연 로딩 오류 · 불필요한 정보 노출을 막음.
- **확인**: H2 콘솔(`/h2-console`)로 데이터 확인 → Postman으로 두 API 테스트 → 프론트 `.env`의 `VITE_API_BASE`를 `http://localhost:8080`으로 바꿔 1차 연동.

</details>

<details>
<summary><b>2일차 · 미션 4 — 등록 · 부분 수정 · 삭제 + 검증</b></summary>

<br>

```java
// 등록 요청 — 제목 · 저자 · 내용 필수, 길이 제한은 프론트 폼과 동일
public record BookCreateRequest(
        @NotBlank @Size(max = 50) String title,
        @NotBlank @Size(max = 20) String author,
        @NotBlank @Size(max = 1000) String content,
        String coverImageUrl) {}

// 수정 요청 — 부분 수정이라 null(안 보냄)은 통과, 빈 문자열 · 공백만 있으면 400
public record BookUpdateRequest(
        @Pattern(regexp = "(?s).*\\S.*", message = "제목은 비울 수 없습니다.") @Size(max = 50) String title,
        ...)
```

```java
// Book 엔티티 — setter 없이 메서드로만 변경, null인 필드는 그대로 둠
public void update(String title, String author, String content, String coverImageUrl) {
    if (title != null) this.title = title;
    if (author != null) this.author = author;
    if (content != null) this.content = content;
    if (coverImageUrl != null) this.coverImageUrl = coverImageUrl;
}
```

| API | 처리 | 응답 |
|---|---|---|
| `POST /books` | `@Valid`로 검증 후 저장 | `201 Created` + 도서 |
| `PATCH /books/{id}` | 보낸 필드만 수정 (변경 감지로 저장) | `200 OK` + 도서 |
| `DELETE /books/{id}` | 해당 도서의 좋아요를 먼저 지운 뒤 도서 삭제 | `204 No Content` |

- **요청 DTO를 쓰는 이유**: 엔티티로 바로 받으면 `id`나 등록자 같은 값을 요청으로 덮어쓸 수 있음 → 받을 필드만 DTO에 정의.
- **확인**: Postman과 React 화면 양쪽에서 등록 → 수정 → 삭제 동작 확인.

</details>

<details>
<summary><b>3일차 · 미션 5 — 사용자 정의 예외 + @Transactional</b></summary>

<br>

```java
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)          // 조회 메서드는 기본으로 읽기 전용
public class BookService {

    public Book findById(Long id) {      // 없으면 사용자 정의 예외 → 404
        return bookRepository.findById(id)
                .orElseThrow(() -> new BookException(BookErrorCode.BOOK_NOT_FOUND));
    }

    @Transactional                       // 등록 · 수정 · 삭제는 쓰기 트랜잭션
    public void deleteById(Long id) { ... }
}
```

- **예외 구조**: `exception/BookException` + `BookErrorCode`(enum). 오류마다 상태 코드 · `code` · 문구를 한곳에서 관리 (`BOOK_NOT_FOUND` → 404).
- **트랜잭션**: 클래스에 `readOnly = true`를 걸고, CUD 메서드에만 `@Transactional`을 다시 붙임. 삭제 중 실패하면 좋아요 삭제까지 함께 롤백.

</details>

<details>
<summary><b>3일차 · 미션 6 — 전역 예외 처리 (@RestControllerAdvice)</b></summary>

<br>

```java
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BookException.class)                    // 도서 없음 → 404
    public ResponseEntity<ErrorResponse> handleBookException(BookException e) { ... }

    @ExceptionHandler(MethodArgumentNotValidException.class)  // 검증 실패 → 400 (첫 필드 오류 문구)
    public ResponseEntity<ErrorResponse> handleMethodArgumentNotValid(...) { ... }

    @ExceptionHandler(Exception.class)                        // 그 외 → 500 (상세는 서버 로그에만)
    public ResponseEntity<ErrorResponse> handleException(Exception e) { ... }
}
```

```json
// 오류 응답 형식 (모든 컨트롤러 공통)
{ "status": 404, "code": "BOOK_NOT_FOUND", "message": "요청하신 책을 찾을 수 없어요." }
```

| 상황 | 상태 코드 | code |
|---|---|---|
| 없는 도서 조회 · 수정 · 삭제 | 404 | `BOOK_NOT_FOUND` |
| 필수값 누락 · 길이 초과 | 400 | `INVALID_INPUT` |
| JSON 형식 오류 | 400 | `INVALID_JSON` |
| 지원하지 않는 메서드 | 405 | `METHOD_NOT_ALLOWED` |
| 그 외 서버 오류 | 500 | `INTERNAL_SERVER_ERROR` |

- **확인**: Postman으로 위 시나리오를 요청해 상태 코드 확인, React 화면에서 없는 도서 · 입력 오류 안내 확인.

</details>

<details>
<summary><b>4일차 · 미션 7 — AI 표지 생성 흐름</b></summary>

<br>

```
[React] 제목 · 저자 · 내용 + API Key 입력
   → [OpenAI] POST /v1/images/generations (gpt-image-2)
   → [React] 응답 이미지(base64)를 Data URL로 미리보기
   → [Backend] PATCH /books/{id}  { "coverImageUrl": "data:image/webp;base64,..." }
   → [H2] books.cover_image_url (TEXT) 에 저장
```

```java
// Book — Data URL은 길어서 VARCHAR 대신 TEXT 컬럼
@Column(name = "cover_image_url", columnDefinition = "TEXT")
private String coverImageUrl;
```

- **표지 저장**: 별도 API 없이 도서 부분 수정(`PATCH /books/{id}`) 사용. 수정 요청에 `coverImageUrl`만 담아 보냄.
- **OpenAI 호출**: 4차 프론트 코드(`src/features/cover/api/openai.js`) 재사용. API Key는 화면에서만 입력하고 코드 · 서버에 저장하지 않음.
- **확인**: 등록 → AI 표지 생성 → 저장 → 목록 · 상세 표시 → 수정 · 삭제까지 전체 흐름 확인.

</details>

<br>

## 🧯 트러블슈팅

| 문제 | 원인 | 해결 |
|---|---|---|
| 표지 이미지가 db.json에 저장되지 않음 (4차) | 교안의 전역 설치 명령으로 받은 json-server(1.0 베타)가 프로젝트 버전(0.17.4)과 달라 저장이 막힌 것으로 추정. 버전을 맞춰도 표지 한 장이 약 3.4MB라 데이터가 너무 무거움 | 프로젝트 버전(`npm run server`)으로 통일하고, 요청 옵션을 PNG → WebP · 압축률 20으로 바꿔 한 장을 100KB 수준으로 줄임 |
| Vercel 배포본에서 상세 주소로 바로 들어가면 404 (4차) | SPA는 `index.html` 하나로 동작하는데 서버가 `/books/12` 파일을 찾음 | `vercel.json`에 rewrite 추가 |
| 잘못된 API 키인데 "네트워크 오류"로 안내 (4차) | 오류 응답에 CORS 헤더가 없어 브라우저가 상태 코드를 가림 | 오프라인일 때만 네트워크 오류, 아니면 API 키 확인 안내 |
| React의 POST · PATCH · DELETE가 403 (5차 · 보안) | Spring Security 기본 설정은 CSRF 토큰을 요구하는데, React는 토큰 없이 JSON으로 요청 | CSRF를 끄는 대신 세션 쿠키를 `SameSite=Lax`로 설정해 다른 사이트에서 보낸 요청에는 쿠키가 실리지 않게 함 |
| 남의 도서를 API로 직접 수정 · 삭제할 수 있는 위험 (5차 · 보안, IDOR) | 화면에서 버튼만 숨기면 `PATCH /books/{남의 id}`를 직접 호출해 우회 가능 | 서버에서 `Book.isEditableBy`로 본인 또는 관리자만 허용하고 아니면 `403 BOOK_FORBIDDEN`. 화면 버튼은 상세 응답의 `editable`로 표시만 함 |
| 배포 환경에서 세션 쿠키가 실리지 않을 위험 (5차 · 배포) | 프론트(Vercel)와 백엔드(Render)는 도메인이 달라, `SameSite=Lax` 쿠키가 다른 사이트 요청으로 취급되어 전송되지 않음 | Vercel rewrite로 `/backend/*`를 Render로 전달해 브라우저 입장에서 같은 사이트로 만듦 (`VITE_API_BASE=/backend`). 로컬은 http라 쿠키 `secure` 설정을 환경변수(`SESSION_COOKIE_SECURE`)로 분리 |
| 목록 좋아요 수 조회 시 쿼리 N+1번 (5차 · 성능) | 책마다 좋아요를 따로 세면 책 N권에 쿼리가 N+1번 발생 | `GROUP BY` 한 번으로 `Map<bookId, count>`를 만들어 목록에 붙임 → 책 수와 상관없이 쿼리 2번 (목록 1 + 집계 1). 목록 · 마이페이지 공통 사용 |

<br>

## 🤝 협업 규칙

- 기능별 브랜치에서 작업 후 PR → 리뷰 → `main`에 merge
- 브랜치 이름: 백엔드 `feat/be-...`, 프론트 `feat/fe-...` (예: `feat/be-book-entity`, `feat/fe-login`)
- 커밋 메시지: `feat:` 기능 추가 / `fix:` 버그 수정 / `refactor:` 동작 변경 없는 코드 개선 / `style:` 스타일 / `docs:` 문서 / `chore:` 설정 · 기타
- CI: 프론트 변경은 lint · build, 백엔드 변경은 Gradle build · test가 PR에서 자동 실행
- 커밋 금지: `node_modules`, `.env`, `backend/data/`(H2 DB 파일)
