# syntax=docker/dockerfile:1
# Build: docker compose -f Bills/docker-compose.app.yml build  (contexto = raíz del repo)
# Levanta solo la aplicación de Bills, sin la base de datos ni otros servicios.

# ---- build ----
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /workspace
# Contratos OpenAPI: el pom.xml los lee en ${project.basedir}/../openApi
COPY openApi/ openApi/
COPY Bills/pom.xml Bills/pom.xml
RUN --mount=type=cache,target=/root/.m2 mvn -f Bills/pom.xml -B -q dependency:go-offline || true
COPY Bills/src Bills/src
RUN --mount=type=cache,target=/root/.m2 mvn -f Bills/pom.xml -B -DskipTests package

# ---- runtime ----
FROM eclipse-temurin:21-jre

# curl para el healthcheck de docker
RUN command -v curl >/dev/null 2>&1 || (apt-get update \
    && apt-get install -y --no-install-recommends curl \
    && rm -rf /var/lib/apt/lists/*)
RUN groupadd --system app && useradd --system --gid app --no-create-home app
WORKDIR /app
COPY --from=build /workspace/Bills/target/bills-service-1.0.0.jar app.jar
USER app
EXPOSE 8082
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=75 -XX:+ExitOnOutOfMemoryError"
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
