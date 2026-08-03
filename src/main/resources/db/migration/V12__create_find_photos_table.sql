CREATE TABLE find_photos
(
    id          UUID PRIMARY KEY      DEFAULT uuid_generate_v4(),
    find_id     UUID         NOT NULL REFERENCES finds (id) ON DELETE CASCADE,
    fileId VARCHAR(500) NOT NULL,
    file_name   VARCHAR(255) NOT NULL,
    file_size   BIGINT       NOT NULL,
    mime_type   VARCHAR(100) NOT NULL,
    sort_order  INTEGER      NOT NULL DEFAULT 0,
    sync_status varchar(10)  not null default 'SYNCED',
    deleted_at  timestamp    null,
    created_at  TIMESTAMP    NOT NULL DEFAULT NOW()

    CONSTRAINT chk_categories_sync_status
        CHECK (sync_status IN ('SYNCED', 'PENDING', 'CONFLICT'))
);

CREATE INDEX idx_find_photos_find_id
    ON find_photos (find_id);