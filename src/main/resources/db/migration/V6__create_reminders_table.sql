CREATE TABLE reminders
(
    id                 uuid primary key      default uuid_generate_v4(),
    project_id         uuid         not null references projects (id) ON DELETE CASCADE,
    user_id            uuid         not null references users (id) ON DELETE CASCADE,
    title              varchar(255) not null,
    description        text         null,
    type               varchar(20)  not null default 'PERMIT_EXPIRY',
    remind_at          date         not null, -- remind date
    days_before        integer      not null, -- how many days before user want his reminder
    permit_expires_at  date         null,
    report_deadline_at date         null,
    is_dismissed       boolean      not null default false,
    sync_status        varchar(10)  NOT NULL DEFAULT 'SYNCED',
    created_at         timestamp    not null default now(),
    updated_at         timestamp    not null default now(),

    CONSTRAINT chk_reminders_type
        CHECK (type IN ('PERMIT_EXPIRY', 'REPORT_DEADLINE')),
    CONSTRAINT chk_reminders_dates
        CHECK (
            (type = 'PERMIT_EXPIRY' AND permit_expires_at IS NOT NULL) OR
            (type = 'REPORT_DEADLINE' AND report_deadline_at IS NOT NULL)
            ),

    CONSTRAINT chk_sync_status
        CHECK (sync_status IN ('SYNCED', 'PENDING', 'CONFLICT'))
);

CREATE INDEX idx_reminders_remind_at
    ON reminders (remind_at)
    WHERE is_dismissed = FALSE;


CREATE INDEX idx_reminders_project_id
    ON reminders (project_id);

CREATE INDEX idx_reminders_user_id
    ON reminders (user_id);