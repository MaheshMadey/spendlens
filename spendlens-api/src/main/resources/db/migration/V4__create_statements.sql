CREATE TABLE statements (
    id           UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id      UUID NOT NULL REFERENCES users(id),
    filename     VARCHAR(255) NOT NULL,
    s3_key       VARCHAR(500) NOT NULL,
    bank_name    VARCHAR(100),
    file_type    VARCHAR(10) NOT NULL,
    period_start DATE,
    period_end   DATE,
    uploaded_at  TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_statements_user ON statements(user_id);
