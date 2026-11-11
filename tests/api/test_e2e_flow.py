"""전 과정 E2E: 접수 → 레벨테스트 응시(학생 사이트) → 채점 → 진단 → 반 배정 → 출결 → 숙제 → 오답 피드백 → 학부모 리포트 → 발송.

시드와 무관하게 자기 데이터를 만들고 끝나면 지운다 (학생 이름 접두사 E2E_). 단계가 앞 단계 결과에 의존하므로 순서대로 실행된다.
AI 초안은 Mock 어댑터 기준으로 워커(15초 주기)가 채울 때까지 기다린다 — 전체 1~2분.

  python3 -m unittest discover -s tests/api -p 'test_e2e_flow.py' -v
"""
import time
import unittest
from datetime import date, timedelta

from lms_client import Session, sql, student_site, wait_until

TEST_CODE_SQL = "SELECT legacy_testcode FROM lms_level_test WHERE status = 'ACTIVE' ORDER BY sn DESC LIMIT 1"


class EndToEndFlowTest(unittest.TestCase):
    state = {}

    @classmethod
    def setUpClass(cls):
        cls.owner = Session("superadmin")
        cls.counselor = Session("admin1111")
        cls.tag = "E2E_%d" % int(time.time())
        cls.phone = "0107777%04d" % (int(time.time()) % 10000)
        cls.today = date.today()
        cls.cleanup()                      # 이전 실행이 중간에 죽었을 때 남은 것 정리

    @classmethod
    def tearDownClass(cls):
        cls.cleanup()

    @classmethod
    def cleanup(cls):
        st = "(SELECT sn FROM lms_student WHERE name LIKE 'E2E\\_%')"
        cl = "(SELECT sn FROM lms_class WHERE name LIKE 'E2E\\_%')"
        sql("\n".join([
            "SET FOREIGN_KEY_CHECKS = 0;",
            "CREATE TEMPORARY TABLE e2e_st AS SELECT sn, guardian_sn FROM lms_student WHERE name LIKE 'E2E\\_%';",
            "CREATE TEMPORARY TABLE e2e_cl AS SELECT sn FROM lms_class WHERE name LIKE 'E2E\\_%';",
            "DELETE FROM lms_notification WHERE student_sn IN (SELECT sn FROM e2e_st);",
            "DELETE FROM lms_report_schedule WHERE student_sn IN (SELECT sn FROM e2e_st);",
            "DELETE FROM lms_report WHERE student_sn IN (SELECT sn FROM e2e_st);",
            "DELETE f FROM lms_homework_feedback f JOIN lms_homework_assignment a ON a.sn = f.assignment_sn WHERE a.student_sn IN (SELECT sn FROM e2e_st);",
            "DELETE FROM lms_homework_assignment WHERE student_sn IN (SELECT sn FROM e2e_st);",
            "DELETE FROM lms_homework WHERE title LIKE 'E2E\\_%' OR diagnosis_sn IN (SELECT sn FROM lms_diagnosis WHERE student_sn IN (SELECT sn FROM e2e_st));",
            "DELETE FROM lms_daily_test_result WHERE student_sn IN (SELECT sn FROM e2e_st);",
            "DELETE FROM lms_attendance WHERE student_sn IN (SELECT sn FROM e2e_st);",
            "DELETE FROM lms_class_session WHERE class_sn IN (SELECT sn FROM e2e_cl);",
            "DELETE FROM lms_class_student WHERE student_sn IN (SELECT sn FROM e2e_st) OR class_sn IN (SELECT sn FROM e2e_cl);",
            "DELETE FROM lms_diagnosis WHERE student_sn IN (SELECT sn FROM e2e_st);",
            "DELETE a FROM lms_test_answer a JOIN lms_test_attempt t ON t.sn = a.attempt_sn WHERE t.student_sn IN (SELECT sn FROM e2e_st);",
            "DELETE FROM lms_test_attempt WHERE student_sn IN (SELECT sn FROM e2e_st);",
            "DELETE FROM lms_counsel_note WHERE student_sn IN (SELECT sn FROM e2e_st);",
            "DELETE l FROM lms_intake_log l JOIN lms_intake i ON i.sn = l.intake_sn WHERE i.student_sn IN (SELECT sn FROM e2e_st);",
            "DELETE FROM lms_intake WHERE student_sn IN (SELECT sn FROM e2e_st);",
            "DELETE l FROM lms_ai_job_log l JOIN lms_ai_job j ON j.sn = l.job_sn WHERE j.student_sn IN (SELECT sn FROM e2e_st);",
            "DELETE FROM lms_ai_job WHERE student_sn IN (SELECT sn FROM e2e_st);",
            "DELETE FROM lms_student WHERE sn IN (SELECT sn FROM e2e_st);",
            "DELETE FROM lms_guardian WHERE sn IN (SELECT guardian_sn FROM e2e_st) AND sn NOT IN (SELECT guardian_sn FROM lms_student WHERE guardian_sn IS NOT NULL);",
            "DELETE FROM lms_class WHERE sn IN (SELECT sn FROM e2e_cl);",
            "SET FOREIGN_KEY_CHECKS = 1;",
        ]))

    def need(self, *keys):
        for k in keys:
            if k not in self.state:
                self.skipTest("앞 단계가 실패해 건너뜀 (%s 없음)" % k)
        return [self.state[k] for k in keys] if len(keys) > 1 else self.state[keys[0]]

    def jobs_done(self, student):
        jobs = self.owner.ok("GET", "/api/ai/jobs?studentSn=%d&limit=50" % student)
        return jobs and all(j["status"] in ("SUCCEEDED", "DEAD") for j in jobs)

    # ------------------------------------------------------------------ 1. 접수 → 학생

    def test_01_register_student_by_phone_intake(self):
        s = self.counselor.ok("POST", "/api/lms-students", {"name": self.tag + "_학생", "guardianPhone": self.phone, "guardianName": "E2E 보호자",
                                                              "school": "E2E중학교", "grade": "중2", "source": "PHONE", "memo": "E2E 전화 접수"})
        self.assertEqual("PROSPECT", s["status"])
        self.assertEqual(self.phone, s["guardianPhone"])
        self.state["student"] = s["sn"]
        detail = self.counselor.ok("GET", "/api/lms-students/%d" % s["sn"])
        self.assertEqual(1, len(detail["intakes"]), "접수 관리에도 이력이 남아야 한다")
        self.assertEqual("PHONE", detail["intakes"][0]["source"])
        self.state["intake"] = detail["intakes"][0]["sn"]
        listed = self.counselor.ok("GET", "/api/intakes?q=" + self.tag)
        self.assertTrue(any(i["sn"] == self.state["intake"] for i in listed["items"]))

    # ------------------------------------------------------------------ 2. 레벨테스트 발급 → 학생 사이트 응시

    def test_02_issue_level_test_link(self):
        student, intake = self.need("student", "intake")
        a = self.counselor.ok("POST", "/api/level-tests/issue", {"studentSn": student, "intakeSn": intake})
        self.assertEqual("ISSUED", a["status"])
        self.assertFalse(a["reused"])
        self.assertIn(a["accessToken"], a["url"])
        self.state["attempt"], self.state["token"] = a["sn"], a["accessToken"]
        again = self.counselor.ok("POST", "/api/level-tests/issue", {"studentSn": student})
        self.assertTrue(again["reused"], "열린 응시가 있으면 같은 링크를 돌려준다")
        self.assertEqual(a["sn"], again["sn"])
        sent = sql("SELECT COUNT(*) FROM lms_notification WHERE student_sn = %d AND template_code = 'LEVEL_TEST_LINK';" % student, fetch=True)
        self.assertEqual("1", sent[0][0], "응시 링크 알림은 한 번만")

    def test_03_student_takes_test_on_student_site(self):
        token = self.need("token")
        status, page = student_site("GET", "/api/public/level-tests/" + token)
        self.assertEqual(200, status, page)
        self.assertNotIn(self.tag, page["studentName"], "공개 화면에서는 이름을 가린다")
        questions = page["questions"]
        self.assertTrue(questions)
        self.assertFalse(any("answer" in q or "jungdap" in q or "correct" in q for q in questions), "정답이 노출되면 안 된다")
        # 정답 키: 어휘는 전부 맞히고 나머지는 틀린다 → 영역별 점수를 예측할 수 있다
        key = {r[0]: r[1] for r in sql("SELECT q.sn, (SELECT MIN(a.answord) FROM khqstnans a WHERE a.qstsn = q.sn) FROM wiz_test t JOIN khtestqstn r ON r.tsn = t.sn "
                                       "JOIN khqstn q ON q.sn = r.qsn WHERE t.testcode = (%s);" % TEST_CODE_SQL, fetch=True) if len(r) > 1 and r[1] != "NULL"}
        answers, expect = {}, {"VOCAB": 0}
        gradable = {}
        for q in questions:
            if q["id"] in key:
                gradable[q["area"]] = gradable.get(q["area"], 0) + 1
            if q["area"] == "VOCAB" and q["id"] in key:
                answers[q["id"]] = key[q["id"]]
                expect["VOCAB"] += 1
            else:
                answers[q["id"]] = "모름"
        self.assertGreater(expect["VOCAB"], 0)
        self.state["expect_vocab"], self.state["gradable"] = expect["VOCAB"], gradable
        self.assertEqual(200, student_site("POST", "/api/public/level-tests/%s/start" % token)[0])
        self.assertEqual(200, student_site("PUT", "/api/public/level-tests/%s/answers" % token, {"answers": dict(list(answers.items())[:5])})[0])
        self.assertEqual("IN_PROGRESS", self.counselor.ok("GET", "/api/level-tests/attempts/%d" % self.state["attempt"])["status"])
        status, done = student_site("POST", "/api/public/level-tests/%s/submit" % token, {"answers": answers})
        self.assertEqual(200, status, done)
        status, _ = student_site("POST", "/api/public/level-tests/%s/submit" % token, {"answers": answers})
        self.assertIn(status, (400, 409, 410), "제출 후에는 다시 제출할 수 없다")

    # ------------------------------------------------------------------ 3. 채점 → 진단서

    def test_04_scoring_creates_diagnosis(self):
        attempt, student, vocab, gradable = self.need("attempt", "student", "expect_vocab", "gradable")
        # 자동채점 워커(30초)가 먼저 채점했어도 운영자 재채점은 같은 결과를 내야 한다
        a = self.owner.ok("POST", "/api/level-tests/attempts/%d/score" % attempt)
        self.assertEqual("SCORED", a["status"])
        total_max = sum(gradable.values())
        self.assertEqual(float(vocab), float(a["totalScore"]))
        self.assertEqual(float(total_max), float(a["maxScore"]))
        areas = a["areaScores"]
        self.assertEqual(100.0, float(areas["VOCAB"]["pct"]))
        self.assertEqual("A", areas["VOCAB"]["level"])
        self.assertEqual(0.0, float(areas["GRAMMAR"]["score"]))
        self.assertEqual("C", areas["GRAMMAR"]["level"])
        pct = vocab * 100.0 / total_max
        level = "A" if pct >= 85 else "B" if pct >= 65 else "C"
        self.assertIsNotNone(a["diagnosisSn"])
        d = self.counselor.ok("GET", "/api/diagnoses/%d" % a["diagnosisSn"])
        self.assertEqual("DRAFT", d["status"])
        self.assertEqual(level, d["recommendLevel"])
        weak = [w["area"] for w in d["weakAreas"] if w["level"] != "A"]
        self.assertIn("GRAMMAR", weak)
        self.assertNotIn("VOCAB", weak)
        self.assertEqual("TESTED", self.counselor.ok("GET", "/api/lms-students/%d" % student)["status"])
        self.assertEqual(1, int(sql("SELECT COUNT(*) FROM lms_diagnosis WHERE attempt_sn = %d;" % attempt, fetch=True)[0][0]), "재채점은 진단서를 새로 만들지 않는다")
        self.state["diagnosis"], self.state["level"] = a["diagnosisSn"], level

    def test_05_ai_summary_is_deidentified_and_applied(self):
        diagnosis, student = self.need("diagnosis", "student")
        wait_until(lambda: self.jobs_done(student), what="진단 문구 AI 작업")
        d = self.counselor.ok("GET", "/api/diagnoses/%d" % diagnosis)
        self.assertTrue(d["summaryText"], "AI 초안이 진단서에 반영되어야 한다")
        job = self.owner.ok("GET", "/api/ai/jobs?studentSn=%d&type=DIAGNOSIS&limit=1" % student)[0]
        payload = str(self.owner.ok("GET", "/api/ai/jobs/%d" % job["sn"])["request_payload"])
        self.assertNotIn(self.tag, payload, "AI 요청에 학생 이름이 들어가면 안 된다")
        self.assertNotIn(self.phone, payload, "AI 요청에 연락처가 들어가면 안 된다")
        self.counselor.ok("PUT", "/api/diagnoses/%d/summary" % diagnosis, {"summaryText": "E2E: 어휘는 우수, 문법·쓰기 보완 필요."})

    # ------------------------------------------------------------------ 4. 반 배정

    def test_06_confirm_class_placement(self):
        diagnosis, student, level = self.need("diagnosis", "student", "level")
        weekday = ["MON", "TUE", "WED", "THU", "FRI", "SAT", "SUN"][self.today.weekday()]
        c = self.owner.ok("POST", "/api/classes", {"name": self.tag + "_반", "levelCode": level, "teacherUserid": "tch001", "weekdays": weekday,
                                                    "startTime": "16:00", "endTime": "17:30", "capacity": 1})
        self.state["class"] = c["sn"]
        status, _ = self.counselor.post("/api/diagnoses/%d/confirm" % diagnosis, {"classSn": c["sn"]})
        self.assertEqual(403, status, "반 배정 최종 확정은 대표만")
        d = self.owner.ok("POST", "/api/diagnoses/%d/confirm" % diagnosis, {"level": level, "classSn": c["sn"]})
        self.assertEqual("CONFIRMED", d["status"])
        s = self.counselor.ok("GET", "/api/lms-students/%d" % student)
        self.assertEqual("ENROLLED", s["status"])
        self.assertEqual(c["sn"], s["classSn"])
        self.assertEqual(level, s["levelCode"])
        self.assertEqual(1, len([h for h in s["classHistory"] if h["leftAt"] is None]))
        self.assertEqual(409, self.owner.post("/api/diagnoses/%d/confirm" % diagnosis, {"classSn": c["sn"]})[0], "이미 확정된 진단서")
        # 정원 1명인 반에 한 명 더 넣을 수 없다
        other = self.counselor.ok("POST", "/api/lms-students", {"name": self.tag + "_정원초과", "guardianPhone": self.phone, "createIntake": False})
        self.assertEqual(409, self.counselor.put("/api/lms-students/%d/class" % other["sn"], {"classSn": c["sn"]})[0], "정원 초과")

    # ------------------------------------------------------------------ 5. 회차 · 출결 · 데일리 테스트

    def test_07_sessions_and_attendance(self):
        cls, student = self.need("class", "student")
        teacher = Session("tch001")
        r = teacher.ok("POST", "/api/classes/%d/sessions/generate" % cls, {"from": self.today.isoformat(), "to": (self.today + timedelta(days=13)).isoformat()})
        self.assertEqual(2, r["created"], "주 1회 반 2주치")
        again = teacher.ok("POST", "/api/classes/%d/sessions/generate" % cls, {"from": self.today.isoformat(), "to": (self.today + timedelta(days=13)).isoformat()})
        self.assertEqual(0, again["created"], "같은 날짜 회차는 다시 만들지 않는다")
        today_sessions = [x for x in teacher.ok("GET", "/api/sessions?date=%s" % self.today.isoformat()) if x["classSn"] == cls]
        self.assertEqual(1, len(today_sessions))
        session = today_sessions[0]["sn"]
        sheet = teacher.ok("GET", "/api/sessions/%d/attendance" % session)
        self.assertEqual([student], [x["studentSn"] for x in sheet["students"]])
        self.assertEqual(400, teacher.put("/api/sessions/%d/attendance" % session, {"items": [{"studentSn": 1005, "status": "PRESENT"}]})[0], "반 학생이 아니면 거부")
        teacher.ok("PUT", "/api/sessions/%d/attendance" % session, {"items": [{"studentSn": student, "status": "LATE", "note": "E2E 5분 지각"}]})
        teacher.ok("PUT", "/api/sessions/%d/daily-tests" % session, {"testName": "E2E 어휘 테스트", "areaCode": "VOCAB", "maxScore": 20, "items": [{"studentSn": student, "score": 18}]})
        self.assertEqual(400, teacher.put("/api/sessions/%d/daily-tests" % session, {"testName": "x", "maxScore": 20, "items": [{"studentSn": student, "score": 21}]})[0], "만점 초과")
        sheet = teacher.ok("GET", "/api/sessions/%d/attendance" % session)
        self.assertEqual("LATE", sheet["students"][0]["status"])
        self.assertEqual(1, self.counselor.ok("GET", "/api/lms-students/%d" % student)["attendance"]["LATE"])
        self.assertEqual(403, Session("tch002").get("/api/sessions/%d/attendance" % session)[0], "다른 강사는 볼 수 없다")
        self.state["session"] = session

    # ------------------------------------------------------------------ 6. 숙제 → 채점 → 피드백

    def test_08_homework_cycle(self):
        cls, student = self.need("class", "student")
        teacher = Session("tch001")
        h = teacher.ok("POST", "/api/homework", {"title": self.tag + "_숙제", "areaCode": "GRAMMAR", "items": [
            {"question": "She ___ to school.", "choices": ["go", "goes", "going"], "answer": "2"},
            {"question": "\"선택하다\" 영어로?", "answer": "choose"},
            {"question": "I ___ a student.", "choices": ["am", "is", "are"], "answer": "am"}]})
        self.assertEqual("APPROVED", h["status"], "강사가 직접 만든 세트는 바로 승인 상태")
        self.assertEqual(403, Session("tch002").put("/api/homework/%d" % h["sn"], {"title": "x"})[0], "다른 강사는 수정 불가")
        due = (self.today + timedelta(days=3)).isoformat() + " 22:00:00"
        self.assertEqual(1, teacher.ok("POST", "/api/homework/%d/assign" % h["sn"], {"classSn": cls, "dueAt": due})["assigned"])
        self.assertEqual(0, teacher.ok("POST", "/api/homework/%d/assign" % h["sn"], {"classSn": cls, "dueAt": due})["assigned"], "중복 배포 없음")
        a = teacher.ok("GET", "/api/homework/assignments?homeworkSn=%d" % h["sn"])["items"][0]
        self.assertEqual("ASSIGNED", a["status"])
        self.assertEqual(409, teacher.post("/api/homework/assignments/%d/review" % a["sn"], {})[0], "제출 전에는 검토 불가")
        # 1번 보기 번호 정답, 2번 오답, 3번 보기 텍스트 정답 → 2/3
        done = teacher.ok("POST", "/api/homework/assignments/%d/submit" % a["sn"], {"answers": [{"no": 1, "answer": "2"}, {"no": 2, "answer": "pick"}, {"no": 3, "answer": "am"}]})
        self.assertEqual("SUBMITTED", done["status"])
        self.assertEqual(2.0, float(done["score"]))
        self.assertEqual([True, False, True], [x["correct"] for x in done["answers"]])
        reviewed = teacher.ok("POST", "/api/homework/assignments/%d/review" % a["sn"], {})
        self.assertEqual("REVIEWED", reviewed["status"])
        teacher.ok("POST", "/api/homework/assignments/%d/feedback" % a["sn"])
        draft = wait_until(lambda: teacher.ok("GET", "/api/homework/assignments/%d" % a["sn"]).get("feedbackDraft"), what="오답 피드백 AI 초안")
        self.assertTrue(draft)
        final = teacher.ok("PUT", "/api/homework/assignments/%d/feedback" % a["sn"], {"finalText": "E2E: choose 복습", "publish": True})
        self.assertEqual("COMPLETED", final["status"])
        self.assertEqual("PUBLISHED", final["feedbackStatus"])
        self.assertEqual(409, teacher.post("/api/homework/assignments/%d/review" % a["sn"], {})[0], "완료된 숙제는 재검토 불가")
        self.assertEqual(409, teacher.put("/api/homework/%d" % h["sn"], {"items": [{"question": "바꿈", "answer": "x"}]})[0], "제출된 답안이 있으면 문항 변경 불가")

    # ------------------------------------------------------------------ 7. 리포트 → 승인 → 발송 → 열람

    def test_09_parent_report(self):
        student = self.need("student", "session") and self.state["student"]
        frm, to = (self.today - timedelta(days=6)).isoformat(), self.today.isoformat()
        preview = self.counselor.ok("GET", "/api/reports/preview?studentSn=%d&from=%s&to=%s" % (student, frm, to))
        r = self.counselor.ok("POST", "/api/reports/generate", {"studentSn": student, "from": frm, "to": to})
        self.assertEqual("DRAFT", r["status"])
        m = r["metrics"]
        self.assertEqual(preview["attendance"], m["attendance"], "미리보기와 저장된 집계가 같아야 한다")
        self.assertEqual(1, m["attendance"]["sessions"])
        self.assertEqual(1, m["attendance"]["LATE"])
        self.assertEqual(90.0, float(m["achievement"]["overallPct"]), "데일리 테스트 18/20")
        self.assertEqual(1, m["homework"]["assigned"])
        self.assertEqual(1, m["homework"]["submitted"])
        self.assertEqual(409, self.counselor.post("/api/reports/%d/send" % r["sn"])[0], "승인 전에는 발송 불가")
        wait_until(lambda: self.counselor.ok("GET", "/api/reports/%d" % r["sn"]).get("draftText"), what="리포트 문구 AI 초안")
        approved = self.counselor.ok("POST", "/api/reports/%d/approve" % r["sn"], {"finalText": "E2E 리포트 본문"})
        self.assertEqual("APPROVED", approved["status"])
        self.assertEqual("admin1111", approved["approvedBy"])
        sent = self.counselor.ok("POST", "/api/reports/%d/send" % r["sn"])
        self.assertEqual("SENT", sent["status"])
        self.assertEqual(1, len(sent["notifications"]))
        n = sent["notifications"][0]
        self.assertEqual("SENT", n["status"])
        self.assertIn(self.phone, str(n))
        payload = sql("SELECT payload FROM lms_notification WHERE report_sn = %d ORDER BY sn DESC LIMIT 1;" % r["sn"], fetch=True)[0][0]
        self.assertIn("/api/public/reports/%s/pdf" % sent["viewToken"], payload, "알림톡에 PDF 첨부 링크")
        # 학부모가 링크를 열면 열람 시각이 남는다 (학생 사이트 공개 API)
        status, public = student_site("GET", "/api/public/reports/" + sent["viewToken"])
        self.assertEqual(200, status, public)
        self.assertIn("E2E 리포트 본문", str(public))
        self.assertTrue(wait_until(lambda: self.counselor.ok("GET", "/api/reports/%d" % r["sn"]).get("viewedAt"), timeout=15, interval=1, what="열람 시각 기록"))

    def test_10_alimtalk_opt_out_blocks_sending(self):
        student = self.need("student", "session") and self.state["student"]
        self.counselor.ok("PUT", "/api/lms-students/%d/guardian" % student, {"name": "E2E 보호자", "phone": self.phone, "alimtalkOptin": "N"})
        r = self.counselor.ok("POST", "/api/reports/generate", {"studentSn": student, "from": self.today.isoformat(), "to": self.today.isoformat()})
        self.counselor.ok("POST", "/api/reports/%d/approve" % r["sn"], {"finalText": "E2E 수신 거부 확인"})
        status, body = self.counselor.post("/api/reports/%d/send" % r["sn"])
        self.assertEqual(409, status, body)
        self.assertEqual("APPROVED", self.counselor.ok("GET", "/api/reports/%d" % r["sn"])["status"], "수신 거부는 실패(FAILED)가 아니라 미발송")

    # ------------------------------------------------------------------ 8. 대시보드

    def test_11_dashboard_reflects_flow(self):
        self.need("session")
        d = Session("tch001").ok("GET", "/api/dashboard/lms")
        self.assertGreaterEqual(d["sessionsToday"], 1)
        o = self.owner.ok("GET", "/api/dashboard/lms")
        self.assertGreaterEqual(o["enrolled"], 1)
        self.assertGreaterEqual(o["intakesToday"], 1)


if __name__ == "__main__":
    unittest.main()
