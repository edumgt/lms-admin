# LMS Admin (backoffice)

Spring Boot 4 REST API (`/api/**`, JWT) + Vanilla JS SPA in `fe/`. Shares the `kheng` MariaDB with `lms-student`, which owns the database container and the LMS schema (`lms_*` tables, see its `src/main/resources/db/migration/`). Start `lms-student` first; this backend logs an error at startup when `lms_schema_version` is below `LmsSchemaCheck.REQUIRED_VERSION`.

## Run

Start both projects from a checkout where `lms-student` and `lms-admin` are sibling directories. The script waits for the student database and backend before starting the admin stack. Local Compose does not require the production Caddy network.

```bash
bash deploy/local/up.sh   # FE at http://localhost:18080, API proxied under /api
```

Set `FE_PORT` to use a different admin port. You can also run each project's `docker compose up -d --build --wait` separately, starting `lms-student` first.

On the production server, `deploy/server/deploy.sh` adds the external Caddy network through `deploy/server/compose.yaml`.

## LMS modules (`src/main/java/com/kh/lms/`)

- `role/` — OWNER(대표) / COUNSELOR(상담실장) / TEACHER(강사). Derived from the legacy `usertype` (SA·SC→OWNER, SB→COUNSELOR, TT→TEACHER) unless overridden in `lms_staff_role`. `GET /api/roles/me`, `GET /api/roles`, `PUT|DELETE /api/roles/{userid}`. Controllers call `api.requireRole(request, LmsRole...)`.
- `ai/` — AI pipeline job queue (`lms_ai_job`). `AiJobService.enqueue(type, studentSn, refTable, refSn, input, actor)` de-identifies the input (`Deidentifier`), attaches the active prompt from `lms_rule_asset`, and `AiJobWorker` submits it through `AiPipelineClient` (mock when `AI_PIPELINE_URL` is empty, HTTP otherwise). Retries with exponential backoff up to `max_attempts`, then `DEAD` until `POST /api/ai/jobs/{sn}/retry`. Async pipelines answer 202 and later call `POST /api/ai/callbacks/{sn}` with `X-Pipeline-Token: $AI_CALLBACK_TOKEN`. Implement `AiJobResultHandler` per job type to write results into domain tables.
- `intake/` — 접수 관리 (`/api/intakes`, COUNSELOR 이상). 접수는 lms-student 공개 폼이 `lms_intake` 에 만들고, 여기서 목록·상세(`lms_intake_log` 이력)·상태 전이(RECEIVED→CONTACTED→RESERVED→DONE, 종료 전 CANCELLED)·담당 배정·내용 수정·학생 전환(`POST /{sn}/convert`: 보호자 전화번호 재사용 + `lms_student` 생성 + `student_sn` 연결)을 한다. FE `#/intakes` (`pages/intakes.js`).
- `leveltest/` — 레벨테스트 정의(`lms_level_test`, 문항 소스는 레거시 `wiz_test`→`khtestqstn`→`khqstn`)·응시 링크 발급(`POST /api/level-tests/issue`, `POST /api/intakes/{sn}/level-test`; 링크는 `STUDENT_BASE_URL/level-test/{token}`, 알림톡은 `lms_notification` MOCK 이력)·응시 조회·자동채점(`POST /api/level-tests/attempts/{sn}/score`, `ScoringWorker` 30초 주기). 정답은 `khqstn.jungdap`/`khqstnans.answord`, 규칙은 활성 `LEVEL_TEST_SCORING`(areas, pointsPerItem, areaWeights?, levelBands). 수치는 코드로만 산출한다.
- `diagnosis/` — 진단서(`/api/diagnoses`): 채점 직후 DRAFT 생성(취약 영역, 권장 레벨, `CLASS_PLACEMENT` 규칙 → 권장 반) + `AiJobService.enqueue(DIAGNOSIS)` 로 설명 문구 요청, `DiagnosisResultHandler` 가 `summary_text` 반영(운영자가 고친 문구는 덮어쓰지 않음). `POST /{sn}/confirm` 은 OWNER 만: `lms_student.level_code/class_sn`, `lms_class_student`, 반을 고르면 ENROLLED.
- `student/` — LMS 학생·보호자(`/api/lms-students`): 목록·상세(접수·응시·진단·반 이력·출결 누계·상담 기록)·직접 등록(전화/방문 → 접수 이력도 생성)·수정·보호자 수정·반 이동·레거시 학습 계정(`usert.userid`) 연결·상담 기록. 조회는 TEACHER 포함, 변경은 COUNSELOR 이상.
- `classroom/` — 반(`/api/classes`): 목록(강사는 `mine`)·상세(학생·회차 수)·생성(OWNER)·수정·상태, 회차 생성(`POST /{sn}/sessions/generate {from,to}` 요일 규칙, 보강 회차 추가), `/api/sessions`: 날짜별 회차·출석부(`GET/PUT /{sn}/attendance`)·데일리 테스트(`PUT /{sn}/daily-tests`)·회차 상태/주제. TEACHER 는 `lms_class.teacher_userid` 가 본인인 반만.
- `homework/` — 숙제(`/api/homework`): 문항 세트(강사 작성 APPROVED / AI 보충 DRAFT→승인, `HomeworkResultHandlers.HomeworkItems`), 반·학생 배포, 제출(정답 비교 자동 채점)·검토, 오답 피드백(AI 초안 `HomeworkResultHandlers.FeedbackDraft` → 강사 확정·발행 → 배포 건 COMPLETED). TEACHER 는 담당 반 학생만. 학생 제출 화면은 lms-student.
- `report/` — 학부모 리포트(`/api/reports`): `ReportService.buildMetrics` 가 출결·성취도(영역별 데일리 테스트)·숙제·오답·다음 과제를 코드로 집계 → `lms_report` DRAFT(view_token) + AI REPORT 큐 초안(`ReportResultHandler`) → 상담실장/대표 승인 → `NotificationService` 가 `AlimtalkClient`(기본 `MockAlimtalkClient`, `ALIMTALK_PROVIDER=mock`) 로 링크 발송(`lms_notification`) → SENT, 열람 시 `viewed_at`. 보호자 `alimtalk_optin='N'` 이면 발송 차단. `lms_report_schedule` + `ReportScheduleWorker` 로 주 2회 자동 초안. 열람 페이지는 lms-student `/report/{view_token}`.
- `rule/` — versioned rules, prompts and templates (`/api/rules`). 화면 `#/rules`(버전 보기·새 버전·활성화). AI 큐 모니터 `#/ai-jobs`, LMS 역할 관리 `#/roles`(회원관리 메뉴). 4xx 사유는 `LmsExceptionAdvice` 가 `{message}` 로 통일. 테스트 데이터 정리 SQL: `hermes/workspace/enhancements/cleanup-test-data.sql`. One active version per code; the seed codes are `LEVEL_TEST_SCORING`, `CLASS_PLACEMENT`, `DIAGNOSIS_PROMPT`, `FEEDBACK_PROMPT`, `HOMEWORK_PROMPT`, `REPORT_PROMPT`, `PARENT_REPORT`.

Environment: `STUDENT_BASE_URL`, `ALIMTALK_PROVIDER`(mock), `REPORT_VIEW_DAYS`, `REPORT_SCHEDULE_ENABLED`, `LEVELTEST_AUTO_SCORE`, `AI_PIPELINE_URL`, `AI_PIPELINE_TOKEN`, `AI_CALLBACK_TOKEN`, `AI_RUNNING_TIMEOUT_MINUTES`, `AI_WORKER_ENABLED`, `AI_WORKER_BATCH`, `AI_WORKER_DELAY_MS` (see `application.properties`).
