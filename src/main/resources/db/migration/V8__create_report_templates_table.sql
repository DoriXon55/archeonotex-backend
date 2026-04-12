CREATE TABLE report_templates
(
    id          uuid primary key      default uuid_generate_v4(),
    user_id     uuid         null references users (id) ON DELETE SET NULL, -- null when user use build in template
    name        varchar(255) not null,
    description text         null,
    file_key    varchar(500) not null,                                      -- key for R2
    is_system   boolean      not null default false,                        -- additional security bool
    created_at  timestamp    not null DEFAULT NOW()
);

CREATE INDEX idx_report_templates_user_id
    ON report_templates (user_id)
    WHERE user_id IS NOT NULL;