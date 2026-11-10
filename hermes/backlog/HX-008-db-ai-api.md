---
id: HX-008
title: 데이터 통합 DB 설계 및 AI 파이프라인 연동 API 구현
priority: P0
status: proposed
area: frontend
stages: [pm, design, dev, qa]
acceptance:
  - 학생, 반 기준 출결, 테스트, 숙제, 상담 기록 통합 DB 설계 및 구현
  - AI 진단서, 피드백, 숙제, 리포트 결과 수신 및 저장 API 구현
  - 요청 상태, 처리 결과, 오류 이력 및 재처리 로직 구현
  - 개인정보 비식별 처리 및 식별자 관리 구현
---
## 배경

고객 요구사항 2-6 데이터 통합 및 AI 파이프라인 연동, 개인정보 처리 포함

## 범위

- 통합 DB 테이블 설계 및 마이그레이션
- AI 파이프라인 연동 API 및 처리 이력 관리 구현
- 개인정보 비식별화 및 식별자 관리 로직 구현

## 참고 파일

- src/main/java/com/kh/api/ContentMutationApiController.java
- src/main/java/com/kh/api/ScreenApiController.java

## 출처

Tech Lead 에이전트 제안. 사람이 검토 후 `hermes-fleet approve <repo> <ID>`로 승인한다.


## 기능 강화 프로젝트

- 프로젝트 ID: PX-20261110-115504-563
- 요구사항 원문: `hermes/workspace/enhancements/PX-20261110-115504-563/requirements.md`
- 이 원문을 범위 판단의 최우선 기준으로 사용한다.
