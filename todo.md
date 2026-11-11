# TODO — lms-admin (2026-11-11 12:00 갱신)

## 현재 상태
- 1단계 기반 → 2단계 접수 관리 → 3단계 레벨테스트·채점·진단서·반 배정 → 4단계 학생 관리·반 운영·출석부(4c4d5bd) → 대시보드 LMS 타일(4482044) → **5단계 숙제·오답 피드백 완료·커밋(afb173e)**. 학생 쪽 제출 화면은 lms-student 에 구현됨(계정 연결 기준 `wiz_member.id`).
  - 패키지: `com.kh.lms.{role, ai, rule, intake, leveltest, diagnosis, classroom, student, homework}`, 공통 `LmsRows`, `LmsDashboardApiController`.
  - FE(운영관리 메뉴): `#/intakes` 접수 관리, `#/level-tests` 레벨테스트 응시, `#/diagnoses` 진단서·반 배정, `#/lms-students` 학생 관리(LMS), `#/classes` 반 운영, `#/attendance` 출석부, `#/homework` 숙제·오답 피드백(+`#/homework-review`). 대시보드 page-head 에 역할별 LMS 타일.
  - 검증: curl E2E(학생 등록·반 이동·정원 409·회차 생성 13건·출결·데일리 테스트·휴강 409·강사 담당 반 403) + Playwright(세 화면 1920×1080 세로 스크롤 없음, 모달 정중앙, 콘솔 오류 없음).
- 티켓: HX-005(접수·채점·진단)·HX-006(출석부·숙제) 범위 전부 구현(proposed + 진행 메모 → 사람 검토 후 done), HX-007 리포트·알림톡 미착수.
- 학습 계정 연결: 학생 사이트 로그인 테이블은 `wiz_member`(usert 아님). `LmsStudentService` 검색·검증은 둘 다 허용. 테스트: lmskim01 ↔ lms_student 3.
- 실행: lms-student 먼저 기동 후 `FE_PORT=18080 docker compose up -d --build`. env `STUDENT_BASE_URL`(응시 링크 도메인). 테스트 계정 superadmin·lect002(OWNER), admin1111·lect001(COUNSELOR), 비밀번호 123456. 강사 테스트는 `PUT /api/roles/{id} {role:TEACHER}` 오버라이드 후 반 `teacherUserid` 지정.
- 주의: 새 컨트롤러 클래스 이름이 `com.kh.api` 의 레거시 클래스와 겹치면 Spring bean 이름 충돌로 기동 실패 → `Lms*` 접두사 사용(`LmsStudentApiController`).
- Hermes 데몬: 이 레포 **pause 상태** (`hermes-fleet resume lms-admin`). 푸시는 안 함.

## 5단계 완료 내역 (참고)
- `HomeworkService`: 문항 세트(강사 APPROVED / AI DRAFT→approve), `assign`(반 현재 소속 + 학생 지정, INSERT IGNORE), `submit`(정답 비교 자동 채점: 번호·알파벳·텍스트), `review`(정오 수정·점수, COMPLETED 재검토 불가), `requestFeedback`(오답 → FEEDBACK 큐), `finalizeFeedback`(APPROVED/PUBLISHED → COMPLETED). 결과 핸들러 `HomeworkResultHandlers.{HomeworkItems, FeedbackDraft}`.
- 미구현: 출석부 모달의 "이 회차 숙제" 탭(회차 `homework_plan` 연결), 마감 지남 알림.

## 6단계 (이 레포 몫) — 다음 작업: 학부모 리포트·알림톡 (요구사항 2-5, HX-007)
1. **집계** `com.kh.lms.report.ReportService.buildMetrics(studentSn, from, to)`: 출결(lms_attendance), 데일리 테스트 평균(영역별), 숙제 제출률·평균, 오답 상위 영역, 다음 과제(미제출 숙제·예정 회차) → `lms_report.metrics` JSON. 수치는 코드로만.
2. **생성·문구**: `POST /api/reports/generate {studentSn|classSn, from, to}` → `lms_report` DRAFT(view_token UUID, template_sn = 활성 PARENT_REPORT) + `AiJobService.enqueue(REPORT …)` → `AiJobResultHandler`(REPORT) 가 draft_text. 주 2회 자동 생성은 `lms_report_schedule` + `@Scheduled` 워커(기본 WED,SAT 18:00).
3. **승인·발송**: `POST /api/reports/{sn}/approve {finalText}` (COUNSELOR/OWNER) → APPROVED; `POST /api/reports/{sn}/send` → `AlimtalkClient` 인터페이스(Mock 구현: lms_notification SENT/MOCK, payload {studentName, url}) → SENT. 보호자 `alimtalk_optin='N'` 이면 발송 차단. 링크는 `STUDENT_BASE_URL/report/{view_token}` (lms-student 6단계 열람 페이지).
4. FE `#/reports`: 기간·학생/반 선택 생성, 초안 목록(상태 칩), 상세 모달(수치 표·AI 초안·확정 문구 편집·승인·발송·열람 여부), 발송 이력.
5. 그 뒤 7단계: 룰·프롬프트 관리 UI(`/api/rules` 화면), AI 작업 큐 모니터 화면(`/api/ai/jobs`), 공통 `@RestControllerAdvice`, 테스트 데이터 정리.

## 메모
- 4xx `{message}` 는 컨트롤러별 `@ExceptionHandler` → 공통 `@RestControllerAdvice` 통합 검토.
- DATETIME 은 `LmsRows.normalize` 로 KST 문자열. 새 서비스도 동일.
- 출석부 학생 목록은 "그 날짜에 반에 속한 학생"(joined_at ≤ 수업일 < left_at) 기준이라 과거 회차에는 이후 배정된 학생이 안 보인다. 의도된 동작.
- 문항 소스 시험 `2311045428` 1번 문항 정답 없음 → 35/36 채점. 문항 관리에서 보완.
- 테스트 데이터: 학생 2(홍길동 PROSPECT)·3(김영희 ENROLLED, C반)·4(박민수 WITHDRAWN), 반 1(중2 C반, 11월 회차 14건), 접수 1~14. 운영 전 정리.
