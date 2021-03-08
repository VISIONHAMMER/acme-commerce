# Acme Commerce

Backend services for the Acme online store.

## Running locally

```bash
./mvnw package -DskipTests
POSTGRES_PASSWORD=... AUTH_DEMO_PASSWORD=... docker compose up --build
```

The gateway listens on http://localhost:8080.
