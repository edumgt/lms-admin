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
