# ArcheoNoteX Backend

[English](README.md) | **Polski**

[![CI](https://github.com/DoriXon55/archeonotex-backend/actions/workflows/ci.yml/badge.svg)](https://github.com/DoriXon55/archeonotex-backend/actions/workflows/ci.yml)
[![Licencja: AGPL-3.0-or-later](https://img.shields.io/badge/license-AGPL--3.0--or--later-blue)](LICENSE)

Serwer REST dla [ArcheoNoteX](https://github.com/DoriXon55/archeonotex-mobile), aplikacji do dokumentacji terenowej dla archeologów działającej w trybie offline first. Serwer loguje użytkowników przez Google, wydaje własne tokeny i synchronizuje dane projektów między telefonem a PostgreSQL.


## Funkcje

- **Logowanie przez Google** – aplikacja wysyła token ID Google. Serwer sprawdza jego podpis, ważność, odbiorcę i potwierdzony adres e-mail.
- **Własne tokeny** – krótkotrwały token dostępu JWT (15 minut) i refresh token (30 dni). Refresh tokeny są jednorazowe, wymieniane przy każdym odświeżeniu i przechowywane tylko jako skróty SHA-256.
- **Synchronizacja** – aplikacja wysyła zmiany z kolejki i pobiera zmiany wprowadzone gdzie indziej.
- **Testy zamknięte** – opcjonalna lista dozwolonych adresów e-mail (`ALLOWED_EMAILS`) ogranicza, kto może się zalogować.
- **Migracje bazy** – schematem zarządza Flyway. Hibernate tylko go sprawdza.
- **Monitoring** – stan aplikacji (Actuator) i metryki Prometheusa na osobnym porcie zarządzania (8081).
- **Kontener** – wieloetapowy obraz Dockera uruchamiany bez uprawnień roota.

## Architektura

```mermaid
flowchart LR
    App["Aplikacja mobilna"] -- "POST /auth/google" --> Auth["auth"]
    Auth -- "weryfikacja tokenu ID" --> Keys["Klucze publiczne Google"]
    Auth -- "JWT dostępu + refresh token" --> App
    App -- "Bearer JWT: /sync/push, /sync/pull" --> Sync["sync"]
    Auth --> PG[("PostgreSQL")]
    Sync --> PG
```

Kod jest pogrupowany według funkcji, np. `auth`, `sync`, `user` i `common`. Każdy pakiet zawiera tylko potrzebne mu warstwy, np. kontrolery, serwisy, repozytoria i DTO. Spring Security działa bezstanowo: wszystko poza `/auth/**` wymaga ważnego tokenu dostępu.

## Główne endpointy

| Metoda | Ścieżka | Opis |
| --- | --- | --- |
| POST | `/auth/google` | Logowanie tokenem ID Google |
| POST | `/auth/refresh` | Wymiana refresh tokenu na nową parę tokenów |
| POST | `/auth/logout` | Unieważnienie refresh tokenu |
| POST | `/sync/push` | Wysłanie lokalnych zmian z aplikacji |
| POST | `/sync/pull` | Pobranie zmian od ostatniej synchronizacji |

## Technologie

| Obszar | Technologia |
| --- | --- |
| Język i środowisko | Kotlin, Java 21 |
| Framework | Spring Boot 4, Spring Security, Spring Data JPA |
| Baza danych | PostgreSQL 18, Flyway |
| Uwierzytelnianie | weryfikacja tokenów ID Google, JWT (HS256) |
| Testy | JUnit 5, MockK |
| Dostarczanie | Docker, GitHub Actions, GitHub Container Registry |

## Konfiguracja

Cała konfiguracja pochodzi ze zmiennych środowiskowych. Sekrety nigdy nie trafiają do repozytorium ani do obrazu.

| Zmienna | Wymagana | Opis |
| --- | --- | --- |
| `DB_URL` | nie | Adres JDBC, domyślnie `jdbc:postgresql://localhost:5432/archeonotex` |
| `DB_USERNAME` | tak | Użytkownik bazy |
| `DB_PASSWORD` | tak | Hasło do bazy |
| `GOOGLE_CLIENT_ID` | tak | Identyfikator klienta OAuth typu **Web**, ten sam co w aplikacji |
| `JWT_SECRET` | tak | Losowy klucz do podpisywania tokenów dostępu, co najmniej 32 bajty |
| `ALLOWED_EMAILS` | nie | Adresy e-mail oddzielone przecinkami, które mogą się logować. Pusta wartość oznacza wszystkich |
| `SPRING_PROFILES_ACTIVE` | nie | Profil Springa, domyślnie `local` |
| `SERVER_PORT` | nie | Port API, domyślnie `8080` |

## Uruchomienie lokalne

Wymagania: Docker albo JDK 21 i PostgreSQL.

### Przez Docker Compose

```bash
cp .env.example .env
docker compose up --build
```

Najpierw uzupełnij `.env`. API jest dostępne pod `http://localhost:8080`. Żeby uruchomić też Prometheusa, dodaj `--profile monitoring`.

### Przez Gradle

```bash
docker compose up -d db
./gradlew bootRun
```

Zmienne z tabeli powyżej ustaw w terminalu albo w konfiguracji uruchomieniowej IDE.

## Testy i CI

```bash
./gradlew test
```

Testy uruchamiają kontekst Springa, więc potrzebują PostgreSQL i zmiennych z tabeli powyżej.

GitHub Actions buduje projekt, uruchamia testy na PostgreSQL 18 i sprawdza, czy obraz Dockera się buduje, przy każdym pushu na `main` i przy każdym pull requeście. Dependabot co tydzień otwiera pull requesty z aktualizacjami Gradle, obrazów bazowych Dockera i GitHub Actions.

## Wydania i wdrożenie

Wypchnięcie taga, np. `v1.0.0`, uruchamia CI i publikuje obraz w GitHub Container Registry:

```bash
git tag v1.0.0
git push origin v1.0.0
```

Obraz dostaje tagi `1.0.0`, `1.0`, `latest` i skrót commita. Wdrożenie wersji na Azure Container Apps:

```bash
az containerapp update --name <nazwa-aplikacji> --resource-group <grupa-zasobow> --image ghcr.io/DoriXo55/archeonotex-backend:1.0.0
```

Hasło do bazy, `JWT_SECRET` i `GOOGLE_CLIENT_ID` przekaż jako sekrety albo zmienne środowiskowe Container Apps.

## Bezpieczeństwo

Nie zgłaszaj problemów z bezpieczeństwem w publicznych issues. Napisz na archeonotex@gmail.com.

## Licencja

Copyright (C) 2026 DoriXon55

Kod jest udostępniony na licencji GNU Affero General Public License w wersji 3 lub, według twojego wyboru, dowolnej późniejszej wersji. Jeśli ktoś uruchomi zmienioną wersję na serwerze, jej użytkownicy muszą móc pobrać jej kod źródłowy. Wiążący jest angielski tekst licencji w pliku [LICENSE](LICENSE).

Licencja obejmuje kod źródłowy i nie daje prawa do używania nazwy ani logo ArcheoNoteX do oznaczania innych produktów.

## Autor

DoriXon55 · archeonotex@gmail.com
