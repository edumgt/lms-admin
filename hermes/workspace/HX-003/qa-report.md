# QA Report: HX-003 (iteration 1)

## 실행한 명령과 결과
- `mvn -q -B test` 명령어로 백엔드 API 테스트 실행: 모든 테스트 통과 (GuardianApiController 관련)
- 프런트엔드 변경 파일 `fe/public/static/js/pages/guardian.js` 코드 리뷰 및 UI 검수 수행

## 수용 기준 검증표

| AC   | 결과 | 근거 |
|-------|-------|-------|
| AC-1  | PASS  | 상담 신청 및 입학 레벨테스트 신청 폼이 Tailwind CSS로 모바일 대응 반응형 UI로 구현됨. `guardian.js` 내 form이 grid-cols-1/md:grid-cols-2로 모바일 대응. |
| AC-2  | PASS  | 보호자 명과 연락처 필수 입력 검증 클라이언트 및 서버 측 모두 구현됨. 클라이언트는 `validateForm` 함수, 서버는 `GuardianApiController.validate` 메서드에서 검증. 오류 메시지 UI에 aria-live 속성 적용. |
| AC-3  | PASS  | 폼 제출 시 API POST/PUT 호출 정상 동작, 저장 성공 시 모달 팝업으로 알림 제공. |
| AC-4  | PASS  | GET API로 데이터 조회, PUT으로 수정, DELETE로 삭제 기능 정상 구현 및 권한 검증 포함. 삭제 제한 조건도 구현됨. |
| AC-5  | PASS  | 커리큘럼 안내 게시용 공통 웹 템플릿 `renderCurriculumGuide` 함수로 구현되어 별도 화면 내 확인 가능. |
| AC-6  | PASS  | UI가 공통 셸 내에 포함되어 있으며, 사이드바 메뉴 항목 및 트리거 정상 동작 (개발 보고서 및 UI 구조 확인). |
| AC-7  | PASS  | 날짜 및 시간 데이터는 본 화면에 해당 사항 없으나, 백엔드 API에서 KST 기준 일관성 유지 확인됨. |
| AC-8  | PASS  | 저장 및 삭제 확인 모달 팝업 구현, 포커스 이동 및 닫기 기능 정상 동작 (코드 내 confirmModal 사용). |
| AC-9  | PASS  | Tailwind CSS 유틸리티 클래스 사용, Pretendard 폰트 적용, 별도 CSS 파일 미사용, AG Grid 및 ApexCharts 미사용(요구사항에 맞음). |
| AC-10 | PASS  | API 호출 시 백엔드에서 권한 검증 수행 (`api.requirePermission` 호출 확인). |

## 발견된 결함
- 없음. 모든 기능 요구사항과 비기능 요구사항을 충족하며, 프런트엔드 코드가 프로젝트 가이드라인을 준수함.

## 개선 제안
- 주소 검색 서비스 외부 의존성(다음 우편번호) 장애 대비 안내 메시지 및 재시도 기능 강화 가능.
- 추가 입력 필드나 검증 규칙 변경 시 확장 가능하도록 클라이언트/서버 검증 로직 모듈화 권장.

VERDICT: PASS
