# TODO — lms-admin (2026-11-12 10:40 갱신)

## 현재 상태
- 1단계 기반 → 2단계 접수 관리 → 3단계 레벨테스트·채점·진단서·반 배정 → 4단계 학생 관리·반 운영·출석부(4c4d5bd) → 대시보드 LMS 타일(4482044) → 5단계 숙제·오답 피드백(afb173e) → 6단계 학부모 리포트·알림톡(Mock)(598574c) → **7단계 운영 도구 완료·커밋**: `#/rules` 룰·프롬프트, `#/ai-jobs` AI 큐 모니터, `#/roles` LMS 역할(회원관리 메뉴), `LmsExceptionAdvice`, 대시보드 타일 9개, 테스트 데이터 정리 SQL. 학생 쪽 제출·리포트 열람 화면은 lms-student 에 구현됨(계정 연결 기준 `wiz_member.id`).
  - 패키지: `com.kh.lms.{role, ai, rule, intake, leveltest, diagnosis, classroom, student, homework, report}`, 공통 `LmsRows`, `LmsDashboardApiController`.
  - FE(운영관리 메뉴): `#/intakes` 접수 관리, `#/level-tests` 레벨테스트 응시, `#/diagnoses` 진단서·반 배정, `#/lms-students` 학생 관리(LMS), `#/classes` 반 운영, `#/attendance` 출석부, `#/homework` 숙제·오답 피드백(+`#/homework-review`), `#/reports` 학부모 리포트. 대시보드 page-head 에 역할별 LMS 타일.
  - 검증: curl E2E(학생 등록·반 이동·정원 409·회차 생성 13건·출결·데일리 테스트·휴강 409·강사 담당 반 403) + Playwright(세 화면 1920×1080 세로 스크롤 없음, 모달 정중앙, 콘솔 오류 없음).
- 티켓: HX-005(접수·채점·진단)·HX-006(출석부·숙제)·HX-007(리포트·알림톡) 범위 전부 구현(proposed + 진행 메모 → 사람 검토 후 done). 알림톡은 Mock(`ALIMTALK_PROVIDER=mock`); 업체 확정 시 `AlimtalkClient` 구현체 추가.
- 학습 계정 연결: 학생 사이트 로그인 테이블은 `wiz_member`(usert 아님). `LmsStudentService` 검색·검증은 둘 다 허용. 테스트: lmskim01 ↔ lms_student 3.
- 실행: `bash deploy/local/up.sh`가 lms-student를 먼저 올리고 준비 완료 후 관리자 스택을 띄운다(기본 관리자 FE `localhost:18080`, `FE_PORT`로 변경). 개별 기동 시에는 lms-student의 `docker compose up -d --build --wait` 다음 관리자 Compose를 실행한다. 로컬 Compose는 `lms-web` 사전 생성이 필요 없고, 운영 배포 스크립트만 Caddy용 외부 네트워크를 연결한다. env `STUDENT_BASE_URL`(응시 링크 도메인). 테스트 계정 superadmin·lect002(OWNER), admin1111·lect001(COUNSELOR), 비밀번호 123456. 강사 테스트는 `PUT /api/roles/{id} {role:TEACHER}` 오버라이드 후 반 `teacherUserid` 지정.
- 주의: 새 컨트롤러 클래스 이름이 `com.kh.api` 의 레거시 클래스와 겹치면 Spring bean 이름 충돌로 기동 실패 → `Lms*` 접두사 사용(`LmsStudentApiController`).
- Hermes 데몬: 이 레포 **pause 상태** (`hermes-fleet resume lms-admin`). 푸시는 안 함.
- **검증용 가상 데이터**: `python3 tools/seed/seed_demo.py` (정리 → SQL 적재 → API 로 채점·진단·리포트 생성, 약 6분). `--clean` 으로 시드만 삭제. 범위는 sn 1001~1999, 강사 계정 `tch001~006`(permi TT, 비밀번호 123456), 학습 계정 `lmsdemo01~10`(비밀번호는 lmskim01 과 동일). 강사 테스트는 이제 역할 오버라이드 없이 `tch001`(반 1001·학생 1001~1004), `tch002`(반 1002·학생 1005~1008)로 한다.
- **API 회귀 테스트**: `python3 -m unittest discover -s tests/api -v` (실행 중인 스택 대상, 39개, 약 1분). `test_features.py` 는 접수 등록·회차 숙제·마감 알림·PDF 를 검증한다(시드 필요).
- **수강생 테이블은 `wiz_member` 하나**: 학생 사이트 로그인·수강생 관리·학습 계정 연결이 모두 `wiz_member` 를 본다. `usert` 는 수강생 테이블이 아니며(현재 `superadmin` 1건) 수강생 코드에서 새로 참조하지 않는다.
- **알림톡·AI 는 계속 Mock**: 발주처 확정 전까지 `ALIMTALK_PROVIDER=mock`, `AI_PIPELINE_URL` 비움. 새 알림 템플릿 코드 `HOMEWORK_OVERDUE`(마감 지남), 리포트 알림 payload 에 `pdfUrl` 추가됨 — 실연동 때 템플릿 매핑 대상. `test_permissions.py` 는 시드 데이터 필요, `test_e2e_flow.py` 는 자기 데이터(`E2E_` 접두사)를 만들고 지운다.
- **강사 조회 범위**: 목록·통계 서비스 메서드는 마지막 인자 `teacher`(강사 userid 또는 null)로 범위를 좁힌다. 새 조회 API 를 만들 때 `TeacherScope.of(role, userid)` 를 넘기고, 단건은 `scope.requireStudent/requireClass` 로 막는다.
- **그리드 페이징 규칙**: 서버 페이징이면 `onPage`, 전체 행을 한 번에 받는 목록이면 `clientPaging: true`. `onPage: () => {}` 같은 빈 핸들러는 쓰지 않는다(전체 행이 펼쳐져 페이지 스크롤 발생).

