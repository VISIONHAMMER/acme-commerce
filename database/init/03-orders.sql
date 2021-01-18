CREATE TABLE orders (
    id             UUID        PRIMARY KEY,
    customer_email VARCHAR(254) NOT NULL,
    amount_cents   BIGINT      NOT NULL CHECK (amount_cents > 0),
    status         VARCHAR(20) NOT NULL,
    created_at     TIMESTAMPTZ NOT NULL
);

CREATE INDEX orders_created_at_idx ON orders (created_at);
