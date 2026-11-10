# Backlog

Hermes Fleet(상위 폴더 하네스)이 처리하는 작업 티켓입니다. 파일 하나가 티켓 하나이며 YAML frontmatter + 마크다운 본문 형식입니다.

- 상태 전이: proposed →(사람 `hermes-fleet approve <repo> <ID>`)→ todo →(데몬)→ in-progress →(QA PASS)→ review →(일일 자동 머지)→ done
- QA FAIL 또는 오류 시 blocked (사람이 티켓을 고쳐 todo로 되돌림)
- 산출물: hermes/workspace/<ID>/ (prd.md, design.md, dev-report.md, qa-report.md, summary.md)

## 레포 분담 (2026-11-10 확정)

| 레포 | 담당 요구사항 |
|---|---|
| lms-student | 2-1 상담·입학 접수(공개 폼), 2-2 학생·학부모 화면, 알림톡 링크 리포트 열람 페이지, **통합 DB 스키마 소유**(`src/main/resources/db/migration/`) |
| lms-admin | 2-3 운영자, 2-4 강사, 2-5 리포트 관리·알림톡 발송, 2-6 AI 연동 API·룰/프롬프트 관리·역할 |

스키마 변경은 lms-student 의 `db/migration/V00n__*.sql` 새 파일로만 한다. lms-admin 은 `LmsSchemaCheck.REQUIRED_VERSION` 을 올려 따라간다.
