CREATE TABLE projects
(
    id                UUID PRIMARY KEY        DEFAULT uuid_generate_v4(),
    user_id           UUID           NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    name              VARCHAR(255)   NOT NULL,
    description       TEXT           NULL,
    azp_number        VARCHAR(50)    NULL,
    permit_number     VARCHAR(100)   NULL,
    permit_issued_at  DATE           NULL,
    permit_expires_at DATE           NULL,
    report_deadline_at DATE          NULL,
    latitude          DECIMAL(10, 8) NULL,
    longitude         DECIMAL(11, 8) NULL,
    location_name     VARCHAR(255)   NULL,
    is_archived       BOOLEAN        NOT NULL DEFAULT FALSE,
    version           INTEGER        NOT NULL DEFAULT 0,
    deleted_at        TIMESTAMPTZ    NULL,
    created_at        TIMESTAMPTZ    NOT NULL DEFAULT NOW(),
    updated_at        TIMESTAMPTZ    NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_projects_user_id
    ON projects (user_id);

CREATE INDEX idx_projects_permit_expires_at
    ON projects (permit_expires_at)
    WHERE permit_expires_at IS NOT NULL
        AND is_archived = FALSE;