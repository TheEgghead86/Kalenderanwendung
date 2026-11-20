# Stage 1: Build mit Maven
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /workspace

COPY pom.xml .
RUN mvn -B dependency:go-offline

COPY src ./src
RUN mvn -B clean package

# Stage 2: Schlankes Runtime-Image
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

# Passe den JAR-Namen an dein Projekt an (z. B. target/kaw-cli-1.0.0.jar)
COPY --from=build /workspace/target/*.jar /app/app.jar

ENTRYPOINT ["java", "-jar", "/app/app.jar"]