CREATE TABLE reminders
(
    id                 uuid primary key      default uuid_generate_v4(),
    project_id         uuid         not null references projects (id) ON DELETE CASCADE,
    user_id            uuid         not null references users (id) ON DELETE CASCADE,
    title              varchar(255) not null,
    description        text         null,
    type               varchar(20)  not null default 'PERMIT_EXPIRY',
    remind_at          date         not null, -- remind date
    days_before        integer      NULL, -- how many days before user want his reminder
    is_dismissed       boolean      not null default false,
    version            INTEGER      NOT NULL DEFAULT 0,
    deleted_at         TIMESTAMPTZ  null,
    created_at         TIMESTAMPTZ  not null default now(),
    updated_at         TIMESTAMPTZ  not null default now(),

    CONSTRAINT chk_reminders_type
        CHECK (type IN ('PERMIT_EXPIRY', 'REPORT_DEADLINE', 'CUSTOM'))
);

CREATE INDEX idx_reminders_remind_at
    ON reminders (remind_at)
    WHERE is_dismissed = FALSE;

CREATE INDEX idx_reminders_project_id
    ON reminders (project_id);

CREATE INDEX idx_reminders_user_id
    ON reminders (user_id);