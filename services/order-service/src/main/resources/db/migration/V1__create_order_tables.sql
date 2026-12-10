CREATE TABLE orders (
    id             VARCHAR(36)   PRIMARY KEY,
    customer_id    VARCHAR(64)   NOT NULL,
    customer_email VARCHAR(255)  NOT NULL,
    status         VARCHAR(20)   NOT NULL CHECK (status IN ('PENDING', 'CONFIRMED', 'CANCELLED')),
    total_amount   NUMERIC(12,2) NOT NULL CHECK (total_amount >= 0),
    failure_reason VARCHAR(255),
    version        BIGINT        NOT NULL DEFAULT 0,
    created_at     TIMESTAMPTZ   NOT NULL DEFAULT now(),
    updated_at     TIMESTAMPTZ   NOT NULL DEFAULT now()
);

CREATE INDEX idx_orders_customer ON orders (customer_id);

CREATE TABLE order_item (
    id           BIGSERIAL     PRIMARY KEY,
    order_id     VARCHAR(36)   NOT NULL REFERENCES orders (id) ON DELETE CASCADE,
    product_id   VARCHAR(64)   NOT NULL,
    product_name VARCHAR(200)  NOT NULL,
    unit_price   NUMERIC(12,2) NOT NULL CHECK (unit_price > 0),
    quantity     INTEGER       NOT NULL CHECK (quantity > 0)
);

CREATE INDEX idx_order_item_order ON order_item (order_id);

CREATE TABLE outbox_event (
    id           BIGSERIAL    PRIMARY KEY,
    aggregate_id VARCHAR(36)  NOT NULL,
    event_type   VARCHAR(100) NOT NULL,
    topic        VARCHAR(100) NOT NULL,
    payload      TEXT         NOT NULL,
    created_at   TIMESTAMPTZ  NOT NULL DEFAULT now(),
    published_at TIMESTAMPTZ
);

CREATE INDEX idx_outbox_unpublished ON outbox_event (id) WHERE published_at IS NULL;

CREATE TABLE processed_event (
    event_id     VARCHAR(100) PRIMARY KEY,
    processed_at TIMESTAMPTZ  NOT NULL DEFAULT now()
);
