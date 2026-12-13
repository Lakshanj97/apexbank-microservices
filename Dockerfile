# syntax=docker/dockerfile:1
# One multi-stage Dockerfile for both services. Build with:
#   docker build --build-arg SERVICE=loan-service    -t loan-service .
#   docker build --build-arg SERVICE=payment-service -t payment-service .

# ---------- Stage 1: build ----------
FROM maven:3.9-eclipse-temurin-17 AS build
ARG SERVICE
WORKDIR /build
# Layer caching: dependencies are resolved before the source is copied.
COPY pom.xml ./
COPY loan-service/pom.xml loan-service/
COPY payment-service/pom.xml payment-service/
RUN mvn -B -q -pl ${SERVICE} -am dependency:go-offline
COPY loan-service/src loan-service/src
COPY payment-service/src payment-service/src
# Tests already ran in the pipeline's build job.
RUN mvn -B -q -pl ${SERVICE} -am package -DskipTests && cp ${SERVICE}/target/app.jar /build/app.jar

# ---------- Stage 2: runtime ----------
FROM eclipse-temurin:17-jre-alpine
RUN addgroup -S -g 10001 app \
 && adduser -S -D -H -u 10001 -G app -s /sbin/nologin app
WORKDIR /app
COPY --from=build --chown=10001:10001 /build/app.jar /app/app.jar
USER 10001
EXPOSE 8080
HEALTHCHECK --interval=30s --timeout=5s --start-period=60s --retries=3 \
  CMD wget -q -O /dev/null http://localhost:8080/actuator/health || exit 1
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "/app/app.jar"]
