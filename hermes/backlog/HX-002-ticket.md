---
id: HX-002
title: 대시보드 화면 브라우저 세로 스크롤 발생 가능성 및 레이아웃 개선 필요
priority: P1
status: todo
area: frontend
stages: [pm, design, dev, qa]
acceptance:
  - 대시보드 화면에서 document.documentElement.scrollHeight가 window.innerHeight를 초과하지 않도록 레이아웃을 조정한다.
  - 세로 스크롤이 발생하지 않도록 차트 높이 조정 로직을 개선한다.
  - QA가 1920×1080 뷰포트에서 세로 스크롤이 없음을 확인한다.
---
## 배경

['fe/public/static/js/pages/dashboard.js (63~145줄)에서 차트 높이를 동적으로 조정하나, 3회 패스에도 document.documentElement.scrollHeight - window.innerHeight > 0일 경우 높이를 줄이는 방식으로 세로 스크롤이 발생할 수 있음.', '현재 차트 높이 조정은 복잡하며, 뷰포트 높이 변화에 따라 스크롤 발생 가능성이 있음.', "프런트엔드 기술 가이드의 화면 품질 기준 '브라우저 세로 스크롤 없음' 위반 가능성."]

## 범위

- 대시보드 차트 높이 계산 및 조정 로직 검토 및 개선.
- 필요 시 차트 영역 레이아웃 CSS 조정.
- 스크롤 발생 여부 자동 테스트 또는 수동 QA 검증 추가.

## 참고 파일

- fe/public/static/js/pages/dashboard.js

## 출처

Tech Lead 에이전트 제안. 사람이 검토 후 `hermes-fleet approve <repo> <ID>`로 승인한다.
