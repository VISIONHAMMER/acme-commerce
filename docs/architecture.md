# Architecture

Acme Commerce is a small set of Spring Boot services behind an API gateway, with a
React storefront and a shared PostgreSQL database.

## Service graph

```mermaid
graph LR
    web --> api-gateway
    api-gateway --> auth
    api-gateway --> orders
    api-gateway --> inventory
    orders --> payments
    orders --> database[(database)]
    payments --> billing
    payments --> notifications
    payments --> legacy-erp
    billing --> reports
    notifications --> reports
    inventory --> database
    search --> database
    legacy-erp --> database
```

Every arrow is an HTTP call made by an explicit client class (or a JDBC connection, for
`database`). The same dependencies are declared with `depends_on` in `docker-compose.yml`.

## Services

| Service | Purpose | Endpoints | Calls (env var) | Local port |
|---|---|---|---|---|
| `web` | React storefront, served by nginx; proxies `/api` to the gateway | static files | `api-gateway` | 3000 |
| `api-gateway` | Public entry point; checks tokens and assigns the request id | `POST /api/auth/login`, `POST /api/orders`, `GET /api/inventory` | `auth` (`AUTH_URL`), `orders` (`ORDERS_URL`), `inventory` (`INVENTORY_URL`) | 8080 |
| `auth` | Customer login and token introspection | `POST /login`, `POST /introspect` | none | 8081 |
| `orders` | Prices orders from the catalog and takes payment | `POST /orders`, `GET /orders/{id}` | `payments` (`PAYMENTS_URL`), `database` | 8082 |
| `payments` | Captures payments, issues the invoice and the receipt | `POST /payments` | `billing` (`BILLING_URL`), `notifications` (`NOTIFICATIONS_URL`), `legacy-erp` (`LEGACY_ERP_URL`) | 8083 |
| `billing` | Issues invoices | `POST /invoices` | `reports` (`REPORTS_URL`) | 8084 |
| `notifications` | Sends customer notifications | `POST /notifications` | `reports` (`REPORTS_URL`) | 8085 |
| `reports` | Business counters | `POST /events`, `GET /summary` | none | 8086 |
| `inventory` | Product catalog and stock | `GET /inventory`, `GET /inventory/{sku}` | `database` | 8087 |
| `search` | Product search | `GET /search?q=` | `database` | 8088 |
| `legacy-erp` | Mirrors ledger postings to the ERP | `POST /postings`, `GET /postings/{orderId}` | `database` | 8089 |
| `database` | PostgreSQL | | | 5432 (internal) |

Inside Docker Compose every backend service listens on port 8080; the local ports above are
the defaults when a service runs on its own (`./mvnw -pl orders spring-boot:run`).

Every service exposes `GET /actuator/health`.

## Placing an order

1. `web` sends `POST /api/orders` with the customer's bearer token.
2. `api-gateway` asks `auth` who the token belongs to, then forwards the items to `orders`.
3. `orders` reads prices from `database`, stores the order and calls `payments`.
4. `payments` asks `billing` for an invoice, records the posting in `legacy-erp`, renders the
   receipt and hands it to `notifications`.
5. `billing` and `notifications` report what happened to `reports`.

## Data

All services that need storage share one PostgreSQL database; the schema lives in
`database/init` and is applied when the database volume is created.

| Table | Written by | Read by |
|---|---|---|
| `products` | seed data | `inventory`, `orders`, `search` |
| `orders` | `orders` | `orders` |
| `erp_postings` | `legacy-erp` | `legacy-erp` |

## Logging

Services write one JSON object per line to stdout:

| Field | Meaning |
|---|---|
| `service` | Service name, as in the graph above |
| `level` | `INFO`, `WARN`, `ERROR` |
| `message` | Fixed text describing the event; variable data goes into separate fields |
| `request_id` | Id of the storefront request, assigned by nginx or the gateway |
| `trace_id` | Distributed trace id, propagated on every service call |
| `stack_trace` | Present on errors |

The request id travels between services as tracing baggage (`x-request-id`), so a single id
follows a request through the whole graph. `observability/config.alloy` ships these logs over
OTLP/HTTP; see the README.

## Teams

| Team | Owns |
|---|---|
| platform | `api-gateway`, `auth`, build and infrastructure |
| checkout | `orders` |
| finance | `billing`, `reports`, `legacy-erp` |
| customer-comms | `notifications` |
| storefront | `web`, `inventory`, `search` |
