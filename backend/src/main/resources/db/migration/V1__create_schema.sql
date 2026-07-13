CREATE TABLE users (
    id                  BIGSERIAL PRIMARY KEY,
    email               VARCHAR(255),
    username            VARCHAR(100) UNIQUE,
    password_hash       VARCHAR(255),
    provider            VARCHAR(20)  NOT NULL DEFAULT 'LOCAL',
    provider_subject_id VARCHAR(255),
    created_at          TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE TABLE user_roles (
    user_id BIGINT      NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    role    VARCHAR(20) NOT NULL,
    PRIMARY KEY (user_id, role)
);

CREATE UNIQUE INDEX idx_users_provider_subject
    ON users(provider, provider_subject_id)
    WHERE provider_subject_id IS NOT NULL;
