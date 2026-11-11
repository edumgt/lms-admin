"""API 회귀 테스트 공용 도구 (표준 라이브러리만 사용).

실행 중인 스택을 대상으로 한다: lms-admin FE(nginx, /api 프록시) + lms-student + 공유 MariaDB.
환경 변수: LMS_BASE_URL(기본 http://localhost), LMS_STUDENT_URL(기본 http://localhost:8081),
           LMS_DB_CONTAINER(기본 lms-student-mariadb-1), DB_NAME/DB_USERNAME/DB_PASSWORD, LMS_PASSWORD(기본 123456).
"""
import json
import os
import subprocess
import time
import urllib.error
import urllib.request

BASE_URL = os.environ.get("LMS_BASE_URL", "http://localhost").rstrip("/")
STUDENT_URL = os.environ.get("LMS_STUDENT_URL", "http://localhost:8081").rstrip("/")
DB_CONTAINER = os.environ.get("LMS_DB_CONTAINER", "lms-student-mariadb-1")
DB_NAME = os.environ.get("DB_NAME", "kheng")
DB_USER = os.environ.get("DB_USERNAME", "kheng")
DB_PASS = os.environ.get("DB_PASSWORD", "kheng1234")
PASSWORD = os.environ.get("LMS_PASSWORD", "123456")

_tokens = {}


def request(method, url, body=None, token=None):
    """(HTTP 상태, JSON 본문 또는 None) 을 돌려준다. 4xx/5xx 도 예외 없이 상태로."""
    req = urllib.request.Request(url, method=method, data=None if body is None else json.dumps(body).encode("utf-8"))
    req.add_header("Content-Type", "application/json")
    if token:
        req.add_header("Authorization", "Bearer " + token)
    try:
        with urllib.request.urlopen(req, timeout=60) as r:
            status, raw = r.status, r.read().decode("utf-8")
    except urllib.error.HTTPError as e:
        status, raw = e.code, e.read().decode("utf-8", "replace")
    try:
        return status, json.loads(raw) if raw else None
    except ValueError:
        return status, raw


class Session:
    """운영 계정 하나로 로그인한 API 세션. 토큰은 계정별로 한 번만 발급받는다."""

    def __init__(self, userid):
        self.userid = userid
        if userid not in _tokens:
            status, body = request("POST", BASE_URL + "/api/auth/login", {"userid": userid, "userpw": PASSWORD})
            if status != 200:
                raise RuntimeError("로그인 실패 %s: %s %s (tools/seed/seed_demo.py 로 시드를 넣었는지 확인)" % (userid, status, body))
            _tokens[userid] = body["accessToken"]
        self.token = _tokens[userid]

    def call(self, method, path, body=None):
        return request(method, BASE_URL + path, body, self.token)

    def get(self, path):
        return self.call("GET", path)

    def post(self, path, body=None):
        return self.call("POST", path, body)

    def put(self, path, body=None):
        return self.call("PUT", path, body)

    def ok(self, method, path, body=None):
        """200 이 아니면 바로 실패시키고 본문만 돌려준다."""
        status, data = self.call(method, path, body)
        if status != 200:
            raise AssertionError("%s %s -> %s %s" % (method, path, status, data))
        return data


def anonymous(method, path, body=None):
    return request(method, BASE_URL + path, body)


def student_site(method, path, body=None):
    return request(method, STUDENT_URL + path, body)


def sql(statement, fetch=False):
    cmd = ["docker", "exec", "-i", DB_CONTAINER, "mysql", "-u" + DB_USER, "-p" + DB_PASS, DB_NAME, "--default-character-set=utf8mb4"]
    if fetch:
        cmd += ["-N", "-B"]
    p = subprocess.run(cmd, input=statement.encode("utf-8"), capture_output=True)
    if p.returncode != 0:
        raise RuntimeError("mysql: " + p.stderr.decode("utf-8", "replace"))
    return [line.split("\t") for line in p.stdout.decode("utf-8").splitlines()] if fetch else None


def wait_until(predicate, timeout=120, interval=3, what="조건"):
    """predicate() 가 참 값을 돌려줄 때까지 기다렸다가 그 값을 돌려준다."""
    deadline = time.time() + timeout
    while time.time() < deadline:
        v = predicate()
        if v:
            return v
        time.sleep(interval)
    raise AssertionError("%d초 안에 충족되지 않음: %s" % (timeout, what))
