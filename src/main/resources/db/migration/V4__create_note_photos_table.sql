CREATE TABLE note_photos
(
    id          uuid primary key      default uuid_generate_v4(),
    note_id     uuid         not null references notes (id) ON DELETE CASCADE,
    fileId varchar(500) not null, -- file key from for example Cloudflare R2
    file_name   varchar(255) not null, -- original file name
    file_size   bigint       not null, -- size in B
    mime_type   varchar(100) not null,
    sort_order  integer      not null default 0,
    sync_status varchar(10) not null default 'SYNCED',
    deleted_at timestamp    null,
    created_at  timestamp    not null default NOW()

    CONSTRAINT chk_photos_sync_status CHECK (
        sync_status IN ('SYNCED', 'PENDING', 'CONFLICT')
        )


);



CREATE INDEX idx_note_photos_note_id
    ON note_photos (note_id);

