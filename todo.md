# TODO — lms-admin (2026-11-15 15:00 KST 갱신)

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
- **2026-11-15 15:00 KST — 숙제 서술형·논술 첨삭과 첨부파일 첨삭, 사용법 영상 교체, 운영 반영 (Claude)**
  - 숙제 문항에 서술형·논술(`ESSAY`) 유형을 추가했다. 문항 입력에서 `[서술]` 또는 `[논술]`로 시작하면 정답 없이 강사가 첨삭한다(`HomeworkService.normalizeItems`, `fe/public/static/js/pages/homework.js`).
  - 제출 검토 창: 왼쪽에 답안·정오·학생 첨부파일, 오른쪽에 서술형 첨삭과 오답 피드백. 학생 답안 옆에서 첨삭본을 고쳐 쓰면 지운 말·고쳐 쓴 말 미리보기가 바로 바뀐다. 문항별 코멘트·점수, 첨부파일별 코멘트, 첨삭 파일 올리기·삭제, 파일 내려받기(`api.download`). 검토 완료에 만점(`maxScore`) 입력을 추가했다.
  - API: `PUT /api/homework/assignments/{sn}/corrections`, `POST·DELETE·GET /api/homework/assignments/{sn}/files[/{fileSn}]`. 제출됐고 완료(피드백 발행) 전인 숙제만 첨삭할 수 있다. 배포 건 상세에 `files`·`corrections` 포함. `LmsSchemaCheck.REQUIRED_VERSION` 5(테이블은 lms-student `V005`가 만든다).
  - 사용법 영상: 배지가 재생하는 `https://www.edumgt.co.kr/sample.mp4`를 "학생 학습 포털 개편 안내"(5분 58초)로 교체했다. 이전 업무 흐름 영상은 `output/lms-workflow-tutorial-20261112.mp4`에 있다. 파이프라인 `output/portal-source/`, 절차 `docs/workflow-video.md`. 영상 `aria-label`을 "AI LMS 사용법 영상"으로 고쳤다(`layout.js`).
  - 검증: 로컬 `tests/api` 39건 통과, 검토 창에서 첨삭 저장·미리보기·내려받기 확인(브라우저 오류 0건). 운영에서 시드 스크립트(lms-student `tools/seed/seed_homework_correction.py`)로 숙제 생성→배포→학생 제출→첨삭·첨삭 파일→검토→학생 열람까지 통과, `lms.edumgt.co.kr` 200, 스키마 버전 5 확인.
  - 운영 반영: SSM Run Command로 변경 파일 7개만 전송(sha256 확인)하고 be·fe 컨테이너만 재빌드. 이 레포의 다른 미커밋 변경(리포트 관련 파일, 시드)은 건드리지 않았고 배포하지 않았다. **DB 변경은 lms-student V005**(사전 백업 `kheng-before-homework-correction-20261115.sql.gz`). 이 todo.md와 `docs/workflow-video.md`는 서버에 동기화하지 않았고 커밋하지 않았다.
  - 남은 것: 관리자 검토 창의 첨삭 영역은 밝은 테마 기준 색을 썼다(어두운 테마 대비 미확인). 운영자 대리 입력은 서술형도 한 줄 입력칸이다.
- **2026-11-15 10:32 KST — 학부모 리포트 PDF 바로 보기·출결 캘린더·문항별 정오답·성적 추이 고도화**
  - 리포트 목록에 행 클릭과 독립적인 `PDF 보기` 버튼을 넣었다. PDF는 출결 원장을 월별 수업 시간·주제·상태가 보이는 캘린더로도 출력하고, 숙제의 모든 문항을 문제·제출 답·정답·정오답으로 페이지 분할해 표시한다. 여러 반·강좌의 데일리 테스트는 최근 평가를 0~100% 공통 축의 시간순 선 그래프와 상세 목록으로 추가했다.
  - 새 리포트는 이 데이터를 생성 시 스냅샷으로 보존한다. 기존 리포트도 PDF 재열람 시 누락된 문항·추이 부록만 안전하게 보충해 데모 데이터가 바로 활용된다. `mvn -q -DskipTests package`, API 기능 회귀 10건 통과. 운영 배포 후 월간 PDF 8쪽·관리자 HTTPS 200을 확인했고, 목록의 학생명 바로 옆 `PDF 보기` 버튼 6개가 즉시 렌더링됨을 확인했다. 운영 모달은 1440×900에서 내부 넘침 없이, 390×844에서 단일 세로 스크롤·가로 넘침 없이 열리고 닫기 버튼도 유지됐다. **DB 변경 없음.**
