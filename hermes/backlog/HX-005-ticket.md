---
id: HX-005
title: 운영자 화면 접수 관리 및 자동채점 기능 구현
priority: P0
status: proposed
area: frontend
stages: [pm, design, dev, qa]
acceptance:
  - 상담·입학테스트 신청 목록 조회 및 상태 관리 가능
  - 자동채점 기능이 제공된 정답 및 채점 기준에 따라 정상 동작
  - 권한별 접근 제어 및 오류 처리 구현
---
## 배경

고객 요구사항 2-3 운영자 화면, fe/public/static/js/pages/dashboard.js, src/main/java/com/kh/api/ScreenApiController.java 참고

## 범위

- 접수 관리 화면 UI 및 상태 변경 기능 구현
- 자동채점 로직 및 API 연동 구현
- 권한 관리 및 오류 처리 로직 구현

## 참고 파일

- fe/public/static/js/pages/dashboard.js
- src/main/java/com/kh/api/ScreenApiController.java

## 출처

Tech Lead 에이전트 제안. 사람이 검토 후 `hermes-fleet approve <repo> <ID>`로 승인한다.


## 기능 강화 프로젝트

- 프로젝트 ID: PX-20261110-115504-563
- 요구사항 원문: `hermes/workspace/enhancements/PX-20261110-115504-563/requirements.md`
- 이 원문을 범위 판단의 최우선 기준으로 사용한다.

## 구현 지침 (2026-11-10)

- 접수 관리: `lms_intake` 목록·상세·상태 변경(RECEIVED→CONTACTED→RESERVED→DONE|CANCELLED), 변경마다 `lms_intake_log`. 담당 배정 `assigned_to`. 역할: `api.requireRole(request, LmsRole.COUNSELOR)` (OWNER 자동 통과).
- 자동채점: `lms_test_attempt`(status=SUBMITTED) + `lms_test_answer` 를 `lms_rule_asset` 활성 `LEVEL_TEST_SCORING` 규칙으로 채점 → `total_score/max_score/area_scores`, status=SCORED. 정답은 khqstnans 참조. 수치는 코드로 산출, AI 는 쓰지 않는다.
- 진단서: 채점 후 `lms_diagnosis` DRAFT 생성 + `AiJobService.enqueue(AiJobType.DIAGNOSIS, studentSn, "lms_diagnosis", diagnosisSn, input)` 로 설명 문구 요청. 결과 반영은 `AiJobResultHandler` 구현체(type=DIAGNOSIS)를 `@Component` 로 추가해 `summary_text` 갱신.
- 반 배정: `CLASS_PLACEMENT` 규칙으로 `recommend_class_sn` 표시, 대표(OWNER)만 `confirmed_class_sn` 확정 → `lms_student.class_sn`, `lms_class_student`.
- 스키마 원본: lms-student `src/main/resources/db/migration/V001__lms_v1_core.sql`. 이 레포에서 DDL 을 실행하지 말 것.

## 진행 메모 (2026-11-11, 사람 직접 구현)

- 전반부 **접수 관리** 완료: `com.kh.lms.intake.{IntakeService, IntakeAdminApiController}` (`/api/intakes` 목록·stats·assignees·상세·status/assign PATCH·PUT·convert), FE `pages/intakes.js` + 메뉴 "운영관리 > 접수 관리". curl 로 전이 검증(RECEIVED→RESERVED 409, RESERVED 에 reservedAt 필수 400, DONE→CANCELLED 409), TEACHER 403, convert 중복 409 확인.
- 후반부 **자동채점·진단서·반 배정**은 미착수 (3단계). 티켓 status 는 proposed 유지 — 크루에 맡기려면 `hermes-fleet approve lms-admin HX-005`, 단 접수 관리 부분은 이미 구현됐으니 범위를 자동채점 이후로 좁혀 줄 것.
- (2026-11-11 오후) 후반부 **레벨테스트 발급·자동채점·진단서·반 배정** 완료: `com.kh.lms.leveltest`, `com.kh.lms.diagnosis`, `com.kh.lms.classroom`, FE `#/level-tests`, `#/diagnoses`, 접수 모달 "레벨테스트 링크 발급". E2E: 발급 → lms-student 응시 제출 → 채점 17/35(영역별 점수, 레벨 C) → 진단서 DRAFT + Mock AI 문구 → 반 생성 → 권장 반 → OWNER 확정 → 학생 ENROLLED/class_sn/lms_class_student. COUNSELOR 확정 403, TEACHER 조회 403. 티켓 범위는 모두 구현됐으므로 사람이 검토 후 status 를 done 으로 바꿔도 된다.
