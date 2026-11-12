#!/usr/bin/env python3
"""Add reversible, clearly named attendance history to the shared LMS DB.

  python3 tools/seed/seed_attendance_history.py          # preview
  python3 tools/seed/seed_attendance_history.py --apply  # insert missing demo rows
  python3 tools/seed/seed_attendance_history.py --clean  # remove only this demo range

Two closed demo classes and ten former students cover January–September 2026.
Existing classes, sessions, and attendance are not modified.
"""

import argparse
import subprocess
from datetime import date, timedelta
from pathlib import Path

STUDENT_REPO = Path(__file__).resolve().parents[3] / "lms-student"
START = date(2026, 1, 5)
END = date(2026, 9, 30)
SESSION_START = 30001
ATTENDANCE_START = 300001
CLASSES = (
    (3001, "과거 시연 중1 A반 (월수금)", "tch001", "MON,WED,FRI", "17:00:00", "18:30:00", {0, 2, 4}),
    (3002, "과거 시연 중2 B반 (화목)", "tch002", "TUE,THU", "18:40:00", "20:10:00", {1, 3}),
)


def db(sql):
    proc = subprocess.run(
        ["docker", "compose", "exec", "-T", "mariadb", "sh", "-lc",
         'MYSQL_PWD="$MARIADB_ROOT_PASSWORD" mariadb -uroot "$MARIADB_DATABASE" --batch --raw --skip-column-names'],
        input="SET NAMES utf8mb4;\n" + sql + "\n", text=True, capture_output=True,
        cwd=STUDENT_REPO, check=False,
    )
    if proc.returncode:
        raise RuntimeError(proc.stderr.strip() or "MariaDB query failed")
    return [line.split("\t") for line in proc.stdout.splitlines() if line]


def quote(value):
    if value is None:
        return "NULL"
    if isinstance(value, (int, float)):
        return str(value)
    return "'" + str(value).replace("\\", "\\\\").replace("'", "''") + "'"


def insert(table, columns, rows):
    for start in range(0, len(rows), 400):
        chunk = rows[start:start + 400]
        vals = ",\n".join("(" + ",".join(quote(v) for v in row) + ")" for row in chunk)
        db(f"INSERT IGNORE INTO {table} ({','.join(columns)}) VALUES\n{vals};")


def rows():
    classes = []
    students = []
    memberships = []
    sessions = []
    attendance = []
    session_sn = SESSION_START
    attendance_sn = ATTENDANCE_START
    for class_sn, name, teacher, weekdays, start_time, end_time, days in CLASSES:
        classes.append((class_sn, name, teacher, weekdays, start_time, end_time, 8, "CLOSED", "2026-01-01 09:00:00"))
        for slot in range(5):
            student_sn = class_sn + slot * 2  # 3001,3003,... / 3002,3004,...
            students.append((student_sn, f"과거 시연 학생 {student_sn}", "LEAVE", "2026-01-05", "2026-01-05 09:00:00"))
            memberships.append((student_sn, class_sn, student_sn, "2026-01-05", "2026-09-30"))
        day = START
        number = 0
        while day <= END:
            if day.weekday() in days:
                number += 1
                cancelled = number % 19 == 0
                sessions.append((session_sn, class_sn, number, day.isoformat(), f"가상 과거 수업 {number}회", "교재 진도", "복습", "CANCELLED" if cancelled else "HELD", f"{day} 09:00:00"))
                if not cancelled:
                    for slot in range(5):
                        student_sn = class_sn + slot * 2
                        n = number * 7 + slot * 13 + class_sn
                        status = "ABSENT" if n % 37 == 0 else "EXCUSED" if n % 23 == 0 else "LATE" if n % 11 == 0 else "PRESENT"
                        attendance.append((attendance_sn, session_sn, student_sn, status, "가상 과거 출결", teacher, f"{day} 21:00:00"))
                        attendance_sn += 1
                session_sn += 1
            day += timedelta(days=1)
    return classes, students, memberships, sessions, attendance


