#!/usr/bin/env python3
"""LMS 검증용 가상 데이터 시드 (표준 라이브러리만 사용).

  python3 tools/seed/seed_demo.py            # 정리 → SQL 적재 → API 로 파생 데이터 생성
  python3 tools/seed/seed_demo.py --clean    # 시드 데이터만 삭제
  python3 tools/seed/seed_demo.py --sql-only # SQL 파일만 다시 만들기 (적용 안 함)

구성
  1단계(SQL, tools/seed/seed-demo-data.sql): 강사 계정 6, 학습 계정 24, 보호자·학생·반·접수·상담·응시 답안·
      회차·출결·데일리 테스트·숙제·배포·리포트 일정을 sn 1001~ 고정 번호로 넣는다. 다시 실행해도 같은 결과(멱등).
  2단계(API): 채점 → 진단서 → 반 배정 확정 → AI 보충 숙제 → 오답 피드백 → 학부모 리포트 생성·승인·발송을
      실제 서비스 코드로 만든다. 그래서 점수·영역별 성취도·리포트 집계는 운영 로직이 계산한 값이다.

환경 변수: LMS_BASE_URL(기본 http://localhost), LMS_DB_CONTAINER(기본 lms-student-mariadb-1),
           DB_NAME/DB_USERNAME/DB_PASSWORD(기본 kheng/kheng/kheng1234), LMS_OWNER/LMS_COUNSELOR/LMS_PASSWORD.
"""
import hashlib
import json
import os
import subprocess
import sys
import time
import urllib.error
import urllib.request
from datetime import date, datetime, timedelta
from pathlib import Path

BASE_URL = os.environ.get("LMS_BASE_URL", "http://localhost").rstrip("/")
DB_CONTAINER = os.environ.get("LMS_DB_CONTAINER", "lms-student-mariadb-1")
DB_NAME = os.environ.get("DB_NAME", "kheng")
DB_USER = os.environ.get("DB_USERNAME", "kheng")
DB_PASS = os.environ.get("DB_PASSWORD", "kheng1234")
OWNER = os.environ.get("LMS_OWNER", "superadmin")
COUNSELOR = os.environ.get("LMS_COUNSELOR", "admin1111")
PASSWORD = os.environ.get("LMS_PASSWORD", "123456")
SQL_FILE = Path(__file__).with_name("seed-demo-data.sql")

LO, HI = 1001, 1999          # 시드가 쓰는 sn 범위 (학생·보호자·반·접수·응시·회차·숙제)
N = 30
TEST_SN = 1                  # lms_level_test (입학 레벨테스트)
TEST_CODE = "2311045428"
MD5_123456 = "e10adc3949ba59abbe56e057f20f883e"  # 레거시 로그인 해시 (로그인 시 BCrypt 로 승격)

TODAY = date.today()
THIS_MON = TODAY - timedelta(days=TODAY.weekday())
START = THIS_MON - timedelta(weeks=5)      # 개강일
END = THIS_MON + timedelta(days=20)        # 회차 생성 끝
WD = ["MON", "TUE", "WED", "THU", "FRI", "SAT", "SUN"]
AREA_LABEL = {"GRAMMAR": "문법", "VOCAB": "어휘", "READING": "독해", "LISTENING": "듣기", "WRITING": "쓰기"}

TEACHERS = [("tch001", "김하늘"), ("tch002", "이도윤"), ("tch003", "박서연"), ("tch004", "최민준"), ("tch005", "정유나"), ("tch006", "한지호")]
STUDENT_NAMES = ["강서준", "고은채", "권도현", "김나연", "남지후", "노하린", "류시우", "문채원", "민준서", "박소율",
                 "배건우", "서다인", "손예준", "송지안", "신우진", "안유진", "양현우", "오서아", "유태민", "윤하은",
                 "이준혁", "임수아", "장민재", "전예린", "정시윤", "조아인", "차은호", "최가은", "하도윤", "홍세아"]
GUARDIAN_GIVEN = ["미경", "성호", "은정", "정훈", "현주", "상민", "지영", "동욱", "수진", "영수"]
SCHOOLS = ["가람중학교", "한빛중학교", "새솔중학교"]
COUNSELORS = ["admin1111", "lect001"]

# 학생이 실제로 다니는 반 6개 (나머지 24개는 신규 개설·종강 반)
CORE_CLASSES = [
    # sn, 학년, 레벨, 요일, 시작, 끝, 강사
    (1001, "중1", "A", "MON,WED,FRI", "16:00:00", "17:30:00", "tch001"),
    (1002, "중2", "A", "TUE,THU", "17:00:00", "18:30:00", "tch002"),
    (1003, "중1", "B", "MON,WED,FRI", "17:40:00", "19:10:00", "tch003"),
    (1004, "중2", "B", "TUE,THU", "18:40:00", "20:10:00", "tch004"),
    (1005, "중1", "C", "MON,WED,FRI", "19:20:00", "20:50:00", "tch005"),
    (1006, "중2", "C", "TUE,THU", "20:20:00", "21:50:00", "tch006"),
]
CURRICULUM = {
    "A": ["관계대명사 심화", "분사구문", "가정법 과거", "장문 독해 전략", "서술형 영작 1", "어휘 Day 21-25", "to부정사 심화", "수동태 심화", "비교 구문", "서술형 영작 2"],
    "B": ["현재완료", "to부정사 용법", "동명사", "수동태 기초", "관계대명사 기초", "어휘 Day 11-15", "접속사", "비교급·최상급", "단문 독해", "문장 전환"],
    "C": ["be동사·일반동사", "시제 기초", "조동사", "명사·대명사", "형용사·부사", "어휘 Day 1-5", "의문문 만들기", "전치사", "짧은 글 읽기", "문장 쓰기 기초"],
}

