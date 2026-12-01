# LMS Admin (백오피스)

Spring Boot 4 REST API(`/api/**`, JWT)와 `fe/`의 Vanilla JS SPA로 구성된 학원 운영 백오피스입니다.  
`lms-student`와 동일한 `kheng` MariaDB를 공유하며, 데이터베이스 컨테이너와 LMS 스키마(`lms_*` 테이블, `lms-student/src/main/resources/db/migration/`)는 `lms-student`가 소유합니다. `lms-student`를 먼저 기동해야 하며, `lms_schema_version`이 `LmsSchemaCheck.REQUIRED_VERSION` 미만이면 시작 시 오류를 기록합니다.

---

## 주요 기능

### 1. 운영 현황 대시보드 · 역할 및 권한 관리 (`role/`)
- **대시보드 (`#/dashboard`)**: 오늘 접수·채점 대기·출결 미입력·숙제 검토 등 실시간 운영 지표와 월별 매출 추이, 강좌별 수강인원, 시험별 응시인원을 한눈에 확인합니다.
- **역할 기반 접근 제어 (`#/roles`)**: `OWNER`(대표) / `COUNSELOR`(상담실장) / `TEACHER`(강사) 3단계 역할을 지원합니다.
  - 기본 역할은 레거시 `usertype`(SA·SC → `OWNER`, SB → `COUNSELOR`, TT → `TEACHER`)에서 유도되며 `lms_staff_role`로 개별 재정의할 수 있습니다.
  - API: `GET /api/roles/me`, `GET /api/roles`, `PUT|DELETE /api/roles/{userid}` (컨트롤러는 `api.requireRole(request, LmsRole...)`으로 검증)

![운영 현황 대시보드](docs/images/dashboard.png)

---

### 2. 상담 · 입학 관리 (`intake/`, `leveltest/`, `diagnosis/`)

#### 상담 · 레벨테스트 접수 (`intake/`, `#/intakes`)
- `lms-student` 공개 폼으로 접수된 `lms_intake` 신청 및 전화·방문 접수를 통합 관리합니다(`COUNSELOR` 이상).
- 목록·상세(`lms_intake_log` 이력), 상태 전이(`RECEIVED` → `CONTACTED` → `RESERVED` → `DONE`, 종료 전 `CANCELLED`), 담당자 배정, 내용 수정, 학생 전환(`POST /api/intakes/{sn}/convert`: 보호자 전화번호 재사용 + `lms_student` 생성 + `student_sn` 연결)을 지원합니다.

![상담·레벨테스트 접수 관리](docs/images/intakes.png)

#### 레벨테스트 출제 · 응시 · 자동채점 (`leveltest/`)
- 레거시 문항 소스(`wiz_test` → `khtestqstn` → `khqstn`) 기반 레벨테스트 정의(`lms_level_test`) 및 응시 링크 발급(`POST /api/level-tests/issue`, `POST /api/intakes/{sn}/level-test`)을 제공합니다.
- 발급 링크는 `STUDENT_BASE_URL/level-test/{token}` 형태이며, 알림톡은 `lms_notification` MOCK 이력으로 기록됩니다.
- 자동채점(`POST /api/level-tests/attempts/{sn}/score`, `ScoringWorker` 30초 주기)은 `khqstn.jungdap`/`khqstnans.answord` 정답과 활성 `LEVEL_TEST_SCORING` 규칙(`areas`, `pointsPerItem`, `areaWeights?`, `levelBands`)을 기반으로 **코드로만 수치를 산출**합니다.

#### 진단서 및 반 배정 확정 (`diagnosis/`)
- 채점 직후 취약 영역·권장 레벨·권장 반(`CLASS_PLACEMENT` 규칙)이 포함된 `DRAFT` 진단서를 생성하고, `AiJobService.enqueue(DIAGNOSIS)`로 설명 문구 초안을 요청합니다(`DiagnosisResultHandler`가 `summary_text`에 반영하며 운영자가 수정한 문구는 덮어쓰지 않음).
- `POST /api/diagnoses/{sn}/confirm`은 `OWNER`만 실행할 수 있으며 `lms_student.level_code`/`class_sn`, `lms_class_student`를 반영하고 반 선택 시 `ENROLLED` 상태로 전환합니다.