## 최근 작업 기록
- **2026-11-12 10:40 KST — 상담·진단·반 운영 학생의 온라인 아이디 연결 상태 표시**
  - `lms_student`는 온라인 계정 없이도 등록될 수 있고, 계정을 연결하면 `wiz_member`의 아이디를 사용한다. 접수·레벨테스트·진단·학생 관리 목록과 상세, 반 학생 명단·출석부·회차 숙제 현황에서 이름 옆에 실제 연결된 계정은 ‘온라인 ID: 아이디’, 없으면 ‘온라인 ID 없음’을 표시한다. 접수 전환 전 학생도 미연결로 구분한다. 변경: `IntakeService`, `LevelTestService`, `DiagnosisService`, `LmsStudentService`, `ClassService`, `HomeworkService`, `fe/public/static/js/studentIdentity.js`, 관련 페이지 JS·CSS.
  - 검증: Java 컴파일·JS 문법·`git diff --check` 통과, 관리자 Compose 재빌드 후 BE/FE healthy. 실제 API에서 접수 44건 중 연결 11/미연결 33, 레벨테스트 34건 중 12/22, 진단 32건 중 12/20, 학생 34건 중 12/22를 확인했고 목록·상세의 계정 값 일치도 확인했다. Playwright로 연결·미연결 상세, 반 명단, 접수 목록을 확인했고 콘솔 오류가 없었다. 미연결 배지는 밝은·어두운 테마 전환에 따라 읽기 쉬운 색으로 변경된다.
- **2026-11-12 10:29 KST — 수강생 상세를 학생 마이페이지 수준으로 확장**
  - 수강생 상세의 ‘마이페이지 상세’에 학원 학습 현황(반·레벨·진단·최근 출결·테스트·리포트), 월별 출결과 수업 회차, 숙제별 마감·제출·점수·문항·답안·피드백, 강좌·시험·교재 구매내역을 추가했다. 기존 개인정보 수정과 온라인 수강·응시 이력도 사용할 수 있다. 목록 팝업에서 전체 상세로 이동하는 버튼 이름을 ‘마이페이지 상세 보기’로 바꿨다. 변경: `LmsStudentMypageService`, `UsertCtr`, `fe/public/static/js/{studentMypage.js,forms.js,pages/legacyform.js,pages/students.js}`, `fe/public/static/css/app.css`.
  - 검증: Java 컴파일·JS 문법·`git diff --check` 통과, 관리자 BE/FE 재빌드 및 실행 확인. `leens1` 상세 API에서 수업 회차 24·데일리 테스트 4·숙제 6·리포트 2·강좌 구매 10·시험 구매 10건을 확인했다. Playwright에서 숙제 6건과 첫 숙제 5문항·답안, 출결 월별 보기, 구매내역과 밝은·어두운 테마 전환을 확인했으며 브라우저 오류는 없었다.
