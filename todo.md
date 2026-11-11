# TODO — lms-admin (2026-11-11 13:50 갱신)

## 현재 상태
- 1단계 기반 → 2단계 접수 관리 → 3단계 레벨테스트·채점·진단서·반 배정 → 4단계 학생 관리·반 운영·출석부(4c4d5bd) → 대시보드 LMS 타일(4482044) → 5단계 숙제·오답 피드백(afb173e) → 6단계 학부모 리포트·알림톡(Mock)(598574c) → **7단계 운영 도구 완료·커밋**: `#/rules` 룰·프롬프트, `#/ai-jobs` AI 큐 모니터, `#/roles` LMS 역할(회원관리 메뉴), `LmsExceptionAdvice`, 대시보드 타일 9개, 테스트 데이터 정리 SQL. 학생 쪽 제출·리포트 열람 화면은 lms-student 에 구현됨(계정 연결 기준 `wiz_member.id`).
  - 패키지: `com.kh.lms.{role, ai, rule, intake, leveltest, diagnosis, classroom, student, homework, report}`, 공통 `LmsRows`, `LmsDashboardApiController`.
  - FE(운영관리 메뉴): `#/intakes` 접수 관리, `#/level-tests` 레벨테스트 응시, `#/diagnoses` 진단서·반 배정, `#/lms-students` 학생 관리(LMS), `#/classes` 반 운영, `#/attendance` 출석부, `#/homework` 숙제·오답 피드백(+`#/homework-review`), `#/reports` 학부모 리포트. 대시보드 page-head 에 역할별 LMS 타일.
  - 검증: curl E2E(학생 등록·반 이동·정원 409·회차 생성 13건·출결·데일리 테스트·휴강 409·강사 담당 반 403) + Playwright(세 화면 1920×1080 세로 스크롤 없음, 모달 정중앙, 콘솔 오류 없음).
- 티켓: HX-005(접수·채점·진단)·HX-006(출석부·숙제)·HX-007(리포트·알림톡) 범위 전부 구현(proposed + 진행 메모 → 사람 검토 후 done). 알림톡은 Mock(`ALIMTALK_PROVIDER=mock`); 업체 확정 시 `AlimtalkClient` 구현체 추가.
- 학습 계정 연결: 학생 사이트 로그인 테이블은 `wiz_member`(usert 아님). `LmsStudentService` 검색·검증은 둘 다 허용. 테스트: lmskim01 ↔ lms_student 3.
- 실행: lms-student 먼저 기동 후 `FE_PORT=18080 docker compose up -d --build`. env `STUDENT_BASE_URL`(응시 링크 도메인). 테스트 계정 superadmin·lect002(OWNER), admin1111·lect001(COUNSELOR), 비밀번호 123456. 강사 테스트는 `PUT /api/roles/{id} {role:TEACHER}` 오버라이드 후 반 `teacherUserid` 지정.
- 주의: 새 컨트롤러 클래스 이름이 `com.kh.api` 의 레거시 클래스와 겹치면 Spring bean 이름 충돌로 기동 실패 → `Lms*` 접두사 사용(`LmsStudentApiController`).
- Hermes 데몬: 이 레포 **pause 상태** (`hermes-fleet resume lms-admin`). 푸시는 안 함.

## 5단계 완료 내역 (참고)
- `HomeworkService`: 문항 세트(강사 APPROVED / AI DRAFT→approve), `assign`(반 현재 소속 + 학생 지정, INSERT IGNORE), `submit`(정답 비교 자동 채점: 번호·알파벳·텍스트), `review`(정오 수정·점수, COMPLETED 재검토 불가), `requestFeedback`(오답 → FEEDBACK 큐), `finalizeFeedback`(APPROVED/PUBLISHED → COMPLETED). 결과 핸들러 `HomeworkResultHandlers.{HomeworkItems, FeedbackDraft}`.
- 미구현: 출석부 모달의 "이 회차 숙제" 탭(회차 `homework_plan` 연결), 마감 지남 알림.

