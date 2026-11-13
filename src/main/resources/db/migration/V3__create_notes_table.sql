CREATE TABLE notes
(
    id             UUID PRIMARY KEY,
    site_id        uuid           not null references sites (id) ON DELETE CASCADE,
    user_id        uuid           not null references users (id) ON DELETE CASCADE,
    title          TEXT   not null,
    content        text           null,
    latitude       decimal(10, 8) null,
    longitude      decimal(11, 8) null,
    altitude       decimal(8, 2)  null,
    recorded_at    TIMESTAMPTZ    not null,
    version     BIGINT      NOT NULL,
    change_seq  BIGINT      NOT NULL,
    last_op_id  UUID        NOT NULL,
    deleted_at  TIMESTAMPTZ NULL,
    created_at     TIMESTAMPTZ    NOT NULL DEFAULT NOW(),
    updated_at     TIMESTAMPTZ    NOT NULL DEFAULT NOW()

);

CREATE INDEX idx_notes_site_id
    ON notes (site_id);

CREATE INDEX idx_notes_user_id
    ON notes (user_id);

CREATE UNIQUE INDEX uq_notes_user_change_seq ON notes (user_id, change_seq);