- **2026-11-12 10:24 KST — 수강생 상세에 LMS 학원 활동 표시**
  - `leens1`의 출결·데일리 테스트·숙제·리포트는 LMS 테이블에 있었지만 수강생 상세의 학습 이력은 예전 온라인 재생·응시 테이블만 읽어 비어 보였다. 계정 ID로 연결된 LMS 활동을 날짜순 최대 100건 조회해 상세 화면과 목록 팝업의 첫 ‘학원 활동’ 탭에 표시하고, 기존 이력은 ‘온라인 수강’·‘온라인 응시’로 구분했다. 변경: `LmsStudentActivityService`, `UsertCtr`, `fe/public/static/js/{forms.js,pages/legacyform.js,pages/students.js}`.
  - 검증: Java 컴파일·JS 문법·`git diff --check` 통과, 로컬 Compose 재기동 성공, `studentRead?userid=leens1`에서 출결 15·테스트 4·숙제 6·리포트 2건(총 27건) 확인. Playwright에서 상세 화면·목록 팝업 모두 첫 탭에 활동이 보이고 콘솔 오류가 없었다. 차트 코드는 변경하지 않았다.
- **2026-11-12 10:19 KST — 로컬·운영 Compose 네트워크와 기동 준비 상태 분리**
  - 로컬 `docker-compose.yaml`에서 Caddy 전용 `lms-web` 의존성을 제거하고, 운영 `deploy/server/compose.yaml`에서만 기존 별칭 `lms-admin-fe`로 연결하도록 구성했다. BE의 DB 포함 상태 확인과 FE의 BE 준비 대기를 추가했다. `deploy/local/up.sh`는 두 저장소를 학생→관리자 순서로 준비 완료까지 띄운다. 배포 스크립트·`Readme.md`의 실행 명령도 갱신했다.
  - 검증: 로컬·운영 Compose 설정 및 셸 문법 검사 통과, 기존 관리자 Compose 명령과 통합 스크립트 모두 성공, BE 재시작 0회·healthy, 스키마 v3 확인(요구 v2), `localhost:18080` FE HTTP 200·미인증 API HTTP 401, 공유 DB 네트워크 연결 확인. 화면 코드 변경이 없어 상세 라우팅·테마 차트 회귀 점검 대상은 아니다.
- **2026-11-12 10:14 KST — 로컬 Compose 외부 네트워크 누락 및 공유 DB 복구**
  - 로컬 Docker에 없던 `lms-web` 네트워크를 생성하고 관리자 BE·FE를 다시 기동했다. 공유 MariaDB도 이전 Docker Desktop 파일 마운트 경로 오류로 중단되어 있어, 기존 데이터 볼륨을 유지한 채 `lms-student`의 DB 컨테이너만 다시 생성했다. 새 환경의 실행 순서가 드러나도록 `Readme.md`와 실행 메모에 네트워크 생성 단계를 추가했다. 애플리케이션 코드는 변경하지 않았다.
  - 검증: `docker compose config --quiet` 통과, MariaDB `healthy` 및 관리자 두 컨테이너 실행 중, 관리자 FE HTTP 200, API의 미인증 요청 HTTP 401(프록시와 백엔드 연결 확인), 학생 FE HTTP 200, 관리자 FE가 `lms-web`에 연결됨. 화면 코드 변경이 없어 상세 라우팅·테마 차트 회귀 점검 대상은 아니다.
- **2026-11-11 16:58 KST — 로컬 통합 DB SQL 백업 및 운영 DB 복원**
  - 로컬 공유 MariaDB `kheng` 전체를 `backup/kheng-local-20261111-1658.sql`로 백업하고, 동일 덤프를 운영 서버에 복원했다. 관리자와 학생 서비스는 같은 DB를 사용하므로 한 번의 일관된 덤프로 이관했다.
  - 이관 전 운영 DB 전체 스냅샷은 서버 `/home/ubuntu/backups/lms/kheng-before-local-import-20261111-1658.sql`에 보관했다. 운영 `.env`와 백업 파일의 민감 데이터는 출력하지 않았다.
  - 검증: 로컬/운영의 출석 343, 수업 회차 134, 반 배정 33, 학생 34, 회원 88행이 모두 일치했고, 관리자·학생 HTTPS는 모두 200 응답이다. UI 코드 변경이 없어 상세 라우팅·테마 차트 회귀 점검 대상은 아니다.
- **2026-11-11 16:54 KST — Codex 직접 운영 배포 절차 기록**
  - GitHub Actions 외에도 Codex가 AWS SSM으로 대상 EC2(`i-0436b32f1d5c9ae5b`) 접근을 준비하고, 현재 작업본을 `/home/ubuntu/lms-admin`으로 동기화한 뒤 `deploy/server/deploy.sh`를 실행하는 절차를 Codex LMS 작업 스킬에 기록했다. 서버 `.env`는 동기화 대상에서 제외한다.
  - 완료 판정은 Compose 설정 검사·컨테이너 상태·`https://lms.edumgt.co.kr` HTTPS 200 확인으로 고정했다.
