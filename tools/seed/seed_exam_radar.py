#!/usr/bin/env python3
"""Create reversible exam/radar demo data in the local shared MariaDB.

  python3 tools/seed/seed_exam_radar.py          # preview
  python3 tools/seed/seed_exam_radar.py --apply  # seed 30 demo takers on every paper
  python3 tools/seed/seed_exam_radar.py --clean  # remove only RADAR26* demo data

Existing member answers and question definitions are never changed. The one
existing paper with no questions receives ten tagged demo questions so it can
participate; --clean removes those tagged links too.
"""

import argparse
import subprocess
from datetime import datetime, timedelta
from pathlib import Path
from zoneinfo import ZoneInfo

STUDENT_REPO = Path(__file__).resolve().parents[3] / "lms-student"
PREFIX = "radardemo"
TEST_PREFIX = "RADAR26T"
QUESTION_PREFIX = "RADAR26Q"
TAKERS = 30
AREAS = ("문법", "어휘", "독해", "리스닝", "작문")
TOPICS = ("핵심 개념", "응용", "실전")


def db(sql):
    proc = subprocess.run(
        ["docker", "compose", "exec", "-T", "mariadb", "sh", "-lc",
         'mariadb -uroot -p"$MARIADB_ROOT_PASSWORD" "$MARIADB_DATABASE" --batch --raw --skip-column-names'],
        input="SET NAMES utf8mb4;\n" + sql + "\n", text=True, capture_output=True,
        cwd=STUDENT_REPO, check=False,
    )
    if proc.returncode:
        raise RuntimeError(proc.stderr.strip() or "MariaDB query failed")
    return [line.split("\t") for line in proc.stdout.splitlines() if line]


def quote(value):
    if value is None:
        return "NULL"
    return "'" + str(value).replace("\\", "\\\\").replace("'", "''") + "'"


def values(rows):
    return ",\n".join("(" + ",".join(quote(v) for v in row) + ")" for row in rows)


def batches(rows, size=800):
    for i in range(0, len(rows), size):
        yield rows[i:i + size]


