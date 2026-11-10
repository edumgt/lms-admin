# TODO — lms-admin (2026-11-10 17:30 중단, 다음 날 이어서)

## 현재 상태
- 1단계(기반) 완료·커밋: `com.kh.lms.{role,ai,rule}`, `LmsSchemaCheck`, `ApiSupport.requireRole`. 스키마 DDL 은 lms-student 소유(`db/migration`), 이 레포는 `REQUIRED_VERSION` 만 올림.
- 실행: lms-student 먼저 기동 후 `FE_PORT=18080 docker compose up -d --build`. 로그인 superadmin/123456 → OWNER.
- 분담·우선순위: `hermes/backlog/README.md` 하단. 이 레포 = 2-3 운영자, 2-4 강사, 2-5 리포트·알림톡, 2-6 AI 연동.

## 2단계: 접수 관리 (HX-005 전반부) — 다음 작업
1. **백엔드** `src/main/java/com/kh/lms/intake/IntakeAdminApiController.java` + `IntakeService.java` (JdbcTemplate, `api.requireRole(request, LmsRole.COUNSELOR)`; OWNER 자동 통과, TEACHER 403)
   - `GET /api/intakes?status=&kind=&q=&from=&to=&page=&size=` → `{items, total, page, size}` (`ApiSupport.page()` 참고). q 는 student_name/guardian_phone LIKE
   - `GET /api/intakes/stats` → 상태별 건수(RECEIVED/CONTACTED/RESERVED/DONE/CANCELLED), 오늘 접수 수
   - `GET /api/intakes/{sn}` → 접수 + `lms_intake_log` 이력 + 연결 student_sn
   - `PATCH /api/intakes/{sn}/status` `{status, note?, reservedAt?, assignedTo?}` → 전이 검증(RECEIVED→CONTACTED→RESERVED→DONE, 어디서든 CANCELLED), `lms_intake_log` 기록(actor=JWT subject)
   - `PUT /api/intakes/{sn}` 메모·학교·학년·희망일정 수정
   - `POST /api/intakes/{sn}/convert` → `lms_guardian`(phone 기준 재사용) + `lms_student`(status TESTED 또는 PROSPECT) 생성, `lms_intake.student_sn` 연결. 3단계 레벨테스트 링크 발급의 선행.
2. **프런트** (`fe/public/static/js`, ES modules: `pages/*.js` 가 `export async function renderXxx(view, ...)`, `api.get/post` from `../api.js`, `esc` from `../dom.js`, `confirmModal` from `../modal.js`; 라우트·메뉴는 `app.js`/`menu.js` 의 기존 항목(예: 보호자 `#/guardians`) 패턴 복제)
   - `pages/intakes.js`: 목록(상태 칩 필터 + 종류 + 검색, 테이블: 접수일·종류·학생·학년·보호자 연락처·희망일정·상태·담당), 행 클릭 → 상세 패널/모달(이력 타임라인, 상태 변경 버튼, 예약일시 입력, 담당 배정 select = `GET /api/roles` 의 COUNSELOR/OWNER, "학생으로 전환" 버튼)
   - 메뉴 "접수 관리" (운영 그룹 상단). 1920×1080 세로 스크롤 없음 규약 준수(`hermes-fleet/templates/org.yaml` frontend_guide 참고), 브라우저 confirm 대신 `confirmModal`.
3. **검증**: curl 로 상태 전이·403·convert, FE 에서 목록/상세. 완료 후 `hermes/backlog/HX-005-ticket.md` 는 자동채점 부분이 남으므로 status 유지(proposed→todo 는 사람 승인), 진행 메모만 추가.

## 3단계 (이 레포 몫, 접수 관리 다음)
- 레벨테스트 링크 발급(`lms_test_attempt` 생성 + access_token, lms-student 응시 URL 안내), 자동채점(`LEVEL_TEST_SCORING` 룰, khqstnans 정답), `lms_diagnosis` DRAFT + `AiJobService.enqueue(DIAGNOSIS...)`, `AiJobResultHandler` 구현체(type=DIAGNOSIS → summary_text), 반 배정 권장·OWNER 확정.
- 알림톡: 업체 미정 → `AlimtalkClient` 인터페이스 + Mock 먼저. 발주처 파이프라인 명세 확정 시 `HttpAiPipelineClient` 만 수정.

## 메모
- HX-005/006/007 은 proposed(기능 강화 티켓은 자동 승인 제외). 크루에 맡길 거면 `hermes-fleet approve lms-admin HX-005`.
- 접수 관리 UI 가 끝나면 `Readme.md` 의 LMS modules 절에 `intake/` 추가.
