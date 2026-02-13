# Multi-stage build to produce the WAR and run it on Tomcat
FROM maven:3.9.6-eclipse-temurin-8 AS build
WORKDIR /workspace
COPY pom.xml .
COPY src ./src
RUN mvn -B -DskipTests package

FROM tomcat:9.0-jdk8-temurin
ENV TZ=Asia/Seoul \
    CATALINA_OPTS="-Djava.security.egd=file:/dev/./urandom"
COPY --from=build /workspace/target/nurse-1.0.war /usr/local/tomcat/webapps/ROOT.war
EXPOSE 8080
CMD ["catalina.sh", "run"]