```yaml
- title: 상담·입학 접수 화면 기본 UI 및 데이터 저장 구현
  priority: P0
  area: frontend|backend|api|db
  stages: [pm, design, dev, qa]
  acceptance:
    - 상담 신청 및 입학 레벨테스트 신청 폼 구현 및 데이터 저장 확인
    - 모바일 대응 UI 구현 및 필수 입력 검증
    - API 및 DB 저장 정상 동작 확인
  background: 고객 요구사항 2-1 상담·입학 접수 화면, fe/public/static/js/pages/guardian.js, src/main/java/com/kh/api/GuardianApiController.java 참고
  scope:
    - 상담 신청 및 입학 레벨테스트 신청 화면 UI 구현 (모바일 대응)
    - 입력 데이터 API 연동 및 저장 기능 구현
    - 커리큘럼 안내 게시용 공통 웹 템플릿 구현
  files:
    - fe/public/static/js/pages/guardian.js
    - src/main/java/com/kh/api/GuardianApiController.java

- title: 학생·학부모 화면 레벨테스트 응시 및 숙제 열람/제출 기능 구현
  priority: P0
  area: frontend|backend|api|db
  stages: [pm, design, dev, qa]
  acceptance:
    - 학생이 온라인으로 레벨테스트 응시 및 응답 저장 가능
    - 숙제 배포, 답안 제출 및 제출 결과 저장 기능 정상 동작
    - 학부모 리포트 알림톡 링크를 통한 열람 기능 구현 및 권한 제어 확인
  background: 고객 요구사항 2-2 학생·학부모 화면, fe/public/static/js/pages/students.js, src/main/java/com/kh/api/StudentApiController.java 참고
  scope:
    - 레벨테스트 응시 화면 및 응답 저장 API 구현
    - 숙제 배포 및 제출 관리 기능 구현
    - 학부모 리포트 열람 및 접근 제어 기능 구현
  files:
    - fe/public/static/js/pages/students.js
    - src/main/java/com/kh/api/StudentApiController.java

- title: 운영자 화면 접수 관리 및 자동채점 기능 구현
  priority: P0
  area: frontend|backend|api|db
  stages: [pm, design, dev, qa]
  acceptance:
    - 상담·입학테스트 신청 목록 조회 및 상태 관리 가능
    - 자동채점 기능이 제공된 정답 및 채점 기준에 따라 정상 동작
    - 권한별 접근 제어 및 오류 처리 구현
  background: 고객 요구사항 2-3 운영자 화면, fe/public/static/js/pages/dashboard.js, src/main/java/com/kh/api/ScreenApiController.java 참고
  scope:
    - 접수 관리 화면 UI 및 상태 변경 기능 구현
    - 자동채점 로직 및 API 연동 구현
    - 권한 관리 및 오류 처리 로직 구현
  files:
    - fe/public/static/js/pages/dashboard.js
    - src/main/java/com/kh/api/ScreenApiController.java

- title: 강사 화면 출석부 및 숙제 배포·회수 기능 구현
  priority: P0
  area: frontend|backend|api|db
  stages: [pm, design, dev, qa]
  acceptance:
    - 반별 출결 입력 및 해당 회차 커리큘럼 반영 출석부 조회 가능
    - 숙제 배포, 제출 상태 확인 및 회수 기능 정상 동작
    - 오답 피드백 AI 초안 확인 및 수정 기능 구현
  background: 고객 요구사항 2-4 강사 화면, fe/public/static/js/pages/staff.js, 관련 API 참고
  scope:
    - 출석부 UI 및 출결 입력 기능 구현
    - 숙제 배포 및 제출 상태 관리 기능 구현
    - AI 오답 피드백 초안 확인 및 수정 기능 구현
  files:
    - fe/public/static/js/pages/staff.js

- title: 학부모 리포트 생성, 승인 및 알림톡 발송 기능 구현
  priority: P0
  area: frontend|backend|api|db|infra
  stages: [pm, design, dev, qa]
  acceptance:
    - 출결, 성취도, 숙제, 오답, 다음 과제 반영 리포트 생성 기능 구현
    - 담당자 초안 확인, 수정, 승인 후 발송 프로세스 구현
    - 알림톡 연동 및 발송 성공/실패 이력 관리, 재발송 기능 구현
  background: 고객 요구사항 2-5 학부모 리포트 관리, 알림톡 연동 필요
  scope:
    - 리포트 생성 API 및 UI 구현
    - 승인 절차 UI 및 권한 관리 구현
    - 알림톡 발송 연동 및 이력 관리 기능 구현
  files:
    - fe/public/static/js/pages/dashboard.js
    - src/main/java/com/kh/api/ContentMutationApiController.java

- title: 데이터 통합 DB 설계 및 AI 파이프라인 연동 API 구현
  priority: P0
  area: backend|api|db|infra
  stages: [pm, design, dev, qa]
  acceptance:
    - 학생, 반 기준 출결, 테스트, 숙제, 상담 기록 통합 DB 설계 및 구현
    - AI 진단서, 피드백, 숙제, 리포트 결과 수신 및 저장 API 구현
    - 요청 상태, 처리 결과, 오류 이력 및 재처리 로직 구현
    - 개인정보 비식별 처리 및 식별자 관리 구현
  background: 고객 요구사항 2-6 데이터 통합 및 AI 파이프라인 연동, 개인정보 처리 포함
  scope:
    - 통합 DB 테이블 설계 및 마이그레이션
    - AI 파이프라인 연동 API 및 처리 이력 관리 구현
    - 개인정보 비식별화 및 식별자 관리 로직 구현
  files:
    - src/main/java/com/kh/api/ContentMutationApiController.java
    - src/main/java/com/kh/api/ScreenApiController.java
```