#!/usr/bin/env bash
set -euo pipefail

DB_HOST="${DB_HOST:-127.0.0.1}"
DB_PORT="${DB_PORT:-3306}"
DB_NAME="${DB_NAME:-kheng}"
DB_USER="${DB_USER:-root}"
DB_PASSWORD="${DB_PASSWORD:-123456}"

if command -v mvn >/dev/null 2>&1; then
  MVN_CMD="mvn"
else
  echo "Error: Maven (mvn) is not installed. In Codespaces, rebuild the devcontainer to apply Maven installation." >&2
  exit 1
fi

"${MVN_CMD}" -DskipTests package

rm -rf tomcat/webapps/ROOT tomcat/webapps/ROOT.war
cp target/khadmin-1.0.war tomcat/webapps/ROOT.war

export CATALINA_OPTS="${CATALINA_OPTS:-} -Ddb.host=${DB_HOST} -Ddb.port=${DB_PORT} -Ddb.name=${DB_NAME} -Ddb.user=${DB_USER} -Ddb.password=${DB_PASSWORD}"

exec tomcat/bin/catalina.sh run
