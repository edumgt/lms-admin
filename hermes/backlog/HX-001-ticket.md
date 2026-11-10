---
id: HX-001
title: 프런트엔드 공통 셸 사이드바 세 상태 미구현 및 상단 바 내비게이션 부재
priority: P1
status: review
area: frontend
stages: [pm, design, dev, qa]
acceptance:
  - 데스크톱에서 사이드바가 펼침(248px), 레일(68px), 모바일 시트 세 상태를 모두 구현한다.
  - 상단 바 왼쪽에 사이드바 트리거 버튼이 있으며, aria-controls, aria-expanded 속성 및 단축키(Ctrl/⌘+B, Alt+M)를 지원한다.
  - 사이드바 상태는 localStorage에 저장되고, 상태에 따라 body data-lnb 속성으로 표현한다.
  - QA가 1920×1080 뷰포트에서 세로 스크롤 없이 정상 동작함을 확인한다.
---
## 배경

['현재 fe/public/static/js/layout.js (60~173줄)에서 사이드바는 접기/펼치기만 구현되어 있고, 레일 상태(아이콘만, 68px 폭)와 모바일 시트 상태가 구현되어 있지 않음.', '상단 바(67~80줄)에는 사이드바 트리거 버튼이 있으나 aria-controls, aria-expanded 속성 및 단축키 지원이 없음.', 'body에 data-lnb 속성을 설정하는 코드가 없고, 사이드바 상태 저장도 COLLAPSED_KEY 하나만 사용 중임.', '프런트엔드 기술 가이드의 레이아웃·내비게이션 규약 위반.']

## 범위

- 사이드바에 레일 상태와 모바일 시트 상태 UI 및 동작 추가.
- 상단 바 사이드바 트리거에 접근성 속성 및 단축키 추가.
- 사이드바 상태를 body data-lnb 속성으로 표현하고 localStorage에 세 상태 모두 저장.
- 기존 COLLAPSED_KEY 외에 상태 관리 키 추가 및 관련 코드 수정.

## 참고 파일

- fe/public/static/js/layout.js
- fe/public/static/js/app.js

## 출처

Tech Lead 에이전트 제안. 사람이 검토 후 `hermes-fleet approve <repo> <ID>`로 승인한다.
