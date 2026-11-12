#!/usr/bin/env bash
set -Eeuo pipefail

admin_dir="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"
student_dir="$(cd "$admin_dir/../lms-student" && pwd)"

(
  cd "$student_dir"
  docker compose up -d --build --wait --remove-orphans
)

(
  cd "$admin_dir"
  FE_PORT="${FE_PORT:-18080}" docker compose up -d --build --wait --remove-orphans
)
