# AI LMS (khadmin)

LMS 관리자(백오피스) 시스템입니다. **BE(Spring Boot REST API, JWT)** 와 **FE(nginx + Vanilla JS SPA)** 로 분리되어 있으며,
아직 SPA로 옮기지 않은 화면은 기존 JSP를 그대로 사용하는 **단계적 전환(strangler)** 구조입니다.

```
브라우저 ──► fe (nginx :80)
              ├─ /, /static/**      SPA (로그인, 대시보드, 수강생, 강좌, 통/집계)
              ├─ /api/**        ──► be (Spring Boot :8080, JWT)  ──► mariadb
              └─ 그 외 경로     ──► be (아직 이전하지 않은 JSP 화면)
```

## 기술 스택

### Backend (`/`)
- Java 17, Spring Boot 4.0.5 (Spring MVC, 내장 Tomcat 11, Jakarta EE)
- MyBatis (`mybatis-spring-boot-starter`), HikariCP
- JWT: `jjwt` 0.12 (HS256)

### Frontend (`fe/`)
- nginx 1.27 (정적 서빙 + BE 리버스 프록시)
- Vanilla JS (ES Modules, 빌드 단계 없음)
- 목록: **AG Grid Community** 32.3 / 차트: **ApexCharts** 3.54 (이미지 빌드 시 버전 고정으로 포함)
- 폰트: Pretendard
- 로그인 화면: **Three.js** 0.152 3D 배경(검정 바탕, 와이어프레임 형상·궤도·입자, 포인터 패럴랙스). WebGL이 없거나 `prefers-reduced-motion` 이면 정지/그라디언트로 대체

### Database
- Java-Spring_MVC_JSP Compose 프로젝트가 소유하는 공용 MariaDB 10.6 (`kheng` 데이터베이스)

## 테스트 계정

### 로그인 화면

