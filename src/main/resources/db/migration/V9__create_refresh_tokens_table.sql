CREATE TABLE refresh_tokens
(
    id         uuid primary key      default uuid_generate_v4(),
    user_id    uuid         not null references users (id) ON DELETE CASCADE,
    token_hash varchar(255) not null,
    expires_at timestamp    not null,
    created_at timestamp    not null default now(),
    revoked_at timestamp    null,
    CONSTRAINT uq_refresh_tokens_token_hash UNIQUE (token_hash)

);

create index idx_refresh_tokens_user_id
    on refresh_tokens (user_id);