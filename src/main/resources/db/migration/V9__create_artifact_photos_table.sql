CREATE TABLE artifact_photos
(
    id            UUID PRIMARY KEY      DEFAULT uuid_generate_v4(),
    artifact_id   UUID         NOT NULL REFERENCES artifacts (id) ON DELETE CASCADE,
    drive_file_id VARCHAR(500) NULL,
    file_name     VARCHAR(255) NOT NULL,
    file_size     BIGINT       NOT NULL,
    mime_type     VARCHAR(100) NOT NULL,
    sort_order    INTEGER      NOT NULL DEFAULT 0,
    version       INTEGER      NOT NULL DEFAULT 0,
    deleted_at    TIMESTAMPTZ  NULL,
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_artifact_photos_artifact_id
    ON artifact_photos (artifact_id);