- **2026-11-15 10:25 KST — 학부모 종합 리포트용 다량·다양 데모 데이터 확장**
  - `tools/seed/seed_demo.py`가 재원생 24명 전체에 강좌 36건·시험 16건·교재 36건의 서로 다른 구매 이력을 만들고, 각 생성 리포트에 이력을 스냅샷으로 담도록 확장했다. 주간·격주·직전 달 전체 월간 리포트를 합쳐 76건을 생성하며, 초안·승인·발송·열람 상태가 섞여 목록과 PDF를 실감 나게 확인할 수 있다. 월간 표본은 출결 최대 11건, 과제 3건, 평가 4건을 포함한다.
  - 운영 반영 전 관련 LMS·구매 테이블을 `/home/ubuntu/backups/parent-report-demo-20261115-101113.sql.gz`에 백업했다. 운영 시드 완료 결과: 발송 42·승인 19·초안 15, 76건 모두 구매 이력 스냅샷 보유. 월간 PDF A4 5쪽과 관리자 HTTPS 200·Compose health를 확인했다. **DB 데모 데이터 변경 있음(스키마 변경 없음).**
- **2026-11-15 09:53 KST — 학부모 종합 리포트 PDF에 출결·학습·구매 이력 부록 추가**
  - `ReportService`가 리포트 생성 시 기간별 수업 출결 원장, 과제별 배포·제출·채점, 테스트 기록과 학생 앱과 같은 원본의 강좌·시험·교재 구매 이력을 집계 스냅샷에 보존한다. `ReportPdfService`는 기존 요약·차트 1쪽 뒤에 출결, 숙제, 평가, 구매·수강 이력을 표로 전부 이어 출력하고, 이력이 길면 머리글을 반복해 페이지를 나눈다. 관리자 리포트 상세에도 수강 정보·구매 요약과 구매 목록을 추가했다. **DB 변경 없음.**
  - `mvn -q -DskipTests package`, `python3 -m unittest discover -s tests/api -p 'test_features.py' -v`(10건) 및 PDF 응답 회귀를 통과했다. 운영 EC2에 배포해 Compose 설정·BE/FE health를 확인하고 관리자 HTTPS 200을 확인했다. 실제 운영 리포트 모달은 1440×900에서 내부 스크롤·가로 넘침 없이, 390×844에서 하나의 세로 스크롤·가로 넘침 없이 열리고 닫기 동작도 확인했다.
- **2026-11-12 15:06 KST — 관리자 GNB 사용법 영상 배지·재생 모달**
  - `fe/public/static/js/layout.js`에 모든 관리자 화면에서 보이는 사용법 영상 배지를 추가했다. 클릭하면 CloudFront의 `https://www.edumgt.co.kr/sample.mp4`를 모달에서 재생하며, 닫기·배경 클릭·Escape·화면 이동 시 중지하고 포커스를 복원한다. `fe/public/static/css/app.css`에서 동영상 비율에 맞춰 모달을 화면 최대 범위로 배치하고 좁은 GNB에서는 배지와 상담 알림을 줄였다. **DB 변경 없음.**
  - 로컬 브라우저에서 1440×900 밝은·어두운 테마, 390×844·320×568 모바일 및 가로 화면을 열어 모달 가로·세로 넘침 0, 재생·닫기·포커스 복원을 확인했다. 운영 EC2 동기화·`deploy/server/deploy.sh` 실행 후 Compose 설정·BE/FE 정상, 관리자 HTTPS 200·공유 DB 접수 API 200을 확인했다. 운영 브라우저 1440×900·390×844·320×568에서도 영상 재생, 모달 넘침 0, Escape 닫기와 포커스 복원을 확인했다.
