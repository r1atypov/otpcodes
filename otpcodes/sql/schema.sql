-- USERS TABLE
CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(100) NOT NULL UNIQUE,
    password_hash VARCHAR(256) NOT NULL,
    role VARCHAR(20) NOT NULL CHECK (role IN ('ADMIN', 'USER'))
);

-- OTP CONFIG (SINGLETON)
CREATE TABLE otp_config (
    id SMALLINT PRIMARY KEY DEFAULT 1,
    code_length INT NOT NULL CHECK (code_length > 0 AND code_length <= 20),
    ttl_seconds INT NOT NULL CHECK (ttl_seconds > 0 AND ttl_seconds <= 3600)
);

-- OTP CODES
CREATE TABLE otp_codes (
    id BIGSERIAL PRIMARY KEY,
    operation_id VARCHAR(200) NOT NULL,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    code VARCHAR(20) NOT NULL,
    status VARCHAR(20) NOT NULL CHECK (status IN ('ACTIVE', 'EXPIRED', 'USED')),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    expires_at TIMESTAMPTZ NOT NULL
);