# 숙제 문항 은행: (유형, 질문, 보기, 정답)
BANK = {
    "GRAMMAR": [
        ("MCQ", "She ___ to school every day.", ["go", "goes", "going", "gone"], "2"),
        ("MCQ", "I have ___ finished my homework.", ["yet", "already", "ago", "since"], "2"),
        ("TEXT", "괄호 안 동사를 알맞게 고치세요: He (study) English for three years.", [], "has studied"),
        ("MCQ", "This book ___ by many students.", ["reads", "is read", "reading", "read"], "2"),
        ("MCQ", "I want ___ a doctor.", ["be", "being", "to be", "been"], "3"),
        ("TEXT", "빈칸에 알맞은 관계대명사: The boy ___ is running is my brother.", [], "who"),
        ("MCQ", "If I ___ you, I would study harder.", ["am", "was", "were", "be"], "3"),
        ("MCQ", "She is ___ than her sister.", ["tall", "taller", "tallest", "more tall"], "2"),
    ],
    "VOCAB": [
        ("MCQ", "increase 의 뜻은?", ["감소하다", "증가하다", "유지하다", "제거하다"], "2"),
        ("TEXT", "\"선택하다\"를 영어로 쓰세요.", [], "choose"),
        ("MCQ", "curious 의 뜻은?", ["조용한", "호기심 많은", "정직한", "게으른"], "2"),
        ("TEXT", "\"격려하다\"를 영어로 쓰세요.", [], "encourage"),
        ("MCQ", "abandon 의 뜻은?", ["버리다", "모으다", "지키다", "고치다"], "1"),
        ("MCQ", "considerate 의 뜻은?", ["사려 깊은", "상당한", "복잡한", "위험한"], "1"),
        ("TEXT", "\"창의성\"을 영어로 쓰세요.", [], "creativity"),
        ("MCQ", "preserve 의 뜻은?", ["준비하다", "보존하다", "예방하다", "제공하다"], "2"),
    ],
    "READING": [
        ("MCQ", "글의 주제로 알맞은 것은? \"Many students feel sleepy in class because they go to bed late.\"", ["수면 부족의 원인", "학교 급식", "방과 후 활동", "교통 안전"], "1"),
        ("MCQ", "밑줄 친 it 이 가리키는 것은? \"I bought a new bag. It is very light.\"", ["I", "a new bag", "light", "bought"], "2"),
        ("TEXT", "다음 글에서 Tom 이 좋아하는 과목을 영어로 쓰세요: \"Tom likes science best.\"", [], "science"),
        ("MCQ", "글의 분위기로 알맞은 것은? \"The room was dark and silent. Nobody answered.\"", ["즐거운", "긴장되는", "활기찬", "평화로운"], "2"),
        ("MCQ", "빈칸에 알맞은 연결어는? \"It rained a lot. ___, we stayed home.\"", ["However", "So", "But", "Because"], "2"),
        ("MCQ", "글쓴이의 주장은? \"We should read books every day.\"", ["매일 독서하자", "운동을 하자", "일찍 자자", "물을 아끼자"], "1"),
        ("TEXT", "다음 글에서 Jane 의 직업을 영어로 쓰세요: \"Jane is a nurse at a hospital.\"", [], "nurse"),
        ("MCQ", "글의 순서로 알맞은 것은? (A) He woke up. (B) He went to school. (C) He ate breakfast.", ["A-B-C", "A-C-B", "B-A-C", "C-A-B"], "2"),
    ],
}


# ----------------------------------------------------------------------------- helpers

def q(v):
    """SQL 리터럴."""
    if v is None:
        return "NULL"
    if isinstance(v, bool):
        return "'Y'" if v else "'N'"
    if isinstance(v, (int, float)):
        return str(v)
    if isinstance(v, (datetime,)):
        return "'" + v.strftime("%Y-%m-%d %H:%M:%S") + "'"
    if isinstance(v, date):
        return "'" + v.isoformat() + "'"
    return "'" + str(v).replace("\\", "\\\\").replace("'", "''") + "'"


def insert(table, cols, rows):
    if not rows:
        return ""
    out = []
    for i in range(0, len(rows), 200):
        chunk = rows[i:i + 200]
        out.append("INSERT INTO %s (%s) VALUES\n%s;" % (table, ", ".join(cols), ",\n".join("(" + ", ".join(q(v) for v in r) + ")" for r in chunk)))
    return "\n".join(out) + "\n"


def js(o):
    return json.dumps(o, ensure_ascii=False, separators=(",", ":"))


def at(d, hh, mm=0):
    return datetime(d.year, d.month, d.day, hh, mm)


def token(kind, sn):
    return hashlib.md5(("lms-seed-%s-%s" % (kind, sn)).encode()).hexdigest()


def mysql(sql, fetch=False):
    cmd = ["docker", "exec", "-i", DB_CONTAINER, "mysql", "-u" + DB_USER, "-p" + DB_PASS, DB_NAME, "--default-character-set=utf8mb4"]
    if fetch:
        cmd += ["-N", "-B"]
    p = subprocess.run(cmd, input=sql.encode("utf-8"), capture_output=True)
    if p.returncode != 0:
        sys.exit("mysql failed: " + p.stderr.decode("utf-8", "replace"))
    return [line.split("\t") for line in p.stdout.decode("utf-8").splitlines()] if fetch else None


class Api:
    def __init__(self, userid):
        self.userid = userid
        self.token = None
        self.token = self.call("POST", "/api/auth/login", {"userid": userid, "userpw": PASSWORD})["accessToken"]

    def call(self, method, path, body=None, ok=(200,)):
        req = urllib.request.Request(BASE_URL + path, method=method, data=None if body is None else json.dumps(body).encode("utf-8"))
        req.add_header("Content-Type", "application/json")
        if self.token:
            req.add_header("Authorization", "Bearer " + self.token)
        try:
            with urllib.request.urlopen(req, timeout=60) as r:
                raw = r.read().decode("utf-8")
                return json.loads(raw) if raw else None
        except urllib.error.HTTPError as e:
            raw = e.read().decode("utf-8", "replace")
            if e.code in ok:
                return {"_status": e.code, "_body": raw}
            sys.exit("%s %s -> %s %s" % (method, path, e.code, raw[:400]))


# ----------------------------------------------------------------------------- 데이터 모델