---

### 3. 재원생 · 반 운영 · 출결 관리 (`student/`, `classroom/`)

#### LMS 학생 · 보호자 관리 (`student/`, `/api/lms-students`)
- 학생 목록·상세(접수·응시·진단·반 이력·출결 누계·상담 기록), 전화/방문 직접 등록(접수 이력 자동 생성), 학생·보호자 정보 수정, 반 이동, 레거시 학습 계정(`usert.userid`) 연결, 상담 기록을 관리합니다.
- 조회는 `TEACHER` 포함 전체 운영자, 변경은 `COUNSELOR` 이상 권한이 필요합니다.

#### 반 · 수업 회차 · 출석부 · 데일리 테스트 (`classroom/`, `/api/classes`, `/api/sessions`)
- 반 목록(강사는 `mine` 기준 담당 반만 조회)·상세(학생·회차 수)·생성(`OWNER`)·수정·상태 관리를 제공합니다.
- 요일 규칙 기반 회차 일괄 생성(`POST /api/classes/{sn}/sessions/generate {from, to}`) 및 보강 회차 추가를 지원합니다.
- 날짜별 회차 조회, 출석부(`GET/PUT /api/sessions/{sn}/attendance`), 데일리 테스트(`PUT /api/sessions/{sn}/daily-tests`), 회차 상태·주제를 관리하며 `TEACHER`는 `lms_class.teacher_userid`가 본인인 반만 접근합니다.

![반 운영 · 회차 및 출석부 관리](docs/images/class-detail.png)

---

### 4. 숙제 · 오답 피드백 (`homework/`, `/api/homework`)
- **문항 세트 및 배포**: 강사 직접 작성(`APPROVED`) 및 AI 보충 숙제(`DRAFT` → 승인, `HomeworkResultHandlers.HomeworkItems`)를 반·학생 단위로 배포합니다.
- **제출 검토 및 오답 피드백**: 학생 제출 답안(`lms-student`)의 정답 비교 자동 채점·검토를 지원하며, AI 오답 피드백 초안(`HomeworkResultHandlers.FeedbackDraft`)을 강사가 확정·발행하면 배포 건이 `COMPLETED`로 완료됩니다(`TEACHER`는 담당 반 학생만 관리).

---

### 5. 학부모 리포트 · 알림톡 발송 (`report/`, `/api/reports`)
- `ReportService.buildMetrics`가 출결·성취도(영역별 데일리 테스트)·숙제·오답·다음 과제를 코드로 집계해 `lms_report` `DRAFT`(`view_token` 포함)를 만들고 AI 리포트 초안(`ReportResultHandler`)을 생성합니다.
- 상담실장/대표 승인 후 `NotificationService`가 `AlimtalkClient`(기본 `MockAlimtalkClient`, `ALIMTALK_PROVIDER=mock`)로 열람 링크(`lms-student` `/report/{view_token}`)를 발송(`lms_notification`)하여 `SENT`로 전환되며, 학부모 열람 시 `viewed_at`이 기록됩니다.
- 보호자 `alimtalk_optin='N'`인 경우 발송이 차단되며, `lms_report_schedule` + `ReportScheduleWorker`로 주 2회 자동 초안을 생성합니다.

---

### 6. AI 파이프라인 · 룰 및 프롬프트 운영 (`ai/`, `rule/`)

