
# Stage 1: Build mit Maven
FROM maven:3.9-eclipse-temurin-25 AS build
WORKDIR /workspace

COPY pom.xml .
RUN mvn -B dependency:go-offline

COPY src ./src
RUN mvn -B -DskipTests -Dexec.skip=true package

# Stage 2: Schlankes Runtime-Image
FROM eclipse-temurin:25-jre-alpine
WORKDIR /app

COPY --from=build /workspace/target/*.jar /app/app.jar

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
