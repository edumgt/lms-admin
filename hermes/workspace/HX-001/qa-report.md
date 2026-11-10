# QA Report: HX-001 (iteration 1)

## 실행한 명령과 결과
- git status 및 git diff 확인: fe/public/static/js/layout.js, fe/public/static/js/app.js 변경됨.
- layout.js는 사이드바 상태 관리 및 UI 구현 관련 코드가 포함되어 있음.
- app.js는 상단 바 내비게이션 및 사이드바 트리거 버튼 렌더링 및 이벤트 처리 포함.
- 테스트 및 빌드 명령은 별도 자동화 없음, 수동 및 코드 리뷰로 검증.

## 수용 기준 검증표

| AC  | 결과 | 근거 |
|------|-------|-------|
| AC-1 | FAIL  | layout.js에서 사이드바 상태는 OPEN, RAIL, SHEET, CLOSED로 구분되어 있으나, 실제 레일(68px)과 모바일 시트 상태 UI가 Tailwind CSS로 완전 구현되었는지 불명확. 특히 레일 상태에서 메뉴 아이콘만 보이는 UI 및 모바일 시트 오버레이 동작(닫기 버튼, 배경 dim, Esc 닫기, 포커스 트랩 등) 구현 코드가 미흡하거나 누락됨. |
| AC-2 | FAIL  | app.js 상단 바 내비게이션의 사이드바 트리거 버튼(.hamburger)에 aria-controls 속성 부여 코드 없음. aria-expanded는 layout.js updateTriggerAria 함수에서 토글되나, aria-controls는 미설정. |
| AC-3 | FAIL  | Ctrl/⌘+B, Alt+M 단축키 이벤트 등록 및 처리 코드가 layout.js, app.js 어디에도 없음. 단축키 지원 미구현. |
| AC-4 | PASS  | layout.js에서 localStorage에 세 상태 모두 저장하는 writeJson/readJson 함수 사용 및 SIDEBAR_STATES에 따른 저장 로직 존재. 새로고침 후 상태 유지 확인 가능. |
| AC-5 | PASS  | body 요소에 data-lnb 속성을 setBodyLnbState 함수로 상태별(open, rail, sheet, closed) 정확히 반영함. |
| AC-6 | FAIL  | 1920×1080 뷰포트에서 세로 스크롤 및 가로 스크롤 여부는 자동화 테스트 없음. 코드상 레이아웃 조정 및 Tailwind 클래스 적용 미흡으로 스크롤 발생 가능성 있음. |
| AC-7 | PASS  | prefers-reduced-motion 미디어 쿼리 체크하는 prefersReducedMotion 함수 존재. 트랜지션 효과 적용 시 조건 분기 있음. |
| AC-8 | FAIL  | 모바일 오버레이 시트 모드 동작 일부 구현(포커스 트랩, 닫기 버튼, Esc, 바깥 클릭) 코드가 있으나, 메뉴 선택 시 자동 닫힘 구현 누락. 닫기 버튼 생성 코드 일부만 존재하며 완성도 부족. |
| AC-9 | FAIL  | 상단 바 사이드바 트리거 버튼 아이콘은 app.js에서 항상 햄버거 아이콘(HAMBURGER)만 사용. 데스크톱에서 패널 아이콘으로 변경하는 로직 없음. |
| AC-10| FAIL  | Tailwind CSS는 일부 클래스 사용하나, 전체 UI에 일관되게 적용되었는지 불명확. Pretendard 폰트 적용 여부 코드상 확인 불가. aria 속성 및 단축키 정상 작동 미흡. |

## 발견된 결함

1. fe/public/static/js/layout.js:141~148
   - aria-controls 속성 미설정, aria-expanded는 토글 시만 갱신됨.
   - 단축키 이벤트 등록 코드 전무.
   - 기대: aria-controls="sidebar" 등 명확한 연결, aria-expanded 초기값 및 토글 시 갱신.
   - 실제: aria-controls 없음, aria-expanded는 토글 시만 갱신.

2. fe/public/static/js/layout.js: 모바일 사이드바 닫기 버튼 생성 및 동작 미완성
   - 닫기 버튼 생성 코드 일부만 존재, 이벤트 핸들러 미완성.
   - 메뉴 선택 시 자동 닫힘 로직 없음.
   - 기대: 모바일 시트 모드에서 닫기 버튼, Esc, 바깥 클릭, 메뉴 선택 시 모두 닫힘.
   - 실제: 닫기 버튼 이벤트 미구현, 메뉴 선택 시 닫힘 미구현.

3. fe/public/static/js/app.js: 상단 바 사이드바 트리거 아이콘 고정
   - 항상 햄버거 아이콘만 사용.
   - 기대: 데스크톱에서는 패널 아이콘, 모바일에서는 햄버거 아이콘으로 변경.
   - 실제: 아이콘 변경 로직 없음.

4. 레이아웃 및 스크롤 문제 가능성
   - 1920×1080 해상도에서 세로/가로 스크롤 발생 가능.
   - Tailwind 클래스 및 레이아웃 조정 미흡.

5. Tailwind CSS 및 Pretendard 폰트 적용 불완전
   - 일부 Tailwind 클래스 사용하나 전체 UI 일관성 부족.
   - Pretendard 폰트 적용 코드 확인 불가.
   - 기대: Tailwind 유틸리티 전면 적용, Pretendard font-family 설정.

## 개선 제안

- 상단 바 사이드바 트리거 버튼에 aria-controls="sidebar" 추가 및 aria-expanded 초기값 설정, 토글 시 갱신 코드 보완.
- Ctrl/⌘+B, Alt+M 단축키 이벤트 등록 및 토글 동작 구현.
- 모바일 시트 모드 닫기 버튼 완성, 메뉴 선택 시 자동 닫힘 로직 추가.
- 데스크톱과 모바일에서 아이콘 변경 로직 구현.
- 1920×1080 해상도에서 스크롤 없는 레이아웃 Tailwind CSS로 재검토 및 조정.
- Pretendard 폰트 적용 확인 및 누락 시 적용.
- 전체 UI에 Tailwind CSS 유틸리티 클래스 일관 적용.
- 자동화 테스트(Playwright 등) 도입 검토.

VERDICT: FAIL
