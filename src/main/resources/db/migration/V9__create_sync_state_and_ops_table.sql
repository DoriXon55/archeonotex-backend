CREATE TABLE sync_state (
                            user_id         UUID   PRIMARY KEY REFERENCES users (id) ON DELETE CASCADE,
                            last_change_seq BIGINT NOT NULL DEFAULT 0
);

CREATE TABLE sync_ops (
                          op_id       UUID        NOT NULL,
                          user_id     UUID        NOT NULL REFERENCES users (id) ON DELETE CASCADE,
                          device_id   UUID        NOT NULL,
                          entity_type VARCHAR(20) NOT NULL,
                          entity_id   UUID        NOT NULL,
                          status      VARCHAR(10) NOT NULL CHECK (status IN ('APPLIED', 'REJECTED')),
                          version     BIGINT      NULL,
                          reason      TEXT        NULL,
                          created_at  TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    PRIMARY KEY (op_id, user_id)
);
CREATE INDEX idx_sync_ops_user_created ON sync_ops (user_id, created_at);