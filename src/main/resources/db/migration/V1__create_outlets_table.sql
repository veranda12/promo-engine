CREATE EXTENSION IF NOT EXISTS pgcrypto;  -- required for gen_random_uuid in some older postgres, but native in pg 14+ though good to have

CREATE TABLE outlets (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    code        VARCHAR(50) NOT NULL UNIQUE,
    name        VARCHAR(200) NOT NULL,
    address     TEXT,
    city        VARCHAR(100),
    timezone    VARCHAR(50) NOT NULL DEFAULT 'Asia/Jakarta',
    is_active   BOOLEAN NOT NULL DEFAULT true,
    metadata    JSONB DEFAULT '{}',
    created_at  TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

CREATE UNIQUE INDEX idx_outlets_code ON outlets(code);
CREATE INDEX idx_outlets_active ON outlets(is_active);
