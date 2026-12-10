# syntax=docker/dockerfile:1
# Build: docker compose build frontend  (contexto = raíz del repo)
# Compila la SPA de Angular hace de proxy /api/* hacia los backends.

# ---- build ----
FROM node:24-bookworm-slim AS build
# Java para openapi-generator-cli (npm run build -> prebuild -> generate:api)
RUN apt-get update \
    && apt-get install -y --no-install-recommends openjdk-17-jre-headless \
    && rm -rf /var/lib/apt/lists/*
WORKDIR /workspace
# Contratos OpenAPI: openapitools.json los lee en ../openApi
COPY openApi/ openApi/
COPY frontend/package.json frontend/package-lock.json frontend/
RUN --mount=type=cache,target=/root/.npm npm --prefix frontend ci --no-audit --no-fund
COPY frontend/ frontend/
WORKDIR /workspace/frontend
RUN npm run build

# ---- runtime ----
FROM nginx:1.27-alpine
# La imagen oficial aplica envsubst a /etc/nginx/templates/*.template al arrancar
# (USERS_HOST, BILLS_PORT, ... llegan desde docker-compose) y genera conf.d/default.conf
COPY frontend/nginx/default.conf.template /etc/nginx/templates/default.conf.template
COPY --from=build /workspace/frontend/dist/frontend-simple/browser/ /usr/share/nginx/html/
EXPOSE 80
