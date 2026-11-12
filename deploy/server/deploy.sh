#!/usr/bin/env bash
set -Eeuo pipefail

cd "$(dirname "$0")/../.."

# Caddy joins this external network and proxies to the `fe` service by its
# stable network alias. Creating it is idempotent and safe on a new host.
docker network inspect lms-web >/dev/null 2>&1 || docker network create lms-web

docker compose -f docker-compose.yaml -f deploy/server/compose.yaml pull --ignore-buildable
docker compose -f docker-compose.yaml -f deploy/server/compose.yaml up -d --build --wait --remove-orphans
docker compose -f docker-compose.yaml -f deploy/server/compose.yaml ps
