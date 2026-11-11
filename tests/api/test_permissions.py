"""역할 권한 회귀 테스트: OWNER / COUNSELOR / TEACHER.

시드 데이터(tools/seed/seed_demo.py)에 의존한다:
  tch001 = 반 1001 담당, 학생 1001~1004      tch002 = 반 1002 담당, 학생 1005~1008
  superadmin = OWNER, admin1111 = COUNSELOR, 숙제 1002(tch002 작성·승인·반 1002 배포), 숙제 1020(tch002 작성·DRAFT)

거부되어야 하는 요청만 변경 메서드로 보내므로 데이터를 바꾸지 않는다.

  python3 -m unittest discover -s tests/api -p 'test_permissions.py' -v
"""
import unittest

from lms_client import Session, anonymous, sql

MY_CLASS, OTHER_CLASS = 1001, 1002
MY_STUDENTS = {1001, 1002, 1003, 1004}
OTHER_STUDENT = 1005
SHARED_HW, OTHER_DRAFT_HW, MY_HW = 1002, 1020, 1001


class PermissionTest(unittest.TestCase):

    @classmethod
    def setUpClass(cls):
        cls.owner = Session("superadmin")
        cls.counselor = Session("admin1111")
        cls.teacher = Session("tch001")
        rows = sql("SELECT (SELECT COUNT(*) FROM lms_student WHERE class_sn = %d), (SELECT teacher_userid FROM lms_class WHERE sn = %d), "
                   "(SELECT teacher_userid FROM lms_class WHERE sn = %d);" % (MY_CLASS, MY_CLASS, OTHER_CLASS), fetch=True)
        if not rows or rows[0][1] != "tch001" or rows[0][2] != "tch002":
            raise unittest.SkipTest("시드 데이터가 없습니다. python3 tools/seed/seed_demo.py 를 먼저 실행하세요.")
        cls.other_session = cls.owner.ok("GET", "/api/classes/%d/sessions?from=2000-01-01&to=2099-12-31" % OTHER_CLASS)[0]["sn"]
        cls.other_assignment = cls.owner.ok("GET", "/api/homework/assignments?studentSn=%d" % OTHER_STUDENT)["items"][0]["sn"]
        cls.other_report = cls.owner.ok("GET", "/api/reports?studentSn=%d" % OTHER_STUDENT)["items"][0]["sn"]
        cls.my_report = cls.owner.ok("GET", "/api/reports?studentSn=1001")["items"][0]["sn"]
        cls.other_job = cls.owner.ok("GET", "/api/ai/jobs?studentSn=%d&limit=1" % OTHER_STUDENT)[0]["sn"]
        cls.other_diagnosis = int(sql("SELECT sn FROM lms_diagnosis WHERE student_sn = %d ORDER BY sn DESC LIMIT 1;" % OTHER_STUDENT, fetch=True)[0][0])

    def assertStatus(self, expected, result, msg=None):
        status, body = result
        self.assertEqual(expected, status, "%s — 응답: %s" % (msg or "", str(body)[:300]))
        return body

    # ------------------------------------------------------------------ 인증

    def test_unauthenticated_is_rejected(self):
        for path in ("/api/lms-students", "/api/homework", "/api/reports", "/api/classes", "/api/ai/jobs", "/api/dashboard/lms"):
            self.assertStatus(401, anonymous("GET", path), path)

    # ------------------------------------------------------------------ 강사: 학생

    def test_teacher_student_list_is_limited_to_own_classes(self):
        body = self.assertStatus(200, self.teacher.get("/api/lms-students?size=100"))
        self.assertEqual(MY_STUDENTS, {s["sn"] for s in body["items"]})
        self.assertEqual(len(MY_STUDENTS), body["totalItems"])
        # 필터로도 범위를 벗어날 수 없다
        self.assertEqual(0, self.assertStatus(200, self.teacher.get("/api/lms-students?classSn=%d" % OTHER_CLASS))["totalItems"])
        self.assertEqual(0, self.assertStatus(200, self.teacher.get("/api/lms-students?status=TESTED"))["totalItems"])

    def test_teacher_student_stats_are_scoped(self):
        stats = self.assertStatus(200, self.teacher.get("/api/lms-students/stats"))
        self.assertEqual(len(MY_STUDENTS), stats["total"])
        self.assertGreater(self.assertStatus(200, self.counselor.get("/api/lms-students/stats"))["total"], stats["total"])

    def test_teacher_student_detail(self):
        self.assertStatus(200, self.teacher.get("/api/lms-students/1001"))
        self.assertStatus(403, self.teacher.get("/api/lms-students/%d" % OTHER_STUDENT), "다른 반 학생 상세")
        self.assertStatus(403, self.teacher.post("/api/lms-students/%d/counsel-notes" % OTHER_STUDENT, {"channel": "PHONE", "note": "권한 테스트"}), "다른 반 학생 상담 기록")

    def test_teacher_cannot_change_students(self):
        self.assertStatus(403, self.teacher.post("/api/lms-students", {"name": "권한테스트", "guardianPhone": "01000000000"}))
        self.assertStatus(403, self.teacher.put("/api/lms-students/1001", {"memo": "x"}))
        self.assertStatus(403, self.teacher.put("/api/lms-students/1001/guardian", {"name": "x"}))
        self.assertStatus(403, self.teacher.put("/api/lms-students/1001/class", {"classSn": OTHER_CLASS}))
        self.assertStatus(403, self.teacher.get("/api/lms-students/accounts?q=lms"))

    # ------------------------------------------------------------------ 강사: 반 · 출석부

    def test_teacher_classes(self):
        classes = self.assertStatus(200, self.teacher.get("/api/classes"))
        self.assertTrue(classes)
        self.assertEqual({"tch001"}, {c["teacherUserid"] for c in classes})
        self.assertStatus(200, self.teacher.get("/api/classes/%d" % MY_CLASS))
        self.assertStatus(403, self.teacher.get("/api/classes/%d" % OTHER_CLASS), "다른 강사 반 상세(학생·보호자 연락처)")
        self.assertStatus(403, self.teacher.get("/api/classes/%d/sessions" % OTHER_CLASS))
        self.assertStatus(403, self.teacher.post("/api/classes/%d/sessions/generate" % OTHER_CLASS, {"from": "2030-01-01", "to": "2030-01-07"}))
        self.assertStatus(403, self.teacher.put("/api/classes/%d" % MY_CLASS, {"capacity": 99}), "반 정보 수정은 상담실장 이상")
        self.assertStatus(403, self.teacher.post("/api/classes", {"name": "권한테스트"}), "반 개설은 대표만")

    def test_teacher_attendance_of_other_class(self):
        s = self.other_session
        self.assertStatus(403, self.teacher.get("/api/sessions/%d/attendance" % s))
        self.assertStatus(403, self.teacher.put("/api/sessions/%d/attendance" % s, {"items": [{"studentSn": OTHER_STUDENT, "status": "ABSENT"}]}))
        self.assertStatus(403, self.teacher.put("/api/sessions/%d/daily-tests" % s, {"testName": "x", "maxScore": 10, "items": [{"studentSn": OTHER_STUDENT, "score": 1}]}))
        self.assertStatus(403, self.teacher.call("PATCH", "/api/sessions/%d" % s, {"topic": "x"}))

    # ------------------------------------------------------------------ 강사: 숙제

    def test_teacher_homework_sets(self):
        items = self.assertStatus(200, self.teacher.get("/api/homework?size=100"))["items"]
        self.assertTrue(items)
        for h in items:
            # 다른 강사의 미승인 세트와 다른 반 학생의 AI 세트는 보이지 않는다
            self.assertFalse(h["createdBy"] != "tch001" and h["status"] == "DRAFT", h)
            self.assertFalse(h["source"] == "AI" and h["createdBy"] != "tch001", h)
        self.assertStatus(403, self.teacher.get("/api/homework/%d" % OTHER_DRAFT_HW), "다른 강사의 DRAFT 세트")
        self.assertStatus(403, self.teacher.post("/api/homework/%d/approve" % OTHER_DRAFT_HW))
        self.assertStatus(403, self.teacher.put("/api/homework/%d" % SHARED_HW, {"title": "x"}), "공용 세트는 볼 수만 있다")
        # 공용(승인) 세트는 볼 수 있지만 다른 반의 배포 현황은 빠진다
        shared = self.assertStatus(200, self.teacher.get("/api/homework/%d" % SHARED_HW))
        self.assertEqual([], shared["assignments"])
        mine = self.assertStatus(200, self.teacher.get("/api/homework/%d" % MY_HW))
        self.assertTrue(mine["assignments"])
        self.assertTrue({a["studentSn"] for a in mine["assignments"]} <= MY_STUDENTS)

    def test_teacher_homework_assignments(self):
        body = self.assertStatus(200, self.teacher.get("/api/homework/assignments?size=100"))
        self.assertTrue(body["items"])
        self.assertTrue({a["studentSn"] for a in body["items"]} <= MY_STUDENTS)
        self.assertEqual(0, self.assertStatus(200, self.teacher.get("/api/homework/assignments?classSn=%d" % OTHER_CLASS))["totalItems"])
        self.assertEqual(0, self.assertStatus(200, self.teacher.get("/api/homework/assignments?studentSn=%d" % OTHER_STUDENT))["totalItems"])
        a = self.other_assignment
        self.assertStatus(403, self.teacher.get("/api/homework/assignments/%d" % a), "다른 반 학생 답안")
        self.assertStatus(403, self.teacher.post("/api/homework/assignments/%d/submit" % a, {"answers": []}))
        self.assertStatus(403, self.teacher.post("/api/homework/assignments/%d/review" % a, {}))
        self.assertStatus(403, self.teacher.post("/api/homework/assignments/%d/feedback" % a))
        self.assertStatus(403, self.teacher.put("/api/homework/assignments/%d/feedback" % a, {"finalText": "x", "publish": True}))

    def test_teacher_cannot_assign_outside_own_class(self):
        self.assertStatus(403, self.teacher.post("/api/homework/%d/assign" % MY_HW, {"classSn": OTHER_CLASS}), "다른 반 전체 배포")
        self.assertStatus(403, self.teacher.post("/api/homework/%d/assign" % MY_HW, {"studentSns": [OTHER_STUDENT]}), "다른 반 학생 지정 배포")
        self.assertStatus(403, self.teacher.post("/api/homework/ai", {"studentSn": OTHER_STUDENT}), "다른 반 학생 AI 숙제")
        self.assertStatus(403, self.teacher.post("/api/homework/ai", {"diagnosisSn": self.other_diagnosis}), "다른 반 학생 진단서로 AI 숙제")

    def test_teacher_homework_stats_are_scoped(self):
        mine = self.assertStatus(200, self.teacher.get("/api/homework/stats"))
        everyone = self.assertStatus(200, self.owner.get("/api/homework/stats"))
        expected = int(sql("SELECT COUNT(*) FROM lms_homework_assignment a JOIN lms_student s ON s.sn = a.student_sn WHERE a.status = 'SUBMITTED' AND s.class_sn IN "
                           "(SELECT sn FROM lms_class WHERE teacher_userid = 'tch001');", fetch=True)[0][0])
        self.assertEqual(expected, mine["toReview"])
        self.assertLessEqual(mine["toReview"], everyone["toReview"])

    # ------------------------------------------------------------------ 강사: 리포트 · AI 작업

    def test_teacher_reports(self):
        body = self.assertStatus(200, self.teacher.get("/api/reports?size=100"))
        self.assertTrue(body["items"])
        self.assertTrue({r["studentSn"] for r in body["items"]} <= MY_STUDENTS)
        self.assertEqual(0, self.assertStatus(200, self.teacher.get("/api/reports?studentSn=%d" % OTHER_STUDENT))["totalItems"])
        self.assertStatus(200, self.teacher.get("/api/reports/%d" % self.my_report))
        self.assertStatus(403, self.teacher.get("/api/reports/%d" % self.other_report), "다른 반 학생 리포트(보호자 연락처 포함)")
        self.assertStatus(403, self.teacher.get("/api/reports/preview?studentSn=%d&from=2026-01-01&to=2026-01-07" % OTHER_STUDENT))
        stats = self.assertStatus(200, self.teacher.get("/api/reports/stats"))
        self.assertEqual(body["totalItems"], sum(stats["byStatus"].values()))

    def test_teacher_cannot_manage_reports(self):
        r = self.my_report
        self.assertStatus(403, self.teacher.post("/api/reports/generate", {"studentSn": 1001}))
        self.assertStatus(403, self.teacher.put("/api/reports/%d/text" % r, {"finalText": "x"}))
        self.assertStatus(403, self.teacher.post("/api/reports/%d/approve" % r))
        self.assertStatus(403, self.teacher.post("/api/reports/%d/send" % r))
        self.assertStatus(403, self.teacher.post("/api/reports/%d/regenerate" % r))
        self.assertStatus(403, self.teacher.get("/api/reports/schedules"))
        self.assertStatus(403, self.teacher.put("/api/reports/schedules/1001", {"active": False}))

    def test_teacher_ai_jobs(self):
        jobs = self.assertStatus(200, self.teacher.get("/api/ai/jobs?limit=200"))
        self.assertTrue(jobs)
        self.assertTrue({j["student_sn"] for j in jobs} <= MY_STUDENTS)
        stats = self.assertStatus(200, self.teacher.get("/api/ai/jobs/stats"))
        self.assertEqual(len(jobs), sum(v for k, v in stats.items() if k != "adapter"))
        self.assertStatus(403, self.teacher.get("/api/ai/jobs/%d" % self.other_job), "다른 반 학생 AI 작업")
        self.assertStatus(403, self.teacher.post("/api/ai/jobs/%d/retry" % self.other_job))
        self.assertStatus(403, self.teacher.post("/api/ai/jobs", {"type": "REPORT", "studentSn": 1001}))

    # ------------------------------------------------------------------ 강사: 운영자 전용 화면

    def test_teacher_has_no_access_to_admission_and_admin_tools(self):
        for path in ("/api/intakes", "/api/level-tests", "/api/level-tests/attempts", "/api/diagnoses", "/api/roles"):
            self.assertStatus(403, self.teacher.get(path), path)
        self.assertStatus(403, self.teacher.post("/api/level-tests/issue", {"studentSn": 1001}))
        self.assertStatus(403, self.teacher.post("/api/diagnoses/%d/confirm" % self.other_diagnosis, {"classSn": MY_CLASS}))

    def test_teacher_dashboard_is_teacher_view(self):
        d = self.assertStatus(200, self.teacher.get("/api/dashboard/lms"))
        self.assertEqual("TEACHER", d["role"])
        self.assertEqual(len(MY_STUDENTS), d["myStudents"])
        self.assertNotIn("intakesOpen", d)

    # ------------------------------------------------------------------ 상담실장 · 대표

    def test_counselor_sees_everything_but_owner_only_actions(self):
        self.assertGreaterEqual(self.assertStatus(200, self.counselor.get("/api/lms-students?size=100"))["totalItems"], 30)
        self.assertStatus(200, self.counselor.get("/api/lms-students/%d" % OTHER_STUDENT))
        self.assertStatus(200, self.counselor.get("/api/classes/%d" % OTHER_CLASS))
        self.assertStatus(200, self.counselor.get("/api/reports/%d" % self.other_report))
        self.assertStatus(200, self.counselor.get("/api/homework/%d" % OTHER_DRAFT_HW))
        self.assertStatus(200, self.counselor.get("/api/ai/jobs/%d" % self.other_job))
        self.assertEqual("COUNSELOR", self.assertStatus(200, self.counselor.get("/api/dashboard/lms"))["role"])
        # 대표 전용
        self.assertStatus(403, self.counselor.get("/api/roles"))
        self.assertStatus(403, self.counselor.put("/api/roles/tch001", {"role": "OWNER"}))
        self.assertStatus(403, self.counselor.post("/api/classes", {"name": "권한테스트"}))
        self.assertStatus(403, self.counselor.call("PATCH", "/api/classes/%d/status" % MY_CLASS, {"status": "CLOSED"}))
        self.assertStatus(403, self.counselor.post("/api/diagnoses/%d/confirm" % self.other_diagnosis, {"classSn": MY_CLASS}), "반 배정 최종 확정은 대표만")

    def test_owner_has_full_access(self):
        self.assertStatus(200, self.owner.get("/api/roles"))
        self.assertStatus(200, self.owner.get("/api/intakes"))
        self.assertStatus(200, self.owner.get("/api/diagnoses"))
        self.assertStatus(200, self.owner.get("/api/level-tests/attempts"))
        self.assertStatus(200, self.owner.get("/api/ai/jobs/%d" % self.other_job))
        self.assertEqual("OWNER", self.assertStatus(200, self.owner.get("/api/dashboard/lms"))["role"])


if __name__ == "__main__":
    unittest.main()
