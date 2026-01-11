-- Product Table
CREATE TABLE IF NOT EXISTS product (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    stock INTEGER NOT NULL CHECK (stock >= 0),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Purchase Log Table (for idempotency and audit)
CREATE TABLE IF NOT EXISTS purchase_log (
    id BIGSERIAL PRIMARY KEY,
    event_id VARCHAR(255) UNIQUE NOT NULL,  -- Prevents duplicate processing
    product_id BIGINT NOT NULL,
    quantity_purchased INTEGER NOT NULL,
    customer_email VARCHAR(255) NOT NULL,
    initial_stock INTEGER NOT NULL,
    remaining_stock INTEGER NOT NULL,
    processed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    status VARCHAR(50) NOT NULL,
    FOREIGN KEY (product_id) REFERENCES product(id)
);

-- Index for fast lookup during idempotency check
CREATE INDEX IF NOT EXISTS idx_purchase_log_event_id ON purchase_log(event_id);
CREATE INDEX IF NOT EXISTS idx_purchase_log_product_id ON purchase_log(product_id);

-- Initial Data
INSERT INTO product (id, name, stock)
VALUES (1, 'Laptop', 10)
ON CONFLICT (id) DO NOTHING;

-- Reset sequence
SELECT setval('product_id_seq', (SELECT MAX(id) FROM product));