#### AI 작업 큐 (`ai/`, `#/ai-jobs`)
- `AiJobService.enqueue(type, studentSn, refTable, refSn, input, actor)`가 입력을 비식별화(`Deidentifier`)하고 `lms_rule_asset`의 활성 프롬프트를 결합해 `lms_ai_job` 큐에 적재합니다.
- `AiJobWorker`가 `AiPipelineClient`(`AI_PIPELINE_URL` 미설정 시 mock, 설정 시 HTTP)로 요청하며, 실패 시 `max_attempts`까지 지수 백오프로 재시도 후 `DEAD` 상태로 전환됩니다(`POST /api/ai/jobs/{sn}/retry`로 수동 재시도).
- 비동기 파이프라인은 HTTP 202 응답 후 `POST /api/ai/callbacks/{sn}`(`X-Pipeline-Token: $AI_CALLBACK_TOKEN`)로 결과를 전달하며, 작업 유형별 `AiJobResultHandler`가 도메인 테이블에 반영합니다.

#### 버전 관리 룰 · 프롬프트 (`rule/`, `#/rules`, `/api/rules`)
- 규칙·프롬프트·템플릿의 버전 조회, 새 버전 생성, 활성화를 관리합니다(코드당 1개의 활성 버전 유지).
- 기본 시드 코드: `LEVEL_TEST_SCORING`, `CLASS_PLACEMENT`, `DIAGNOSIS_PROMPT`, `FEEDBACK_PROMPT`, `HOMEWORK_PROMPT`, `REPORT_PROMPT`, `PARENT_REPORT`
- 4xx 오류 응답은 `LmsExceptionAdvice`가 `{message}` 형식으로 통일합니다.

---

## 실행 방법 (Run)

`lms-student`와 `lms-admin`이 같은 상위 디렉터리에 나란히 체크아웃된 상태에서 실행합니다. 로컬 스크립트는 학생 DB와 백엔드가 준비될 때까지 대기한 뒤 어드민 스택을 기동하며, 운영 Caddy 네트워크를 필요로 하지 않습니다.

```bash
bash deploy/local/up.sh   # FE: http://localhost:18080 (API는 /api로 프록시)
```

- 다른 포트를 사용하려면 `FE_PORT` 환경 변수를 지정합니다.
- `lms-student`를 먼저 기동한 뒤 각 프로젝트에서 `docker compose up -d --build --wait`를 개별 실행할 수도 있습니다.
- 운영 서버에서는 `deploy/server/deploy.sh`가 `deploy/server/compose.yaml`을 통해 외부 Caddy 네트워크를 연결합니다.
- 테스트 데이터 정리 SQL: `hermes/workspace/enhancements/cleanup-test-data.sql`

---

## 환경 변수 (Environment)

자세한 기본값은 `application.properties`를 참고하세요.

| 구분 | 변수명 | 설명 |
| --- | --- | --- |
| 학생 포털·알림 | `STUDENT_BASE_URL` | 레벨테스트·리포트 링크의 학생 포털 기본 URL |
| | `ALIMTALK_PROVIDER` | 알림톡 발송 어댑터 (기본 `mock`) |
| 리포트·채점 | `REPORT_VIEW_DAYS` | 학부모 리포트 열람 링크 유효 일수 |
| | `REPORT_SCHEDULE_ENABLED` | 주 2회 리포트 자동 초안 워커 활성화 여부 |
| | `LEVELTEST_AUTO_SCORE` | 레벨테스트 자동채점 워커 활성화 여부 |
| AI 파이프라인 | `AI_PIPELINE_URL` | 외부 AI 파이프라인 엔드포인트 (비어 있으면 mock) |
| | `AI_PIPELINE_TOKEN` | AI 파이프라인 호출 인증 토큰 |
| | `AI_CALLBACK_TOKEN` | 비동기 콜백(`X-Pipeline-Token`) 검증 토큰 |
| | `AI_RUNNING_TIMEOUT_MINUTES` | 실행 중 작업 타임아웃(분) |
| | `AI_WORKER_ENABLED`, `AI_WORKER_BATCH`, `AI_WORKER_DELAY_MS` | AI 큐 워커 활성화·배치 크기·폴링 간격(ms) |