- **2026-11-11 16:52 KST — 운영 도메인·HTTPS·GitHub Actions 자동 배포 구성**
  - `lms.edumgt.co.kr`을 관리자 FE로 Caddy 역방향 프록시하고 Let’s Encrypt 인증서를 발급했다. 공개 URL을 `REPORT_PDF_BASE_URL=https://lms.edumgt.co.kr`로, 학생 사이트 URL을 `STUDENT_BASE_URL=https://stu.edumgt.co.kr`로 운영 환경 변수에 설정했다.
  - `lms-web` 외부 Docker 네트워크와 안정적인 `lms-admin-fe` 별칭을 추가했다. Caddy는 이 네트워크로만 FE에 연결하고, 컨테이너 포트는 서버 loopback에만 바인딩한다.
  - `.github/workflows/deploy.yml`은 `main` 푸시 및 수동 실행에서 소스를 서버에 동기화한 뒤 Compose를 재기동한다. 서버 전용 `.env`와 GitHub Actions `DEPLOY_SSH_KEY` 시크릿으로 민감값을 저장소에서 분리했다.
  - 검증: `docker compose config --quiet`, 외부 `https://lms.edumgt.co.kr` HTTP 200, 유효한 Let’s Encrypt 인증서 확인. 화면 기능·상세 라우팅·차트 코드에는 변경이 없어 해당 UI 회귀 점검 대상은 아니다.
- **2026-11-11 17:30 KST — 수강생 테이블 통합, 운영 보강 4종, 리포트 PDF(방사형 차트)·월간 요약, 화이트 모드 글자색**
  - **수강생 테이블 통합(`leens1` 기준)**: `leens1` 은 `wiz_member`(88건)에만 있고 `usert` 에는 관리자 `superadmin` 1건뿐이라 옮길 수강생 데이터는 없었다(`lms_student.userid` 중 `wiz_member` 에 없는 계정 0건). 수강생 관리 목록·상세·수정·삭제·엑셀 업로드는 이미 `wiz_member` 였고, 남아 있던 `usert` 의존만 정리했다: ① 학습 계정 검색·연결 검증(`LmsStudentService`)을 `wiz_member` 전용으로, ② `/studentSave` 의 신규 등록이 `usert` 에 넣던 것(목록·로그인 어디에도 안 나오는 계정 생성)을 400 으로 차단 — 신규는 학생 사이트 회원가입·재원생 엑셀 업로드로만. `usert` 테이블 자체는 지우지 않았다(레거시 강사·관리자 화면과 lms-student 매퍼가 참조). 호출되지 않는 `usert` 쿼리(sms.xml, cosuser.xml 등)는 그대로 둠.
  - **전화·방문 접수 직접 등록**: `POST /api/intakes`(COUNSELOR 이상) + 접수 관리 "전화·방문 접수 등록" 버튼. `CONTACTED` 로 시작, 등록자가 담당자, 연락처는 숫자만 저장, 이후 학생 전환은 기존 흐름.
  - **출석부 "이 회차 숙제" 탭**: `GET/POST /api/sessions/{sn}/homework`. 스키마 변경 없이 "수업일 0시 ~ 같은 반 다음 수업일 0시(없으면 7일)"에 그 반으로 배포된 숙제를 이 회차 숙제로 본다. 숙제 계획 + 세트별 제출 현황 + 학생별 상태, 현재 회차에서는 승인된 세트를 반 전체에 배포(마감 기본값 다음 수업일 09:00). 지난 회차는 409. AI 보충 세트(학생 1명용)는 배포 목록에서 제외.
  - **숙제 마감 지남 알림**: `HomeworkService.notifyOverdue` + `HomeworkOverdueWorker`(10분 주기, 09~21시만) + 수동 `POST /api/homework/overdue/notify`(숙제 화면 "마감 지남 알림", 강사는 담당 반만). 템플릿 `HOMEWORK_OVERDUE`, 배포 건당 1회(`lms_notification` 의 SENT 이력으로 중복 방지), 재원생·수신 동의 보호자만, 최근 7일 안에 마감된 건만. 설정: `HOMEWORK_OVERDUE_NOTIFY_ENABLED`, `HOMEWORK_OVERDUE_NOTIFY_DAYS`.
  - **진단서 인쇄·PDF 저장**: 진단서 모달 "인쇄 · PDF 저장" → A4 한 장(총점·정답률·레벨·배정 반 타일, 영역별 막대, 보완 영역, 설명 문구, 상담일·담당 서명란). 공용 `js/print.js`(숨은 iframe 인쇄).
  - **리포트 PDF(서버 생성)**: `ReportPdfService`(PDFBox, 나눔고딕 내장). 핵심 지표 4개 타일 → **학습활동 방사형 차트 5축**(출석률·정시 출석·숙제 제출·숙제 정답률·테스트 성취도, 이번 기간 vs 직전 기간) + 영역별 성취도 막대 + 오답 많은 영역 → (월간) 주차별 흐름 → 선생님 코멘트 → 테스트 기록 → 미제출 숙제·다가오는 수업. 수치는 `buildMetrics` 값만 그린다. 직전 기간은 이번 기간의 모든 축에 값이 있을 때만 겹쳐 그린다(빈 축을 0 으로 그리면 급락처럼 보이므로).
    - `GET /api/reports/{sn}/pdf`(강사는 담당 반만), 리포트 모달 "PDF" 버튼.
    - **월간 요약**: `POST /api/reports/generate {month:"YYYY-MM"}` → 그 달 1일~말일 리포트, PDF 가 월간 양식(주차별 출석·숙제·테스트). 생성 모달에 "월간 요약" 선택 추가. 예시: 리포트 #1038(학생 1009, 2026-10).
    - **알림톡 첨부 링크**: 발송 payload 에 `pdfUrl` = `{REPORT_PDF_BASE_URL}/api/public/reports/{token}/pdf`. JWT 없이 32자 열람 토큰으로만 열리고, 발송(SENT)된 리포트·열람 기한 안에서만 200, 그 외 404. **운영 시 `REPORT_PDF_BASE_URL` 을 관리자 FE 의 공개 도메인으로 설정해야 한다**(기본 `http://localhost`).
  - **화이트 모드 글자색**: 작업 영역 잉크 3단계와 사이드바·상단바 글자를 한 단계씩 진하게, 상태 배지(재원·접수 등)는 흰 바탕용 진한 색으로 분리(다크 모드는 기존 색 유지).
  - 검증: API 테스트 39개 통과, PDF 주간·월간 렌더링 확인, 1920×1080 라이트·다크 5개 화면 세로 스크롤 없음·콘솔 오류 없음, 진단서 출력물·출석부 숙제 탭·접수 등록 모달 확인.
  - 변경: `com/kh/lms/report/{ReportPdfService(신규),ReportService,ReportApiController}`, `com/kh/lms/homework/{HomeworkService,HomeworkApiController,HomeworkOverdueWorker(신규)}`, `com/kh/lms/classroom/SessionApiController`, `com/kh/lms/intake/*`, `com/kh/lms/student/LmsStudentService`, `com/ultarischool/usert/UsertCtr`, `com/kh/WebConfig`, `application.properties`, `docker-compose.yaml`, FE `js/{api,print(신규)}.js`, `js/pages/{diagnoses,intakes,classes,homework,reports}.js`, `css/app.css`, `tests/api/test_features.py`(신규). **커밋은 하지 않았다.**
