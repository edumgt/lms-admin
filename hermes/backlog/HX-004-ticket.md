---
id: HX-004
title: 학생·학부모 화면 레벨테스트 응시 및 숙제 열람/제출 기능 구현
priority: P0
status: blocked
area: frontend
stages: [pm, design, dev, qa]
acceptance:
  - 학생이 온라인으로 레벨테스트 응시 및 응답 저장 가능
  - 숙제 배포, 답안 제출 및 제출 결과 저장 기능 정상 동작
  - 학부모 리포트 알림톡 링크를 통한 열람 기능 구현 및 권한 제어 확인
---
## 배경

고객 요구사항 2-2 학생·학부모 화면, fe/public/static/js/pages/students.js, src/main/java/com/kh/api/StudentApiController.java 참고

## 범위

- 레벨테스트 응시 화면 및 응답 저장 API 구현
- 숙제 배포 및 제출 관리 기능 구현
- 학부모 리포트 열람 및 접근 제어 기능 구현

## 참고 파일

- fe/public/static/js/pages/students.js
- src/main/java/com/kh/api/StudentApiController.java

## 출처

Tech Lead 에이전트 제안. 사람이 검토 후 `hermes-fleet approve <repo> <ID>`로 승인한다.


## 기능 강화 프로젝트

- 프로젝트 ID: PX-20261110-115504-563
- 요구사항 원문: `hermes/workspace/enhancements/PX-20261110-115504-563/requirements.md`
- 이 원문을 범위 판단의 최우선 기준으로 사용한다.

## 이관 (2026-11-10)

학생·학부모 화면(요구사항 2-2)은 **lms-student** 레포 HX-004 담당이다. 이 레포에서는 진행하지 않는다 (blocked 로 유지).
마지막 실행은 QA 템플릿 변수 오류로 실패했으며 재시도하지 않는다.
