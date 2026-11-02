CREATE TABLE artifact_photos
(
    id            UUID PRIMARY KEY,
    user_id         uuid    NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    artifact_id   UUID         NOT NULL REFERENCES artifacts (id) ON DELETE CASCADE,
    drive_file_id TEXT NOT NULL,
    file_name     TEXT NOT NULL,
    file_size     BIGINT       NOT NULL,
    mime_type     TEXT NOT NULL,
    sort_order    INTEGER      NOT NULL DEFAULT 0,
    version     BIGINT      NOT NULL,
    change_seq  BIGINT      NOT NULL,
    last_op_id  UUID        NOT NULL,
    deleted_at  TIMESTAMPTZ NULL,
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at  timestamptz not null default now()
);

CREATE INDEX idx_artifact_photos_artifact_id
    ON artifact_photos (artifact_id);

CREATE UNIQUE INDEX uq_artifact_photos_user_change_seq ON artifact_photos (user_id, change_seq);