## 6단계 완료 내역 (참고)
- `ReportService`: `buildMetrics`(출결·영역별 성취도·숙제·오답·다음 과제, 코드 집계) → `generate`/`generateForClass`(DRAFT + view_token + AI REPORT 큐) → `saveText`/`approve`(APPROVED) → `send`(`NotificationService` → `AlimtalkClient`, 수신 거부 차단, 실패 시 FAILED) → 열람 시 lms-student 가 `viewed_at` 기록. `upsertSchedule`/`runDueSchedules` + `ReportScheduleWorker`(5분 주기, 기한 지난 일정은 최근 7일 리포트 초안 생성).
- FE `pages/reports.js`: 상태 칩·KPI(확정 대기·발송 대기·열람·자동 일정·채널), 생성 모달(학생/반·기간), 상세 모달(집계 표·영역 막대·AI 초안·본문 편집·승인·발송·링크 복사·발송 이력), 자동 일정 모달.

## 7단계 완료 내역 (참고)
- `pages/rules.js`: 종류 칩·코드 검색, 상세(JSON 정렬 보기·버전 이력), "이 내용으로 새 버전"(JSON 종류는 파싱 검사), 활성화. `pages/aiJobs.js`: 상태 칩·종류 필터·어댑터 표시, 요청/결과 JSON·이벤트 로그·대상 열기·재시도. `pages/roles.js`: OWNER 전용, 오버라이드 저장/제거.
- 공통: `LmsExceptionAdvice`(com.kh.lms 전체 4xx `{message}`), `IntakeService.normalize` → `LmsRows`, AI 작업 API KST 문자열, `/api/dashboard/lms` 에 숙제 검토·리포트 확정·AI 실패.
- 검증: curl(룰 v2 등록→활성→복원, 404/400 메시지, AI 재시도 409, 역할 403) + Playwright(세 화면 세로 스크롤 없음, 모달 정중앙, 콘솔 오류 없음).

## 다음 작업 후보 (V1 범위 외 또는 발주처 확인 필요)
1. **알림톡 실연동**: 업체 확정 후 `AlimtalkClient` 구현체(REST/SDK), 템플릿 코드 매핑(`LEVEL_TEST_LINK`, `PARENT_REPORT_LINK`), 실패 재시도 워커(`lms_notification.attempts`), 발송 결과 웹훅.
2. **AI 파이프라인 실연동**: `AI_PIPELINE_URL` 설정 후 `HttpAiPipelineClient` 요청/응답 스키마를 발주처 명세에 맞춤(현재 결과 키 가정: summaryText / items / draftText). 콜백 토큰 운영값.
3. **전화·방문 접수 UI 보강**: 접수 관리 화면에서 직접 접수 등록(현재는 학생 관리 "학생 등록" 경유).
4. **리포트 PDF 서버 생성**(한글 폰트 설치됨) 및 알림톡 첨부, 월간 요약 리포트.
5. **운영 전 점검**: `cleanup-test-data.sql` 실행, `STUDENT_BASE_URL` 운영 도메인, JWT/콜백 시크릿 교체, HX-005~007 done 처리, Hermes 재개(`hermes-fleet resume lms-admin`).
6. 레거시 수강생(`usert`)·회원(`wiz_member`) 이중 계정 체계 정리 방안 합의.

## 메모
- 4xx `{message}` 는 컨트롤러별 `@ExceptionHandler` → 공통 `@RestControllerAdvice` 통합 검토.
- DATETIME 은 `LmsRows.normalize` 로 KST 문자열. 새 서비스도 동일.
- 출석부 학생 목록은 "그 날짜에 반에 속한 학생"(joined_at ≤ 수업일 < left_at) 기준이라 과거 회차에는 이후 배정된 학생이 안 보인다. 의도된 동작.
- 문항 소스 시험 `2311045428` 1번 문항 정답 없음 → 35/36 채점. 문항 관리에서 보완.
- 테스트 데이터: 학생 2(홍길동 PROSPECT)·3(김영희 ENROLLED, C반, 계정 lmskim01)·4(박민수 WITHDRAWN, 보호자 수신거부), 반 1(중2 C반, 11월 회차 14건), 접수 1~14, 숙제 1·2, 리포트 1~3, 일정 1. 운영 전 정리.
