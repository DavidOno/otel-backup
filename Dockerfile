# syntax=docker/dockerfile:1
# Builds one service of the Gradle build: docker build --build-arg SERVICE=order-service .
FROM eclipse-temurin:21-jdk AS build
WORKDIR /workspace
COPY . .
ARG SERVICE
RUN --mount=type=cache,target=/root/.gradle,sharing=locked \
    ./gradlew --no-daemon -q :${SERVICE}:bootJar \
    && cp ${SERVICE}/build/libs/${SERVICE}.jar /app.jar

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app.jar app.jar
ENTRYPOINT ["java", "-jar", "app.jar"]