- **2026-11-12 15:01 KST — 상담~학부모 리포트 안내 영상 S3·CloudFront 게시**
  - 실사이트 캡처 영상·안내문·자막과 편집 원본을 `output/`으로 옮기고, `.gitignore`에서 `/output/`과 MP4를 제외했다. `docs/workflow-video.md`에 공개 주소와 교체 절차를 기록했다. MP4를 `s3://www.edumgt.co.kr/sample.mp4`에 업로드하고 기존 CloudFront 배포 `EWR0TS02XHGPK`의 `/sample.mp4` 캐시를 무효화했다. 공개 재생 URL: `https://www.edumgt.co.kr/sample.mp4`.
  - CloudFront 무효화 완료, HTTPS 200·`video/mp4`·10,157,912바이트, 구간 요청 206, 전체 다운로드 SHA-256 원본 일치를 확인했다. 운영 EC2에 저장소와 `output/`을 동기화하고 `deploy/server/deploy.sh` 실행, Compose 설정·BE/FE 정상·관리자 HTTPS 200·공유 DB 접수 API 200을 확인했다. **DB 변경 없음.**
- **2026-11-12 14:41 KST — 관리자 목록 그리드를 화면 하단까지 확장**
  - 공통 `grid.js`가 페이지 이동 영역의 실제 높이와 카드·본문 여백을 측정해 그리드 높이와 페이지당 행 수를 맞춘다. 상단 지표·검색 폼의 높이 변화 및 창 크기 변경 후 재계산하며, 페이지형 목록의 하단 여백을 줄였다. 모바일에서도 API가 1~4행 요청을 그대로 처리하도록 `ApiSupport`와 LMS 목록 서비스 6곳의 최소 페이지 크기를 5에서 1로 변경했다. DB 스키마·데이터 변경 없음.
  - 로컬 Playwright에서 숙제·접수·레벨테스트·리포트·보호자 목록을 390×844, 768×800, 1440×900, 1893×868, 1920×1080으로 확인했다. 문서 가로·세로 및 그리드 내부 세로 넘침 0, 창 크기 변경 뒤 행 수 재계산과 상세 모달의 데스크톱·모바일 가로 넘침 0을 확인했다. 운영 EC2 소스 배포·Compose 설정·BE/FE 상태·관리자 HTTPS 200 및 공유 DB API `size=1` 조회를 확인했고, 운영 목록·월별 통계에서도 카드 하단 18~22px·스크롤 0·브라우저 오류 0을 확인했다. **DB 변경 없음.**
- **2026-11-12 14:30 KST — 검색 조건과 엑셀 다운로드를 한 줄로 정리**
  - 검색 폼이 바로 위에 있는 관리자 그리드는 엑셀 다운로드 버튼을 검색 조건 우측으로 옮겨 별도 버튼 행과 빈 공간을 없앴다. 검색 폼이 없는 통계 등 목록은 기존 우측 상단 배치를 유지한다. 변경: `fe/public/static/js/grid.js`, `fe/public/static/css/app.css`.
  - 로컬·운영 보호자 관리에서 1440px 검색 폼·버튼 같은 줄, 390px 줄바꿈·가로 넘침 0, 엑셀 파일 열기 및 상세 팝업 열기·닫기와 가로 넘침 0을 확인했다. 검색 폼 없는 월별 통계의 버튼 유지, JS 문법·diff 검사 통과. 운영 EC2 배포 후 Compose 설정·BE/FE 정상, 관리자 HTTPS 200, 공유 DB 접수 API 조회 200. **DB 변경 없음.**