- **2026-11-11 16:20 KST — 검증용 가상 데이터, 문항 LIMIT 회귀 수정, 메뉴 3분할 확인, 강사 조회 권한 보강, API 회귀·E2E 테스트, 화면 폭 활용 개선**
  - **가상 데이터(테이블별 30건 이상)**: `tools/seed/seed_demo.py` + 생성물 `tools/seed/seed-demo-data.sql`. 1단계 SQL 로 보호자 30·학생 30(재원 24, 진단 대기 4, 휴원 1, 퇴원 1)·반 30(학생 있는 반 6, 신설 18, 종강 6)·반 배정 이력 30·접수 30(이력 116)·상담 기록 30·응시 32(답안 1,092)·회차 120·출결 326·데일리 테스트 113·숙제 20·배포 72·리포트 일정 30 을 넣고, 2단계는 **실제 API** 로 채점 → 진단서 30(확정 26, 초안 4) → AI 보충 숙제 10 → 오답 피드백 30(발행 18, 승인 6, 초안 6) → 학부모 리포트 30(발송 17, 승인 7, 초안 6) → 알림 49 → AI 작업 102(실패 예시 DEAD 2 포함)를 만든다. 점수·영역별 성취도·리포트 집계는 운영 로직이 계산한 값이라 화면 수치와 원본 데이터가 일치한다. 적재 전 백업은 세션 임시 폴더에만 있으므로 되돌릴 때는 `--clean` 을 쓴다.
    - 30건을 넣지 않은 테이블: `lms_level_test`·`lms_rule_asset`·`lms_schema_version`(정의·설정), `lms_staff_role`(강사는 permi TT 계정으로 대체), `lms_checkout*`(lms-student 결제 소유).
    - 주의: 재원생 24명의 리포트 자동 일정이 활성이라 `ReportScheduleWorker` 가 일정 시각(18:00)마다 초안을 추가로 만든다. 수신 거부 보호자 3명(학생 1008·1020·1030)은 발송이 409 로 막힌다.
  - **1. 문항 LIMIT 회귀 수정**: `selectByExampleSp` 는 응시·미리보기 화면(`/examhj`, `/mexamhj`, `/mexamhj1`)과 공유되어 LIMIT 추가 후 10문항만 내려가고 있었다. 공통 SQL 을 `<sql id="examQuestionRows">` 로 빼고 전체 조회 `selectByExampleSp` 와 문항관리 그리드 전용 `selectByExampleSpPaged` 로 분리, `SurveypoolSvc.selectQstn` 만 페이징 쿼리를 쓴다. 검증: `/examhj`·`/mexamhj` 36문항 전부 렌더링, `/api/screens/surveypoolList?svyno=2311045428_44` 10·10·…·6건(총 36, 4쪽).
  - **2. 메뉴 3분할**: 상담·진단 / 학습운영 / 운영도구 그룹과 아이콘을 브라우저에서 확인(그룹 펼침, 활성 메뉴 강조, 14개 화면 콘솔 오류 없음). `docs/v1-requirements-audit.md` 와 함께 커밋 대상.
  - **3. 강사 조회 권한 보강**: 신규 `com.kh.lms.role.TeacherScope`. 강사는 담당 반(현재 소속) 학생과 그 학생의 숙제·리포트·AI 작업만 본다.
    - 학생: 목록·통계 범위 제한, 상세·상담 기록 403. 반: 다른 강사 반 상세 403(학생·보호자 연락처 노출 차단).
    - 숙제: 문항 세트는 본인 작성·승인된 공용 세트·담당 학생 관련만 조회, 수정·승인은 본인 작성과 담당 학생 AI 세트만. 배포 건 목록·상세·통계 범위 제한. **다른 반으로 `classSn` 배포, 다른 반 학생 진단서(`diagnosisSn`)로 AI 숙제 요청이 막혀 있지 않던 것도 차단**.
    - 리포트: 목록·통계·상세·미리보기 범위 제한. AI 작업: 목록·통계·상세 범위 제한.
  - **4. 테스트 추가**: `tests/api/`(Python 표준 라이브러리, 의존성 없음). 권한 회귀 18개(OWNER·COUNSELOR·TEACHER, 미인증 401, 거부 요청만 변경 메서드로 보내 데이터 불변) + 전 과정 E2E 11개(전화 접수 → 링크 발급 → **학생 사이트 공개 API 로 응시** → 채점·재채점 → 진단서·AI 초안 비식별 확인 → 반 배정·정원 409 → 회차·출결·데일리 테스트 → 숙제 자동채점·검토·피드백 발행 → 리포트 집계·승인·발송·열람 기록 → 수신 거부 차단). 결과: 29개 모두 통과.
  - **화면 폭 활용(사용자 지적: 시험지 상세가 왼쪽 절반만 사용)**: 공통 상세 폼(`pages/legacyform.js` — 코드·배너·강의·교재·강좌·시험지·클래스·주문·수강생·게시물)을 폭에 맞춰 여러 열로 배치(`form-grid--cols`, FHD 3열·노트북 2열·모바일 1열, 에디터·긴 textarea 는 한 줄 전체). 시험지 상세는 1750×870 에서 스크롤 없이 한 화면. 필드에 `wide: true/false` 로 개별 지정 가능.
  - **목록 페이지 스크롤 수정**: 시드로 행이 늘자 반 운영·출석부·AI 작업 큐·역할·룰 목록이 전체 행을 펼쳐 문서 스크롤이 생겼다(빈 `onPage` 핸들러 때문). `createDataGrid` 에 `clientPaging` 옵션을 추가해 화면에 맞는 행 수만 보여 주고 페이저로 넘긴다(정렬은 전체 행 기준). KPI 타일이 늦게 채워져 그리드가 밀리는 경우도 데이터 적재 후 한 번 더 측정한다. 검증: 1920×1080, 1750×870 에서 8개 화면 세로 스크롤 없음.
  - 변경: `tools/seed/*`, `tests/api/*`, `src/main/resources/mapper/surveypoolMapper.xml`, `com/ultarischool/surveypool/SurveypoolSvc.java`, `com/kh/lms/role/TeacherScope.java`, `com/kh/lms/{student,homework,report,ai,classroom}/*`(컨트롤러·서비스), `fe/public/static/js/{grid.js,pages/legacyform.js,pages/classes.js,pages/aiJobs.js,pages/roles.js,pages/rules.js}`, `fe/public/static/css/app.css`, `hermes/workspace/enhancements/cleanup-test-data.sql`. **커밋은 하지 않았다**(Codex 의 메뉴·감사 문서 변경 포함, 사용자 확인 후 커밋).
