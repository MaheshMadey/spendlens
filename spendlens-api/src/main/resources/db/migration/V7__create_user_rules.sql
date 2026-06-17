CREATE TABLE user_rules (
    id               UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id          UUID NOT NULL REFERENCES users(id),
    merchant_pattern VARCHAR(255) NOT NULL,
    category_id      UUID NOT NULL REFERENCES categories(id),
    created_at       TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT uq_user_rule UNIQUE (user_id, merchant_pattern)
);
