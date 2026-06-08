# Backlog

Small, ready-to-pick tickets.

## ACME-142: Filter orders by status

Customer support needs to list orders in a given state, for example every order whose
payment failed today.

**Scope:** `orders` service.

**Acceptance criteria**

- `GET /orders?status=PAYMENT_FAILED` returns the orders with that status, newest first.
- Accepted values are the ones in `OrderStatus` (`PENDING`, `PAID`, `PAYMENT_FAILED`);
  any other value returns `400` with a problem detail naming the accepted values.
- Results are capped at 100 orders.
- `GET /orders` without `status` is not part of this ticket and keeps returning `405`.
- Covered by controller and service tests.

## ACME-143: Export the report summary as CSV

Finance wants to paste the daily numbers into a spreadsheet.

**Scope:** `reports` service.

**Acceptance criteria**

- `GET /summary` with `Accept: text/csv` returns
  `invoices_issued,notifications_sent,revenue_cents` as the header row and one data row.
- The response has `Content-Type: text/csv` and
  `Content-Disposition: attachment; filename="summary.csv"`.
- The JSON response stays the default.
- Covered by tests.
