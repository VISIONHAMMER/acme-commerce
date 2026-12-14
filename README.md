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
observability/   log shipping (Grafana Alloy)
scripts/         traffic generator and repository tooling
docs/            architecture and backlog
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
| `make traffic` | Sends storefront traffic through the gateway for `TRAFFIC_DURATION_SECONDS` |
| `make reset-demo` | Prepares a pull request that restores the `demo-baseline` tag (see below) |

## Configuration

All configuration comes from environment variables; `.env.example` lists them. `.env` is
ignored by git and must never be committed.

## Logs and monitoring

Every service logs JSON to stdout with the fields `service`, `level`, `message`,
`request_id` and `trace_id` (details in the architecture doc).

To ship the logs, set `VH_LOGS_ENDPOINT` (an OTLP/HTTP logs URL) and `VH_LOGS_TOKEN`
(sent as a bearer token) in `.env`, then start the collector:

```bash
docker compose --profile observability up -d
```

Grafana Alloy reads the logs of the containers labelled `com.acme.logs=true` and forwards
them; its configuration is in `observability/config.alloy`.

## Traffic generator

`make traffic` signs in, browses the catalog and places orders through the gateway once a
second, so the logs show normal activity. It exits with an error if any request fails.

Setting `FAULTS=on` (in `.env` or on the command line: `FAULTS=on make traffic`) also
orders the partner-only gift card every few seconds; those orders currently fail in billing
and leave errors in the logs. It is off by default.

## Demo environment

The `demo-baseline` tag marks the state the demo environment starts from. To go back to it
after a recording:

```bash
make reset-demo                    # or: scripts/reset-demo.sh --push
```

The script creates a `chore/reset-demo-<timestamp>` branch from `main`, makes every file
identical to `demo-baseline` (restoring changed files and deleting files added since) and
commits. With `--push` it also pushes the branch and opens the pull request with `gh`;
otherwise it prints the two commands to do so. Nothing is force-pushed and history is kept:
the reset is merged like any other pull request.

If a required check fails on the reset pull request (for example because it reverts a
dependency upgrade), an admin can merge it using the bypass allowed by the ruleset.

## Repository setup

`scripts/setup-github.sh` configures the GitHub repository once: a ruleset on `main` that
requires a pull request with 1 approval (code owners included) and the `Build`, `Tests`
and `Security scan` checks, and blocks direct and force pushes. It needs `gh` with admin
rights on the repository.

## Contributing

Branch from `main`, open a pull request and fill in the template. CI runs the `Build`,
`Tests` and `Security scan` jobs on every pull request.
