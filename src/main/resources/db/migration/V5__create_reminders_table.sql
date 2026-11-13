CREATE TABLE reminders
(
    id                 uuid primary key,
    project_id         uuid         not null references projects (id) ON DELETE CASCADE,
    user_id            uuid         not null references users (id) ON DELETE CASCADE,
    title              TEXT not null,
    description        text         null,
    type               varchar(20)  not null default 'PERMIT_EXPIRY',
    remind_at          date         not null, -- remind date
    days_before        integer      NULL, -- how many days before user want his reminder
    is_dismissed       boolean      not null default false,
    version     BIGINT      NOT NULL,
    change_seq  BIGINT      NOT NULL,
    last_op_id  UUID        NOT NULL,
    deleted_at  TIMESTAMPTZ NULL,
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

CREATE UNIQUE INDEX uq_reminders_user_change_seq ON reminders (user_id, change_seq);