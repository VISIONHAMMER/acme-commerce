-- Product catalog shared by inventory, orders and search.
CREATE TABLE products (
    sku    VARCHAR(32)    PRIMARY KEY,
    name   VARCHAR(120)   NOT NULL,
    price  NUMERIC(10, 2) NOT NULL CHECK (price > 0),
    stock  INTEGER        NOT NULL DEFAULT 0 CHECK (stock >= 0),
    listed BOOLEAN        NOT NULL DEFAULT TRUE
);

INSERT INTO products (sku, name, price, stock, listed) VALUES
    ('ACME-MUG-01',    'Enamel mug',        12.50,  40, TRUE),
    ('ACME-TEE-02',    'Logo t-shirt',      24.00, 120, TRUE),
    ('ACME-CAP-03',    'Canvas cap',        18.75,  65, TRUE),
    ('ACME-BAG-04',    'Tote bag',           8.75, 200, TRUE),
    ('ACME-BTL-05',    'Steel bottle',      21.25,  80, TRUE),
    ('ACME-NTB-06',    'Dot-grid notebook',  6.50, 150, TRUE),
    -- Not shown in the storefront; sold through partner promotions only.
    ('ACME-GIFT-1999', 'Gift card',         19.99, 999, FALSE);
