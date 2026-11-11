# TODO — lms-admin (2026-11-11 10:45 갱신)

## 현재 상태
- 1단계 기반 → 2단계 접수 관리 → 3단계 레벨테스트·채점·진단서·반 배정 → **4단계 학생 관리·반 운영·출석부 완료·커밋(4c4d5bd)**. 대시보드 LMS 타일(`/api/dashboard/lms`)은 작성 후 빌드·커밋 예정(아래 "진행 중" 참고).
  - 패키지: `com.kh.lms.{role, ai, rule, intake, leveltest, diagnosis, classroom, student}`, 공통 `LmsRows`.
  - FE(운영관리 메뉴): `#/intakes` 접수 관리, `#/level-tests` 레벨테스트 응시, `#/diagnoses` 진단서·반 배정, `#/lms-students` 학생 관리(LMS), `#/classes` 반 운영, `#/attendance` 출석부.
  - 검증: curl E2E(학생 등록·반 이동·정원 409·회차 생성 13건·출결·데일리 테스트·휴강 409·강사 담당 반 403) + Playwright(세 화면 1920×1080 세로 스크롤 없음, 모달 정중앙, 콘솔 오류 없음).
- 티켓: HX-005(접수·채점·진단) 범위 전부 구현(proposed + 메모), HX-006 출석부 완료·숙제 미착수(메모), HX-007 리포트·알림톡 미착수.
- 실행: lms-student 먼저 기동 후 `FE_PORT=18080 docker compose up -d --build`. env `STUDENT_BASE_URL`(응시 링크 도메인). 테스트 계정 superadmin·lect002(OWNER), admin1111·lect001(COUNSELOR), 비밀번호 123456. 강사 테스트는 `PUT /api/roles/{id} {role:TEACHER}` 오버라이드 후 반 `teacherUserid` 지정.
- 주의: 새 컨트롤러 클래스 이름이 `com.kh.api` 의 레거시 클래스와 겹치면 Spring bean 이름 충돌로 기동 실패 → `Lms*` 접두사 사용(`LmsStudentApiController`).
- Hermes 데몬: 이 레포 **pause 상태** (`hermes-fleet resume lms-admin`). 푸시는 안 함.

## 진행 중 (2026-11-11 11:20) — 5단계 숙제·오답 피드백, 미커밋
- 대시보드 LMS 타일은 커밋됨(4482044).
- 작성됨(컴파일 통과, 도커 빌드 중): `com.kh.lms.homework.{HomeworkService, HomeworkApiController, HomeworkResultHandlers(HOMEWORK/FEEDBACK)}` (`/api/homework`, `/api/homework/assignments`), FE `pages/homework.js` (#/homework 문항 세트·배포, #/homework-review 제출 검토, 배포 건 모달: 대리 제출·검토·AI 피드백·발행), 메뉴 1건, 대시보드 타일 CSS 축소.
- 남은 것: 빌드 후 `/tmp/.../scratchpad/e2e_stage5.sh` 검증 → Playwright → 커밋 → HX-006 메모 갱신. 중단됐다면 `git status` → `mvn -q -o -DskipTests compile` → 빌드 → 검증 → 커밋.

## 5단계 (이 레포 몫) — 다음 작업: 숙제·오답 피드백 (요구사항 2-4/2-6, HX-006 후반부)
1. **숙제 배포** `com.kh.lms.homework`: `lms_homework`(제목·범위·마감·반/학생 대상, 생성자) + `lms_homework_assignment`(학생별 ASSIGNED→SUBMITTED→REVIEWED). 회차 `homework_plan` 과 연결(선택). API `/api/homework` CRUD + `POST /{sn}/assign {classSn|studentSns}`.
2. **AI 보충 숙제 생성**: 진단 취약 영역 기반 `AiJobService.enqueue(HOMEWORK, studentSn, "lms_homework", sn, {weakAreas, count})` → `AiJobResultHandler`(HOMEWORK) 구현체가 `items` JSON 을 숙제 문항으로 저장(운영자 검수 후 배포).
3. **회수·채점·오답 피드백**: 제출(lms-student 쪽) 결과를 강사가 확인·점수 입력, 오답 목록으로 `enqueue(FEEDBACK …)` → `lms_homework_feedback` 초안, 강사 수정 후 확정.
4. FE `#/homework`(배포 목록·제출 현황·피드백 검수), 출석부 모달에 "이 회차 숙제" 탭. 강사 권한은 담당 반만(ClassService.requireOwnClass 재사용).
5. 6단계: 리포트·알림톡(`AlimtalkClient` 인터페이스 + Mock, `lms_report` 집계·`view_token`·승인·`lms_notification` 발송, HX-007).

## 메모
- 4xx `{message}` 는 컨트롤러별 `@ExceptionHandler` → 공통 `@RestControllerAdvice` 통합 검토.
- DATETIME 은 `LmsRows.normalize` 로 KST 문자열. 새 서비스도 동일.
- 출석부 학생 목록은 "그 날짜에 반에 속한 학생"(joined_at ≤ 수업일 < left_at) 기준이라 과거 회차에는 이후 배정된 학생이 안 보인다. 의도된 동작.
- 문항 소스 시험 `2311045428` 1번 문항 정답 없음 → 35/36 채점. 문항 관리에서 보완.
- 테스트 데이터: 학생 2(홍길동 PROSPECT)·3(김영희 ENROLLED, C반)·4(박민수 WITHDRAWN), 반 1(중2 C반, 11월 회차 14건), 접수 1~14. 운영 전 정리.
