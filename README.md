# Acme Commerce

Online store for Acme merchandise: a React storefront, an API gateway and a handful of
Spring Boot services that take orders, charge customers and keep the books.

See [docs/architecture.md](docs/architecture.md) for the service graph and how a request
flows through it.

## Layout

```
api-gateway/     public entry point (Spring Boot)
auth/            login and token introspection
orders/          order placement
payments/        payment capture and receipts
billing/         invoices
notifications/   customer notifications
reports/         business counters
inventory/       product catalog and stock
search/          product search
legacy-erp/      bridge to the ERP ledger
web/             storefront (React, Vite, TypeScript)
database/        PostgreSQL schema and seed data
docs/            architecture
```

## Requirements

- Java 21 (Maven comes with the wrapper: `./mvnw`)
- Node.js 26
- Docker with Compose

## Getting started

```bash
cp .env.example .env    # then set the passwords in .env
make test               # backend and frontend tests
make up                 # build and start everything, waits until all containers are healthy
```

Then open http://localhost:3000 and sign in with `AUTH_DEMO_EMAIL` / `AUTH_DEMO_PASSWORD`
from your `.env`. The gateway is on http://localhost:8080.

## Make targets

| Target | What it does |
|---|---|
| `make test` | Backend (`./mvnw -q test`) and frontend (`npm test`) tests |
| `make build` | Builds the backend jars |
| `make up` | Builds the jars and images and starts the stack |
| `make down` | Stops the stack |
| `make logs` | Follows the logs of every container |

## Configuration

All configuration comes from environment variables; `.env.example` lists them. `.env` is
ignored by git and must never be committed.

## Contributing

Branch from `main`, open a pull request and fill in the template. CI runs the `Build`,
`Tests` and `Security scan` jobs on every pull request.