![로그인 화면](https://github.com/user-attachments/assets/0b6bf2f3-8f87-4ba5-939a-056547e1beef)

### admin@test.com 로그인 (역할: SA — 슈퍼관리자)

| 계정 | 비밀번호 | 역할 |
|------|---------|------|
| `admin@test.com` | `123456` | SA (슈퍼관리자) |
| `test1@test.com` | `123456` | SB (강사) |

**admin@test.com [SA] 대시보드**

![admin 대시보드](https://github.com/user-attachments/assets/9249152a-0bca-4ee6-ab75-82d0f4539410)

**test1@test.com [SB] 대시보드**

![test1 대시보드](https://github.com/user-attachments/assets/73843539-128e-4884-a996-d33f7cc3c2fd)

---

## 프로젝트 구조

- `src/main/java/com/kh/api` : REST API + JWT (`JwtProvider`, `JwtAuthInterceptor`, `*ApiController`)
- `src/main/java` (그 외) : 기존 Spring MVC 컨트롤러/서비스 (JSP 화면용)
- `src/main/resources/application.properties` : DB / MyBatis / JWT / CORS 설정
- `src/main/resources/mapper` : MyBatis Mapper XML
- `src/main/webapp` : 기존 JSP 화면과 정적 파일 (`assets/css/ui-modern.css` : 폰트·버튼 공통 스타일)
- `fe/` : FE 컨테이너 (`nginx.conf`, `public/` SPA)
- `Dockerfile` (BE), `fe/Dockerfile` (FE), `docker-compose.yaml`

---

## Docker Compose로 실행

```bash
# Run this once first, from ../Java-Spring_MVC_JSP
docker compose up -d mariadb

# Then run this project
docker compose up -d --build
```

- 접속: `http://localhost/` (포트 변경: `FE_PORT=8081 docker compose up -d`)
- BE는 외부에 포트를 열지 않으며 FE(nginx)를 통해서만 접근합니다.
- 이 Compose 파일은 MariaDB를 생성하지 않고 `shared-mariadb-network`를 통해 공용 DB에 접속합니다. 따라서 Java-Spring_MVC_JSP 프로젝트를 먼저 기동해야 합니다. 이 프로젝트에서 `docker compose down`을 실행해도 공용 DB는 삭제되지 않습니다.

### 환경 변수

| 변수 | 기본값 | 설명 |
|---|---|---|
| `JWT_SECRET` | 개발용 값 | **운영에서는 반드시 변경** (32바이트 이상) |
| `JWT_EXPIRATION_MINUTES` | `131` | 토큰 만료(분) |
| `CORS_ALLOWED_ORIGINS` | (없음) | FE를 다른 도메인에서 서비스할 때만 지정 (콤마 구분) |
| `DB_HOST` / `DB_PORT` / `DB_NAME` / `DB_USERNAME` / `DB_PASSWORD` | `shared-mariadb` / `3306` / `kheng` / `kheng` / `kheng1234` | 공용 DB 접속 |
| `FE_PORT` | `80` | FE 공개 포트 |

---

## 인증 (JWT)

| Method | Path | 설명 |
|---|---|---|
| POST | `/api/auth/login` | `{userid, userpw}` → `{accessToken, tokenType, expiresIn, user}` |
| GET | `/api/auth/me` | 토큰의 사용자 정보 |
| POST | `/api/auth/legacy-session` | 토큰 → 기존 JSP용 세션 발급 (이전 중인 화면 진입용) |
| POST | `/api/auth/logout` | 기존 JSP 세션 종료 (토큰은 FE에서 폐기) |

`/api/auth/login` 외의 모든 `/api/**` 는 `Authorization: Bearer <token>` 이 필요하며, 없거나 위·변조/만료 시 `401` 을 반환합니다.
메뉴 권한은 기존과 동일하게 `tuserpermi`(역할 + 화면) 기준으로 검사하며, 권한이 없으면 `403` 입니다.

### 기존 JSP 화면 인증 (`LegacyAuthInterceptor`)

기존 컨트롤러는 **서버에서** 로그인 여부를 검사합니다(세션 `USERID` 또는 유효한 JWT).
미로그인 시 화면 요청은 `/login`(SPA 로그인)으로 리다이렉트, AJAX/JSON 요청은 `401` 입니다. 정적 파일은 검사하지 않습니다.

로그인 없이 열리는 경로(`WebConfig.PUBLIC_LEGACY_PATHS`):
- 로그인 흐름: `/login`, `/loginView`, `/logout`, 카카오 OAuth(`/kakaoLogin`, `/kakaologin`, `/kakaocallback`)
- **학생 시험 흐름**(시험 링크/QR로 진입, URL 파라미터로 학생 식별): `/q`, `/qr`, `/SchoolTrip`, `/examhj`, `/examhj2`, `/examresulthj`,
  `/teststart`, `/edmsaveexam`, `/mexamhj`, `/mexamhj1`, `/mexamhj2`, `/mexamhj3`, `/mexamresulthj`

### 관리자 비밀번호 (BCrypt)

`wiz_admin` 비밀번호는 BCrypt로 저장·검증합니다(`com.kh.auth.PasswordService`). 기존 MD5 해시도 로그인은 되며,
**로그인 성공 시 자동으로 BCrypt로 전환**됩니다. 관리자 등록(`usertSave`)도 BCrypt로 저장합니다.
`wiz_admin.passwd` 컬럼은 기동 시 `VARCHAR(100)`으로 자동 확장됩니다(`SchemaMigrations`).
학생(`wiz_member`) 비밀번호는 외부 학생 사이트와 공유될 수 있어 변경하지 않았습니다.

### 학생 시험 링크 서명

학생 시험 경로(`/examhj*`, `/mexamhj*`, `/teststart`, `/edmsaveexam`, 결과 화면)는 `?userid=` 를 서명으로 확인합니다.

- 서명: `sig = hex(HMAC-SHA256(EXAM_LINK_SECRET, userid + "|" + exp))`, 링크에 `&exp=<epoch초>&sig=<hex>` 추가
- 관리자용 발급 API: `GET /api/exam-links?svyno&idx&userid&device=pc|tablet|mobile` (JWT 필요) → `{ "url": "/examhj2?...&exp=..&sig=.." }`
- 서명이 확인되면 학생 아이디를 세션에 기억하므로 시험 진행 중 링크·폼에는 서명이 필요 없습니다. 같은 세션에서 다른 `userid` 는 거부됩니다.
- `EXAM_LINK_MODE=warn`(기본): 서명 없는 접근도 허용하고 로그만 남김(기존 외부 링크 호환) / `enforce`: `403` 으로 차단
- 관리자 로그인 상태의 시험 미리보기는 항상 허용됩니다. QR 결과 조회(`/q`, `/qr`)는 대상이 아닙니다.

| 환경 변수 | 기본값 | 설명 |
|---|---|---|
| `EXAM_LINK_SECRET` | 개발용 값 | **운영에서 반드시 변경**, 링크를 만드는 외부 시스템과 공유 |
| `EXAM_LINK_MODE` | `warn` | 외부 시스템이 서명 링크를 만들기 시작하면 `enforce` 로 변경 |
| `EXAM_LINK_TTL_HOURS` | `72` | 발급 링크 유효시간 |

기본 개발용 `JWT_SECRET` / `EXAM_LINK_SECRET` 으로 기동하면 경고 로그가 출력됩니다.

### 업로드 파일

업로드 파일은 `UPLOAD_ROOT`(기본 `/app/uploads`, Docker 볼륨 `uploads`) 아래 기존 운영 서버와 같은 구조(`admin/…`)로 저장되고
`/admin/**` 경로로 제공됩니다. 에디터 이미지(`/image3`), 강좌·문항·교재 이미지(`admin/data/lecimg|testimg|prdimg`), 첨부, HWP 모두 동일합니다.
(이전에는 `C:\tom99\…` Windows 경로와 `/khadmin` 컨텍스트에 의존해 컨테이너에서 업로드가 동작하지 않았습니다.)
`/FileDown` 은 업로드 루트 밖의 파일을 열 수 없도록 경로를 검증합니다.
시드 데이터가 참조하는 강좌·교재 이미지는 원본이 운영 서버에만 있으므로, 업로드 폴더에 없으면 **기동 시 같은 파일명으로 대체 이미지를 생성**합니다
(`com.kh.media.PlaceholderImages`, 제목이 들어간 그라디언트 이미지). 실제 파일이 있으면 건드리지 않습니다.

### 한 화면 맞춤

- SPA 목록: 화면 높이에 맞춰 페이지당 행 수를 계산합니다(페이지 스크롤 없음).
- 기존 JSP 화면(`assets/js/ui-modern.js`): 내용이 창보다 길면 ① 에디터·텍스트영역 높이를 줄이고, ② 그래도 길면 본문 카드(또는 본문 영역) 안에서만 스크롤되게 해
  상단바·메뉴가 항상 보이고 페이지 스크롤바는 생기지 않습니다. 창 크기 변경 시 다시 계산합니다.

## REST API

| Method | Path | 대응 기존 화면 |
|---|---|---|
| GET | `/api/dashboard` | `/statdash` 요약 |
| GET | `/api/students?page&username&userid&signout` | `/studentList` |
| GET | `/api/courses?page&title` | `/courseList` |
| GET | `/api/stats/monthly-sales` | `/MonthlyStat1` |
| GET | `/api/stats/course-enrollment` | `/MonthlyStat2` |
| GET | `/api/stats/exam-takers` | `/AreaCusStat` |
| GET | `/api/screens/{screen}?page&displayRowCount&<검색조건>` | 아래 19개 목록 화면 + 상세 화면 (공통 어댑터) |
| GET/POST/PUT/DELETE | `/api/guardians[/{sn}]` | 보호자 상세·등록·수정·삭제 |
| GET/POST/PUT/DELETE | `/api/staff[/{userid}]`, `GET /api/staff/options` | 관리자 상세·등록·수정·삭제 (SA 전용) |
| GET | `/api/exam-links?svyno&idx&userid&device` | 서명된 학생 시험 링크 발급 |

### 공통 목록 어댑터 `/api/screens/{screen}`

기존 목록 컨트롤러를 **JSP 렌더링 없이** 내부 호출해 모델의 목록·페이징을 JSON으로 반환합니다.
검색 조건 바인딩, `tuserpermi` 권한 검사(`common/Permi` → `403`), 페이징 로직을 그대로 재사용하며,
기존 코드가 읽는 `USERID/USERTYPE` 은 JWT로 채운 **요청 범위 세션**으로 전달합니다(서버 세션 생성 없음).
비밀번호류 필드와 업로드 파일 필드는 응답에서 제외됩니다.

```json
{ "page": 1, "size": 8, "totalPages": 9, "totalItems": 58,
  "lists": { "courseserList": [ ... ], "courseList": [ ... ] }, "objects": { "faqinfo": { ... } } }
```
상세 화면(`usercodeRead`, `slbannerRead`, `chapterRead`, `productRead` 와 각 `*Form`)은 모델의 단일 객체를 `objects` 로 돌려줍니다.

대상(화이트리스트): `usercodeList, etcgoList, staffList, chapterList, worklist, CosUserList, ExamUserList, BookUserList,
CosExUserList, khqslist, surveyList, surveypoolList, selectVwResponse, productList, basketList, bbsList, StudyPList, bunbanList, slbannerList`

## 화면 이전 현황

- **SPA (AG Grid / ApexCharts)**: 로그인, 대시보드, 통/집계 3종, 그리고 **모든 목록 화면 21개**
  (수강생·강좌 + 공통 어댑터 19개). 목록은 화면 높이에 맞춰 한 페이지 행 수가 정해집니다.
- **기존 JSP**: 아직 옮기지 않은 폼(강좌, 게시물, 문항, 시험지, 분반, 주문 상세 등), 결제 취소 처리·첨삭 평가·수강후기 메인노출 같은
  목록 내 편집 기능, 목록이 아닌 5개 메뉴(재원생/문항 엑셀업로드, PDF·HWP 관리, 권한 관리, 일정 관리). 사이드바에 `기존` 표시.
- 기존 화면은 JWT → 세션 브리지(`/api/auth/legacy-session`)로 열리며, 기존 화면의 메뉴는 이전된 화면을 SPA로 연결합니다.
- 공통 스타일: `assets/css/ui-modern.css` + `assets/js/ui-modern.js` (Pretendard, Tailwind 톤 버튼 — 라벨로 저장/삭제/목록 역할 판별)
- **상세·폼 화면 (SPA)**: 보호자, 관리자, 코드, 홈피 배너, 강의/과제, 교재, 강좌, 시험지, 클래스 등록, 교재 주문, 수강생 — 목록에서 행 클릭 / `신규` 버튼으로 이동
  - 전용 API 방식: 보호자(`/api/guardians`), 관리자(`/api/staff`, SA만 변경 가능·비밀번호 BCrypt·해시 비노출)
  - 기존 저장 재사용 방식(`pages/legacyform.js` + `forms.js`): 조회는 `/api/screens/{xxxRead|xxxForm}` 의 `objects`,
    저장·삭제는 기존 `*Save` / `*Delete` 엔드포인트에 multipart POST(파일 업로드 로직 그대로 재사용). 코드·배너·강의·교재·강좌·시험지·클래스·주문·수강생이 이 방식
    (체크박스 → 숨은 필드 복사, 저장 전 파생값 계산 등 기존 화면의 JS 로직은 `forms.js` 의 `checkboxes` / `beforeSubmit` 으로 옮김)
  - 긴 폼은 페이지 대신 폼 영역 안에서 스크롤되고(저장 버튼 고정), 수강생 상세는 수강·응시 현황 그리드를 함께 표시
  - 새 폼 추가: `forms.js` 에 필드 설정 추가 → `app.js` `FORM_ROUTES` 등록 → `screens.js` 의 `open`/`신규` 를 `{ route }` 로 변경
    (전용 API가 필요하면 보호자/관리자처럼 `com.kh.api` 에 컨트롤러 추가)
- 새 목록 화면 추가: `ScreenApiController.SCREENS` 에 화면 추가 → `fe/public/static/js/screens.js` 에 필터·컬럼 설정 → `menu.js` 의 `legacy` 를 `route: '/s/<화면>'` 로 변경

---

## 참고
- `db.sql`의 개인정보(이름, 연락처, 이메일 등)는 모두 가상 데이터로 대체되어 있습니다.
