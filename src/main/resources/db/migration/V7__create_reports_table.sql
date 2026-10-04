CREATE TABLE reports
(
    id           uuid primary key      default uuid_generate_v4(),
    project_id   uuid         not null references projects (id) ON DELETE CASCADE,
    user_id      uuid         not null references users (id) ON DELETE CASCADE,
    title        varchar(255) not null,
    local_path   varchar(500) null,
    status       varchar(10)  not null default 'DRAFT',
    version      INTEGER      NOT NULL DEFAULT 0,
    generated_at TIMESTAMPTZ  null,
    created_at   TIMESTAMPTZ  not null default now(),
    updated_at   TIMESTAMPTZ  not null default now(),

    CONSTRAINT chk_reports_status
        CHECK (status IN ('DRAFT', 'GENERATED', 'FAILED'))
);

create index idx_reports_project_id
    on reports (project_id);

create index idx_reports_user_id
    on reports (user_id);