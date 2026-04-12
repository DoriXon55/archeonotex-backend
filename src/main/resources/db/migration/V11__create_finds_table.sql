CREATE TABLE finds
(
    id              UUID PRIMARY KEY        DEFAULT uuid_generate_v4(),
    note_id         UUID           NULL REFERENCES notes (id) ON DELETE SET NULL,
    project_id      UUID           NOT NULL REFERENCES projects (id) ON DELETE CASCADE,
    user_id         UUID           NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    find_number     VARCHAR(50)    NOT NULL,
    name            VARCHAR(255)   NOT NULL,
    material        VARCHAR(100)   NULL,
    dimensions      VARCHAR(255)   NULL,
    weight          DECIMAL(8, 2)  NULL,
    condition_state VARCHAR(20)    NULL,
    context         VARCHAR(255)   NULL,
    depth           DECIMAL(6, 2)  NULL,
    latitude        DECIMAL(10, 8) NULL,
    longitude       DECIMAL(11, 8) NULL,
    ai_description  TEXT           NULL,
    ai_analyzed_at  TIMESTAMP      NULL,
    recorded_at     TIMESTAMP      NOT NULL,
    created_at      TIMESTAMP      NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP      NOT NULL DEFAULT NOW(),
    sync_status     VARCHAR(10)    NOT NULL DEFAULT 'SYNCED',

    CONSTRAINT uq_finds_number_per_project
        UNIQUE (project_id, find_number),
    CONSTRAINT chk_finds_sync_status
        CHECK (sync_status IN ('SYNCED', 'PENDING', 'CONFLICT'))
);

CREATE INDEX idx_finds_project_id ON finds (project_id);
CREATE INDEX idx_finds_note_id ON finds (note_id) WHERE note_id IS NOT NULL;