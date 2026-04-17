# Multi-stage build: compile and package as executable JAR, then run it
FROM maven:3.9.9-eclipse-temurin-17 AS build
WORKDIR /workspace
COPY pom.xml .
# Download dependencies first (layer cache)
RUN mvn -B -DskipTests dependency:go-offline
COPY src ./src
RUN mvn -B -DskipTests package

# Runtime image: Java 17 + Korean fonts for server-side rendering
FROM eclipse-temurin:17-jre
ENV TZ=Asia/Seoul
# Install Korean font (Nanum) so server-side image/PDF generation renders Korean correctly
RUN apt-get update -qq && \
    apt-get install -y --no-install-recommends fonts-nanum && \
    fc-cache -fv && \
    rm -rf /var/lib/apt/lists/*
WORKDIR /app
COPY --from=build /workspace/target/khadmin-1.0.jar app.jar
EXPOSE 8080
# Run as executable JAR (embedded Tomcat 11 inside)
ENTRYPOINT ["java", "-Djava.security.egd=file:/dev/./urandom", "-jar", "app.jar"]