- **2026-11-12 14:24 KST — 관리자 공통 그리드 엑셀 다운로드**
  - 모든 AG Grid 목록 상단 우측에 엑셀 다운로드 아이콘을 공통 적용했다. 보이는 열 순서·정렬·표시값과 한글 제목을 반영한 실제 `.xlsx` 파일을 생성하며, 행 번호·온라인 아이디 표시값도 보존한다. 클라이언트 페이징은 필터된 전체 로드 행, 서버 페이징은 현재 페이지를 내려받는다. 변경: `fe/public/static/js/{grid.js,xlsx.js}`, 관련 학생 식별 열과 `fe/public/static/css/app.css`.
  - 로컬 브라우저에서 접수·월별 통계·코드 관리와 접수 2페이지 다운로드, Excel 파일 열기·한글·앞자리 0·수식형 문자열을 확인했다. 1440px·390px에서 버튼 접근·모달 가로 넘침 없음, 모바일 페이지 가로 넘침 0, 브라우저 오류 0. 운영 EC2에 소스를 배포했고 Compose 설정·BE/FE 상태, 관리자 HTTPS 200, 운영 접수 API의 공유 DB 조회 200 및 실제 운영 엑셀 다운로드를 확인했다. **DB 변경 없음.**
- **2026-11-12 14:06 KST — 관리자 데이터 모달 화면 확장 및 스크롤 정리**
  - `fe/public/static/css/app.css`에서 접수·반·리포트 등 정보량이 많은 모달과 수강생·온라인 콘텐츠 편집 모달을 화면 너비와 높이에 맞게 확장했다. `fe/public/static/js/pages/intakes.js`의 레벨테스트 표는 데스크톱에서 넘침 없이 표시하고 모바일에서 행별 카드 형태로 재배치한다.
  - 관리자 작업 스킬과 공통 `webapp-modal-layout` 스킬, 전역 `AGENTS.md`에 향후 웹앱 데이터 모달의 화면 활용·반응형·실제 브라우저 검증 기준을 기록했다. 로컬·운영 Playwright에서 1920×900·1440×900 접수 #1091 상세와 강좌 편집 모달의 내부 가로·세로 넘침 0, 390×844 가로 넘침 0·닫기 동작·브라우저 오류 0을 확인했다. 모바일의 긴 내용은 한 곳에서 세로로 스크롤한다. 운영 소스 배포 및 BE/FE 기동 확인, **DB 변경 없음**.
- **2026-11-12 14:02 KST — 온라인 콘텐츠를 3개 작업 화면으로 통합**
  - `menu.js`의 온라인 콘텐츠 하위 메뉴 10개를 강좌·강의, 시험·문항, 교재·자료 3개로 줄였다. `pages/contentWorkspace.js`에서 각 화면의 탭으로 연결 목록을 전환하고 강좌·시험지의 연결 항목을 자동 필터링한다. 등록·수정, 응시결과 분석, 엑셀 업로드, PDF·HWP 도구를 목록 위 모달로 연다. `app.js`·`pages/{courses,screen,legacyform,examResults,dashboard}.js`와 `app.css`를 함께 조정했다.
  - 로컬에서 8개 탭의 목록, 강좌·시험지 연결, 응시결과 방사형 분석, 편집·도구 모달, 기존 목록 주소 호환, 밝은·어두운 테마와 모바일 폭을 확인했다. 운영에서도 8개 탭의 목록과 시험지→문항 연결 경로를 확인했으며 브라우저 오류 0건이었다. JS 문법·Compose 설정·`git diff --check` 통과, 운영 BE/FE 재배포·관리자/학생 HTTPS 200. **DB 변경 없음**.
- **2026-11-12 12:33 KST — 상담 예약 100건과 일정·GNB 알림 연결, 운영 소스·DB 반영**
  - 기존 학생·보호자 32쌍에 연결된 시연 상담 접수 100건(과거 완료 40, 오늘 예약 10, 미래 예약 50)을 `tools/seed/seed_consultation_schedule_100.sql`로 추가했다. `[DEMO-CONSULT-20261112-###]` 표식이 있으며 재실행해도 중복 생성되지 않는다. 운영 DB 적용 전 `lms_intake`·`lms_intake_log`를 `/home/ubuntu/backups/lms/kheng-intake-before-consult100-20261112-033058.sql.gz`에 백업했다. 기존 접수 28건은 유지했다.
  - `IntakeService`·`IntakeAdminApiController`에 기간별 예약과 오늘·7일 내·지난 미완료·접수 대기 집계 API를 추가했다. `pages/calendar.js`에서 접수의 확정 예약을 기존 일정과 함께 보여 주고 클릭하면 접수 상세를 연다. `layout.js`·`pages/intakes.js`·`app.css`에 실시간 GNB 집계 갱신, 시연 일정 표시, 반응형·다크 모드 스타일을 적용했다.
  - 검증: Maven 빌드·JS 문법·`git diff --check` 통과, 로컬·운영 DB 모두 100건(40·10·50), 학생·보호자 연결 불일치 0건. 운영 API의 GNB 집계 `오늘 10 / 7일 내 7 / 지난 미완료 4 / 접수 대기 12`, 11월 달력 40건(시연 39건) 확인. 운영 브라우저에서 일정 클릭 → 접수 상세, 화면 가로 넘침·브라우저 오류 0건. 운영 Compose 설정·컨테이너 정상, 관리자·학생 HTTPS 200.
