-- ============================================================
-- V1 — Schema inicial do SocketChat
-- ============================================================

CREATE EXTENSION IF NOT EXISTS "pgcrypto";

-- ----------------------------------------------------------------
-- users
-- ----------------------------------------------------------------
CREATE TABLE IF NOT EXISTS users
(
    id            uuid PRIMARY KEY      DEFAULT gen_random_uuid(),
    username      VARCHAR(50)  NOT NULL,
    phone_number  VARCHAR(15)  NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    avatar_url    VARCHAR(500),
    created_at    timestamptz  NOT NULL DEFAULT NOW(),
    updated_at    timestamptz  NOT NULL DEFAULT NOW()
);

-- ----------------------------------------------------------------
-- contacts
-- ----------------------------------------------------------------
CREATE TABLE IF NOT EXISTS contacts
(
    id              uuid PRIMARY KEY     DEFAULT gen_random_uuid(),
    name            VARCHAR(50) NOT NULL,
    phone_number    VARCHAR(15) NOT NULL,
    owner_id        uuid        NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    contact_user_id uuid        NULL REFERENCES users (id),
    created_at      timestamptz NOT NULL DEFAULT NOW(),
    updated_at      timestamptz NOT NULL DEFAULT NOW()
);

-- ----------------------------------------------------------------
-- conversations
-- ----------------------------------------------------------------
CREATE TABLE IF NOT EXISTS conversations
(
    id         uuid PRIMARY KEY     DEFAULT gen_random_uuid(),
    is_group   BOOLEAN     NOT NULL DEFAULT FALSE,
    name       VARCHAR(100),
    created_at timestamptz NOT NULL DEFAULT NOW(),
    updated_at timestamptz NOT NULL DEFAULT NOW()
);

-- ----------------------------------------------------------------
-- conversation_participant  (many-to-many: conversation <-> user)
-- ----------------------------------------------------------------
CREATE TABLE IF NOT EXISTS conversation_participant
(
    conversation_id uuid NOT NULL REFERENCES conversations (id) ON DELETE CASCADE,
    user_id         uuid NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    PRIMARY KEY (conversation_id, user_id)
);

-- ----------------------------------------------------------------
-- messages
-- ----------------------------------------------------------------
CREATE TABLE IF NOT EXISTS messages
(
    id              uuid PRIMARY KEY     DEFAULT gen_random_uuid(),
    conversation_id uuid        NOT NULL REFERENCES conversations (id) ON DELETE CASCADE,
    sender_id       uuid        NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    content         TEXT        NOT NULL,
    created_at      timestamptz NOT NULL DEFAULT NOW(),
    updated_at      timestamptz NOT NULL DEFAULT NOW()
);

-- ----------------------------------------------------------------
-- Índices
-- ----------------------------------------------------------------
CREATE INDEX IF NOT EXISTS idx_messages_conversation_created
    ON messages (conversation_id, created_at DESC);

CREATE INDEX IF NOT EXISTS idx_conv_participant_user
    ON conversation_participant (user_id);

CREATE INDEX IF NOT EXISTS idx_contacts_owner ON contacts (owner_id);