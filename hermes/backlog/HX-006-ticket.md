---
id: HX-006
title: 강사 화면 출석부 및 숙제 배포·회수 기능 구현
priority: P0
status: proposed
area: frontend
stages: [pm, design, dev, qa]
acceptance:
  - 반별 출결 입력 및 해당 회차 커리큘럼 반영 출석부 조회 가능
  - 숙제 배포, 제출 상태 확인 및 회수 기능 정상 동작
  - 오답 피드백 AI 초안 확인 및 수정 기능 구현
---
## 배경

고객 요구사항 2-4 강사 화면, fe/public/static/js/pages/staff.js, 관련 API 참고

## 범위

- 출석부 UI 및 출결 입력 기능 구현
- 숙제 배포 및 제출 상태 관리 기능 구현
- AI 오답 피드백 초안 확인 및 수정 기능 구현

## 참고 파일

- fe/public/static/js/pages/staff.js

## 출처

Tech Lead 에이전트 제안. 사람이 검토 후 `hermes-fleet approve <repo> <ID>`로 승인한다.


## 기능 강화 프로젝트

- 프로젝트 ID: PX-20261110-115504-563
- 요구사항 원문: `hermes/workspace/enhancements/PX-20261110-115504-563/requirements.md`
- 이 원문을 범위 판단의 최우선 기준으로 사용한다.

## 구현 지침 (2026-11-10)

- 반·회차: `lms_class`, `lms_class_session`(회차 커리큘럼: topic/material/homework_plan). 출석부 = 회차 × 반 학생(`lms_class_student`) 격자, 저장은 `lms_attendance` UPSERT (unique session_sn+student_sn). 역할 TEACHER 는 `lms_class.teacher_userid` 가 본인인 반만.
- 보충 숙제: 진단서 취약 영역 → `AiJobType.HOMEWORK` 요청 → 결과 `lms_homework`(source=AI, status=DRAFT) → 강사 확인 후 APPROVED → `lms_homework_assignment` 로 학생별/반별 배포.
- 오답 피드백: 제출(SUBMITTED) 건에 `AiJobType.FEEDBACK` → `lms_homework_feedback.draft_text` → 강사 수정 `final_text` → PUBLISHED.
- 결과 반영은 `com.kh.lms.ai.AiJobResultHandler` 구현체로. 스키마 원본: lms-student `db/migration/V001__lms_v1_core.sql`.

## 진행 메모 (2026-11-11, 사람 직접 구현)

- **출석부 완료**: `com.kh.lms.classroom.{ClassService, SessionApiController}` + FE `#/classes`(반 운영: 학생·회차 생성·월별 회차), `#/attendance`(날짜별 수업 → 출석부 모달: 출결 4종·비고·전원 출석, 데일리 테스트 점수, 휴강·주제). 강사는 담당 반만(403 검증). 학생 관리 `#/lms-students` 도 함께.
- **숙제 배포·회수**는 미착수(5단계: HOMEWORK/FEEDBACK AI 큐 + `lms_homework*`). 티켓 범위를 숙제로 좁혀 승인하면 됨.
- (2026-11-11 11:30) **숙제 배포·회수 완료**: `com.kh.lms.homework` (`/api/homework`, `/api/homework/assignments`): 강사 작성/AI 보충 문항 세트 → 승인 → 반·학생 배포 → 제출(대리 입력 포함, 정답 비교 자동 채점) → 검토 → AI 오답 피드백 초안 → 확정·발행(COMPLETED). FE `#/homework`, `#/homework-review`. E2E 및 TEACHER 담당 반 403 검증. 학생 쪽 제출 화면은 lms-student 에서 별도. 티켓 범위 전부 구현됨 → 사람 검토 후 done.
