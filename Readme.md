# khadmin

Spring MVC + MyBatis 기반의 Java 웹 애플리케이션입니다. WAR 패키징 후 Tomcat에 배포하여 실행합니다.

## 기술 스택

### Backend
- Java 8 (컴파일 타겟) / Java 17(개발 환경 권장)
- Spring Framework 4.3.x (`spring-webmvc`, `spring-tx`, `spring-orm`)
- MyBatis 3.x + mybatis-spring
- Apache Commons DBCP2 (DB 커넥션 풀)

### Database
- MariaDB (JDBC Driver: `org.mariadb.jdbc:mariadb-java-client`)
- 초기 데이터 스크립트: `db.sql`

### Build / Deploy
- Maven (`mvn package`) 
- WAR 배포 (`target/khadmin-1.0.war`)
- Apache Tomcat 9 (저장소에 `tomcat/` 포함)

### Frontend
- JSP / JSTL
- 정적 리소스: CSS, JS, 이미지 (`src/main/webapp`)
- 한글 폰트: [Pretendard](https://github.com/orioncactus/pretendard) (CDN) — 인터넷 연결 환경에서 한글이 깔끔하게 표시됩니다.

---

## 테스트 계정 (로그인 화면 캡처)

### 로그인 화면

![로그인 화면](https://github.com/user-attachments/assets/0b6bf2f3-8f87-4ba5-939a-056547e1beef)

### admin@test.com 로그인 (역할: SA — 슈퍼관리자)

| 계정 | 비밀번호 | 역할 |
|------|---------|------|
| `admin@test.com` | `123456` | SA (슈퍼관리자) |
| `test1@test.com` | `123456` | SB (강사) |

**admin@test.com [SA] 대시보드**

![admin 대시보드](https://github.com/user-attachments/assets/9249152a-0bca-4ee6-ab75-82d0f4539410)

**test1@test.com [SB] 대시보드**

![test1 대시보드](https://github.com/user-attachments/assets/73843539-128e-4884-a996-d33f7cc3c2fd)

---

## 프로젝트 구조

- `src/main/java` : Java 소스
- `src/main/webapp` : JSP, 정적 파일, `WEB-INF` 설정
- `src/main/webapp/WEB-INF/applicationContext.xml` : DB / MyBatis / 트랜잭션 설정
- `db.sql` : MariaDB 초기 스키마/데이터
- `scripts/run-tomcat.sh` : Maven 빌드 + Tomcat 실행 스크립트
- `tomcat/` : 실행 가능한 Tomcat 바이너리

---

## Tomcat 실행 전 체크 포인트

### 1) DB 연결 설정
`applicationContext.xml`에서 DB 접속 정보를 시스템 프로퍼티로 주입받도록 구성되어 있습니다.

기본값:
- host: `127.0.0.1`
- port: `3306`
- db: `kheng`
- user: `root`
- password: `123456`

필요 시 아래 환경 변수로 오버라이드 가능:
- `DB_HOST`
- `DB_PORT`
- `DB_NAME`
- `DB_USER`
- `DB_PASSWORD`

### 2) WAR 빌드 확인
```bash
mvn -DskipTests package
```

### 3) Tomcat 배포 확인
`target/khadmin-1.0.war`를 `tomcat/webapps/ROOT.war`로 배포하면 루트 컨텍스트(`/`)로 실행됩니다.

---

## 로컬에서 실행

### MariaDB 준비 (예시)
```bash
docker run --name khadmin-db -e MARIADB_ROOT_PASSWORD=123456 -e MARIADB_DATABASE=kheng -e MARIADB_USER=kheng -e MARIADB_PASSWORD=kheng1234 -p 3306:3306 -d mariadb:10.6
```

### 앱 실행
```bash
# WSL + Docker MariaDB 사용 시 (기본값: kheng/kheng1234)
./scripts/run-tomcat-wsl-docker.sh

# 또는 기존 실행 스크립트 사용
./scripts/run-tomcat.sh
```

브라우저에서 `http://localhost:8080` 접속.

---

## GitHub Codespaces에서 바로 실행

이 저장소에는 Codespaces 실행을 위한 설정이 포함되어 있습니다.

- `.devcontainer/devcontainer.json`
- `.devcontainer/docker-compose.yml`

동작 방식:
1. Codespace 생성 시 `app`(Java 개발 컨테이너) + `db`(MariaDB) 서비스가 함께 뜹니다.
2. `app` 개발 컨테이너 빌드 시 Maven을 설치하고, `postCreateCommand`에서 Maven 패키징을 1회 수행합니다.
3. 터미널에서 아래 명령만 실행하면 Tomcat이 구동됩니다.

```bash
./scripts/run-tomcat.sh
```

Tomcat 실행 후 `Ports` 탭의 `8080` 포트를 열어 웹 앱에 접속하세요.

---

## 참고
- DB 컨테이너는 최초 기동 시 `db.sql`을 자동으로 실행합니다.
- DB 호스트는 Codespaces 환경에서 자동으로 `db`를 사용하도록 설정되어 있습니다.
- `db.sql`의 개인정보(이름, 연락처, 이메일 등)는 모두 가상 데이터로 대체되어 있습니다.


- `src/main/java` : Java 소스
- `src/main/webapp` : JSP, 정적 파일, `WEB-INF` 설정
- `src/main/webapp/WEB-INF/applicationContext.xml` : DB / MyBatis / 트랜잭션 설정
- `db.sql` : MariaDB 초기 스키마/데이터
- `scripts/run-tomcat.sh` : Maven 빌드 + Tomcat 실행 스크립트
- `tomcat/` : 실행 가능한 Tomcat 바이너리

---

## Tomcat 실행 전 체크 포인트

### 1) DB 연결 설정
`applicationContext.xml`에서 DB 접속 정보를 시스템 프로퍼티로 주입받도록 구성되어 있습니다.

기본값:
- host: `127.0.0.1`
- port: `3306`
- db: `kheng`
- user: `root`
- password: `123456`

필요 시 아래 환경 변수로 오버라이드 가능:
- `DB_HOST`
- `DB_PORT`
- `DB_NAME`
- `DB_USER`
- `DB_PASSWORD`

### 2) WAR 빌드 확인
```bash
mvn -DskipTests package
```

### 3) Tomcat 배포 확인
`target/khadmin-1.0.war`를 `tomcat/webapps/ROOT.war`로 배포하면 루트 컨텍스트(`/`)로 실행됩니다.

---

## 로컬에서 실행

### MariaDB 준비 (예시)
```bash
docker run --name khadmin-db -e MARIADB_ROOT_PASSWORD=123456 -e MARIADB_DATABASE=kheng -e MARIADB_USER=kheng -e MARIADB_PASSWORD=kheng1234 -p 3306:3306 -d mariadb:10.6
```

### 앱 실행
```bash
# WSL + Docker MariaDB 사용 시 (기본값: kheng/kheng1234)
./scripts/run-tomcat-wsl-docker.sh

# 또는 기존 실행 스크립트 사용
./scripts/run-tomcat.sh
```

브라우저에서 `http://localhost:8080` 접속.

---

## GitHub Codespaces에서 바로 실행

이 저장소에는 Codespaces 실행을 위한 설정이 포함되어 있습니다.

- `.devcontainer/devcontainer.json`
- `.devcontainer/docker-compose.yml`

동작 방식:
1. Codespace 생성 시 `app`(Java 개발 컨테이너) + `db`(MariaDB) 서비스가 함께 뜹니다.
2. `app` 개발 컨테이너 빌드 시 Maven을 설치하고, `postCreateCommand`에서 Maven 패키징을 1회 수행합니다.
3. 터미널에서 아래 명령만 실행하면 Tomcat이 구동됩니다.

```bash
./scripts/run-tomcat.sh
```

Tomcat 실행 후 `Ports` 탭의 `8080` 포트를 열어 웹 앱에 접속하세요.

---

## 참고
- DB 컨테이너는 최초 기동 시 `db.sql`을 자동으로 실행합니다.
- DB 호스트는 Codespaces 환경에서 자동으로 `db`를 사용하도록 설정되어 있습니다.
