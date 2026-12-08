-- Day 3: LeetCode-style username/password + multi-provider OAuth2 linking

ALTER TABLE users
    ADD COLUMN username VARCHAR(32),
    ADD COLUMN password_hash VARCHAR(255);

-- Backfill any pre-existing rows before setting NOT NULL
UPDATE users
SET username = 'user_' || LEFT(REPLACE(id::text, '-', ''), 8)
WHERE username IS NULL;

ALTER TABLE users
    ALTER COLUMN username SET NOT NULL;

CREATE UNIQUE INDEX idx_users_username_lower ON users (LOWER(username));

CREATE TABLE auth_identities (
    id               UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id          UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    provider         VARCHAR(32) NOT NULL, -- GOOGLE, GITHUB, LINKEDIN
    provider_user_id VARCHAR(255) NOT NULL,
    created_at       TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_auth_provider_sub UNIQUE (provider, provider_user_id)
);

CREATE INDEX idx_auth_identities_user_id ON auth_identities (user_id);
