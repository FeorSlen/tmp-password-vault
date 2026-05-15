FROM eclipse-temurin:21-jdk-jammy AS builder
ARG SBT_VERSION=1.9.9

RUN apt-get update && \
    apt-get install -y --no-install-recommends curl && \
    rm -rf /var/lib/apt/lists/* && \
    curl -fsSL "https://github.com/sbt/sbt/releases/download/v${SBT_VERSION}/sbt-${SBT_VERSION}.tgz" \
      | tar -xz -C /usr/local
ENV PATH="/usr/local/sbt/bin:${PATH}"

WORKDIR /app

# Слой зависимостей — кешируется, пока build.sbt и plugins не меняются
COPY project/build.properties project/
COPY project/plugins.sbt       project/
COPY build.sbt                 .
RUN sbt update

COPY src/ src/
RUN sbt assembly

# ── runtime ──────────────────────────────────────────────────────────────────
FROM eclipse-temurin:21-jre-jammy
WORKDIR /app

COPY --from=builder /app/target/scala-3.3.3/password-vault.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
