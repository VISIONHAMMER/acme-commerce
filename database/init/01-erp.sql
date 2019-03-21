-- Ledger postings mirrored to the ERP.
CREATE TABLE erp_postings (
    id           BIGSERIAL PRIMARY KEY,
    order_id     VARCHAR(64) NOT NULL,
    amount_cents BIGINT      NOT NULL CHECK (amount_cents > 0),
    posted_at    TIMESTAMP   NOT NULL DEFAULT now()
);
