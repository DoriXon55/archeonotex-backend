CREATE TABLE categories
(
    id         UUID PRIMARY KEY      DEFAULT uuid_generate_v4(),
    user_id    uuid         not null references users (id) ON DELETE CASCADE,
    project_id uuid         null references projects (id) ON DELETE CASCADE,
    name       varchar(100) not null,
    color      varchar(7)   null, -- for HEX colors
    icon       varchar(50)  null, -- icon name
    sync_status        varchar(10)  NOT NULL DEFAULT 'SYNCED',
    deleted_at         timestamp    null,
    created_at timestamp    not null default now()


    CONSTRAINT chk_categories_sync_status
    CHECK (sync_status IN ('SYNCED', 'PENDING', 'CONFLICT'))
);

CREATE INDEX idx_categories_user_id
    ON categories (user_id);

CREATE INDEX idx_categories_project_id
    ON categories (project_id);