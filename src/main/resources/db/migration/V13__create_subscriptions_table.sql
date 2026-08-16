CREATE TABLE subscriptions
(
    id         UUID PRIMARY KEY      DEFAULT uuid_generate_v4(),
    user_id    UUID         NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    plan       VARCHAR(10)  NOT NULL,
    started_at TIMESTAMPTZ    NOT NULL DEFAULT NOW(),
    expires_at TIMESTAMPTZ    NULL,
    play_token VARCHAR(500) NULL, -- token from Google Play Billing
    created_at TIMESTAMPTZ    NOT NULL DEFAULT NOW(),

    CONSTRAINT chk_subscriptions_plan
        CHECK (plan IN ('FREE', 'PRO'))
);

create index idx_subscriptions_user_id
on subscriptions(user_id);