- **2026-11-12 12:21 KST — V1 학원 업무 흐름 중심 관리자 LNB 재구성, 운영 반영**
  - `fe/public/static/js/menu.js`에서 운영 현황 → 상담·입학 → 재원생·반 운영 → 숙제·오답 피드백 → 학부모 소통 → AI·룰 운영을 앞세우고, 통계·온라인 회원·콘텐츠·결제·사이트 관리 영역을 뒤에 묶었다. 기존 41개 메뉴 경로를 모두 유지하면서 `/homework-review`를 `제출·오답 검토` 항목으로 노출했다. `layout.js`에 새 그룹 아이콘을, `app.js`에 검토 화면 활성 메뉴 매핑을 추가했다.
  - 검증: JS 문법·`git diff --check`·Compose 설정 통과, 기존 메뉴 경로 누락·중복 0건. 로컬 PC/모바일 로그인에서 LNB 순서·검토 화면 활성 표시·가로 넘침 없음 확인. 운영 실제 로그인에서 새 메뉴와 `#/homework-review` 이동, 브라우저 오류 0건 확인. 운영 Compose·컨테이너·두 HTTPS 정상, 인증 및 학생 공용 DB 조회 정상. **DB 변경 없음**.
- **2026-11-12 12:05 KST — 전 시스템 출결 일자·수업 시각·입력 시각 병기, 운영 반영**
  - 회차 생성 때 반 시간표를 `lms_class_session.start_time/end_time`에 보존하고, 보강 회차의 시각을 별도로 입력·수정할 수 있게 했다. 출석부 기간 표·반 회차 목록·출결 모달, 수강생 상세의 마이페이지 및 활동 내역, 학부모 리포트의 예정 수업에 해당 회차의 날짜·시간을 표시한다. 출결 입력 시각은 `lms_attendance.recorded_at`으로 구분해 표시한다. 변경: `ClassService`, `LmsStudentMypageService`, `LmsStudentActivityService`, `ReportService`, `fe/public/static/js/pages/classes.js`, `studentMypage.js`, `pages/students.js`.
  - 학생 저장소 V004 DB 마이그레이션을 운영에 적용하기 전 `/home/ubuntu/backups/lms/kheng-before-attendance-time-20261112-1201.sql.gz`로 백업했다. 운영 회차 327건 모두 시작·종료 시각 보유, 출결 1,258건 유지. 과거 반 시간표 변경 이력은 없어 기존 회차는 현재 알려진 반 시간표로 채웠다.
  - 검증: Maven 빌드·JS 문법·`git diff --check` 통과, 로컬 전체 학습 흐름 회귀 11건 통과. 운영 Compose 설정·컨테이너·두 HTTPS 200, 출석부 및 수강생 상세 API 200, 브라우저에서 회차 시각·입력 시각 표시와 오류 0건 확인.
