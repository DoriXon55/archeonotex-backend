CREATE TABLE note_photos
(
    id            uuid primary key,
    user_id         uuid    NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    note_id       uuid         not null references notes (id) ON DELETE CASCADE,
    drive_file_id TEXT NOT NULL,
    file_name     TEXT not null, -- original file name
    file_size     bigint       not null, -- size in B
    mime_type     TEXT not null,
    sort_order    integer      not null default 0,
    version     BIGINT      NOT NULL,
    change_seq  BIGINT      NOT NULL,
    last_op_id  UUID        NOT NULL,
    deleted_at  TIMESTAMPTZ NULL,
    created_at    TIMESTAMPTZ  not null default NOW(),
    updated_at  timestamptz not null default now()

);

CREATE INDEX idx_note_photos_note_id
    ON note_photos (note_id);

CREATE UNIQUE INDEX uq_note_photos_user_change_seq ON note_photos (user_id, change_seq);