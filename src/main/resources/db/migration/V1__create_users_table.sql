CREATE TABLE users
(
    id            UUID PRIMARY KEY      DEFAULT uuid_generate_v4(),
    email         VARCHAR(255) NOT NULL,
    password_hash VARCHAR(255) NULL,
    full_name     VARCHAR(255) NOT NULL,
    provider      VARCHAR(10)  NOT NULL DEFAULT 'LOCAL',
    provider_id   VARCHAR(255) NULL,
    subscription  VARCHAR(10)  NOT NULL DEFAULT 'FREE',
    created_at    TIMESTAMPTZ    NOT NULL DEFAULT NOW(),
    updated_at    TIMESTAMPTZ    NOT NULL DEFAULT NOW(),

    CONSTRAINT uq_users_email UNIQUE (email),
    CONSTRAINT chk_users_provider
        CHECK (provider IN ('LOCAL', 'GOOGLE')),
    CONSTRAINT chk_users_subscription
        CHECK (subscription IN ('FREE', 'PRO'))
);

CREATE INDEX idx_users_email ON users (email);
CREATE INDEX idx_users_provider_id ON users (provider_id) WHERE provider_id IS NOT NULL;