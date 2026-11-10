# Design Spec: HX-001 프런트엔드 공통 셸 사이드바 세 상태 미구현 및 상단 바 내비게이션 부재

## 1. 사용자 흐름 (단계별, 상태 전이)
- 초기 로드 시 localStorage에서 사이드바 상태(open, rail, sheet, closed)를 읽어 body[data-lnb]에 반영.
- 데스크톱(≥1024px)에서는 사이드바가 펼침(248px), 레일(68px), 접기(닫힘) 세 상태를 전환 가능.
- 모바일(<1024px)에서는 사이드바가 오버레이 시트 모드(sheet)로 동작하며, 배경 dim 처리, 닫기 버튼, Esc키, 바깥 클릭, 메뉴 선택 시 자동 닫힘.
- 상단 바 왼쪽의 사이드바 트리거 버튼 클릭 또는 단축키(Ctrl/⌘+B, Alt+M)로 사이드바 상태 토글.
- 사이드바 상태 변경 시 localStorage에 저장하고 body[data-lnb] 속성 업데이트.
- prefers-reduced-motion 설정 시 트랜지션 효과 비활성화.
- 모바일 시트 상태에서 열릴 때 활성 메뉴 항목에 포커스 이동 및 포커스 트랩 적용.

## 2. 화면/컴포넌트 구조
- 공통 셸 구조: 
  - `<header class="topbar">` (높이 56px, 하단 1px 경계선)
    - 좌측: 사이드바 트리거 버튼 (데스크톱: 패널 아이콘, 모바일: 햄버거 아이콘)
    - 중앙: 브랜드 로고 및 서비스명
    - 우측: 테마 토글, 사용자 정보, 로그아웃 버튼
  - `<nav class="sidebar" aria-label="주 메뉴">` (폭 248px 펼침, 68px 레일, 모바일 시트 오버레이)
    - 상단 헤더(높이 56px): 로고 마크 + 서비스명 (레일 상태는 마크만, 클릭 시 펼침)
    - 메뉴 그룹(아코디언 방식)
      - 메뉴 항목: 높이 36px, 좌우 패딩 12px, 아이콘-라벨 간격 12px, 아이콘 18px stroke 1.75 선형 SVG
      - 활성 메뉴는 aria-current="page", 좌측 3px 액센트 막대 및 연한 액센트 배경
      - 배지 및 라이브 점은 점 또는 숫자 배지로 축약
    - 하단 상태 영역: 서비스 상태 점, 테마 토글, 설정 버튼, 사용자 아바타 원형 이니셜, 레일 접기 버튼
  - `<main class="content">` (사이드바 경계선과 뷰포트 오른쪽에서 24px gutter-x, 상단 바 아래 16px gutter-y)
  - `<footer class="app-footer">` (높이 10px, 배경 #000, 중앙에 흰색 대문자 'EDUMGT' 8px, letter-spacing .22em)

- 컴포넌트 트리 (수정/신규 구분):
  - 기존 `layout.js` 내 사이드바 토글 로직 확장 (수정)
  - 상단 바 사이드바 트리거 버튼에 aria-controls, aria-expanded 속성 추가 (수정)
  - 단축키 이벤트 핸들러 추가 (신규)
  - 모바일 오버레이 시트 모드 UI 및 동작 구현 (신규)
  - body[data-lnb] 속성으로 상태 표현 (신규)
  - localStorage에 세 상태 모두 저장하는 상태 관리 키 추가 (신규)

- 표, 차트: 해당 티켓 범위 내 UI에 표/차트 없음.

## 3. 상태별 UI 규칙
- idle: 사이드바 펼침(open, 248px), 레일(rail, 68px), 모바일 시트(sheet, 오버레이) 중 현재 상태에 맞게 표시.
- loading: 사이드바 메뉴 로딩 시 스켈레톤 또는 로딩 인디케이터(기존 패턴 따름).
- success: 정상 상태, 메뉴 활성화 및 토글 가능.
- error: 메뉴 로딩 실패 시 오류 메시지 표시(예: "메뉴를 불러오지 못했습니다.").

- 사이드바 상태 변경 시 트랜지션 효과: transform/width 200ms ease-out, prefers-reduced-motion 환경에서는 트랜지션 비활성화.
- 모바일 시트 상태에서 열릴 때 배경 dim 처리, 닫기 버튼 노출, Esc 및 바깥 클릭으로 닫힘, 메뉴 선택 시 자동 닫힘, 포커스 트랩 적용.
- 상단 바 사이드바 트리거 버튼은 aria-expanded 상태에 따라 "true"/"false" 변경.

## 4. 스타일 토큰
- Tailwind CSS 유틸리티 클래스 사용 (기존 Tailwind 설정(theme.extend) 활용)
- 사이드바 폭: 펼침 248px, 레일 68px
- 사이드바 안쪽 패딩: 8px
- 메뉴 항목 높이: 36px
- 메뉴 항목 가로 패딩: 12px
- 아이콘-라벨 간격: 12px
- 아이콘 크기: 18px, stroke 1.75, 선형 SVG
- 상단 바 높이: 56px, 하단 1px 경계선
- 상단 바 내 사이드바 트리거 버튼: 사이드바 경계선에서 16px, 오른쪽 여백 16px
- 본문 좌우 여백: 사이드바 경계선과 뷰포트 오른쪽에서 24px (gutter-x)
- 본문 상단 및 하단 여백: 16px (gutter-y)
- 카드 간격: 12px, 카드 패딩: 16px, 카드 경계 1px, 반경 12px (사이드바 레일 모드 포함)
- z-index: 상단 바 30, 사이드바 40, 툴팁 50, 토스트 60, 모달은 <dialog> top layer
- 폰트: Pretendard Variable, font-family: "Pretendard Variable", Pretendard, -apple-system, BlinkMacSystemFont, system-ui, Roboto, "Helvetica Neue", "Segoe UI", "Apple SD Gothic Neo", "Noto Sans KR", sans-serif
- 트랜지션: transform/width 200ms ease-out, prefers-reduced-motion 시 비활성화

## 5. 접근성 및 반응형
- aria-controls: 사이드바 트리거 버튼에 사이드바 nav id 연결
- aria-expanded: 사이드바 열림 상태에 따라 true/false 설정
- 키보드 단축키: Ctrl/⌘+B, Alt+M 로 사이드바 토글 지원
- 모바일 폭 기준: 1024px 미만에서 모바일 시트 모드 활성화
- 모바일 시트 모드에서 포커스 트랩 적용, 닫기 버튼, Esc 및 바깥 클릭으로 닫힘, 메뉴 선택 시 자동 닫힘
- 메뉴 항목 활성화 시 aria-current="page" 설정
- 모든 인터랙티브 요소에 focus-visible 스타일 적용

## 6. 문구
- 사이드바 트리거 버튼 aria-label: "메뉴 접기/펼치기"
- 테마 토글 aria-label: "다크 모드로 전환" / "화이트 모드로 전환"
- 오류 메시지 예: "메뉴를 불러오지 못했습니다."
- 모바일 시트 닫기 버튼 aria-label: "사이드바 닫기"
- 기타 메뉴 항목 타이틀 및 라벨은 기존 메뉴 데이터 사용

## 7. 의존성
- Tailwind CSS 4.x (npm: tailwindcss@4, @tailwindcss/vite 또는 @tailwindcss/postcss)
- Pretendard Variable 폰트 (npm: pretendard@1.3.9)
- 기존 의존성 유지, 추가 라이브러리 없음
- CDN 사용 시 버전 고정 및 로드 실패 대비 처리 필요

---

# 디자인 QA 체크리스트
| 항목 | 기준 | PASS/FAIL |
|-------|-------|-----------|
| 사이드바 폭 | 펼침 248px, 레일 68px 정확히 적용 |  |
| 사이드바 패딩 | 안쪽 8px, 메뉴 항목 36px 높이, 좌우 12px 패딩 |  |
| 아이콘 크기 및 간격 | 18px stroke 1.75 SVG, 아이콘-라벨 12px 간격 |  |
| 상단 바 높이 | 56px, 하단 1px 경계선 |  |
| 트리거 버튼 위치 | 사이드바 경계선에서 16px, 오른쪽 16px 여백 |  |
| 본문 여백 | 좌우 24px, 상하 16px |  |
| z-index 순서 | 상단 바 30, 사이드바 40, 툴팁 50, 토스트 60, 모달 최상위 |  |
| body[data-lnb] 속성 | open, rail, sheet, closed 상태에 따라 정확히 반영 |  |
| localStorage 상태 저장 | 세 상태 모두 저장 및 새로고침 후 유지 |  |
| 단축키 동작 | Ctrl/⌘+B, Alt+M 정상 작동 |  |
| 트랜지션 효과 | 200ms ease-out, prefers-reduced-motion 시 비활성화 |  |
| 모바일 시트 동작 | 배경 dim, 닫기 버튼, Esc, 바깥 클릭, 메뉴 선택 시 닫힘 |  |
| 포커스 관리 | 모바일 시트 열릴 때 포커스 이동 및 포커스 트랩 적용 |  |
| 1920×1080 뷰포트 | 세로/가로 스크롤 없음, 바닥 빈 띠 없음 |  |
| 폰트 | Pretendard Variable 적용 |  |
| aria 속성 | aria-controls, aria-expanded 정확히 설정 |  |
| 아이콘 변경 | 데스크톱: 패널 아이콘, 모바일: 햄버거 아이콘 |  |
| 모달 정중앙 | 해당 없음 (모달은 별도 티켓) |  |

---

# 참고
- 기존 `fe/public/static/js/layout.js`와 `fe/public/static/js/app.js` 내 사이드바 및 상단 바 구조와 로직을 확장 및 수정.
- Tailwind CSS 유틸리티 클래스 및 기존 CSS 변수(theme.extend) 활용.
- Pretendard Variable 폰트 적용 위치는 공통 셸 내 텍스트 요소.
- 단축키 이벤트는 전역(window)에서 처리.
- body[data-lnb] 속성으로 사이드바 상태를 표현하며 CSS group-data 변형으로 스타일링.
- 모바일 시트 모드는 오버레이로 구현하며, 닫기 버튼과 배경 dim 포함.
- 트랜지션은 prefers-reduced-motion 미설정 시에만 적용.

이상으로 HX-001 티켓에 대한 화면 및 컴포넌트 설계 스펙을 마칩니다.
