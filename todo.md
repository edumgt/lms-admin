# TODO — lms-admin (2026-11-11 13:05 갱신)

## 현재 상태
- 1단계 기반 → 2단계 접수 관리 → 3단계 레벨테스트·채점·진단서·반 배정 → 4단계 학생 관리·반 운영·출석부(4c4d5bd) → 대시보드 LMS 타일(4482044) → 5단계 숙제·오답 피드백(afb173e) → **6단계 학부모 리포트·알림톡(Mock) 완료·커밋**. 학생 쪽 제출·리포트 열람 화면은 lms-student 에 구현됨(계정 연결 기준 `wiz_member.id`).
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

## 7단계 (이 레포 몫) — 다음 작업: 운영 도구·마무리
1. **룰·프롬프트 관리 UI** `#/rules`: `/api/rules` 목록(kind·code·버전·활성), 상세(내용 보기), 새 버전 등록·활성화(OWNER/COUNSELOR). JSON 룰은 textarea + 유효성(파싱) 검사. 커리큘럼 페이지(`CURRICULUM_PAGE`) 편집도 여기서.
2. **AI 작업 큐 모니터** `#/ai-jobs`: `/api/ai/jobs` 목록(상태·종류·학생 ID·시도·오류), 상세(요청/결과 JSON), 재시도(`POST /{sn}/retry`). 대시보드 타일에 FAILED/DEAD 수.
3. **권한·계정 UI** `#/roles`: `/api/roles` 목록, 오버라이드 부여/해제(OWNER). (현재 API 만 있음)
4. **공통 정리**: 컨트롤러별 `@ExceptionHandler` → `com.kh.lms.LmsExceptionAdvice`(`@RestControllerAdvice`, `basePackages=com.kh.lms`) 로 통합; `IntakeService.normalize` → `LmsRows.normalize` 로 교체; 테스트 데이터 정리 SQL(`hermes/workspace/…/cleanup.sql`) 작성.
5. **알림톡 실연동 준비**: `AlimtalkClient` 실제 구현체 자리(업체 SDK/REST), 템플릿 코드 매핑표(`LEVEL_TEST_LINK`, `PARENT_REPORT_LINK`), 발송 실패 재시도(`lms_notification.attempts`) 워커.
6. **리포트 PDF/인쇄**: lms-student `/report/{token}` 인쇄 CSS 또는 서버 PDF(기존 한글 폰트 설치됨).
7. Hermes 크루에 넘길 때: `hermes-fleet resume lms-admin`, HX-005~007 은 status done 처리 후 7단계 티켓 신규 작성(`hermes-fleet new`).

## 메모
- 4xx `{message}` 는 컨트롤러별 `@ExceptionHandler` → 공통 `@RestControllerAdvice` 통합 검토.
- DATETIME 은 `LmsRows.normalize` 로 KST 문자열. 새 서비스도 동일.
- 출석부 학생 목록은 "그 날짜에 반에 속한 학생"(joined_at ≤ 수업일 < left_at) 기준이라 과거 회차에는 이후 배정된 학생이 안 보인다. 의도된 동작.
- 문항 소스 시험 `2311045428` 1번 문항 정답 없음 → 35/36 채점. 문항 관리에서 보완.
- 테스트 데이터: 학생 2(홍길동 PROSPECT)·3(김영희 ENROLLED, C반, 계정 lmskim01)·4(박민수 WITHDRAWN, 보호자 수신거부), 반 1(중2 C반, 11월 회차 14건), 접수 1~14, 숙제 1·2, 리포트 1~3, 일정 1. 운영 전 정리.
