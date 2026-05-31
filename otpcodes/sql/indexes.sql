-- Быстрый поиск активного OTP по операции и пользователю
CREATE INDEX idx_otp_active_lookup
    ON otp_codes (operation_id, user_id)
    WHERE status = 'ACTIVE';

-- Быстрый поиск просроченных кодов
CREATE INDEX idx_otp_expiration
    ON otp_codes (expires_at);

-- Индекс по статусу (для очистки EXPIRED/USED)
CREATE INDEX idx_otp_status
    ON otp_codes (status);