def student_plan():
    """학생 30명: 1001~1024 재원(반 6개 × 4명), 1025~1028 진단 대기, 1029 휴원, 1030 퇴원."""
    plan = []
    for i in range(N):
        sn = LO + i
        if i < 24:
            cls = CORE_CLASSES[i // 4]
            status, class_sn, level, grade = "ENROLLED", cls[0], cls[2], cls[1]
        elif i < 28:
            status, class_sn, level, grade = "TESTED", None, "ABCC"[i - 24], ["중3", "중1", "중2", "중3"][i - 24]
        elif i == 28:
            status, class_sn, level, grade = "LEAVE", None, "B", "중1"
        else:
            status, class_sn, level, grade = "WITHDRAWN", None, "C", "중1"
        plan.append({"i": i, "sn": sn, "name": STUDENT_NAMES[i], "status": status, "class_sn": class_sn, "level": level, "grade": grade,
                     # 재원생 모두 계정을 연결해 PDF의 강좌·시험·교재 구매 이력을 학생별로 다르게 보여 준다.
                     "school": SCHOOLS[i % 3], "userid": "lmsdemo%02d" % (i + 1) if i < 24 else None})
    return plan


def answer_key():
    """레벨테스트 문항과 정답 (LevelTestService.questions 와 같은 순서)."""
    rows = mysql("SELECT q.sn, COALESCE(q.qsri,''), COALESCE((SELECT MIN(a.answord) FROM khqstnans a WHERE a.qstsn = q.sn), '') "
                 "FROM wiz_test t JOIN khtestqstn r ON r.tsn = t.sn JOIN khqstn q ON q.sn = r.qsn WHERE t.testcode = '%s' ORDER BY r.tord, q.sn;" % TEST_CODE, fetch=True)
    area = {"문법": "GRAMMAR", "어법": "GRAMMAR", "어휘": "VOCAB", "독해": "READING", "듣기": "LISTENING", "작문": "WRITING", "쓰기": "WRITING"}
    return [{"ref": r[0], "area": area.get(r[1].strip(), "OTHER"), "answer": (r[2] if len(r) > 2 else "").strip()} for r in rows]


def target_correct(level, i):
    """레벨별 목표 정답 수 (문법 10 / 어휘 20 / 쓰기 5). 채점 규칙: A ≥85%, B ≥65%, 그 외 C."""
    v = i % 3
    if level == "A":
        return {"GRAMMAR": 9 + (v == 0), "VOCAB": 18 + v % 2 + (v == 2), "WRITING": 4 + (v == 1)}
    if level == "B":
        return {"GRAMMAR": 6 + v, "VOCAB": 15 + (v == 1), "WRITING": 3 + (v == 2)}
    return {"GRAMMAR": 3 + v, "VOCAB": 9 + 2 * v % 4, "WRITING": v % 2}


def build_sql():
    students = student_plan()
    key = answer_key()
    if not key:
        sys.exit("레벨테스트 문항(%s)을 찾지 못했습니다." % TEST_CODE)
    s = ["-- LMS 검증용 가상 데이터 (tools/seed/seed_demo.py 가 생성, 기준일 %s). 직접 고치지 말고 스크립트를 다시 실행하세요." % TODAY,
         "-- 범위: sn %d~%d, 강사 계정 tch001~006, 학습 계정 lmsdemo01~10. 파생 데이터(채점·진단·리포트)는 스크립트 2단계가 API 로 만든다." % (LO, HI),
         "SET NAMES utf8mb4;", cleanup_sql(), "SET FOREIGN_KEY_CHECKS = 0;"]

    # 이후 API 가 만드는 행도 1001 번부터 시작하도록 (기존 수동 테스트 데이터와 구분)
    for t in ["lms_diagnosis", "lms_ai_job", "lms_ai_job_log", "lms_report", "lms_notification", "lms_homework", "lms_homework_assignment", "lms_homework_feedback",
              "lms_intake_log", "lms_counsel_note", "lms_attendance", "lms_daily_test_result", "lms_test_answer", "lms_class_student", "lms_report_schedule"]:
        s.append("ALTER TABLE %s AUTO_INCREMENT = %d;" % (t, LO))

    # --- 계정
    s.append(insert("wiz_admin", ["id", "passwd", "name", "hphone", "permi", "wdate"],
                    [(uid, MD5_123456, name, "0105550%04d" % (9001 + k), "TT", START.isoformat()) for k, (uid, name) in enumerate(TEACHERS)]))
    s.append("SET @pw := (SELECT passwd FROM wiz_member WHERE id = 'lmskim01');  -- 학습 계정 비밀번호는 lmskim01 과 같게")
    s.append(insert("wiz_member", ["id", "passwd", "name", "hphone", "email", "addinfo3", "addinfo4"],
                    [(st["userid"], "@@pw", st["name"], "0105551%04d" % (1001 + st["i"]), st["userid"] + "@example.com", st["school"][:30], st["grade"])
                     for st in students if st["userid"]]).replace("'@@pw'", "@pw"))

    # --- 구매·수강 이력: 종합 PDF의 구매 부록을 실제처럼 풍부하게 보이게 한다.
    # 각 재원생은 2~5개의 서로 다른 강좌·시험·교재 구매를 가지며, 리포트 생성 시 서비스가 이 원본을 스냅샷으로 보존한다.
    courses, tests, books = [], [], []
    course_names = ["내신 완성 문법", "어휘 집중 트레이닝", "서술형 독해 마스터", "듣기·말하기 실전"]
    test_names = ["주간 성취도 진단", "문법 단원평가", "독해 실력 점검"]
    book_names = ["중등 영문법 워크북", "필수 어휘 1800", "내신 독해 훈련", "서술형 대비 노트"]
    for st in students[:24]:
        i, sn, uid = st["i"], st["sn"], st["userid"]
        for n in range(1 + i % 2):
            bought = START - timedelta(days=35 - i - n * 9)
            price = 98000 + (i % 4) * 12000 + n * 7000
            courses.append(("DEMO-L-%d-%d" % (sn, n + 1), uid, "DL%04d%02d" % (sn, n + 1), bought, course_names[(i + n) % len(course_names)], st["name"], price, price, "OY", bought + timedelta(days=90), at(bought, 10), at(bought, 10, 3)))
        if i % 3 != 1:
            bought = START - timedelta(days=18 - i % 9)
            price = 18000 + (i % 3) * 4000
            tests.append(("DT%04d" % sn, uid, test_names[i % len(test_names)], "D-TEST-%d" % sn, at(bought, 11), st["name"], price, price, "OY", at(bought, 10)))
        for n in range(1 + (i + 1) % 2):
            bought = START - timedelta(days=28 - i - n * 6)
            price = 14000 + ((i + n) % 4) * 2500
            books.append(("DEMO-B-%d-%d" % (sn, n + 1), "DB%04d%02d" % (sn, n + 1), book_names[(i + n) % len(book_names)], price, uid, n + 1, at(bought, 14), "OY", "P", "N"))
    s.append(insert("wiz_lecatt", ["attcode", "memid", "leccode", "sdate", "lecname", "name", "lec_price", "total_price", "status", "edate", "order_date", "pay_date"], courses))
    s.append(insert("wiz_test_order", ["testcode", "memid", "testname", "tno", "pay_date", "name", "test_price", "total_price", "status", "order_date"], tests))
    s.append(insert("wiz_basket", ["orderid", "prdcode", "prdname", "prdprice", "opttitle7", "amount", "wdate", "status", "prdtype", "userdel"], books))

    # --- 보호자
    rows = []
    for st in students:
        i = st["i"]
        rel = "조모" if i == 13 else ("모" if i % 2 == 0 else "부")
        rows.append((st["sn"], st["name"][0] + GUARDIAN_GIVEN[i % 10] if rel != "모" else "이김박최정"[i % 5] + GUARDIAN_GIVEN[i % 10],
                     "0105550%04d" % (1001 + i), rel, "N" if i in (7, 19, 29) else "Y", "저녁 7시 이후 통화 가능" if i % 6 == 0 else None, at(START - timedelta(days=16 - i % 10), 10)))
    s.append(insert("lms_guardian", ["sn", "name", "phone", "relation", "alimtalk_optin", "memo", "created_at"], rows))

    # --- 반 30개
    classes = []
    for c in CORE_CLASSES:
        days = "".join("월화수목금토일"[WD.index(d)] for d in c[3].split(","))
        classes.append((c[0], "%s %s반 (%s)" % (c[1], c[2], days), c[2], c[6], c[3], c[4], c[5], 8, "ACTIVE", at(START - timedelta(days=20), 9)))
    extra = [("중3", "A", "MON,WED,FRI"), ("중3", "B", "TUE,THU"), ("중3", "C", "MON,WED,FRI"), ("중1", "A", "TUE,THU"), ("중1", "B", "TUE,THU"), ("중1", "C", "TUE,THU"),
             ("중2", "A", "MON,WED,FRI"), ("중2", "B", "MON,WED,FRI"), ("중2", "C", "MON,WED,FRI"), ("중3", "A", "SAT"), ("중3", "B", "SAT"), ("중3", "C", "SAT"),
             ("중1", "A", "SAT"), ("중1", "B", "SAT"), ("중2", "A", "SAT"), ("중2", "B", "SAT"), ("중1", "C", "SAT"), ("중2", "C", "SAT")]
    for k, (g, lv, wd) in enumerate(extra):
        days = "".join("월화수목금토일"[WD.index(d)] for d in wd.split(","))
        tag = "주말" if wd == "SAT" else "신설"
        classes.append((1007 + k, "%s %s반 %s (%s)" % (g, lv, tag, days), lv, TEACHERS[k % 6][0], wd, "10:00:00" if wd == "SAT" else "15:00:00",
                        "12:00:00" if wd == "SAT" else "16:30:00", 6 + k % 5, "ACTIVE", at(TODAY - timedelta(days=9 - k % 7), 9)))
    for k in range(6):
        g, lv = ["중1", "중2", "중3"][k % 3], "ABC"[k % 3]
        classes.append((1025 + k, "여름특강 %s %s반 (종강)" % (g, lv), lv, TEACHERS[k][0], "MON,TUE,WED,THU", "13:00:00", "15:00:00", 10, "CLOSED", at(START - timedelta(days=100), 9)))
    s.append(insert("lms_class", ["sn", "name", "level_code", "teacher_userid", "weekdays", "start_time", "end_time", "capacity", "status", "created_at"], classes))

    # --- 학생
    rows = []
    for st in students:
        i = st["i"]
        enrolled = START if st["status"] in ("ENROLLED", "LEAVE", "WITHDRAWN") else None
        memo = {"LEAVE": "개인 사정으로 휴원 (12월 복귀 예정)", "WITHDRAWN": "이사로 퇴원"}.get(st["status"], "접수 #%d 에서 전환" % st["sn"])
        rows.append((st["sn"], st["userid"], st["name"], st["school"], st["grade"], "0105551%04d" % (1001 + i) if i % 3 != 2 else None, st["sn"], st["status"],
                     st["level"] if st["status"] != "TESTED" else None, st["class_sn"], enrolled, memo, at(START - timedelta(days=14 - i % 10), 11)))
    s.append(insert("lms_student", ["sn", "userid", "name", "school", "grade", "phone", "guardian_sn", "status", "level_code", "class_sn", "enrolled_at", "memo", "created_at"], rows))

    # --- 반 배정 이력 30건: 현재 소속 24 + 휴원·퇴원 2 + 여름특강 4
    members = {c[0]: [] for c in CORE_CLASSES}   # class_sn -> [(student_sn, joined, left)]
    rows = []
    for st in students:
        if st["class_sn"]:
            rows.append((st["class_sn"], st["sn"], START, None))
            members[st["class_sn"]].append((st["sn"], START, None))
    for sn, cls, left in ((1029, 1003, TODAY - timedelta(days=10)), (1030, 1005, TODAY - timedelta(days=14))):
        rows.append((cls, sn, START, left))
        members[cls].append((sn, START, left))
    for sn, cls in ((1001, 1025), (1002, 1025), (1009, 1026), (1017, 1027)):
        rows.append((cls, sn, START - timedelta(days=70), START - timedelta(days=35)))
    s.append(insert("lms_class_student", ["class_sn", "student_sn", "joined_at", "left_at"], rows))

    # --- 접수 30 + 처리 이력 + 상담 기록
    intakes, logs, notes = [], [], []
    for st in students:
        i, sn = st["i"], st["sn"]
        created = at(START - timedelta(days=16 - i % 10), 9 + i % 8, 5 * (i % 12))
        kind = "LEVEL_TEST" if i % 2 == 0 else "CONSULT"
        source = ["WEB", "WEB", "PHONE", "VISIT"][i % 4]
        status = "DONE" if st["status"] != "TESTED" else ["RESERVED", "CONTACTED", "DONE", "RESERVED"][i - 24]
        staff = COUNSELORS[i % 2]
        reserved = created + timedelta(days=2, hours=3) if status in ("RESERVED", "DONE") else None
        intakes.append((sn, kind, st["name"], st["school"], st["grade"], None, "0105550%04d" % (1001 + i), created + timedelta(days=2), created + timedelta(days=3),
                        ["내신 대비 상담을 받고 싶습니다.", "레벨테스트 후 반 배정 상담 원합니다.", "문법이 약해서 기초부터 배우고 싶어요.", "주 2회 수업 가능한지 문의드립니다."][i % 4],
                        source, status, reserved, staff, sn, "Y", created))
        flow = ["RECEIVED", "CONTACTED", "RESERVED", "DONE"]
        upto = flow.index(status)
        prev = None
        for step, to in enumerate(flow[:upto + 1]):
            note = ["온라인 접수" if source == "WEB" else "운영자 직접 등록 (%s)" % source, "보호자 통화 완료", "레벨테스트·방문 상담 예약", "상담 완료 · 학생 전환"][step]
            logs.append((sn, prev, to, note, None if step == 0 and source == "WEB" else staff, created + timedelta(days=step, hours=step)))
            prev = to
        notes.append((sn, sn, created + timedelta(days=1, hours=2), ["PHONE", "VISIT", "KAKAO"][i % 3],
                      ["학부모 통화: 내신 성적 향상이 목표. 문법 기초 보완 요청.", "방문 상담: 레벨테스트 일정 안내, 교재·수업 시간 설명.", "카카오톡 문의 응대: 셔틀 노선과 수강료 안내."][i % 3], staff))
    s.append(insert("lms_intake", ["sn", "kind", "student_name", "student_school", "student_grade", "guardian_name", "guardian_phone", "preferred_at", "preferred_at2", "message",
                                   "source", "status", "reserved_at", "assigned_to", "student_sn", "privacy_consent", "created_at"], intakes))
    s.append("UPDATE lms_intake i JOIN lms_guardian g ON g.sn = i.student_sn SET i.guardian_name = g.name WHERE i.sn BETWEEN %d AND %d;" % (LO, HI))
    s.append(insert("lms_intake_log", ["intake_sn", "from_status", "to_status", "note", "actor", "created_at"], logs))
    s.append(insert("lms_counsel_note", ["student_sn", "intake_sn", "counsel_at", "channel", "note", "actor"], notes))

    # --- 레벨테스트 응시 30 (제출 상태, 답안만) + 재응시 2 (발급 / 응시 중). 채점은 2단계에서 실제 채점 로직으로.
    attempts, answers, notis = [], [], []
    for st in students:
        i, sn = st["i"], st["sn"]
        created = at(START - timedelta(days=13 - i % 10), 14, 10)
        submitted = created + timedelta(days=1, hours=2, minutes=35 + i % 5)
        attempts.append((sn, TEST_SN, sn, sn, token("attempt", sn), created + timedelta(days=7), "SUBMITTED", submitted - timedelta(minutes=35 + i % 5), submitted, created))
        target = target_correct(st["level"], i)
        seen = {}
        for qn in key:
            a = qn["area"]
            seen[a] = seen.get(a, 0) + 1
            if not qn["answer"]:
                ans = "3"                      # 정답 미등록 문항 (채점 제외)
            else:
                total = sum(1 for k in key if k["area"] == a and k["answer"])
                wrong = total - target.get(a, 0)
                # 틀리는 문항을 학생마다 다른 위치에서 시작
                pos = (seen[a] - 1 - i) % total
                ans = qn["answer"] if pos >= wrong else ["잘 모르겠음", "x", "pass"][(i + seen[a]) % 3]
            answers.append((sn, qn["ref"], ans, submitted))
        notis.append((sn, "ALIMTALK", "0105550%04d" % (1001 + i), "LEVEL_TEST_LINK",
                      js({"studentName": st["name"], "url": "http://localhost:8081/level-test/" + token("attempt", sn), "expiresDays": 7}), "SENT", "MOCK", 1, created, created))
    for sn, stu, status in ((1031, 1005, "ISSUED"), (1032, 1012, "IN_PROGRESS")):
        created = at(TODAY - timedelta(days=1), 15)
        attempts.append((sn, TEST_SN, stu, None, token("attempt", sn), created + timedelta(days=7), status, at(TODAY, 9) if status == "IN_PROGRESS" else None, None, created))
        if status == "IN_PROGRESS":
            answers += [(sn, qn["ref"], qn["answer"] or "2", at(TODAY, 9, 10)) for qn in key[:12]]
        notis.append((stu, "ALIMTALK", "0105550%04d" % (stu - 1000 + 1000), "LEVEL_TEST_LINK",
                      js({"studentName": STUDENT_NAMES[stu - LO], "url": "http://localhost:8081/level-test/" + token("attempt", sn), "expiresDays": 7}), "SENT", "MOCK", 1, created, created))
    s.append(insert("lms_test_attempt", ["sn", "test_sn", "student_sn", "intake_sn", "access_token", "token_expires", "status", "started_at", "submitted_at", "created_at"], attempts))
    s.append(insert("lms_test_answer", ["attempt_sn", "question_ref", "answer", "answered_at"], answers))
    s.append(insert("lms_notification", ["student_sn", "channel", "recipient_phone", "template_code", "payload", "status", "provider", "attempts", "sent_at", "created_at"], notis))

    # --- 회차 · 출결 · 데일리 테스트
    sessions, attendance, daily = [], [], []
    sess_sn = LO
    for c in CORE_CLASSES:
        cls, level, teacher = c[0], c[2], c[6]
        days = [WD.index(d) for d in c[3].split(",")]
        last_day = max(days)
        no = 0
        d = START
        while d <= END:
            if d.weekday() in days:
                no += 1
                cancelled = no == 7
                held = d < TODAY or (d == TODAY and cls == 1001)
                status = "CANCELLED" if cancelled else ("HELD" if held else "PLANNED")
                topic = "휴강 (학교 시험 기간)" if cancelled else CURRICULUM[level][(no - 1) % 10]
                sessions.append((sess_sn, cls, no, d, topic, None if cancelled else "레벨 %s 교재 Unit %d" % (level, (no - 1) % 12 + 1),
                                 None if cancelled else "워크북 p.%d~%d" % (10 + no * 2, 11 + no * 2), status, at(START - timedelta(days=3), 10)))
                if status == "HELD" or (d == TODAY and cls == 1005):      # 1005 반은 오늘 출결을 절반만 입력 (미입력 타일 확인용)
                    present = []
                    roster = [m for m in members[cls] if m[1] <= d and (m[2] is None or d < m[2])]
                    if d == TODAY and cls == 1005:
                        roster = roster[:2]
                    for stu, _, _ in roster:
                        h = (stu * 7 + no * 13 + cls) % 20
                        st_, note = ("ABSENT", "무단 결석 - 보호자 연락") if h == 0 else ("LATE", "10분 지각") if h == 1 else ("EXCUSED", "병결 (사전 연락)") if h == 2 else ("PRESENT", None)
                        attendance.append((sess_sn, stu, st_, note, teacher, at(d, 21)))
                        if st_ != "ABSENT" and st_ != "EXCUSED":
                            present.append(stu)
                    if d.weekday() == last_day and status == "HELD":       # 주 마지막 수업에 주간 테스트
                        week = (d - START).days // 7 + 1
                        area = ["VOCAB", "GRAMMAR", "READING", "LISTENING", "WRITING"][(week - 1) % 5]
                        for stu in present:
                            lv = STUDENT_LEVEL[stu]
                            base = {"A": 17, "B": 13, "C": 8}[lv]
                            score = min(20, base + (stu * 3 + week * 5) % ({"A": 4, "B": 5, "C": 7}[lv]))
                            daily.append((stu, sess_sn, "%d주차 %s 테스트" % (week, AREA_LABEL[area]), area, score, 20, d, teacher, at(d, 21, 5)))
                sess_sn += 1
            d += timedelta(days=1)
    s.append(insert("lms_class_session", ["sn", "class_sn", "session_no", "session_date", "topic", "material", "homework_plan", "status", "created_at"], sessions))
    s.append(insert("lms_attendance", ["session_sn", "student_sn", "status", "note", "recorded_by", "recorded_at"], attendance))
    s.append(insert("lms_daily_test_result", ["student_sn", "session_sn", "test_name", "area_code", "score", "max_score", "taken_at", "recorded_by", "created_at"], daily))

    # --- 숙제 20세트(강사 작성) + 배포. AI 보충 숙제 10세트는 2단계에서.
    homework, assigns = [], []
    areas = ["GRAMMAR", "VOCAB", "READING"]
    for k in range(20):
        sn = LO + k
        c = CORE_CLASSES[k % 6]
        area = areas[k % 3]
        items = []
        for n in range(5):
            typ, question, choices, ans = BANK[area][(k + n * 3) % 8]
            items.append({"no": n + 1, "type": typ, "question": question, "choices": choices, "answer": ans})
        assigned = at(START + timedelta(days=1 + k * 2), 18)
        status = "APPROVED" if k < 17 else "DRAFT"
        homework.append((sn, "%s %s반 %s 복습 %d회" % (c[1], c[2], AREA_LABEL[area], k // 6 + 1), "TEACHER", area, js({"items": items}), status, c[6], assigned - timedelta(hours=3)))
        if status != "APPROVED":
            continue
        due = at(assigned.date() + timedelta(days=3), 22)
        for stu, joined, left in members[c[0]]:
            if left is not None and assigned.date() >= left:
                continue
            lv = STUDENT_LEVEL[stu]
            h = (stu * 3 + k * 5) % 10
            if due.date() < TODAY:
                st_ = "ASSIGNED" if h == 0 else "SUBMITTED" if h in (1, 2) else "REVIEWED"
            else:
                st_ = "SUBMITTED" if h < 5 else "ASSIGNED"
            ans_json, score, submitted = None, None, None
            if st_ != "ASSIGNED":
                submitted = min(due - timedelta(hours=26 - h), at(TODAY, 8))
                out, correct = [], 0
                wrong_rate = {"A": 1, "B": 3, "C": 5}[lv]
                for it in items:
                    miss = (stu * 11 + k * 7 + it["no"] * 3) % 10 < wrong_rate
                    if miss:
                        a = str(int(it["answer"]) % len(it["choices"]) + 1) if it["type"] == "MCQ" else "모르겠어요"
                    else:
                        a = it["answer"]
                        correct += 1
                    out.append({"no": it["no"], "answer": a, "correct": not miss})
                ans_json, score = js(out), correct
            assigns.append((sn, stu, c[0], c[6], assigned, due, st_, submitted, ans_json, score, 5))
    s.append(insert("lms_homework", ["sn", "title", "source", "area_code", "content", "status", "created_by", "created_at"], homework))
    s.append(insert("lms_homework_assignment", ["homework_sn", "student_sn", "class_sn", "assigned_by", "assigned_at", "due_at", "status", "submitted_at", "answers", "score", "max_score"], assigns))

    # --- 리포트 자동 일정 30 (재원생만 활성)
    rows = []
    for st in students:
        wd = ["WED,SAT", "TUE,FRI", "MON,THU"][st["i"] % 3]
        days = [WD.index(d) for d in wd.split(",")]
        nxt = datetime.now().replace(hour=18, minute=0, second=0, microsecond=0)
        while nxt <= datetime.now() or nxt.weekday() not in days:
            nxt = (nxt + timedelta(days=1)).replace(hour=18, minute=0)
        rows.append((st["sn"], st["sn"], wd, "18:00:00", "Y" if st["status"] == "ENROLLED" else "N", nxt if st["status"] == "ENROLLED" else None))
    s.append(insert("lms_report_schedule", ["sn", "student_sn", "weekdays", "run_time", "active", "next_run_at"], rows))

    s.append("SET FOREIGN_KEY_CHECKS = 1;")
    SQL_FILE.write_text("\n".join(x for x in s if x) + "\n", encoding="utf-8")
    return students


STUDENT_LEVEL = {st["sn"]: st["level"] for st in student_plan()}


def cleanup_sql():
    r = "BETWEEN %d AND %d" % (LO, HI)
    return "\n".join([
        "SET FOREIGN_KEY_CHECKS = 0;",
        "DELETE FROM lms_notification WHERE student_sn %s;" % r,
        "DELETE FROM lms_report_schedule WHERE student_sn %s;" % r,
        "DELETE FROM lms_report WHERE student_sn %s;" % r,
        "DELETE f FROM lms_homework_feedback f JOIN lms_homework_assignment a ON a.sn = f.assignment_sn WHERE a.student_sn %s;" % r,
        "DELETE FROM lms_homework_assignment WHERE student_sn %s;" % r,
        "DELETE FROM lms_homework WHERE sn %s OR diagnosis_sn IN (SELECT sn FROM lms_diagnosis WHERE student_sn %s);" % (r, r),
        "DELETE FROM lms_daily_test_result WHERE student_sn %s;" % r,
        "DELETE FROM lms_attendance WHERE student_sn %s;" % r,
        "DELETE FROM lms_class_session WHERE class_sn %s;" % r,
        "DELETE FROM lms_class_student WHERE student_sn %s OR class_sn %s;" % (r, r),
        "DELETE FROM lms_diagnosis WHERE student_sn %s;" % r,
        "DELETE a FROM lms_test_answer a JOIN lms_test_attempt t ON t.sn = a.attempt_sn WHERE t.student_sn %s;" % r,
        "DELETE FROM lms_test_attempt WHERE student_sn %s;" % r,
        "DELETE FROM lms_counsel_note WHERE student_sn %s;" % r,
        "DELETE FROM lms_intake_log WHERE intake_sn %s;" % r,
        "DELETE FROM lms_intake WHERE sn %s;" % r,
        "DELETE l FROM lms_ai_job_log l JOIN lms_ai_job j ON j.sn = l.job_sn WHERE j.student_sn %s;" % r,
        "DELETE FROM lms_ai_job WHERE student_sn %s;" % r,
        "DELETE FROM lms_student WHERE sn %s;" % r,
        "DELETE FROM lms_guardian WHERE sn %s;" % r,
        "DELETE FROM lms_class WHERE sn %s;" % r,
        "DELETE FROM lms_staff_role WHERE userid LIKE 'tch0__';",
        "DELETE FROM wiz_admin WHERE id LIKE 'tch0__';",
        "DELETE FROM wiz_lecatt WHERE memid LIKE 'lmsdemo__';",
        "DELETE FROM wiz_test_order WHERE memid LIKE 'lmsdemo__';",
        "DELETE FROM wiz_basket WHERE opttitle7 LIKE 'lmsdemo__';",
        "DELETE FROM wiz_member WHERE id LIKE 'lmsdemo__';",
        "SET FOREIGN_KEY_CHECKS = 1;",
    ])


# ----------------------------------------------------------------------------- 2단계: API

def wait_jobs(owner, label):
    """AI 작업 큐가 빌 때까지 대기 (워커가 15초마다 5건씩 처리)."""
    for _ in range(120):
        st = owner.call("GET", "/api/ai/jobs/stats")
        pending = int(st.get("QUEUED", 0)) + int(st.get("RUNNING", 0)) + int(st.get("FAILED", 0))
        if pending == 0:
            return
        print("   … %s: AI 작업 %d건 처리 대기" % (label, pending), flush=True)
        time.sleep(10)
    sys.exit("AI 작업 큐가 비지 않습니다 (%s)." % label)


def phase2(students):
    owner, counselor = Api(OWNER), Api(COUNSELOR)
    by_sn = {st["sn"]: st for st in students}

    print("2-1 채점 → 진단서", flush=True)
    diag = {}
    for st in students:
        r = owner.call("POST", "/api/level-tests/attempts/%d/score" % st["sn"])
        pct = float(r["totalScore"]) * 100 / float(r["maxScore"])
        level = "A" if pct >= 85 else "B" if pct >= 65 else "C"
        if level != st["level"]:
            sys.exit("학생 %d: 채점 레벨 %s (기대 %s, %.1f%%)" % (st["sn"], level, st["level"], pct))
        diag[st["sn"]] = r["diagnosisSn"]
    wait_jobs(owner, "진단 문구")

    print("2-2 진단 문구 다듬기 · 반 배정 확정", flush=True)
    for st in students:
        if st["status"] == "TESTED":
            continue                                   # 진단서 DRAFT 로 남긴다 (확정 대기 화면 확인용)
        d = owner.call("GET", "/api/diagnoses/%d" % diag[st["sn"]])
        weak = [w for w in (d.get("weakAreas") or []) if w.get("level") != "A"]
        names = "·".join(w["label"] for w in weak[:2]) or "전 영역"
        text = ("%s 학생은 레벨테스트 결과 %s 레벨로 진단되었습니다. " % (st["name"], st["level"])
                + ("%s 영역 보완이 우선이며, 주간 테스트와 보충 숙제로 점검하겠습니다." % names if weak else "전 영역이 고르게 우수하여 심화 과정을 권장합니다."))
        counselor.call("PUT", "/api/diagnoses/%d/summary" % diag[st["sn"]], {"summaryText": text})
        if st["status"] == "ENROLLED":
            owner.call("POST", "/api/diagnoses/%d/confirm" % diag[st["sn"]], {"level": st["level"], "classSn": st["class_sn"]})
    # 휴원·퇴원생은 과거에 확정된 것으로 (API 로 확정하면 다시 반에 배정되므로 직접 기록)
    mysql("UPDATE lms_diagnosis SET status = 'CONFIRMED', confirmed_class_sn = CASE student_sn WHEN 1029 THEN 1003 ELSE 1005 END, confirmed_by = '%s', "
          "confirmed_at = created_at WHERE student_sn IN (1029, 1030);" % OWNER)

    print("2-3 AI 보충 숙제 10세트", flush=True)
    ai_hw = {}
    for sn in range(1009, 1019):
        ai_hw[sn] = owner.call("POST", "/api/homework/ai", {"diagnosisSn": diag[sn], "count": 5})["sn"]
    wait_jobs(owner, "보충 숙제")
    for n, (sn, hw) in enumerate(ai_hw.items()):
        if n >= 7:
            continue                                   # 3세트는 승인 대기(DRAFT)
        owner.call("POST", "/api/homework/%d/approve" % hw)
        owner.call("POST", "/api/homework/%d/assign" % hw, {"studentSns": [sn], "dueAt": (TODAY + timedelta(days=3)).isoformat() + " 22:00:00"})
        if n < 3:
            a = owner.call("GET", "/api/homework/assignments?homeworkSn=%d" % hw)["items"][0]
            owner.call("POST", "/api/homework/assignments/%d/submit" % a["sn"], {"answers": [{"no": i + 1, "answer": "AAB AC"[i]} for i in range(5)]})

    print("2-4 오답 피드백 30건", flush=True)
    reviewed = []
    page = 1
    while len(reviewed) < 30:
        r = owner.call("GET", "/api/homework/assignments?status=REVIEWED&size=100&page=%d" % page)
        for a in r["items"]:
            if LO <= a["studentSn"] <= HI and any(x.get("correct") is False for x in a["answers"]) and len(reviewed) < 30:
                reviewed.append(a)
        if page >= r["totalPages"]:
            break
        page += 1
    for a in reviewed:
        owner.call("POST", "/api/homework/assignments/%d/feedback" % a["sn"])
    wait_jobs(owner, "오답 피드백")
    for n, a in enumerate(reviewed):
        wrong = [str(x["no"]) for x in a["answers"] if x.get("correct") is False]
        text = "%s 숙제에서 %s번 문항을 틀렸습니다. 해당 유형을 교재 예문으로 다시 풀고 다음 수업 전까지 오답 노트에 정리하세요." % (a["homeworkTitle"], ", ".join(wrong))
        if n < 18:
            owner.call("PUT", "/api/homework/assignments/%d/feedback" % a["sn"], {"finalText": text, "publish": True})
        elif n < 24:
            owner.call("PUT", "/api/homework/assignments/%d/feedback" % a["sn"], {"finalText": text, "publish": False})

    print("2-5 학부모 리포트 76건 (주간·격주·월간 / 생성 → 승인 → 발송)", flush=True)
    last_from, last_to = THIS_MON - timedelta(days=7), THIS_MON - timedelta(days=1)
    previous_from, previous_to = last_from - timedelta(days=7), last_to - timedelta(days=7)
    # 월간 PDF는 직전 달 1일~말일을 정확히 덮어야 주차별 흐름과 충분한 출결·학습 원장이 보인다.
    month_end = THIS_MON.replace(day=1) - timedelta(days=1)
    month_start = month_end.replace(day=1)
    targets = (
        [(sn, last_from, last_to) for sn in range(1001, 1025)] +
        [(sn, previous_from, previous_to) for sn in range(1001, 1025)] +
        [(sn, previous_from - timedelta(days=7), previous_to - timedelta(days=7)) for sn in range(1001, 1017)] +
        [(sn, month_start, month_end) for sn in range(1001, 1013)]
    )
    reports = []
    for sn, f, t in targets:
        reports.append((sn, counselor.call("POST", "/api/reports/generate", {"studentSn": sn, "from": f.isoformat(), "to": t.isoformat()})["sn"]))
    wait_jobs(owner, "리포트 문구")
    sent = []
    for n, (sn, rsn) in enumerate(reports):
        if n % 5 == 4:
            continue                                   # 6건은 초안(DRAFT) 그대로
        r = counselor.call("GET", "/api/reports/%d" % rsn)
        m = r.get("metrics") or {}
        att, hw = m.get("attendance", {}), m.get("homework", {})
        text = ("%s 학생의 %s ~ %s 학습 리포트입니다. 출석률 %s%%, 숙제 제출률 %s%%입니다. 다음 주에도 꾸준히 지도하겠습니다."
                % (by_sn[sn]["name"], r["periodFrom"], r["periodTo"], att.get("rate", "-"), hw.get("submitRate", "-")))
        counselor.call("POST", "/api/reports/%d/approve" % rsn, {"finalText": text})
        if n % 5 in (0, 1, 2):                         # 18건 발송 시도. 수신 거부 보호자는 409 → APPROVED 로 남는다.
            res = counselor.call("POST", "/api/reports/%d/send" % rsn, ok=(409,))
            if "_status" not in res:
                sent.append(rsn)
    if sent:
        viewed = sent[::2]
        mysql("UPDATE lms_report SET viewed_at = NOW() - INTERVAL 20 MINUTE WHERE sn IN (%s);" % ",".join(map(str, viewed)))

    print("2-6 AI 작업 실패 사례 2건 (모니터 화면 확인용)", flush=True)
    draft = [rsn for n, (sn, rsn) in enumerate(reports) if n % 5 == 4][:2]
    for rsn in draft:
        mysql("INSERT INTO lms_ai_job (job_type, student_sn, ref_table, ref_sn, request_payload, status, attempts, max_attempts, last_error, requested_by, started_at, finished_at) "
              "SELECT 'REPORT', student_sn, 'lms_report', sn, CONCAT('{\"jobType\":\"REPORT\",\"studentId\":', student_sn, ',\"input\":{}}'), 'DEAD', 3, 3, "
              "'pipeline timeout after 60s (seed 예시)', '%s', NOW() - INTERVAL 1 HOUR, NOW() - INTERVAL 50 MINUTE FROM lms_report WHERE sn = %d; "
              "INSERT INTO lms_ai_job_log (job_sn, event, detail) VALUES (LAST_INSERT_ID(), 'DEAD', 'attempt=3, pipeline timeout after 60s');" % (COUNSELOR, rsn))


def counts():
    tables = ["lms_guardian", "lms_student", "lms_class", "lms_class_student", "lms_intake", "lms_intake_log", "lms_counsel_note", "lms_test_attempt", "lms_test_answer",
              "lms_diagnosis", "lms_class_session", "lms_attendance", "lms_daily_test_result", "lms_homework", "lms_homework_assignment", "lms_homework_feedback",
              "lms_report", "lms_report_schedule", "lms_notification", "lms_ai_job", "lms_ai_job_log"]
    rows = mysql(" UNION ALL ".join("SELECT '%s', COUNT(*), SUM(sn >= %d) FROM %s" % (t, LO, t) for t in tables) + ";", fetch=True)
    print("\n%-28s %8s %8s" % ("table", "total", "seed"))
    for t, total, seed in rows:
        print("%-28s %8s %8s" % (t, total, seed))


def main():
    if "--clean" in sys.argv:
        mysql(cleanup_sql())
        print("시드 데이터를 삭제했습니다.")
        return
    students = build_sql()
    print("SQL 생성: %s" % SQL_FILE)
    if "--sql-only" in sys.argv:
        return
    print("1 SQL 적재", flush=True)
    mysql(SQL_FILE.read_text(encoding="utf-8"))
    phase2(students)
    counts()


if __name__ == "__main__":
    main()
