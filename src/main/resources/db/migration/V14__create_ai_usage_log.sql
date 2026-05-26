-- V14__add_ai_usage_log.sql
CREATE TABLE ai_usage_log
(
    id          UUID PRIMARY KEY   DEFAULT uuid_generate_v4(),
    user_id     UUID      NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    action_type VARCHAR(30) NOT NULL,
    entity_id   UUID      NULL,
    tokens_used INTEGER   NULL,
    credits_used INTEGER NOT NULL DEFAULT 1,
    created_at  TIMESTAMP NOT NULL DEFAULT NOW(),

    CONSTRAINT chk_ai_usage_action
        CHECK (action_type IN ('FIND_DESCRIPTION', 'NOTE_DESCRIPTION', 'REPORT_GENERATION'))
);

CREATE INDEX idx_ai_usage_log_user_id ON ai_usage_log (user_id);
CREATE INDEX idx_ai_usage_log_created_at ON ai_usage_log (created_at);
CREATE INDEX idx_ai_usage_log_user_action_date
    ON ai_usage_log (user_id, action_type, created_at DESC);