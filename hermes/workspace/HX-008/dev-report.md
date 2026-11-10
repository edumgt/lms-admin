# HX-008 Dev Report — AI 파이프라인 연동 API · 역할 (lms-admin, 2026-11-10, 사람 직접 구현)

## 변경 파일 (`src/main/java/com/kh/lms/`)
- `LmsSchemaCheck` — 기동 시 `lms_schema_version` ≥ REQUIRED_VERSION(1) 확인, 미달이면 ERROR 로그 (DDL 은 lms-student 소유)
- `role/LmsRole` — OWNER(대표) / COUNSELOR(상담실장) / TEACHER(강사). usertype SA·SC→OWNER, SB→COUNSELOR, TT→TEACHER
- `role/RoleService`, `role/RoleApiController` — `/api/roles/me`, `/api/roles`(OWNER), `PUT/DELETE /api/roles/{userid}`(OWNER), 오버라이드 `lms_staff_role`
- `api/ApiSupport` — `role(request)`, `requireRole(request, ...)` 추가 (OWNER 는 항상 통과)
- `ai/AiJobService` — 큐 등록(비식별 처리 + 활성 프롬프트 첨부) → worker 선점 → 어댑터 호출 → SUCCEEDED / ACCEPTED(콜백 대기) / FAILED(지수 백오프 2·4·8분, max_attempts 3) / DEAD. 모든 전이는 `lms_ai_job_log`
- `ai/Deidentifier` — 이름·연락처·학교·이메일·주소·보호자 키 제거, 값 속 전화·이메일 패턴 마스킹
- `ai/AiPipelineClient` + `MockAiPipelineClient`(URL 미설정) / `HttpAiPipelineClient`(POST JSON, Bearer, 202=ACCEPTED)
- `ai/AiJobResultHandler` — 작업 종류별 결과 반영 훅 (진단서·숙제·피드백·리포트 기능이 구현체 등록)
- `ai/AiJobWorker` — 15초 주기, 스키마 미적용·비활성 시 건너뜀. `AiConfig` 에 `@EnableScheduling`
- `ai/AiJobApiController` — `/api/ai/jobs` 목록·stats·상세(요청/응답/이력)·수동 등록·재처리, `/api/ai/callbacks/{sn}`(JWT 제외, `X-Pipeline-Token`)
- `rule/RuleAssetService`, `rule/RuleAssetApiController` — `/api/rules` 버전 목록·상세·활성 버전·새 버전 등록·활성화
- `WebConfig` — `/api/ai/callbacks/**` JWT 제외; `application.properties`·`docker-compose.yaml` — `AI_PIPELINE_URL/TOKEN`, `AI_CALLBACK_TOKEN` 등

## 환경변수
| 변수 | 의미 | 기본 |
|---|---|---|
| AI_PIPELINE_URL | 발주처 파이프라인 엔드포인트. 비우면 Mock | (빈값) |
| AI_PIPELINE_TOKEN | Bearer 토큰 | (빈값) |
| AI_CALLBACK_TOKEN | 콜백 공유 비밀. 비우면 콜백 거부 | (빈값) |
| AI_RUNNING_TIMEOUT_MINUTES | ACCEPTED 후 콜백 대기 한도 | 30 |
| AI_WORKER_ENABLED / AI_WORKER_BATCH / AI_WORKER_DELAY_MS | 워커 | true / 5 / 15000 |

## 검증
- `mvn compile` 성공. compose 기동 후 superadmin 로그인 → `/api/roles/me` OWNER, `/api/ai/jobs` 등록(이름·연락처 포함 입력) → 저장된 request_payload 에서 제거됨 → 워커가 Mock 으로 SUCCEEDED, 이력 QUEUED→STARTED→SUCCEEDED. `/api/rules` 7건. (상세 로그는 아래 QA 절)

## QA (2026-11-10, compose 기동 상태에서 curl)
- `POST /api/auth/login`(superadmin) → `GET /api/roles/me` = `{"usertype":"SA","role":"OWNER"}`; `GET /api/roles` 에 SB→COUNSELOR, SC/SA→OWNER 매핑 확인.
- `GET /api/rules` 7개 코드 모두 v1 active.
- `POST /api/ai/jobs` 입력에 studentName·guardianPhone·school·메모 속 전화번호 포함 → 저장된 request_payload 에서 키 3개 제거, 전화번호 1건 `[전화번호]` 마스킹, 활성 `DIAGNOSIS_PROMPT v1` 첨부. 15초 내 워커가 Mock 으로 SUCCEEDED, 이력 QUEUED→STARTED→SUCCEEDED.
- QUEUED 작업 재처리 요청 409, `AI_CALLBACK_TOKEN` 미설정 시 콜백 503.
- `lms_staff_role` 로 superadmin 을 TEACHER 로 바꾸면 등록 403, 목록 200 (OWNER 오버라이드 복원 후 삭제).
- `AI_PIPELINE_URL=http://127.0.0.1:9/pipeline`(연결 불가) 로 재기동 → 호출 실패가 FAILED 로 기록되고 QUEUED 로 복귀, `next_attempt_at` 2분 뒤(지수 백오프), 이력에 RETRY. Mock 어댑터로 복원.
