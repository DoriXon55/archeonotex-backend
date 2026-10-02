CREATE TABLE find_photos
(
    id          UUID PRIMARY KEY      DEFAULT uuid_generate_v4(),
    find_id     UUID         NOT NULL REFERENCES finds (id) ON DELETE CASCADE,
    file_id VARCHAR(500) NOT NULL,
    file_name   VARCHAR(255) NOT NULL,
    file_size   BIGINT       NOT NULL,
    mime_type   VARCHAR(100) NOT NULL,
    sort_order  INTEGER      NOT NULL DEFAULT 0,
    version     INTEGER  not null,
    deleted_at  timestamp    null,
    created_at  TIMESTAMPTZ    NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_find_photos_find_id
    ON find_photos (find_id);