- **2026-11-12 11:35 KST — 통/집계 차트·표 레이아웃 및 우측 스크롤 수정, 운영 반영**
  - 월별 추이·강좌별 수강인원·시험별 응시인원의 표를 화면 높이에 맞춘 클라이언트 페이징으로 전환하고, 월별 금액 열을 표 너비에 맞게 조정했다. 차트·표 카드 높이와 제목 간격을 맞추고, 강좌·시험 차트는 읽을 수 있는 상위 10개를 표시하며 표는 전체 데이터를 유지한다. 스크롤 후 차트 높이 계산의 좌표 오류도 수정했다. 변경: `fe/public/static/js/pages/stats.js`, `fe/public/static/css/app.css`.
  - 검증: `node --check`, `git diff --check` 통과. Playwright에서 1888×839 세 화면 모두 문서·표 가로/세로 넘침 0, 카드 높이 동일, 표 페이지 이동·라이트/다크 차트 배경 전환 확인. 1440px에서도 넘침 없고 1024px·768px에서 카드 세로 배치 및 표 내부 스크롤 없음. 운영 `lms.edumgt.co.kr` 세 화면 동일 확인, Compose 설정 유효, 컨테이너 정상, 관리자·학생 HTTPS 200.
- **2026-11-12 11:29 KST — 출석부 일·주·월 및 과거 출결 조회, 학생별 집계, 과거 시연 데이터 운영 반영**
  - `ClassService`·`SessionApiController`에 최대 31일 기간의 회차·학생별 출결 조회를 추가했다. 강사는 담당 반만 보며, 과거 회차 인원은 현재 소속이 아니라 수업일 당시 반 배정으로 계산한다. 휴강은 학생별 출결 대상에서 제외한다. 기존 단일 날짜 API도 유지한다.
  - `fe/public/static/js/pages/classes.js`·`fe/public/static/css/app.css`: 출석부에 일별·주별·월별 전환, 이전·다음 기간과 날짜 선택, 반 필터, 수업일 빠른 이동, 회차별·학생별 표, 출석·지각·결석·공결 합계와 출석률을 추가했다. URL의 `mode`·`date`·`view`·`classSn`으로 과거 화면을 다시 열 수 있다. 출석률은 공결을 제외한 입력 건 중 출석+지각 비율이다.
  - 재실행 가능한 `tools/seed/seed_attendance_history.py --apply`로 2026-01-05~09-30의 이름이 명시된 종료 반 2개·휴원 상태 학생 10명·회차 193개·출결 915건을 로컬과 운영 공유 DB에 추가했다. 기존 데이터는 유지하며 `--clean`은 이 시연 데이터만 삭제한다. 운영 DB 백업: `/home/ubuntu/backups/lms/kheng-before-attendance-20261112-1126.sql.gz`. 시연 학생 10명은 대시보드 통합 상담회원에, 종료 반 2개는 전체 반 수에 포함된다.
  - 검증: Java 컴파일·JS/Python 문법·`git diff --check` 통과, 시드 재실행 후 건수 불변·출결/당시 배정 연결 누락 0건. 로컬·운영 API에서 1월 회차 20개·학생 10명·출결 100건, 강사 담당 반 제한, 기존 오늘 3회차 유지 확인. 운영 Compose 정상, 관리자·학생 HTTPS 200. Playwright로 월별 학생 표, 반 필터, 회차별 전환, 일별 이동·학생 5명 상세, 어두운 테마와 가로 넘침·브라우저 오류 없음 확인.
- **2026-11-12 11:13 KST — 관리자·학생 운영 도메인 소스 및 공유 DB 시험 분석 데이터 반영**
  - 현재 작업본을 EC2 `i-0436b32f1d5c9ae5b`의 두 저장소에 동기화하고 학생→관리자 순서로 운영 Compose를 재빌드했다. 서버 소유 `.env`와 DB 볼륨은 유지했다. 공유 DB 전체 백업을 `/home/ubuntu/backups/lms/kheng-before-deploy-20261112-1109.sql.gz`에 저장하고 압축 무결성을 확인했다.
  - 로컬과 운영 DB의 152개 테이블 중 12개 테이블 값이 달랐다. 리포트·AI 작업·로그의 운영 이력을 덮어쓰지 않도록 전체 DB 복원 대신 `tools/seed/seed_exam_radar.py --apply`를 운영에 실행했다. 운영 DB에 가상 회원 30명, 종합 시험 6개, 문항 180개, 시험·문항 연결 190개, 가상 답안 26,220건이 추가됐다. 가상 응시자는 기존 시험의 순위·평균과 대시보드 온라인 회원 수에 포함된다.
  - 검증: 두 저장소 운영 Compose 설정 검사 통과, MariaDB·양쪽 백엔드/프런트엔드 healthy, 두 HTTPS 도메인 200 및 학생 `/api/health` 정상. 관리자 API에서 대시보드 101/20/121명·운영 반 25/전체 31개, 신규 시험 방사형 5축·기존 시험 3축을 확인했다. 가상 답안 연결 누락 0건. Playwright에서 운영 대시보드 8개 타일, 방사형 차트, 밝은·어두운 테마 전환 및 브라우저 오류 0건을 확인했다.
