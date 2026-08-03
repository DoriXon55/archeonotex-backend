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
    sync_status  varchar(10) NOT NULL DEFAULT 'SYNCED',
    deleted_at TIMESTAMP NULL,
    created_at        TIMESTAMP      NOT NULL DEFAULT NOW(),
    updated_at        TIMESTAMP      NOT NULL DEFAULT NOW(),

    CONSTRAINT chk_sync_status
        CHECK (sync_status IN ('SYNCED', 'PENDING', 'CONFLICT'))
);

CREATE INDEX idx_projects_user_id
    ON projects (user_id);

CREATE INDEX idx_projects_permit_expires_at
    ON projects (permit_expires_at)
    WHERE permit_expires_at IS NOT NULL
        AND is_archived = FALSE;