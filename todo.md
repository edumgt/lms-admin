# TODO — lms-admin (2026-11-11 09:15 갱신)

## 현재 상태
- 1단계(기반) 완료: `com.kh.lms.{role,ai,rule}`, `LmsSchemaCheck`(REQUIRED_VERSION=**2**), `ApiSupport.requireRole`.
- 2단계 **접수 관리 완료·커밋**: `com.kh.lms.intake.{IntakeService, IntakeAdminApiController}` (`/api/intakes` 목록·stats·assignees·상세·PATCH status/assign·PUT·POST convert), FE `pages/intakes.js` + 메뉴 "운영관리 > 접수 관리" (`#/intakes`), `api.patch` 추가. curl·Playwright 검증 완료(1920×1080 세로 스크롤 없음, 모달 정중앙, TEACHER 403).
- HX-005 티켓은 proposed 유지 + 진행 메모(접수 관리 완료, 자동채점 이후 남음). 푸시는 안 함.
- 실행: lms-student 먼저 기동 후 `FE_PORT=18080 docker compose up -d --build`. 로그인 superadmin/123456 → OWNER. 테스트 계정 lect002/123456(SC→OWNER), admin1111·lect001(SB→COUNSELOR).
- Hermes 데몬: 이 레포 **pause 상태** (`hermes-fleet pause lms-admin`, 2026-11-11). 재개는 `hermes-fleet resume lms-admin`.

## 3단계 (이 레포 몫) — 다음 작업: 레벨테스트 발급 → 자동채점 → 진단서 → 반 배정 (HX-005 후반부)
1. **레벨테스트 링크 발급** `com.kh.lms.leveltest`: `POST /api/intakes/{sn}/level-test` 또는 `POST /api/students/{sn}/level-tests` → `lms_level_test`(활성 시험 1개 선택) + `lms_test_attempt`(access_token UUID, expires_at, status READY) 생성, 응답에 lms-student 응시 URL `http://<student>/level-test/{token}`. 접수 상세 모달의 "학생으로 전환" 옆에 "레벨테스트 링크 발급" 버튼(전환된 접수만), 링크 복사 + 알림톡 Mock 발송.
2. **자동채점** `LevelTestScoringService`: `lms_test_attempt(status=SUBMITTED)` + `lms_test_answer` 를 `lms_rule_asset` 활성 `LEVEL_TEST_SCORING`(areas, pointsPerItem, levelBands) 로 채점, 정답은 `khqstnans`. `total_score/max_score/area_scores(JSON)`, status SCORED. 수치는 코드로만, AI 미사용. 트리거: `POST /api/level-tests/attempts/{sn}/score` + 워커(주기적으로 SUBMITTED 스캔).
3. **진단서**: 채점 후 `lms_diagnosis` DRAFT 생성 → `AiJobService.enqueue(AiJobType.DIAGNOSIS, studentSn, "lms_diagnosis", diagnosisSn, input)`; `AiJobResultHandler` 구현체(`@Component`, type=DIAGNOSIS) 가 `summary_text` 갱신. FE 진단서 목록/상세 모달(DRAFT→CONFIRMED, OWNER 확정).
4. **반 배정**: `CLASS_PLACEMENT` 규칙으로 `recommend_class_sn`, OWNER 만 `confirmed_class_sn` 확정 → `lms_student.class_sn`, `lms_class_student`.
5. 알림톡: `AlimtalkClient` 인터페이스 + Mock(`lms_notification` 기록만). 업체 확정 시 구현체 교체.

## 메모
- 4xx 메시지는 컨트롤러별 `@ExceptionHandler(ResponseStatusException)` 로 `{message}` 내려줌(role/rule 컨트롤러는 아직 아님 → 공통 `@RestControllerAdvice` 로 올리는 것 검토).
- DATETIME 응답은 `IntakeService.normalize` 처럼 KST 벽시계 문자열로 통일할 것(Jackson 기본은 UTC ISO).
- HX-006/007 proposed. 크루에 맡길 거면 `hermes-fleet approve lms-admin HX-00n` (HX-005 는 접수 관리가 이미 끝났으니 범위 축소 후).