- **2026-11-12 11:07 KST — 대시보드 온라인·통합 상담회원·오프라인 반 집계 보강**
  - `DashboardApiController`가 실제 회원·학생·반 테이블을 조회한다. 온라인 수강회원은 탈퇴 회원을 제외한 `wiz_member`, 통합 상담회원은 온라인 회원과 퇴원하지 않았으며 온라인 계정이 없는 `lms_student`의 합계이며 계정 연결 학생은 중복 집계하지 않는다. 접수 후 학생 전환 전인 건은 회원 수에 포함하지 않는다. 오프라인 반은 운영 중인 `lms_class`를 주요 값으로, 전체 반 수를 보조 값으로 반환한다.
  - `fe/public/static/js/pages/dashboard.js`에 통합 상담회원과 오프라인 반 타일·구성 숫자를 추가하고 기존 수강회원의 온라인 기준을 명시했다. `fe/public/static/css/app.css`에 8개 타일과 보조 문구 레이아웃을 적용했다.
  - 검증: Java 컴파일·JS 문법·Compose 재빌드 통과, BE/FE healthy. API와 DB 집계가 온라인 101명, 퇴원 제외 계정 미연결 학생 20명, 통합 121명, 운영 중 반 25개/전체 31개로 일치한다. Playwright에서 1920px 화면 스크롤·브라우저 오류 없음, 1440px·1024px 밝은/어두운 테마의 텍스트 가독성과 가로 넘침 없음 확인.
- **2026-11-12 10:53 KST — 전체 시험지 응시결과 방사형 분석 및 대량 가상 데이터**
  - 응시 답안을 시험지 문항 연결(`wiz_test`→`khtestqstn`→`khqstn`)과 문항 속성(영역·유형·난도·주제)에 연결해 정답률을 계산한다. 영역이 1~2개인 시험도 유형·난도 축으로 보완하며, 0점 응시자도 시험 평균과 비교해 볼 수 있다. 분석 축별 정답률·문항 수를 숫자로 표시하고 밝은·어두운 테마에 따라 차트 색을 바꾼다. 변경: `ExamRadarService`, `SurveypoolCtrNml`, `fe/public/static/js/{charts.js,pages/examResults.js}`, CSS.
  - 로컬 공유 DB에 재실행 가능한 `tools/seed/seed_exam_radar.py --apply`로 가상 회원 30명, 종합 시험 6개, 속성이 있는 문항 180개, 시험-문항 연결 190개(기존 빈 시험 1개 보완 포함), 가상 답안 26,220건을 생성했다. 기존 회원 답안과 문항 정의는 유지한다. `--clean`은 `radardemo*`·`RADAR26*` 가상 데이터만 제거한다. 가상 응시자가 기존 시험의 순위·평균에도 포함되는 것은 로컬 데모 데이터의 예상 효과다.
  - 검증: Java 컴파일·JS 문법·`git diff --check` 통과, 관리자 BE/FE healthy. 로컬 53개 시험지 모두에서 가상 응시자 방사형 분석 축 3개 이상·정답률 0~100%를 API로 확인했고, 26,220개 답안은 시험·문항·시험지 문항 연결 누락 0건이다. 생성기를 재실행해도 답안 26,220건이 유지됐다. Playwright에서 기존 0점 응시자의 본인/평균 비교, 신규 5축 시험, 밝은·어두운 테마 전환을 확인했으며 브라우저 오류는 없었다.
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
