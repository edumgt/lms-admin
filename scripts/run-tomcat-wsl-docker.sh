#!/usr/bin/env bash
set -euo pipefail

# ------------------------------------------------------------
# WSL + Docker MariaDB defaults
# ------------------------------------------------------------
export DB_HOST="${DB_HOST:-127.0.0.1}"
export DB_PORT="${DB_PORT:-3306}"
export DB_NAME="${DB_NAME:-kheng}"
export DB_USER="${DB_USER:-kheng}"
export DB_PASSWORD="${DB_PASSWORD:-kheng1234}"

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(cd "${SCRIPT_DIR}/.." && pwd)"

# 상위 폴더의 db.sql
export DB_INIT_SQL="${DB_INIT_SQL:-${PROJECT_ROOT}/db.sql}"

# 초기화 실행 여부 (1=실행, 0=스킵)
export DB_INIT_ENABLED="${DB_INIT_ENABLED:-1}"

# db.sql 실행할 때 사용할 계정(기본은 DB_USER)
# 만약 db.sql에 CREATE USER / GRANT 같은 게 있으면 root로 바꾸세요:
# DB_INIT_USER=root DB_INIT_PASSWORD=123456 ...
export DB_INIT_USER="${DB_INIT_USER:-${DB_USER}}"
export DB_INIT_PASSWORD="${DB_INIT_PASSWORD:-${DB_PASSWORD}}"

# compose 서비스명(일반적으로 mariadb)
export DB_SERVICE_NAME="${DB_SERVICE_NAME:-mariadb}"

# ------------------------------------------------------------
# Helpers
# ------------------------------------------------------------
die() { echo "[ERROR] $*" >&2; exit 1; }

require_docker() {
  command -v docker >/dev/null 2>&1 || die "docker is required but not installed."
  docker info >/dev/null 2>&1 || die "docker daemon is not reachable. (Docker Desktop / dockerd 상태 확인)"
}

find_compose_file() {
  local candidates=(
    "${PROJECT_ROOT}/docker-compose.yml"
    "${PROJECT_ROOT}/docker-compose.yaml"
    "${SCRIPT_DIR}/docker-compose.yml"
    "${SCRIPT_DIR}/docker-compose.yaml"
  )
  for f in "${candidates[@]}"; do
    if [[ -f "$f" ]]; then
      echo "$f"
      return 0
    fi
  done
  return 1
}

docker_compose_cmd() {
  if docker compose version >/dev/null 2>&1; then
    echo "docker compose"
  elif command -v docker-compose >/dev/null 2>&1; then
    echo "docker-compose"
  else
    return 1
  fi
}

# MariaDB 컨테이너 찾기 (name에 mariadb 포함 우선, 없으면 image가 mariadb인 컨테이너)
find_mariadb_container_id() {
  local cid=""
  cid="$(docker ps -aq --filter "name=mariadb" | head -n 1 || true)"
  if [[ -z "$cid" ]]; then
    cid="$(docker ps -aq --filter "ancestor=mariadb" | head -n 1 || true)"
  fi
  echo "$cid"
}

ensure_mariadb_container_running() {
  require_docker

  local cid
  cid="$(find_mariadb_container_id)"

  if [[ -z "$cid" ]]; then
    # 컨테이너가 없으면 compose로 올린다
    local compose_file
    compose_file="$(find_compose_file || true)"
    [[ -n "$compose_file" ]] || die "MariaDB container not found and docker-compose file not found under ${PROJECT_ROOT} or ${SCRIPT_DIR}."

    local dc
    dc="$(docker_compose_cmd || true)"
    [[ -n "$dc" ]] || die "docker compose / docker-compose not found."

    echo "MariaDB container not found. Starting via compose (${DB_SERVICE_NAME})..."
    (cd "$(dirname "$compose_file")" && $dc -f "$compose_file" up -d "${DB_SERVICE_NAME}")

    cid="$(find_mariadb_container_id)"
    [[ -n "$cid" ]] || die "Failed to start MariaDB container via compose."
  else
    # 컨테이너는 있는데 stopped면 start
    local running
    running="$(docker inspect -f '{{.State.Running}}' "$cid" 2>/dev/null || echo "false")"
    if [[ "$running" != "true" ]]; then
      echo "MariaDB container exists but not running. Starting: $cid"
      docker start "$cid" >/dev/null
    fi
  fi

  echo "$cid"
}

