# ArcheoNoteX Backend

**English** | [Polski](README.pl.md)

[![CI](https://github.com/DoriXon55/archeonotex-backend/actions/workflows/ci.yml/badge.svg)](https://github.com/DoriXon55/archeonotex-backend/actions/workflows/ci.yml)
[![License: AGPL-3.0-or-later](https://img.shields.io/badge/license-AGPL--3.0--or--later-blue)](LICENSE)

REST server for [ArcheoNoteX](https://github.com/DoriXon55/archeonotex-mobile), an offline-first field documentation app for archaeologists. The server signs users in with Google, issues its own tokens and synchronizes project data between the phone and PostgreSQL.

## Thesis context

The project was created as part of the engineering thesis *“[THESIS TITLE]”* at [UNIVERSITY], [YEAR], supervised by [SUPERVISOR].

## Features

- **Sign in with Google** – the app sends a Google ID token. The server checks its signature, expiry, audience and verified e-mail.
- **Own tokens** – a short-lived JWT access token (15 minutes) and a refresh token (30 days). Refresh tokens are single-use, rotated on every refresh and stored only as SHA-256 hashes.
- **Synchronisation** – the app pushes its queued changes and pulls changes made elsewhere.
- **Closed testing** – an optional allowlist of e-mail addresses (`ALLOWED_EMAILS`) limits who can sign in.
- **Database migrations** – Flyway manages the schema. Hibernate only validates it.
- **Monitoring** – Actuator health and Prometheus metrics on a separate management port (8081).
- **Container** – multi-stage Docker image running as a non-root user.

## Architecture

```mermaid
flowchart LR
    App["Mobile app"] -- "POST /auth/google" --> Auth["auth"]
    Auth -- "verify ID token" --> Keys["Google public keys"]
    Auth -- "access JWT + refresh token" --> App
    App -- "Bearer JWT: /sync/push, /sync/pull" --> Sync["sync"]
    Auth --> PG[("PostgreSQL")]
    Sync --> PG
```

Code is grouped by feature, for example `auth`, `sync`, `user` and `common`. Each feature package contains only the layers it needs, such as controllers, services, repositories and DTOs. Spring Security works statelessly: everything outside `/auth/**` requires a valid access token.

## Main endpoints

| Method | Path | Description |
| --- | --- | --- |
| POST | `/auth/google` | Sign in with a Google ID token |
| POST | `/auth/refresh` | Exchange a refresh token for a new token pair |
| POST | `/auth/logout` | Revoke a refresh token |
| POST | `/sync/push` | Send local changes from the app |
| POST | `/sync/pull` | Fetch changes since the last synchronisation |

## Tech stack

| Area | Technology |
| --- | --- |
| Language and runtime | Kotlin, Java 21 |
| Framework | Spring Boot 4, Spring Security, Spring Data JPA |
| Database | PostgreSQL 18, Flyway |
| Authentication | Google ID token verification, JWT (HS256) |
| Tests | JUnit 5, MockK |
| Delivery | Docker, GitHub Actions, GitHub Container Registry |

## Configuration

All configuration comes from environment variables. Secrets are never stored in the repository or in the image.

| Variable | Required | Description |
| --- | --- | --- |
| `DB_URL` | no | JDBC URL, default `jdbc:postgresql://localhost:5432/archeonotex` |
| `DB_USERNAME` | yes | Database user |
| `DB_PASSWORD` | yes | Database password |
| `GOOGLE_CLIENT_ID` | yes | OAuth **Web** client ID, the same one the app uses |
| `JWT_SECRET` | yes | Random key for signing access tokens, at least 32 bytes |
| `ALLOWED_EMAILS` | no | Comma-separated e-mail addresses allowed to sign in. Empty means everyone |
| `SPRING_PROFILES_ACTIVE` | no | Spring profile, default `local` |
| `SERVER_PORT` | no | API port, default `8080` |

## Running locally

Requirements: Docker, or JDK 21 and PostgreSQL.

### With Docker Compose

```bash
cp .env.example .env
docker compose up --build
```

Fill in `.env` first. The API is available at `http://localhost:8080`. To start Prometheus as well, add `--profile monitoring`.

### With Gradle

```bash
docker compose up -d db
./gradlew bootRun
```

Set the variables from the table above in your shell or IDE run configuration.

## Tests and CI

```bash
./gradlew test
```

The tests start the Spring context, so they need PostgreSQL and the variables above.

GitHub Actions runs the build and tests against PostgreSQL 18 and checks that the Docker image builds, on every push to `main` and on every pull request. Dependabot opens weekly pull requests with updates for Gradle, Docker base images and GitHub Actions.

## Releases and deployment

Pushing a tag such as `v1.0.0` runs CI and publishes the image to GitHub Container Registry:

```bash
git tag v1.0.0
git push origin v1.0.0
```

The image is tagged `1.0.0`, `1.0`, `latest` and with the commit SHA. To deploy a version to Azure Container Apps:

```bash
az containerapp update --name <app-name> --resource-group <resource-group> --image ghcr.io/DoriXon55/archeonotex-backend:1.0.0
```

Pass the database password, `JWT_SECRET` and `GOOGLE_CLIENT_ID` as Container Apps secrets or environment variables.

## Security

Please do not report security problems in public issues. Write to archeonotex@gmail.com instead.

## License

Copyright (C) 2026 DoriXon55

This program is free software: you can redistribute it and/or modify it under the terms of the GNU Affero General Public License as published by the Free Software Foundation, either version 3 of the License, or (at your option) any later version. If you run a modified version on a server, its users must be able to get its source code. See [LICENSE](LICENSE).

The license covers the source code. It does not grant the right to use the ArcheoNoteX name or logo to identify other products.

## Author

DoriXon55 · archeonotex@gmail.com
