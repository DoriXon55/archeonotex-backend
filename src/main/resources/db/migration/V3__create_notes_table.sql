CREATE TABLE notes
(
    id             UUID PRIMARY KEY        DEFAULT uuid_generate_v4(),
    project_id     uuid           not null references projects (id) ON DELETE CASCADE,
    user_id        uuid           not null references users (id) ON DELETE CASCADE,
    category_id    uuid           not null references categories(id) ON DELETE SET NULL,
    title          varchar(255)   not null,
    content        text           null,
    latitude       decimal(10, 8) null,
    longitude      decimal(11, 8) null,
    altitude       decimal(8, 2)  null,     -- height in npm, needed in archeology
    recorded_at    timestamp      not null, -- when note was really created
    ai_description text           null,     -- AI analyze result
    ai_analyzed_at timestamp      null,
    sync_status  varchar(10) NOT NULL DEFAULT 'SYNCED',
    created_at     TIMESTAMP      NOT NULL DEFAULT NOW(),
    updated_at     TIMESTAMP      NOT NULL DEFAULT NOW(),

    CONSTRAINT chk_notes_recorded_at_not_future
        CHECK ( recorded_at <= NOW() ),

            CONSTRAINT chk_sync_status
            CHECK (sync_status IN ('SYNCED', 'PENDING', 'CONFLICT'))
);

CREATE INDEX idx_notes_project_id
    ON notes (project_id);

CREATE INDEX idx_notes_user_id
    ON notes (user_id);

CREATE INDEX idx_notes_category_id ON notes(category_id);