def question_spec(number):
    area = AREAS[(number - 1) % len(AREAS)]
    difficulty = 1 + (number // len(AREAS)) % 3
    topic = TOPICS[(number // (len(AREAS) * 3)) % len(TOPICS)]
    is_text = number % 4 == 0
    prompt = {
        "문법": "She ___ to school every day.",
        "어휘": "abundant의 뜻으로 알맞은 것은?",
        "독해": "The library opens at nine. 글의 핵심 정보는?",
        "리스닝": "다음 대화문을 읽고 장소를 고르세요: Where is the train?",
        "작문": "I am reading a book. 자연스러운 번역은?",
    }[area]
    correct = {
        "문법": "goes", "어휘": "풍부한", "독해": "도서관 개관 시각",
        "리스닝": "기차역", "작문": "나는 책을 읽고 있다",
    }[area]
    if is_text:
        options = (None, None, None, None)
    else:
        options = ("오답 A", correct, "오답 C", "오답 D")
    return (number, area, difficulty, topic, "Q5" if is_text else "Q1",
            prompt, correct, options)


def ensure_entities():
    members = [(f"{PREFIX}{i:02d}", None, f"가상 응시자 {i:02d}",
                f"{PREFIX}{i:02d}@example.invalid") for i in range(1, TAKERS + 1)]
    db("INSERT IGNORE INTO wiz_member (id,passwd,name,email) VALUES\n" + values(members) + ";")

    tests = [(f"{TEST_PREFIX}{i:02d}", f"가상 종합 분석 시험 {i:02d}", "DBT", "N")
             for i in range(1, 7)]
    db("INSERT IGNORE INTO wiz_test (testcode,testname,testicon,showset) VALUES\n" + values(tests) + ";")
    db("INSERT INTO wiz_testsub (testcode,title,question,time) "
       "SELECT t.testcode,'가상 분석 시험',30,40 FROM wiz_test t "
       f"WHERE t.testcode LIKE '{TEST_PREFIX}%' "
       "AND NOT EXISTS (SELECT 1 FROM wiz_testsub s WHERE s.testcode=t.testcode);")

    questions = []
    answers = []
    for number in range(1, 181):
        _, area, difficulty, topic, kind, prompt, correct, opts = question_spec(number)
        questions.append((f"{QUESTION_PREFIX}{number:04d}", area, kind, difficulty,
                          1 + difficulty, topic, f"[가상] {area} {number:03d}",
                          prompt, correct, *opts))
        answers.append((number, correct))
    db("INSERT IGNORE INTO khqstn "
       "(quuid,qsri,qstype,qsdi,qsbi,keywrd,title,qstsubject,jungdap,ans1,ans2,ans3,ans4) VALUES\n"
       + values(questions) + ";")

    qids = {int(row[0][-4:]): int(row[1]) for row in db(
        f"SELECT quuid,sn FROM khqstn WHERE quuid LIKE '{QUESTION_PREFIX}%'")}
    db("INSERT INTO khqstnans (qstsn,answord,jungdap) "
       "SELECT q.sn,q.jungdap,'Y' FROM khqstn q "
       f"WHERE q.quuid LIKE '{QUESTION_PREFIX}%' AND NOT EXISTS "
       "(SELECT 1 FROM khqstnans a WHERE a.qstsn=q.sn);")

    test_ids = {row[0]: int(row[1]) for row in db(
        f"SELECT testcode,sn FROM wiz_test WHERE testcode LIKE '{TEST_PREFIX}%'")}
    links = []
    for exam in range(1, 7):
        for position in range(1, 31):
            number = (exam - 1) * 30 + position
            links.append((test_ids[f"{TEST_PREFIX}{exam:02d}"], qids[number], position))
    empty = db("SELECT t.testcode,t.sn FROM wiz_test t "
               "LEFT JOIN khtestqstn r ON r.tsn=t.sn "
               f"WHERE t.testcode NOT LIKE '{TEST_PREFIX}%' "
               "GROUP BY t.sn HAVING COUNT(r.sn)=0")
    for _, test_sn in empty:
        reading = [n for n in qids if question_spec(n)[1] == "독해"][:10]
        links.extend((int(test_sn), qids[n], pos) for pos, n in enumerate(reading, 1))
    for batch in batches(links):
        db("INSERT INTO khtestqstn (tsn,qsn,tord) "
           "SELECT v.tsn,v.qsn,v.tord FROM ("
           + " UNION ALL ".join(
               f"SELECT {tsn} AS tsn,{qsn} AS qsn,{order} AS tord"
               for tsn, qsn, order in batch)
           + ") v WHERE NOT EXISTS (SELECT 1 FROM khtestqstn r "
           "WHERE r.tsn=v.tsn AND r.qsn=v.qsn);")
    return len(members), len(tests), len(qids), len(links), len(empty)


def seed_answers():
    # Only this prefix is replaced, so reruns remain deterministic and safe for real users.
    db(f"DELETE FROM edmsaveexam WHERE usersessionid LIKE '{PREFIX}%';")
    pairs = db("SELECT t.testcode,q.sn,HEX(COALESCE("
               "(SELECT a.answord FROM khqstnans a WHERE a.qstsn=q.sn ORDER BY a.sn LIMIT 1),"
               "q.jungdap,'1')) FROM wiz_test t "
               "JOIN khtestqstn r ON r.tsn=t.sn JOIN khqstn q ON q.sn=r.qsn "
               "ORDER BY t.testcode,r.tord,q.sn")
    now = datetime.now(ZoneInfo("Asia/Seoul"))
    rows = []
    for paper, (code, qsn, answer_hex) in enumerate(pairs):
        correct_answer = bytes.fromhex(answer_hex).decode("utf-8", "replace")[:150] or "1"
        for i in range(1, TAKERS + 1):
            # Different students have different, reproducible strengths by question.
            correct = ((int(qsn) * 7 + i * 11 + paper * 3) % 100) < (32 + (i % 7) * 9)
            response = correct_answer if correct else "가상 오답"
            when = now - timedelta(days=(paper + i) % 25)
            rows.append((code, f"{PREFIX}{i:02d}", str(qsn),
                         f"{qsn}||{response}"[:200], 1 if correct else 0,
                         when.strftime("%Y-%m-%d %H:%M:%S")))
    for batch in batches(rows):
        db("INSERT INTO edmsaveexam "
           "(examno,usersessionid,qsn,edumgtsolutionanshidden,jumsu,wdate) VALUES\n"
           + values(batch) + ";")
    return len(pairs), len(rows), len({p[0] for p in pairs})


def clean():
    db(f"DELETE FROM edmsaveexam WHERE usersessionid LIKE '{PREFIX}%';")
    db("DELETE r FROM khtestqstn r JOIN khqstn q ON q.sn=r.qsn "
       f"WHERE q.quuid LIKE '{QUESTION_PREFIX}%';")
    db("DELETE a FROM khqstnans a JOIN khqstn q ON q.sn=a.qstsn "
       f"WHERE q.quuid LIKE '{QUESTION_PREFIX}%';")
    db(f"DELETE FROM khqstn WHERE quuid LIKE '{QUESTION_PREFIX}%';")
    db(f"DELETE FROM wiz_testsub WHERE testcode LIKE '{TEST_PREFIX}%';")
    db(f"DELETE FROM wiz_test WHERE testcode LIKE '{TEST_PREFIX}%';")
    db(f"DELETE FROM wiz_member WHERE id LIKE '{PREFIX}%';")


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    group = parser.add_mutually_exclusive_group()
    group.add_argument("--apply", action="store_true")
    group.add_argument("--clean", action="store_true")
    args = parser.parse_args()
    if args.clean:
        clean()
        print("RADAR26 가상 데이터 삭제 완료")
        return
    papers = db("SELECT COUNT(*),COALESCE(SUM(n=0),0) FROM "
                "(SELECT t.sn,COUNT(r.sn) n FROM wiz_test t LEFT JOIN khtestqstn r ON r.tsn=t.sn "
                f"WHERE t.testcode NOT LIKE '{TEST_PREFIX}%' GROUP BY t.sn) x")[0]
    if not args.apply:
        print(f"미리보기: 기존 시험 {papers[0]}개 (문항 없음 {papers[1]}개), "
              f"가상 종합 시험 6개·문항 180개·응시자 {TAKERS}명 생성 예정")
        return
    member_count, test_count, q_count, links, filled = ensure_entities()
    question_count, answer_count, paper_count = seed_answers()
    print(f"완료: 가상 회원 {member_count}명, 신규 시험 {test_count}개, 신규 문항 {q_count}개, "
          f"신규 연결 {links}개, 기존 빈 시험 보완 {filled}개")
    print(f"응시 데이터: 시험 {paper_count}개, 시험-문항 {question_count}쌍, 답안 {answer_count}건")


if __name__ == "__main__":
    main()
