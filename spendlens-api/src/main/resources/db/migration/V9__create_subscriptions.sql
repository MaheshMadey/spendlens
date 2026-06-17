CREATE TABLE subscriptions (
    id                   UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id              UUID NOT NULL REFERENCES users(id),
    merchant_normalized  VARCHAR(255) NOT NULL,
    amount               NUMERIC(12,2) NOT NULL,
    last_charge_date     DATE,
    next_estimated_date  DATE,
    is_dismissed         BOOLEAN NOT NULL DEFAULT false,
    is_new_alert_shown   BOOLEAN NOT NULL DEFAULT false,
    detected_at          TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT uq_subscription UNIQUE (user_id, merchant_normalized)
);