- **2026-11-11 15:09 KST — 시험지별 문항관리 그리드 페이징 추가 완료**
  - `surveypoolList`는 공통 서버 페이저를 사용하고 있었지만 문항 조회 SQL에 페이지 제한이 없어 선택한 시험지의 전체 문항을 반환했고, 페이저가 긴 목록 아래로 밀렸다. `selectByExampleSp`에 `rowStart`·`displayRowCount` 기반 `LIMIT`를 적용해 화면 높이에 맞는 문항만 조회하고 하단 페이저가 보이도록 수정했다. 변경: `src/main/resources/mapper/surveypoolMapper.xml`.
  - 검증: `mvn -q test` 및 `git diff --check` 통과. 컨트롤러의 `pageCalculate(total)` → API의 `page/totalPages/totalItems` → 공통 그리드 페이저 → MyBatis 페이지 범위 조회 연결을 확인했다.
- **2026-11-11 15:07 KST — 화이트 모드 차트 및 주문 상세 이동 수정 완료**
  - 대시보드·통계 차트의 배경, 격자, 라벨, 시리즈, 마커, 툴팁 색상을 CSS 테마 변수로 전환했다. 화이트 모드는 흰 배경과 청록/블루 계열을 사용하고 다크 모드는 기존 민트/네이비 팔레트를 유지하며, 렌더링 후 테마 전환에도 색상이 함께 변경된다. 변경: `fe/public/static/js/charts.js`, `fe/public/static/css/app.css`.
  - 주문 목록의 `idx`가 숫자 PK가 아니라 `DEMOBOOK20261001` 형식의 주문번호인데 상세 라우터가 숫자만 허용해 대시보드로 잘못 이동하던 문제를 수정했다. 실제 주문번호 형식을 허용하고 경로 생성 시 URL 인코딩하도록 변경했다. 변경: `fe/public/static/js/app.js`, `fe/public/static/js/screens.js`.
  - 검증: 변경 파일 `node --check`, `git diff --check`, ApexCharts CSS 변수의 실제 SVG 계산색 Playwright 확인, 대표 주문번호 라우트 매칭 및 MyBatis `selBookSellOne`의 `orderid = #{sn}` 조회 기준 일치 확인 완료.
  - 재발 방지: 전역 Codex 스킬 `/root/.codex/skills/lms-admin-work-log`을 추가해 모든 `lms-admin` 변경을 이 문서에 기록하고, 식별자 형식·상세 라우팅과 라이트/다크 테마 차트 회귀를 관련 작업마다 확인하도록 했다.

