CREATE TABLE artifacts
(
    id              UUID PRIMARY KEY        DEFAULT uuid_generate_v4(),
    note_id         UUID           NULL REFERENCES notes (id) ON DELETE SET NULL,
    project_id      UUID           NOT NULL REFERENCES projects (id) ON DELETE CASCADE,
    user_id         UUID           NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    artifact_number VARCHAR(50)    NOT NULL,
    name            VARCHAR(255)   NOT NULL,
    material        VARCHAR(100)   NULL,
    dimensions      VARCHAR(255)   NULL,
    weight          DECIMAL(8, 2)  NULL,
    condition_state VARCHAR(20)    NULL,
    context         VARCHAR(255)   NULL,
    depth           DECIMAL(6, 2)  NULL,
    latitude        DECIMAL(10, 8) NULL,
    longitude       DECIMAL(11, 8) NULL,
    recorded_at     TIMESTAMPTZ    NOT NULL,
    created_at      TIMESTAMPTZ    NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ    NOT NULL DEFAULT NOW(),
    version         INTEGER        NOT NULL DEFAULT 0,
    deleted_at      TIMESTAMPTZ    NULL

);
CREATE UNIQUE INDEX uq_artifact_number_per_project
    ON artifacts (project_id, artifact_number)
    WHERE deleted_at IS NULL;

CREATE INDEX idx_artifacts_project_id ON artifacts (project_id);
CREATE INDEX idx_artifacts_note_id ON artifacts (note_id) WHERE note_id IS NOT NULL;