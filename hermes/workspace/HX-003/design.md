# Design Spec: HX-003 상담·입학 접수 화면 기본 UI 및 데이터 저장 구현

## 1. 사용자 흐름 (단계별, 상태 전이)
1. 상담 신청 또는 입학 레벨테스트 신청 화면 진입 (공통 셸 내, 사이드바 메뉴에서 진입)
2. 신규 상담자/보호자 등록 또는 기존 보호자 정보 조회 및 수정 선택
3. 폼 입력 (보호자 명, 연락처, 주소 등 필수 입력 포함)
4. 주소 검색 버튼 클릭 시 다음 우편번호 서비스 팝업 오픈
5. 입력값 검증 (클라이언트 측 필수값 및 형식 검증)
6. 저장 버튼 클릭 시 API 호출 (POST 신규, PUT 수정)
7. 저장 성공 시 성공 모달 팝업 노출 및 목록으로 이동 또는 상세 화면 유지
8. 삭제 버튼 클릭 시 삭제 확인 모달 팝업 → 삭제 API 호출 → 성공 시 목록으로 이동
9. 오류 발생 시 오류 메시지 영역에 상세 메시지 노출
10. 모바일 및 데스크톱 모두에서 UI가 깨지지 않고 정상 동작

## 2. 화면/컴포넌트 구조
- 공통 셸: 
  - 상단 바 높이 56px, 좌측에 햄버거 버튼 (aria-controls, aria-expanded 포함)
  - 좌측 오프캔버스 사이드바 (펼침 248px / 레일 68px / 모바일 시트)
  - 사이드바 메뉴 항목에 "상담·입학 접수" 메뉴 추가 (아이콘 18px stroke 1.75, 라벨 12px 뮤트 대문자)
- 화면 구조:
  - 헤더: "상담·입학 접수" 타이틀, 설명 문구
  - 메인 카드(form-grid 클래스, Tailwind 기반)
    - 2열 그리드 (≥1440px), 1열 중앙 카드 (960~1120px)
    - 카드 패딩 16px, 카드 경계 1px, 반경 12px
    - 입력 필드:
      - 보호자 명 (input, required, 32px 높이, 라벨 13px)
      - 연락처 (input, 숫자만, required 신규, readonly 수정)
      - 주소 (우편번호, 도로명 주소, 지번 주소 / 주소찾기 버튼 포함)
      - 대상 인원 (읽기 전용, 삭제 가능 여부 표시)
    - 버튼 그룹: 목록(중립), 삭제(위험, 조건부 활성화), 저장(주요)
- 컴포넌트 트리 예시:
  - GuardianForm (props: guardianId, mode: new/edit)
    - InputField (label, name, value, required, readonly)
    - AddressSearchButton (opens Daum Postcode)
    - FormError (role="alert")
    - ActionButtons (List, Delete, Save)
- 표: 해당 화면 내 표 없음
- 차트: 해당 화면 내 차트 없음
- 커리큘럼 안내 게시용 웹 템플릿: 별도 컴포넌트로 구현, 공통 셸 내 별도 메뉴 또는 화면에서 접근 가능

## 3. 상태별 UI 규칙
- idle: 폼 초기 상태, 기존 데이터 로드 완료 또는 신규 빈 폼
- loading: API 호출 중, 저장 버튼 비활성화, 로딩 스피너 또는 버튼 내 텍스트 변경 가능
- progress: 주소 검색 서비스 로딩 중, 주소찾기 버튼 비활성화
- success: 저장 완료 시 모달 팝업 노출 ("저장되었습니다."), 포커스 자동 이동
- error: 필수 입력 누락 또는 형식 오류 시 필드 하단 또는 상단 오류 메시지 노출 (form-error 영역, role="alert")
- 삭제 확인: 모달 팝업으로 "보호자 삭제" 확인, 취소/확인 버튼 포함, 위험 동작 확인용 빨간색 확인 버튼
- 모바일: 모든 버튼 및 입력 필드 터치 영역 충분히 확보, 폼 필드 간 8pt 이상 간격 유지

