#!/usr/bin/env bash
set -euo pipefail

# WSL + Docker MariaDB defaults
export DB_HOST="${DB_HOST:-127.0.0.1}"
export DB_PORT="${DB_PORT:-3306}"
export DB_NAME="${DB_NAME:-kheng}"
export DB_USER="${DB_USER:-kheng}"
export DB_PASSWORD="${DB_PASSWORD:-kheng1234}"

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"

wait_for_db() {
  local retries="${DB_WAIT_RETRIES:-30}"
  local delay="${DB_WAIT_DELAY_SEC:-2}"

  echo "Checking MariaDB availability at ${DB_HOST}:${DB_PORT} ..."
  for ((i=1; i<=retries; i++)); do
    if (echo > "/dev/tcp/${DB_HOST}/${DB_PORT}") >/dev/null 2>&1; then
      echo "MariaDB is reachable."
      return 0
    fi
    echo "[$i/$retries] waiting for MariaDB..."
    sleep "${delay}"
  done

  echo "Failed to connect to MariaDB at ${DB_HOST}:${DB_PORT}." >&2
  echo "Tip: make sure your Docker container publishes port 3306 (e.g. -p 3306:3306)." >&2
  exit 1
}

wait_for_db
exec "${SCRIPT_DIR}/run-tomcat.sh"
