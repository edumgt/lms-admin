#!/usr/bin/env bash
set -Eeuo pipefail

cd "$(dirname "$0")/../.."

# Caddy joins this external network and proxies to the `fe` service by its
# stable network alias. Creating it is idempotent and safe on a new host.
docker network inspect lms-web >/dev/null 2>&1 || docker network create lms-web

docker compose pull --ignore-buildable
docker compose up -d --build --remove-orphans
docker compose ps
