CREATE TABLE transactions (
    id                    UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    statement_id          UUID NOT NULL REFERENCES statements(id),
    user_id               UUID NOT NULL REFERENCES users(id),
    tx_date               DATE NOT NULL,
    amount                NUMERIC(12,2) NOT NULL,
    tx_type               VARCHAR(20) NOT NULL,
    description_encrypted BYTEA NOT NULL,
    merchant_normalized   VARCHAR(255),
    category_id           UUID REFERENCES categories(id),
    is_manual_override    BOOLEAN NOT NULL DEFAULT false,
    created_at            TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT idx_tx_dedup UNIQUE (user_id, tx_date, amount, merchant_normalized)
);

CREATE INDEX idx_tx_user_date ON transactions(user_id, tx_date);
CREATE INDEX idx_tx_user_category ON transactions(user_id, category_id);
