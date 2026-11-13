-- Login only with Google: no password, no provider column.
CREATE TABLE users
(
    id         UUID PRIMARY KEY,
    google_sub VARCHAR(255) NOT NULL,
    email      VARCHAR(255) NOT NULL,
    full_name  VARCHAR(255) NULL,
    created_at TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ  NOT NULL DEFAULT NOW(),

    CONSTRAINT uq_users_google_sub UNIQUE (google_sub)
);