def ensure_unused(sessions, attendance):
    existing = db("SELECT sn,name FROM lms_class WHERE sn BETWEEN 3001 AND 3002;")
    if any(not name.startswith("과거 시연 ") for _, name in existing):
        raise RuntimeError("reserved class ID belongs to other data")
    existing = db("SELECT sn,name FROM lms_student WHERE sn BETWEEN 3001 AND 3010;")
    if any(not name.startswith("과거 시연 학생 ") for _, name in existing):
        raise RuntimeError("reserved student ID belongs to other data")
    expected_members = {str(class_sn + slot * 2): (str(class_sn), str(class_sn + slot * 2)) for class_sn, *_ in CLASSES for slot in range(5)}
    existing = db("SELECT sn,class_sn,student_sn FROM lms_class_student WHERE sn BETWEEN 3001 AND 3010;")
    if any(expected_members.get(sn) != (class_sn, student_sn) for sn, class_sn, student_sn in existing):
        raise RuntimeError("reserved membership ID belongs to other data")
    expected_sessions = {str(sn): (str(class_sn), session_date) for sn, class_sn, _, session_date, *_ in sessions}
    existing = db(f"SELECT sn,class_sn,session_date FROM lms_class_session WHERE sn BETWEEN {SESSION_START} AND {sessions[-1][0]};")
    if any(expected_sessions.get(sn) != (class_sn, session_date) for sn, class_sn, session_date in existing):
        raise RuntimeError("reserved session ID belongs to other data")
    expected_attendance = {str(sn): (str(session_sn), str(student_sn)) for sn, session_sn, student_sn, *_ in attendance}
    existing = db(f"SELECT sn,session_sn,student_sn FROM lms_attendance WHERE sn BETWEEN {ATTENDANCE_START} AND {attendance[-1][0]};")
    if any(expected_attendance.get(sn) != (session_sn, student_sn) for sn, session_sn, student_sn in existing):
        raise RuntimeError("reserved attendance ID belongs to other data")


def clean(sessions, attendance):
    ensure_unused(sessions, attendance)
    db(f"DELETE FROM lms_attendance WHERE sn BETWEEN {ATTENDANCE_START} AND {attendance[-1][0]};")
    db(f"DELETE FROM lms_class_session WHERE sn BETWEEN {SESSION_START} AND {sessions[-1][0]};")
    db("DELETE FROM lms_class_student WHERE sn BETWEEN 3001 AND 3010;")
    db("DELETE FROM lms_student WHERE sn BETWEEN 3001 AND 3010;")
    db("DELETE FROM lms_class WHERE sn BETWEEN 3001 AND 3002;")


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    group = parser.add_mutually_exclusive_group()
    group.add_argument("--apply", action="store_true")
    group.add_argument("--clean", action="store_true")
    args = parser.parse_args()
    classes, students, memberships, sessions, attendance = rows()
    if not args.apply and not args.clean:
        print(f"미리보기: {START}~{END}, 종료된 반 {len(classes)}개, 학생 {len(students)}명, 회차 {len(sessions)}개, 출결 {len(attendance)}건")
        return
    ensure_unused(sessions, attendance)
    if args.clean:
        clean(sessions, attendance)
        print("과거 시연 출석 데이터 정리 완료")
        return
    insert("lms_class", ("sn", "name", "teacher_userid", "weekdays", "start_time", "end_time", "capacity", "status", "created_at"), classes)
    insert("lms_student", ("sn", "name", "status", "enrolled_at", "created_at"), students)
    insert("lms_class_student", ("sn", "class_sn", "student_sn", "joined_at", "left_at"), memberships)
    insert("lms_class_session", ("sn", "class_sn", "session_no", "session_date", "topic", "material", "homework_plan", "status", "created_at"), sessions)
    insert("lms_attendance", ("sn", "session_sn", "student_sn", "status", "note", "recorded_by", "recorded_at"), attendance)
    print(f"완료: 반 {len(classes)}개, 학생 {len(students)}명, 회차 {len(sessions)}개, 출결 {len(attendance)}건")


if __name__ == "__main__":
    main()
