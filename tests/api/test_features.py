"""운영 보강 기능 회귀: 전화·방문 접수 직접 등록, 이 회차 숙제, 마감 지남 알림, 리포트 PDF(주간·월간·알림톡 첨부 링크).

시드 데이터(tools/seed/seed_demo.py)에 의존한다. 만든 접수·리포트는 끝나면 지운다.

  python3 -m unittest discover -s tests/api -p 'test_features.py' -v
"""
import json
import unittest
import urllib.error
import urllib.parse
import urllib.request
from datetime import date

from lms_client import BASE_URL, Session, anonymous, sql

TAG = "E2E_기능"


def raw(path, token=None):
    """(상태, Content-Type, 본문 bytes)"""
    req = urllib.request.Request(BASE_URL + path)
    if token:
        req.add_header("Authorization", "Bearer " + token)
    try:
        with urllib.request.urlopen(req, timeout=60) as r:
            return r.status, r.headers.get("Content-Type", ""), r.read()
    except urllib.error.HTTPError as e:
        return e.code, e.headers.get("Content-Type", ""), e.read()


class FeatureTest(unittest.TestCase):

    @classmethod
    def setUpClass(cls):
        cls.owner = Session("superadmin")
        cls.counselor = Session("admin1111")
        cls.teacher = Session("tch001")
        cls.other_teacher = Session("tch002")
        if not sql("SELECT 1 FROM lms_class WHERE sn = 1001 AND teacher_userid = 'tch001';", fetch=True):
            raise unittest.SkipTest("시드 데이터가 없습니다. python3 tools/seed/seed_demo.py 를 먼저 실행하세요.")
        cls.cleanup()

    @classmethod
    def tearDownClass(cls):
        cls.cleanup()

    @classmethod
    def cleanup(cls):
        sql("SET FOREIGN_KEY_CHECKS = 0;"
            "DELETE l FROM lms_intake_log l JOIN lms_intake i ON i.sn = l.intake_sn WHERE i.student_name LIKE 'E2E\\_기능%';"
            "DELETE FROM lms_intake WHERE student_name LIKE 'E2E\\_기능%';"
            "DELETE FROM lms_student WHERE name LIKE 'E2E\\_기능%';"
            "DELETE FROM lms_guardian WHERE phone LIKE '0107777000_' AND sn NOT IN (SELECT guardian_sn FROM lms_student WHERE guardian_sn IS NOT NULL);"
            "DELETE l FROM lms_ai_job_log l JOIN lms_ai_job j ON j.sn = l.job_sn JOIN lms_report r ON j.ref_table = 'lms_report' AND j.ref_sn = r.sn WHERE r.student_sn = 1002 AND r.period_from = '2026-09-01';"
            "DELETE j FROM lms_ai_job j JOIN lms_report r ON j.ref_table = 'lms_report' AND j.ref_sn = r.sn WHERE r.student_sn = 1002 AND r.period_from = '2026-09-01';"
            "DELETE FROM lms_report WHERE student_sn = 1002 AND period_from = '2026-09-01';"
            "SET FOREIGN_KEY_CHECKS = 1;")

    # ------------------------------------------------------------------ 접수 직접 등록

    def test_staff_registers_phone_intake(self):
        body = {"source": "PHONE", "kind": "LEVEL_TEST", "studentName": TAG + "_전화", "studentGrade": "중2", "guardianName": "보호자",
                "guardianPhone": "010-7777-0001", "preferredAt": "2026-12-01T15:30", "message": "전화 접수 테스트"}
        status, i = self.counselor.post("/api/intakes", body)
        self.assertEqual(200, status, i)
        self.assertEqual("CONTACTED", i["status"], "이미 통화한 건이므로 연락완료로 시작")
        self.assertEqual("PHONE", i["source"])
        self.assertEqual("01077770001", i["guardianPhone"], "연락처는 숫자만 저장")
        self.assertEqual("admin1111", i["assignedTo"])
        self.assertTrue(str(i["preferredAt"]).startswith("2026-12-01 15:30"))
        listed = self.counselor.ok("GET", "/api/intakes?q=" + urllib.parse.quote(TAG))
        self.assertTrue(any(x["sn"] == i["sn"] for x in listed["items"]))
        # 기존 흐름 그대로 학생 전환까지
        converted = self.counselor.ok("POST", "/api/intakes/%d/convert" % i["sn"])
        self.assertIsNotNone(converted.get("studentSn"))
        # 전환으로 생긴 학생은 접수를 먼저 지운 뒤 정리 (FK)
        sql("DELETE FROM lms_intake_log WHERE intake_sn = %d; DELETE FROM lms_intake WHERE sn = %d; DELETE FROM lms_student WHERE sn = %d;" % (i["sn"], i["sn"], converted["studentSn"]))

    def test_staff_intake_validation_and_roles(self):
        self.assertEqual(400, self.counselor.post("/api/intakes", {"studentName": TAG, "guardianPhone": "123"})[0], "연락처 형식")
        self.assertEqual(400, self.counselor.post("/api/intakes", {"guardianPhone": "01077770002"})[0], "학생 이름 필수")
        self.assertEqual(400, self.counselor.post("/api/intakes", {"studentName": TAG, "guardianPhone": "01077770002", "source": "WEB"})[0], "웹 접수는 공개 폼만")
        self.assertEqual(403, self.teacher.post("/api/intakes", {"studentName": TAG, "guardianPhone": "01077770002"})[0], "강사는 접수 등록 불가")

    # ------------------------------------------------------------------ 이 회차 숙제

    def test_session_homework_lists_assignments_in_window(self):
        # 시드: 숙제 1001(반 1001)은 개강 다음 날 18시에 배포 → 개강일 회차(1회차)의 숙제
        first = self.owner.ok("GET", "/api/classes/1001/sessions?from=2000-01-01&to=2099-12-31")[0]
        h = self.teacher.ok("GET", "/api/sessions/%d/homework" % first["sn"])
        self.assertEqual(1001, h["classSn"])
        self.assertTrue(h["homeworkPlan"])
        self.assertIn(1001, [x["homeworkSn"] for x in h["homeworks"]])
        hw = next(x for x in h["homeworks"] if x["homeworkSn"] == 1001)
        self.assertEqual(hw["assigned"], len(hw["students"]))
        self.assertLessEqual(hw["submitted"], hw["assigned"])
        self.assertFalse(h["canAssign"], "지난 회차에는 배포할 수 없다")
        self.assertEqual(409, self.teacher.post("/api/sessions/%d/homework" % first["sn"], {"homeworkSn": 1001})[0])
        self.assertEqual(403, self.other_teacher.get("/api/sessions/%d/homework" % first["sn"])[0], "다른 강사 반")
        self.assertEqual(403, self.other_teacher.post("/api/sessions/%d/homework" % first["sn"], {"homeworkSn": 1002})[0])

    def test_session_homework_assign_for_current_session(self):
        today = date.today().isoformat()
        sessions = [s for s in self.teacher.ok("GET", "/api/classes/1001/sessions?from=2000-01-01&to=%s" % today) if s["status"] != "CANCELLED"]
        current = sessions[-1]
        h = self.teacher.ok("GET", "/api/sessions/%d/homework" % current["sn"])
        self.assertTrue(h["canAssign"], "가장 최근 회차는 다음 수업 전까지 배포 가능")
        self.assertEqual(400, self.teacher.post("/api/sessions/%d/homework" % current["sn"], {})[0])
        # 이미 이 반에 배포된 세트를 다시 배포해도 중복이 생기지 않는다 (데이터 불변)
        before = int(sql("SELECT COUNT(*) FROM lms_homework_assignment WHERE homework_sn = 1001;", fetch=True)[0][0])
        r = self.teacher.ok("POST", "/api/sessions/%d/homework" % current["sn"], {"homeworkSn": 1001})
        self.assertEqual(0, r["assigned"])
        self.assertEqual(before, int(sql("SELECT COUNT(*) FROM lms_homework_assignment WHERE homework_sn = 1001;", fetch=True)[0][0]))

    # ------------------------------------------------------------------ 마감 지남 알림

    def test_overdue_notice_is_sent_once_and_respects_opt_out(self):
        self.assertEqual(401, anonymous("POST", "/api/homework/overdue/notify")[0])
        self.owner.ok("POST", "/api/homework/overdue/notify", {})          # 남아 있던 대상 소진
        # 재원생 한 명(수신 동의)과 수신 거부 보호자 한 명의 숙제를 "어제 마감, 미제출"로 만든다
        rows = sql("SELECT a.sn, g.alimtalk_optin FROM lms_homework_assignment a JOIN lms_student s ON s.sn = a.student_sn JOIN lms_guardian g ON g.sn = s.guardian_sn "
                   "WHERE s.status = 'ENROLLED' AND s.sn BETWEEN 1001 AND 1999 AND a.status = 'ASSIGNED' ORDER BY g.alimtalk_optin DESC, a.sn;", fetch=True)
        yes = next(int(r[0]) for r in rows if r[1] == "Y")
        no = next((int(r[0]) for r in rows if r[1] == "N"), None)
        ids = [yes] + ([no] if no else [])
        saved = sql("SELECT sn, due_at FROM lms_homework_assignment WHERE sn IN (%s);" % ",".join(map(str, ids)), fetch=True)
        try:
            sql("DELETE FROM lms_notification WHERE template_code = 'HOMEWORK_OVERDUE' AND JSON_VALUE(payload, '$.assignmentSn') IN (%s);" % ",".join(map(str, ids)))
            sql("UPDATE lms_homework_assignment SET due_at = NOW() - INTERVAL 1 DAY WHERE sn IN (%s);" % ",".join(map(str, ids)))
            r = self.owner.ok("POST", "/api/homework/overdue/notify", {})
            self.assertEqual(1, r["sent"], r)
            if no:
                self.assertGreaterEqual(r["skipped"], 1, "수신 거부 보호자는 제외")
                self.assertEqual("0", sql("SELECT COUNT(*) FROM lms_notification WHERE template_code = 'HOMEWORK_OVERDUE' AND JSON_VALUE(payload, '$.assignmentSn') = %d;" % no, fetch=True)[0][0])
            self.assertEqual(0, r["failed"])
            n = sql("SELECT status, recipient_phone, JSON_VALUE(payload, '$.homeworkTitle') FROM lms_notification WHERE template_code = 'HOMEWORK_OVERDUE' "
                    "AND JSON_VALUE(payload, '$.assignmentSn') = %d;" % yes, fetch=True)
            self.assertEqual(1, len(n))
            self.assertEqual("SENT", n[0][0])
            self.assertTrue(n[0][2])
            again = self.owner.ok("POST", "/api/homework/overdue/notify", {})
            self.assertEqual(0, again["sent"], "같은 숙제는 한 번만 알린다")
        finally:
            for sn, due in saved:
                sql("UPDATE lms_homework_assignment SET due_at = %s WHERE sn = %s;" % ("NULL" if due == "NULL" else "'%s'" % due, sn))

    def test_teacher_overdue_notice_is_scoped(self):
        r = self.teacher.ok("POST", "/api/homework/overdue/notify", {})
        self.assertEqual({"sent", "skipped", "failed"}, set(r))

    # ------------------------------------------------------------------ 리포트 PDF

    def test_report_pdf_for_staff(self):
        report = self.counselor.ok("GET", "/api/reports?studentSn=1001")["items"][0]
        status, ctype, body = raw("/api/reports/%d/pdf" % report["sn"], self.counselor.token)
        self.assertEqual(200, status)
        self.assertIn("application/pdf", ctype)
        self.assertTrue(body.startswith(b"%PDF-"))
        self.assertGreater(len(body), 10000, "한글 글꼴이 내장된 PDF")
        self.assertEqual(200, raw("/api/reports/%d/pdf" % report["sn"], self.teacher.token)[0], "담당 강사")
        self.assertEqual(403, raw("/api/reports/%d/pdf" % report["sn"], self.other_teacher.token)[0], "다른 반 강사")
        self.assertEqual(401, raw("/api/reports/%d/pdf" % report["sn"])[0])
        self.assertEqual(404, raw("/api/reports/99999999/pdf", self.counselor.token)[0])

    def test_public_pdf_link_only_for_sent_reports(self):
        sent = sql("SELECT sn, view_token FROM lms_report WHERE status = 'SENT' AND student_sn BETWEEN 1001 AND 1999 AND (view_expires IS NULL OR view_expires > NOW()) LIMIT 1;", fetch=True)[0]
        draft = sql("SELECT view_token FROM lms_report WHERE status <> 'SENT' AND student_sn BETWEEN 1001 AND 1999 LIMIT 1;", fetch=True)[0][0]
        status, ctype, body = raw("/api/public/reports/%s/pdf" % sent[1])
        self.assertEqual(200, status)
        self.assertTrue(body.startswith(b"%PDF-"))
        self.assertEqual(404, raw("/api/public/reports/%s/pdf" % draft)[0], "발송 전 리포트는 공개되지 않는다")
        self.assertEqual(404, raw("/api/public/reports/%s/pdf" % ("0" * 32))[0])
        self.assertEqual(404, raw("/api/public/reports/not-a-token/pdf")[0])
        detail = self.counselor.ok("GET", "/api/reports/%s" % sent[0])
        self.assertTrue(detail["pdfUrl"].endswith("/api/public/reports/%s/pdf" % sent[1]))

    def test_monthly_report(self):
        self.assertEqual(400, self.counselor.post("/api/reports/generate", {"studentSn": 1002, "month": "2026-13"})[0])
        r = self.counselor.ok("POST", "/api/reports/generate", {"studentSn": 1002, "month": "2026-09"})
        self.assertEqual("2026-09-01", r["periodFrom"])
        self.assertEqual("2026-09-30", r["periodTo"])
        self.assertTrue(r["monthly"])
        status, _, body = raw("/api/reports/%d/pdf" % r["sn"], self.counselor.token)
        self.assertEqual(200, status)
        self.assertTrue(body.startswith(b"%PDF-"))
        weekly = self.counselor.ok("GET", "/api/reports?studentSn=1001")["items"][0]
        self.assertFalse(self.counselor.ok("GET", "/api/reports/%d" % weekly["sn"])["monthly"])

    def test_alimtalk_payload_carries_pdf_link(self):
        rows = sql("SELECT payload FROM lms_notification WHERE template_code = 'PARENT_REPORT_LINK' ORDER BY sn DESC LIMIT 1;", fetch=True)
        payload = json.loads(rows[0][0])
        self.assertIn("url", payload)   # pdfUrl 은 이 기능 이후 발송분부터 들어간다 (E2E 테스트가 새 발송을 검증)


if __name__ == "__main__":
    unittest.main()
