CREATE TABLE notes
(
    id             UUID PRIMARY KEY        DEFAULT uuid_generate_v4(),
    project_id     uuid           not null references projects (id) ON DELETE CASCADE,
    user_id        uuid           not null references users (id) ON DELETE CASCADE,
    title          varchar(255)   not null,
    content        text           null,
    latitude       decimal(10, 8) null,
    longitude      decimal(11, 8) null,
    altitude       decimal(8, 2)  null,
    recorded_at    TIMESTAMPTZ    not null,
    version        INTEGER        NOT NULL DEFAULT 0,
    deleted_at     TIMESTAMPTZ    NULL,
    created_at     TIMESTAMPTZ    NOT NULL DEFAULT NOW(),
    updated_at     TIMESTAMPTZ    NOT NULL DEFAULT NOW(),

    CONSTRAINT chk_notes_recorded_at_not_future
        CHECK ( recorded_at <= NOW() + INTERVAL '1 day' )
);

CREATE INDEX idx_notes_project_id
    ON notes (project_id);

CREATE INDEX idx_notes_user_id
    ON notes (user_id);