CREATE TABLE import_jobs (
    id             UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    statement_id   UUID NOT NULL REFERENCES statements(id),
    status         VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    error_code     VARCHAR(100),
    error_message  TEXT,
    tx_total       INTEGER,
    tx_imported    INTEGER,
    tx_skipped     INTEGER,
    created_at     TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at     TIMESTAMPTZ NOT NULL DEFAULT now()
);
