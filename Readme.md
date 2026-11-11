# LMS Admin (backoffice)

Spring Boot 4 REST API (`/api/**`, JWT) + Vanilla JS SPA in `fe/`. Shares the `kheng` MariaDB with `lms-student`, which owns the database container and the LMS schema (`lms_*` tables, see its `src/main/resources/db/migration/`). Start `lms-student` first; this backend logs an error at startup when `lms_schema_version` is below `LmsSchemaCheck.REQUIRED_VERSION`.

## Run

```bash
FE_PORT=18080 docker compose up -d --build   # FE at http://localhost:18080, API proxied under /api
```

## LMS modules (`src/main/java/com/kh/lms/`)

- `role/` — OWNER(대표) / COUNSELOR(상담실장) / TEACHER(강사). Derived from the legacy `usertype` (SA·SC→OWNER, SB→COUNSELOR, TT→TEACHER) unless overridden in `lms_staff_role`. `GET /api/roles/me`, `GET /api/roles`, `PUT|DELETE /api/roles/{userid}`. Controllers call `api.requireRole(request, LmsRole...)`.
- `ai/` — AI pipeline job queue (`lms_ai_job`). `AiJobService.enqueue(type, studentSn, refTable, refSn, input, actor)` de-identifies the input (`Deidentifier`), attaches the active prompt from `lms_rule_asset`, and `AiJobWorker` submits it through `AiPipelineClient` (mock when `AI_PIPELINE_URL` is empty, HTTP otherwise). Retries with exponential backoff up to `max_attempts`, then `DEAD` until `POST /api/ai/jobs/{sn}/retry`. Async pipelines answer 202 and later call `POST /api/ai/callbacks/{sn}` with `X-Pipeline-Token: $AI_CALLBACK_TOKEN`. Implement `AiJobResultHandler` per job type to write results into domain tables.
- `intake/` — 접수 관리 (`/api/intakes`, COUNSELOR 이상). 접수는 lms-student 공개 폼이 `lms_intake` 에 만들고, 여기서 목록·상세(`lms_intake_log` 이력)·상태 전이(RECEIVED→CONTACTED→RESERVED→DONE, 종료 전 CANCELLED)·담당 배정·내용 수정·학생 전환(`POST /{sn}/convert`: 보호자 전화번호 재사용 + `lms_student` 생성 + `student_sn` 연결)을 한다. FE `#/intakes` (`pages/intakes.js`).
- `rule/` — versioned rules, prompts and templates (`/api/rules`). One active version per code; the seed codes are `LEVEL_TEST_SCORING`, `CLASS_PLACEMENT`, `DIAGNOSIS_PROMPT`, `FEEDBACK_PROMPT`, `HOMEWORK_PROMPT`, `REPORT_PROMPT`, `PARENT_REPORT`.

Environment: `AI_PIPELINE_URL`, `AI_PIPELINE_TOKEN`, `AI_CALLBACK_TOKEN`, `AI_RUNNING_TIMEOUT_MINUTES`, `AI_WORKER_ENABLED`, `AI_WORKER_BATCH`, `AI_WORKER_DELAY_MS` (see `application.properties`).
