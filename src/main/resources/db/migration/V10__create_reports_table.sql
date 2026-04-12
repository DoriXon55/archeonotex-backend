CREATE TABLE reports
(
    id           uuid primary key      default uuid_generate_v4(),
    project_id   uuid         not null references projects (id) ON DELETE CASCADE,
    user_id      uuid         not null references users (id) ON DELETE CASCADE,
    template_id  uuid         null references report_templates (id) ON DELETE SET NULL,
    title        varchar(255) not null,
    file_key     varchar(500) null, -- PDF generated key in R2 for ex.
    status       varchar(10)  not null default 'DRAFT',
    generated_at timestamp    null,
    created_at   timestamp    not null default now(),
    updated_at   timestamp    not null default now(),


    CONSTRAINT chk_reports_status
        CHECK (status IN ('DRAFT', 'GENERATED', 'FAILED'))
);

create index idx_reports_project_id
    on reports (project_id);

create index idx_reports_user_id
    on reports (user_id);

create index idx_reports_template_id
    on reports (template_id);

