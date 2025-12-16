-- Enable UUID extension
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";
-- Cài đặt unaccent hỗ trợ tìm kiếm tiếng Việt không dấu
CREATE EXTENSION IF NOT EXISTS unaccent WITH SCHEMA public;
-- Bắt buộc cài đặt pg_trgm nếu muốn tìm kiếm ILIKE
CREATE EXTENSION IF NOT EXISTS pg_trgm WITH SCHEMA public;

CREATE SCHEMA IF NOT EXISTS data;

-- Table: users (Bảng người dùng chung)
CREATE TABLE IF NOT EXISTS data.users (
    id UUID PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    email VARCHAR(255) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    full_name VARCHAR(255) NOT NULL,
    phone VARCHAR(20),
    avatar_url TEXT,
    is_verified BOOLEAN DEFAULT FALSE,
    is_active BOOLEAN DEFAULT TRUE,

    locked BOOLEAN NOT NULL DEFAULT FALSE,
    locked_until TIMESTAMP,

    meta JSONB,

    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS data.user_credentials (
   created_at TIMESTAMP NOT NULL,
   updated_at TIMESTAMP NOT NULL,

   user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
   type VARCHAR(50) NOT NULL, -- Ví dụ: PASSWORD | OTP | GOOGLE .v.v.

   secret_data TEXT,
   salt VARCHAR(100),
   credential_data TEXT,

   PRIMARY KEY (user_id, type)
);

CREATE INDEX idx_users_email ON users(email);

-- Function: Update updated_at timestamp
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- Triggers for updated_at
CREATE TRIGGER update_users_updated_at
    BEFORE UPDATE ON users
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();