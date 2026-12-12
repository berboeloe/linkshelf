# LinkShelf

Read-later app: save a link, an AI worker summarizes and tags it, a weekly email digest.
See `docs/prd.md` for requirements and `docs/tickets.md` for the ticket index.

## Prerequisites

- Java 25 (the Gradle wrapper downloads Gradle itself)
- Rootless Podman with `podman compose`

## links-api

Kotlin + Ktor REST API in `services/links-api/`.

### Build and test

```bash
cd services/links-api
./gradlew build    # compile and run all tests
./gradlew test     # tests only
```

### Run the local stack (API + Postgres)

```bash
cp .env.example .env              # once; adjust values if you like
podman compose up -d --build      # build the image and start both containers
curl http://127.0.0.1:8080/health # {"status":"ok"}
podman compose down               # stop (add -v to also delete the database volume)
```

The API listens on `127.0.0.1:8080` only, and Postgres is not reachable from the host:
release 1 has no authentication, so the stack must not be exposed to a network.
