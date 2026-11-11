# TODO — lms-admin (2026-11-11 11:05 갱신 — 4단계 진행 중, 미커밋 작업 있음)

## 현재 상태
- 1단계 기반, 2단계 접수 관리(f884acb), 3단계 **레벨테스트 발급·자동채점·진단서·반 배정 완료** (커밋 "feat(HX-005): 레벨테스트 발급…").
  - `com.kh.lms.leveltest` (`/api/level-tests`, `ScoringWorker`), `com.kh.lms.diagnosis` (`/api/diagnoses`, `DiagnosisResultHandler`), `com.kh.lms.classroom` (`/api/classes`), `LmsRows`.
  - FE `#/level-tests`, `#/diagnoses`, 접수 모달 "레벨테스트 링크 발급". 메뉴 운영관리 아래 3건.
  - E2E 검증 완료(발급→lms-student 응시→채점 17/35→진단서+Mock AI 문구→반 생성→OWNER 확정→학생 ENROLLED). Playwright: 두 화면 1920×1080 세로 스크롤 없음, 모달 정중앙, 콘솔 오류 없음.
- HX-005 티켓: 범위 전부 구현. status 는 proposed 그대로 두고 진행 메모만 추가 → 사람이 검토 후 done 으로.
- 실행: lms-student 먼저 기동 후 `FE_PORT=18080 docker compose up -d --build`. env `STUDENT_BASE_URL`(기본 http://localhost:8081) 이 응시 링크 도메인. 테스트 계정 superadmin·lect002(OWNER), admin1111·lect001(COUNSELOR), 비밀번호 123456.
- Hermes 데몬: 이 레포 **pause 상태** (`hermes-fleet resume lms-admin`). 푸시는 안 함.

## 4단계 진행 중 (2026-11-11 11:05, 작성 완료·컴파일 통과·도커 빌드/검증 전, 아직 미커밋)
- 작성됨: `com.kh.lms.student.{StudentService, StudentApiController}` (`/api/lms-students`), `com.kh.lms.classroom.{ClassService, SessionApiController}` + `ClassApiController` 확장(`/api/classes/{sn}`, sessions, `/api/sessions/**`), FE `pages/lmsStudents.js`(#/lms-students), `pages/classes.js`(#/classes, #/attendance), 메뉴 3건.
- 남은 것: `docker compose up -d --build` 후 `/tmp/.../scratchpad/e2e_stage4.sh` 류의 curl 검증(학생 등록·반 이동·회차 생성·출결·데일리 테스트·강사 권한), Playwright 화면 확인, 커밋, 대시보드 LMS 타일.
- 중단됐다면: `git status` 로 미커밋 파일 확인 → `mvn -q -o -DskipTests compile` → 빌드 → 검증 → 커밋 순.

## 4단계 (이 레포 몫) — 계획: 학생·반·출석부 (요구사항 2-3/2-4)
1. **학생 관리 화면** `#/lms-students`: `lms_student` 목록(상태·레벨·반 필터, 보호자 연락처) + 상세(접수·응시·진단·반 이력), 수동 등록(전화·방문 접수 `source=PHONE|VISIT` 도 여기서), 레거시 `usert` 계정 연결(userid).
2. **반 관리 확장** `classroom/`: 반 상세(학생 목록·강사·시간표), 반 이동(`lms_class_student` left_at/joined_at), 정원 경고. 기존 `/s/bunbanList`(레거시 분반)와의 관계는 `legacy_cu_no` 로만 연결.
3. **출석부 (강사 화면, TEACHER 허용)**: `lms_class_session` 회차 생성(요일 규칙으로 월 단위 자동 생성) + `lms_attendance` 출결 입력(출석/지각/결석/보강) + 데일리 테스트 `lms_daily_test_result`. 강사는 자기 반만(`lms_class.teacher_userid`).
4. **대시보드 타일**: 오늘 접수·채점 대기·확정 대기·오늘 출결 미입력 반 — `pages/dashboard.js` 에 LMS 카드 추가.
5. 그 다음 5단계 숙제·오답 피드백(AI HOMEWORK/FEEDBACK 큐 + `AiJobResultHandler` 구현체), 6단계 리포트·알림톡(`AlimtalkClient` 인터페이스 + Mock, `lms_report.view_token` 발급).

## 메모
- 4xx `{message}` 는 컨트롤러별 `@ExceptionHandler` → 공통 `@RestControllerAdvice` 로 통합 검토(role/rule/ai 컨트롤러는 아직 아님).
- DATETIME 응답은 `LmsRows.normalize` 로 KST 문자열 통일. 새 서비스는 모두 이 유틸을 쓸 것.
- 채점 규칙 `areaWeights`(영역별 가중치) 는 코드가 지원하지만 시드 규칙엔 없음. 발주처 규칙 입수 시 `POST /api/rules` 로 새 버전 활성화.
- 진단서 문구: 운영자가 저장하면 `ai_job_sn` 을 비워 늦게 온 AI 결과가 덮어쓰지 않음. "AI 다시 생성" 은 새 작업으로 교체.
- 문항 소스 시험 `2311045428`(진단평가 테스트[1]) 는 1번 문항에 정답이 없어 35/36 만 채점됨 — 문항 관리에서 정답 보완 필요.
