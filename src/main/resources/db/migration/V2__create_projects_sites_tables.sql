CREATE TABLE projects
(
    id                UUID PRIMARY KEY,
    user_id           UUID           NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    name              TEXT   NOT NULL,
    description       TEXT           NULL,
    permit_number     TEXT   NULL,
    permit_issued_at  DATE           NULL,
    permit_expires_at DATE           NULL,
    report_deadline_at DATE          NULL,
    latitude          DECIMAL(10, 8) NULL,
    longitude         DECIMAL(11, 8) NULL,
    location_name     TEXT   NULL,
    is_archived       BOOLEAN        NOT NULL DEFAULT FALSE,
    version     BIGINT      NOT NULL,
    change_seq  BIGINT      NOT NULL,
    last_op_id  UUID        NOT NULL,
    deleted_at  TIMESTAMPTZ NULL,
    created_at        TIMESTAMPTZ    NOT NULL DEFAULT NOW(),
    updated_at        TIMESTAMPTZ    NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_projects_user_id
    ON projects (user_id);

CREATE UNIQUE INDEX uq_projects_user_change_seq ON projects (user_id, change_seq);

CREATE TABLE sites
(
    id              UUID PRIMARY KEY,
    project_id      UUID           NOT NULL REFERENCES projects (id) ON DELETE CASCADE,
    user_id         UUID           NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    locality        TEXT           NOT NULL,
    name            TEXT           NULL,
    locality_number TEXT           NULL,
    azp_area        TEXT           NULL,
    azp_number      TEXT           NULL,
    description     TEXT           NULL,
    latitude        DECIMAL(10, 8) NULL,
    longitude       DECIMAL(11, 8) NULL,
    version     BIGINT      NOT NULL,
    change_seq  BIGINT      NOT NULL,
    last_op_id  UUID        NOT NULL,
    deleted_at  TIMESTAMPTZ NULL,
    created_at      TIMESTAMPTZ    NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ    NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_sites_project_id ON sites (project_id);
CREATE UNIQUE INDEX uq_sites_user_change_seq ON sites (user_id, change_seq);