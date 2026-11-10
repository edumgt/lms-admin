---
id: HX-003
title: 상담·입학 접수 화면 기본 UI 및 데이터 저장 구현
priority: P0
status: done
area: frontend
stages: [pm, design, dev, qa]
acceptance:
  - 상담 신청 및 입학 레벨테스트 신청 폼 구현 및 데이터 저장 확인
  - 모바일 대응 UI 구현 및 필수 입력 검증
  - API 및 DB 저장 정상 동작 확인
---
## 배경

고객 요구사항 2-1 상담·입학 접수 화면, fe/public/static/js/pages/guardian.js, src/main/java/com/kh/api/GuardianApiController.java 참고

## 범위

- 상담 신청 및 입학 레벨테스트 신청 화면 UI 구현 (모바일 대응)
- 입력 데이터 API 연동 및 저장 기능 구현
- 커리큘럼 안내 게시용 공통 웹 템플릿 구현

## 참고 파일

- fe/public/static/js/pages/guardian.js
- src/main/java/com/kh/api/GuardianApiController.java

## 출처

Tech Lead 에이전트 제안. 사람이 검토 후 `hermes-fleet approve <repo> <ID>`로 승인한다.


## 기능 강화 프로젝트

- 프로젝트 ID: PX-20261110-115504-563
- 요구사항 원문: `hermes/workspace/enhancements/PX-20261110-115504-563/requirements.md`
- 이 원문을 범위 판단의 최우선 기준으로 사용한다.

## 재검토 (2026-11-10)

- 실제 변경은 레거시 보호자 등록 폼(`fe/public/static/js/pages/guardian.js`) 개선에 그쳤고, 요구사항 2-1 상담·입학 접수 **화면**은 lms-student 레포 HX-003 담당으로 확정됐다.
- lms-admin 측 2-1 관련 범위(접수 **관리**)는 HX-005 에서 진행한다. 이 티켓은 추가 작업 없이 done 으로 둔다.
