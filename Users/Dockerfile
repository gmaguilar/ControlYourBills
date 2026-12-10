# syntax=docker/dockerfile:1
# Build: docker compose -f Users/docker-compose.app.yml build  (contexto = raíz del repo)
# Levanta solo la aplicación de Users, sin la base de datos ni otros servicios. 

# ---- build ----
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /workspace
# Contratos OpenAPI: el pom.xml los lee en ${project.basedir}/../openApi
COPY openApi/ openApi/
COPY Users/pom.xml Users/pom.xml
RUN --mount=type=cache,target=/root/.m2 mvn -f Users/pom.xml -B -q dependency:go-offline || true
COPY Users/src Users/src
RUN --mount=type=cache,target=/root/.m2 mvn -f Users/pom.xml -B -DskipTests package

# ---- runtime ----
FROM eclipse-temurin:21-jre
# curl para el healthcheck (se instala solo si la imagen no lo trae)
RUN command -v curl >/dev/null 2>&1 || (apt-get update \
    && apt-get install -y --no-install-recommends curl \
    && rm -rf /var/lib/apt/lists/*)
RUN groupadd --system app && useradd --system --gid app --no-create-home app
WORKDIR /app
COPY --from=build /workspace/Users/target/users-service-1.0.0.jar app.jar
USER app
EXPOSE 8084
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=75 -XX:+ExitOnOutOfMemoryError"
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
