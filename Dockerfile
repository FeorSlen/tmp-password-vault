FROM sbtscala/scala-sbt:eclipse-temurin-21.0.2_13_1.9.9_3.3.3 AS builder
WORKDIR /app

# Слой с зависимостями — кешируется пока не меняются build.sbt/plugins
COPY project/build.properties project/
COPY project/plugins.sbt       project/
COPY build.sbt                 .
RUN sbt update

COPY src/ src/
RUN sbt assembly

# ── runtime ──────────────────────────────────────────────────────────────────
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

COPY --from=builder /app/target/scala-3.3.3/password-vault.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