wait_for_db_in_container() {
  local cid="$1"
  local retries="${DB_WAIT_RETRIES:-30}"
  local delay="${DB_WAIT_DELAY_SEC:-2}"

  echo "Checking MariaDB readiness inside container ($cid) ..."
  for ((i=1; i<=retries; i++)); do
    # mysqladmin or mariadb-admin 둘 중 하나 존재
    if docker exec "$cid" sh -lc 'command -v mariadb-admin >/dev/null 2>&1 || command -v mysqladmin >/dev/null 2>&1' >/dev/null 2>&1; then
      if docker exec -e MYSQL_PWD="${DB_INIT_PASSWORD}" "$cid" sh -lc \
        'if command -v mariadb-admin >/dev/null 2>&1; then
            mariadb-admin ping -h 127.0.0.1 -u "'"${DB_INIT_USER}"'" --silent;
         else
            mysqladmin ping -h 127.0.0.1 -u "'"${DB_INIT_USER}"'" --silent;
         fi' >/dev/null 2>&1; then
        echo "MariaDB is ready (container)."
        return 0
      fi
    fi

    echo "[$i/$retries] waiting for MariaDB (container)..."
    sleep "${delay}"
  done

  die "MariaDB did not become ready in container."
}

wait_for_db_tcp() {
  local retries="${DB_WAIT_RETRIES:-30}"
  local delay="${DB_WAIT_DELAY_SEC:-2}"

  echo "Checking MariaDB TCP availability at ${DB_HOST}:${DB_PORT} ..."
  for ((i=1; i<=retries; i++)); do
    if (echo > "/dev/tcp/${DB_HOST}/${DB_PORT}") >/dev/null 2>&1; then
      echo "MariaDB TCP is reachable."
      return 0
    fi
    echo "[$i/$retries] waiting for MariaDB TCP..."
    sleep "${delay}"
  done

  echo "[WARN] MariaDB TCP not reachable at ${DB_HOST}:${DB_PORT}." >&2
  echo "      If Tomcat connects via TCP, ensure container publishes 3306 (e.g. ports: - \"3306:3306\")." >&2
  # 여기서 죽일지 계속 갈지는 선택사항인데, 요구사항이 "접속 확인"이므로 실패 처리
  exit 1
}

apply_db_sql_in_container() {
  local cid="$1"

  if [[ "${DB_INIT_ENABLED}" != "1" ]]; then
    echo "DB init disabled (DB_INIT_ENABLED=${DB_INIT_ENABLED}). Skipping db.sql."
    return 0
  fi

  [[ -f "${DB_INIT_SQL}" ]] || die "db.sql not found: ${DB_INIT_SQL}"

  echo "Applying db.sql inside container..."
  echo "  SQL: ${DB_INIT_SQL}"
  echo "  DB : ${DB_NAME}"
  echo "  User: ${DB_INIT_USER}"

  # 컨테이너 내부에서 SQL 실행 (로컬 mysql client 설치 불필요)
  docker exec -i -e MYSQL_PWD="${DB_INIT_PASSWORD}" "$cid" sh -lc \
    'command -v mariadb >/dev/null 2>&1 || command -v mysql >/dev/null 2>&1' \
    >/dev/null 2>&1 || die "No mariadb/mysql client inside container (unexpected for mariadb image)."

  # mariadb 명령 우선, 없으면 mysql
  if docker exec "$cid" sh -lc 'command -v mariadb >/dev/null 2>&1' >/dev/null 2>&1; then
    docker exec -i -e MYSQL_PWD="${DB_INIT_PASSWORD}" "$cid" sh -lc \
      'mariadb -h 127.0.0.1 -u "'"${DB_INIT_USER}"'" "'"${DB_NAME}"'"' \
      < "${DB_INIT_SQL}"
  else
    docker exec -i -e MYSQL_PWD="${DB_INIT_PASSWORD}" "$cid" sh -lc \
      'mysql -h 127.0.0.1 -u "'"${DB_INIT_USER}"'" "'"${DB_NAME}"'"' \
      < "${DB_INIT_SQL}"
  fi

  echo "db.sql applied."
}

# ------------------------------------------------------------
# Main
# ------------------------------------------------------------
CID="$(ensure_mariadb_container_running)"
wait_for_db_in_container "$CID"
wait_for_db_tcp
apply_db_sql_in_container "$CID"

exec "${SCRIPT_DIR}/run-tomcat.sh"
