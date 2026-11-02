CREATE TABLE artifacts
(
    id              UUID PRIMARY KEY,
    project_id      UUID           NOT NULL REFERENCES projects (id) ON DELETE CASCADE,
    user_id         UUID           NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    artifact_number TEXT    NOT NULL,
    name            TEXT   NOT NULL,
    material        TEXT   NULL,
    dimensions      TEXT   NULL,
    weight          DECIMAL(8, 2)  NULL,
    condition_state TEXT    NULL,
    context         TEXT   NULL,
    depth           DECIMAL(6, 2)  NULL,
    latitude        DECIMAL(10, 8) NULL,
    longitude       DECIMAL(11, 8) NULL,
    recorded_at     TIMESTAMPTZ    NOT NULL,
    created_at      TIMESTAMPTZ    NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ    NOT NULL DEFAULT NOW(),
    version     BIGINT      NOT NULL,
    change_seq  BIGINT      NOT NULL,
    last_op_id  UUID        NOT NULL,
    deleted_at  TIMESTAMPTZ NULL

);


CREATE INDEX idx_artifacts_project_id ON artifacts (project_id);
CREATE UNIQUE INDEX uq_artifacts_user_change_seq ON artifacts (user_id, change_seq);