## 5단계 완료 내역 (참고)
- `HomeworkService`: 문항 세트(강사 APPROVED / AI DRAFT→approve), `assign`(반 현재 소속 + 학생 지정, INSERT IGNORE), `submit`(정답 비교 자동 채점: 번호·알파벳·텍스트), `review`(정오 수정·점수, COMPLETED 재검토 불가), `requestFeedback`(오답 → FEEDBACK 큐), `finalizeFeedback`(APPROVED/PUBLISHED → COMPLETED). 결과 핸들러 `HomeworkResultHandlers.{HomeworkItems, FeedbackDraft}`.
- 미구현: 출석부 모달의 "이 회차 숙제" 탭(회차 `homework_plan` 연결), 마감 지남 알림.

## 6단계 완료 내역 (참고)
- `ReportService`: `buildMetrics`(출결·영역별 성취도·숙제·오답·다음 과제, 코드 집계) → `generate`/`generateForClass`(DRAFT + view_token + AI REPORT 큐) → `saveText`/`approve`(APPROVED) → `send`(`NotificationService` → `AlimtalkClient`, 수신 거부 차단, 실패 시 FAILED) → 열람 시 lms-student 가 `viewed_at` 기록. `upsertSchedule`/`runDueSchedules` + `ReportScheduleWorker`(5분 주기, 기한 지난 일정은 최근 7일 리포트 초안 생성).
- FE `pages/reports.js`: 상태 칩·KPI(확정 대기·발송 대기·열람·자동 일정·채널), 생성 모달(학생/반·기간), 상세 모달(집계 표·영역 막대·AI 초안·본문 편집·승인·발송·링크 복사·발송 이력), 자동 일정 모달.

