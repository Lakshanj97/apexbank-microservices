# syntax=docker/dockerfile:1
# The pipeline builds and tests the JAR once, then copies it in so this image holds only a JRE and the app.
FROM eclipse-temurin:17-jre-alpine
ARG SERVICE
RUN addgroup -S -g 10001 app && adduser -S -D -H -u 10001 -G app -s /sbin/nologin app
WORKDIR /app
COPY --chown=10001:10001 ${SERVICE}/target/app.jar /app/app.jar
USER 10001
EXPOSE 8080
HEALTHCHECK --interval=30s --timeout=5s --start-period=60s --retries=3 \
  CMD wget -q -O /dev/null http://localhost:8080/actuator/health || exit 1
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "/app/app.jar"]