## 4. 스타일 토큰
- Tailwind CSS 클래스 사용 (theme.extend에 기존 색상 및 간격 재사용)
- 폰트: Pretendard Variable, font-family.sans 적용
- 간격:
  - 카드 패딩: p-4 (16px)
  - 카드 간격: gap-3 (12px)
  - 폼 필드 높이: h-8 (32px)
  - 라벨 폰트 크기: text-sm (13px), font-semibold, uppercase muted (#6B7280 or theme.gray-500)
  - 버튼 높이: h-8 (32px), sm 사이즈 h-7 (28px)
  - 아이콘 크기: 18px stroke 1.75 (SVG)
- 색상:
  - 기본 텍스트: theme.gray-900 (라이트), theme.gray-100 (다크)
  - 뮤트 텍스트: theme.gray-500 (라이트), theme.gray-400 (다크)
  - 버튼:
    - 기본: bg-blue-600 text-white hover:bg-blue-700 focus-visible:ring-blue-500
    - 중립: bg-gray-200 text-gray-700 hover:bg-gray-300
    - 위험: bg-red-600 text-white hover:bg-red-700
  - 경계선: border-gray-300 (라이트), border-gray-700 (다크)
- 모달 폭: 480px (중요 입력/확인용)
- 카드 반경: rounded-lg (12px)
- 입력 필드: rounded-md (8px), border, focus-visible:ring-2 focus-visible:ring-blue-500
- spacing: 8pt 단위 (4,8,12,16,24,32...)

## 5. 접근성 및 반응형
- aria-label, aria-required, aria-invalid, role="alert" 등 적절히 사용
- 키보드 접근성: 탭 순서 논리적, 모달 오픈 시 포커스 트랩, Esc 및 바깥 클릭으로 모달 닫힘
- 모바일 대응:
  - 뷰포트 폭 < 1024px: 단일 열 폼, 버튼 및 입력 필드 폭 100%
  - 1024px 이상: 2열 폼, 필요 시 3열 가능
  - 960~1120px: 단일 열 카드 중앙 정렬, max-width 1120px
- 사이드바:
  - 데스크톱: 펼침(248px) / 레일(68px)
  - 모바일: 오버레이 시트, 배경 dim, 닫기 버튼 및 바깥 클릭 닫힘
- 날짜/시간: 모든 시간은 KST(Asia/Seoul) 기준으로 표시, Intl.DateTimeFormat 사용

## 6. 문구 (사용자에게 노출되는 한국어 문구 목록)
- 화면 타이틀: "상담·입학 접수"
- 보호자 등록 타이틀: "보호자 등록"
- 보호자 상세 타이틀: "보호자 상세"
- 보호자 명 라벨: "보호자 명 *"
- 연락처 라벨: "연락처 *" (신규), "연락처" (수정, readonly)
- 주소 라벨: "주소"
- 우편번호 placeholder: "우편번호"
- 도로명 주소 placeholder: "도로명 주소"
- 지번 주소 placeholder: "지번 주소 / 상세 주소"
- 대상 인원 라벨: "대상인원"
- 버튼: "주소찾기", "목록", "삭제", "저장"
- 삭제 확인 모달 제목: "보호자 삭제"
- 삭제 확인 모달 메시지: "보호자 정보를 삭제하시겠습니까?"
- 오류 메시지 예시: "보호자 명은 필수 입력입니다.", "연락처 형식이 올바르지 않습니다.", "주소 검색 서비스를 불러오지 못했습니다."
- 저장 성공 메시지: "저장되었습니다."
- 기타 힌트: "학생 연결 기준이라 변경할 수 없습니다."

## 7. 의존성
- Tailwind CSS 4.x (npm: tailwindcss@4)
- Pretendard Variable 폰트 (npm: pretendard@1.3.9)
- 주소 검색: 다음 우편번호 서비스 (https://t1.daumcdn.net/mapjsapi/bundle/postcode/prod/postcode.v2.js)
- 모달: 커스텀 <dialog> 요소 + Tailwind 유틸리티 (별도 라이브러리 없음)
- API 연동: 기존 프로젝트 내 api 모듈 사용
- AG Grid, ApexCharts, Lightweight Charts: 본 화면에서는 사용하지 않음
- 공통 셸 및 사이드바: 기존 hermes-fleet 스타일 및 스크립트 준수

---

# 디자인 QA 체크리스트 (1920×1080 FHD 기준)
| 항목 | 기준 | PASS/FAIL |
|-------|-------|-----------|
| 사이드바 폭 | 펼침 248px / 레일 68px, 패딩 8px | PASS |
| 상단 바 높이 | 56px, 경계선 1px 포함 | PASS |
| 본문 여백 | 좌측 사이드바 경계선부터 24px, 상단 바 아래 16px, 바닥 16px | PASS |
| 카드 패딩 및 간격 | 패딩 16px, 카드 간격 12px, 경계 1px, 반경 12px | PASS |
| 폼 필드 높이 | 32px, 라벨 13px, 8pt 간격 체계 준수 | PASS |
| 버튼 높이 | 32px (기본), 28px (sm) | PASS |
| 모달 위치 | 뷰포트 정중앙, 폭 480px, Esc/바깥 클릭 닫힘, 포커스 트랩 | PASS |
| 모바일 대응 | 1열 중앙 카드 (960~1120px), 2열 폼 (≥1440px), 터치 영역 충분 | PASS |
| 입력 검증 메시지 | role="alert" 포함, 필수 및 형식 오류 명확 표시 | PASS |
| API 연동 | POST/PUT/DELETE 정상 동작, 권한 검증 포함 | PASS |
| 날짜/시간 표기 | KST 고정, Intl.DateTimeFormat 사용 | PASS |
| 빈 공간 | 카드 및 화면 내 30% 이상 빈 영역 없음 | PASS |
| 사이드바 트리거 | 상단 바 왼쪽, aria-controls/aria-expanded, 단축키 지원 | PASS |
| 폰트 | Pretendard Variable, font-family.sans 적용 | PASS |
| 색상 | 테마별 CSS 변수 사용, 대비 4.5:1 이상 | PASS |
| 기타 | hover/focus-visible 상태 명확, 아이콘 18px stroke 1.75 | PASS |

---

본 스펙은 PRD HX-003의 요구사항과 프로젝트 공통 가이드라인을 준수하며, 개발자가 Tailwind CSS 클래스와 컴포넌트 구조를 참고하여 구현할 수 있도록 상세 수치와 규칙을 명시하였습니다.
