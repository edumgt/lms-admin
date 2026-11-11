---
id: HX-007
title: 학부모 리포트 생성, 승인 및 알림톡 발송 기능 구현
priority: P0
status: proposed
area: frontend
stages: [pm, design, dev, qa]
acceptance:
  - 출결, 성취도, 숙제, 오답, 다음 과제 반영 리포트 생성 기능 구현
  - 담당자 초안 확인, 수정, 승인 후 발송 프로세스 구현
  - 알림톡 연동 및 발송 성공/실패 이력 관리, 재발송 기능 구현
---
## 배경

고객 요구사항 2-5 학부모 리포트 관리, 알림톡 연동 필요

## 범위

- 리포트 생성 API 및 UI 구현
- 승인 절차 UI 및 권한 관리 구현
- 알림톡 발송 연동 및 이력 관리 기능 구현

## 참고 파일

- fe/public/static/js/pages/dashboard.js
- src/main/java/com/kh/api/ContentMutationApiController.java

## 출처

Tech Lead 에이전트 제안. 사람이 검토 후 `hermes-fleet approve <repo> <ID>`로 승인한다.


## 기능 강화 프로젝트

- 프로젝트 ID: PX-20261110-115504-563
- 요구사항 원문: `hermes/workspace/enhancements/PX-20261110-115504-563/requirements.md`
- 이 원문을 범위 판단의 최우선 기준으로 사용한다.

## 구현 지침 (2026-11-10)

- 수치 집계(출결·데일리 테스트·숙제 제출률·오답·다음 과제)는 코드로 산출해 `lms_report.metrics` JSON 에 저장하고, 문구만 `AiJobType.REPORT` 로 요청 → `draft_text`. 승인자(COUNSELOR 이상)가 `final_text` 확정 → APPROVED.
- 일정: `lms_report_schedule`(weekdays, run_time, next_run_at) 을 스케줄러가 읽어 DRAFT 생성.
- 발송: `lms_notification` 에 QUEUED 로 적재 → 알림톡 어댑터(업체 미정: 인터페이스 `AlimtalkClient` + Mock 먼저) → SENT/FAILED, 실패 재발송은 attempts 증가. 열람 링크는 lms-student `GET /api/public/reports/{view_token}`.
- 알림톡 템플릿 코드는 카카오 검수 후 `lms_notification.template_code` 로 쓴다. 검수 리드타임(1~3주) 때문에 업체 선정·템플릿 등록을 먼저 시작해야 한다.

## 진행 메모 (2026-11-11 13:05, 사람 직접 구현)

- **리포트 생성·승인·알림톡 발송 완료**: `com.kh.lms.report` (`/api/reports`: preview/generate(학생·반)/text/approve/send/regenerate/schedules), `AlimtalkClient` 인터페이스 + `MockAlimtalkClient`(실발송 없음, `lms_notification` 이력), `ReportScheduleWorker`(주 2회 자동 초안), FE `#/reports`. lms-student `/api/public/reports/{token}` + `/report/{token}` 열람 페이지(열람 시각 기록), 마이페이지 리포트 목록.
- E2E: 집계 → 생성 → Mock AI 초안 → 승인 → 발송(MOCK) → 학부모 열람(viewed_at) → 발송 후 수정 409, 수신 거부 보호자 발송 409, 강사 생성 403.
- 남은 것: 실제 알림톡 업체 어댑터(템플릿 검수 후), 리포트 PDF/인쇄 양식. 티켓 범위(생성·승인·발송)는 구현됨 → 사람 검토 후 done.
