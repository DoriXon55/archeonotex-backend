CREATE TABLE categories
(
    id         UUID PRIMARY KEY      DEFAULT uuid_generate_v4(),
    user_id    uuid         not null references users (id) ON DELETE CASCADE,
    project_id uuid         null references projects (id) ON DELETE CASCADE,
    name       varchar(100) not null,
    color      varchar(7)   null, -- for HEX colors
    icon       varchar(50)  null, -- icon name
    version    integer      NOT NULL ,
    deleted_at TIMESTAMPTZ    null,
    created_at TIMESTAMPTZ    not null default now()

);

CREATE INDEX idx_categories_user_id
    ON categories (user_id);

CREATE INDEX idx_categories_project_id
    ON categories (project_id);