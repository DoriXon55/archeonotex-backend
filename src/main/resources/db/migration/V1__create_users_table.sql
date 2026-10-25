CREATE TABLE users
(
    id            UUID PRIMARY KEY,
    email         TEXT NOT NULL,
    full_name     TEXT NULL,
    provider      VARCHAR(10)  NOT NULL DEFAULT 'LOCAL',
    provider_id   TEXT NULL,
    created_at    TIMESTAMPTZ    NOT NULL DEFAULT NOW(),
    updated_at    TIMESTAMPTZ    NOT NULL DEFAULT NOW(),

    CONSTRAINT chk_users_provider
        CHECK (provider IN ('LOCAL', 'GOOGLE')),
    UNIQUE (provider, provider_id)
);

CREATE INDEX idx_users_email ON users (email);
CREATE INDEX idx_users_provider_id ON users (provider_id) WHERE provider_id IS NOT NULL;