## 7단계 완료 내역 (참고)
- `pages/rules.js`: 종류 칩·코드 검색, 상세(JSON 정렬 보기·버전 이력), "이 내용으로 새 버전"(JSON 종류는 파싱 검사), 활성화. `pages/aiJobs.js`: 상태 칩·종류 필터·어댑터 표시, 요청/결과 JSON·이벤트 로그·대상 열기·재시도. `pages/roles.js`: OWNER 전용, 오버라이드 저장/제거.
- 공통: `LmsExceptionAdvice`(com.kh.lms 전체 4xx `{message}`), `IntakeService.normalize` → `LmsRows`, AI 작업 API KST 문자열, `/api/dashboard/lms` 에 숙제 검토·리포트 확정·AI 실패.
- 검증: curl(룰 v2 등록→활성→복원, 404/400 메시지, AI 재시도 409, 역할 403) + Playwright(세 화면 세로 스크롤 없음, 모달 정중앙, 콘솔 오류 없음).

## 다음 작업 (바로 진행 가능)
1. **이번 변경 커밋**: 위 16:20 작업분 + Codex 의 메뉴 3분할·`docs/v1-requirements-audit.md`.
2. **남은 작은 공백**: 알림톡 실패 자동 재시도 워커(`lms_notification.attempts`), 월간 리포트 자동 생성 일정(현재 수동 생성), 회차-숙제 연결을 날짜 창 대신 `session_sn` 컬럼으로 고정(lms-student `V003` 마이그레이션 필요 — 지난 회차 소급 배포가 필요해지면).
3. **나머지 폼 화면 폭 활용**: `pages/staff.js`(관리자 상세), `pages/hwpTool.js`, `pages/classDetail.js` 는 아직 2열 고정(`form-grid`). 필드가 적어 급하지 않지만 같은 `form-grid--cols` 로 맞출 수 있다.
4. **테스트 확장**: 강사 범위의 반 이동 직후 동작(학생이 반을 옮기면 이전 강사는 과거 숙제·리포트를 못 본다 — 현재 소속 기준. 발주처와 정책 확인), 리포트 자동 일정 워커, 알림톡 실패 경로.

## 다음 작업 후보 (V1 범위 외 또는 발주처 확인 필요)
1. **알림톡 실연동**: 업체 확정 후 `AlimtalkClient` 구현체(REST/SDK), 템플릿 코드 매핑(`LEVEL_TEST_LINK`, `PARENT_REPORT_LINK`), 실패 재시도 워커(`lms_notification.attempts`), 발송 결과 웹훅.
2. **AI 파이프라인 실연동**: `AI_PIPELINE_URL` 설정 후 `HttpAiPipelineClient` 요청/응답 스키마를 발주처 명세에 맞춤(현재 결과 키 가정: summaryText / items / draftText). 콜백 토큰 운영값.
3. **전화·방문 접수 UI 보강**: 접수 관리 화면에서 직접 접수 등록(현재는 학생 관리 "학생 등록" 경유).
4. ~~리포트 PDF 서버 생성 · 알림톡 첨부 · 월간 요약~~ → 완료(17:30). 남은 것: 실제 알림톡 업체의 첨부/버튼 템플릿 규격에 `pdfUrl` 매핑.
5. **운영 전 점검**: `cleanup-test-data.sql` 실행(시드 강사·학습 계정 `tch0__`·`lmsdemo__` 삭제 포함), `STUDENT_BASE_URL` 운영 도메인, JWT/콜백 시크릿 교체, HX-005~007 done 처리, Hermes 재개(`hermes-fleet resume lms-admin`).
6. ~~레거시 수강생(`usert`)·회원(`wiz_member`) 이중 계정~~ → 수강생은 `wiz_member` 로 통합(17:30). 남은 것: lms-student 레포의 `usert` 참조 매퍼 정리, 레거시 강사·관리자 화면(`/tutorSave`, `/schterSave` 등)이 쓰는 `usert` 를 `wiz_admin` 으로 옮길지 결정 후 테이블 제거.

## 메모
- 4xx `{message}` 는 컨트롤러별 `@ExceptionHandler` → 공통 `@RestControllerAdvice` 통합 검토.
- DATETIME 은 `LmsRows.normalize` 로 KST 문자열. 새 서비스도 동일.
- 출석부 학생 목록은 "그 날짜에 반에 속한 학생"(joined_at ≤ 수업일 < left_at) 기준이라 과거 회차에는 이후 배정된 학생이 안 보인다. 의도된 동작.
- 문항 소스 시험 `2311045428` 1번 문항 정답 없음 → 35/36 채점. 문항 관리에서 보완.
- 시드 데이터(sn 1001~): 위 "검증용 가상 데이터" 참고. 수동 테스트 데이터(아래)와 sn 범위로 구분된다.
- 테스트 데이터: 학생 2(홍길동 PROSPECT)·3(김영희 ENROLLED, C반, 계정 lmskim01)·4(박민수 WITHDRAWN, 보호자 수신거부), 반 1(중2 C반, 11월 회차 14건), 접수 1~14, 숙제 1·2, 리포트 1~3, 일정 1. 운영 전 정리.
