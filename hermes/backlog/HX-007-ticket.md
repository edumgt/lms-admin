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
