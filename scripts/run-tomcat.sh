#!/usr/bin/env bash
set -euo pipefail

DB_HOST="${DB_HOST:-127.0.0.1}"
DB_PORT="${DB_PORT:-3306}"
DB_NAME="${DB_NAME:-kheng}"
DB_USER="${DB_USER:-kheng}"
DB_PASSWORD="${DB_PASSWORD:-kheng1234}"

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
REPO_ROOT="$(cd "${SCRIPT_DIR}/.." && pwd)"
CACHE_DIR="${REPO_ROOT}/.cache"
MAVEN_VERSION="3.9.9"
MAVEN_DIST_DIR="${CACHE_DIR}/apache-maven-${MAVEN_VERSION}"

ensure_maven() {
  if command -v mvn >/dev/null 2>&1; then
    echo "mvn"
    return 0
  fi

  local mvn_local="${MAVEN_DIST_DIR}/bin/mvn"
  if [[ -x "${mvn_local}" ]]; then
    echo "${mvn_local}"
    return 0
  fi

  mkdir -p "${CACHE_DIR}"

  local archive="${CACHE_DIR}/apache-maven-${MAVEN_VERSION}-bin.tar.gz"
  local url="https://archive.apache.org/dist/maven/maven-3/${MAVEN_VERSION}/binaries/apache-maven-${MAVEN_VERSION}-bin.tar.gz"

  echo "Maven (mvn) not found. Downloading Apache Maven ${MAVEN_VERSION}..."
  curl -fsSL "${url}" -o "${archive}"
  tar -xzf "${archive}" -C "${CACHE_DIR}"

  if [[ ! -x "${mvn_local}" ]]; then
    echo "Error: Failed to prepare local Maven at ${mvn_local}." >&2
    exit 1
  fi

  echo "${mvn_local}"
}

MVN_CMD="$(ensure_maven)"

"${MVN_CMD}" -f "${REPO_ROOT}/pom.xml" -DskipTests package

rm -rf "${REPO_ROOT}/tomcat/webapps/ROOT" "${REPO_ROOT}/tomcat/webapps/ROOT.war"
cp "${REPO_ROOT}/target/khadmin-1.0.war" "${REPO_ROOT}/tomcat/webapps/ROOT.war"

export CATALINA_OPTS="${CATALINA_OPTS:-} -Ddb.host=${DB_HOST} -Ddb.port=${DB_PORT} -Ddb.name=${DB_NAME} -Ddb.user=${DB_USER} -Ddb.password=${DB_PASSWORD}"

echo "Starting Tomcat with MariaDB ${DB_HOST}:${DB_PORT}/${DB_NAME} (user: ${DB_USER})"
exec "${REPO_ROOT}/tomcat/bin/catalina.sh" run
