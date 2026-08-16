CREATE TABLE note_photos
(
    id          uuid primary key      default uuid_generate_v4(),
    note_id     uuid         not null references notes (id) ON DELETE CASCADE,
    file_id varchar(500) not null, -- file key from for example Cloudflare R2
    file_name   varchar(255) not null, -- original file name
    file_size   bigint       not null, -- size in B
    mime_type   varchar(100) not null,
    sort_order  integer      not null default 0,
    version     integer     not null,
    deleted_at  TIMESTAMPTZ    null,
    created_at  TIMESTAMPTZ    not null default NOW()



);



CREATE INDEX idx_note_photos_note_id
    ON note_photos (note_id);

