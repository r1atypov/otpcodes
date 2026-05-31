package org.example.service;

import org.example.dao.OtpCodeDao;
import org.example.dao.OtpConfigDao;
import org.example.model.OtpCode;
import org.example.model.OtpConfig;
import org.example.model.OtpStatus;

import java.security.SecureRandom;
import java.time.Instant;

public class OtpService {
    private final OtpCodeDao otpCodeDao;
    private final OtpConfigDao otpConfigDao;
    private final SecureRandom random = new SecureRandom();

    public OtpService(OtpCodeDao otpCodeDao, OtpConfigDao otpConfigDao) {
        this.otpCodeDao = otpCodeDao;
        this.otpConfigDao = otpConfigDao;
    }

    public OtpCode generate(String operationId, long userId) {
        OtpConfig cfg = otpConfigDao.getSingletonConfig();
        String code = generateCode(cfg.getCodeLength());
        Instant now = Instant.now();
        Instant expiresAt = now.plusSeconds(cfg.getTtlSeconds());

        OtpCode otp = new OtpCode();
        otp.setOperationId(operationId);
        otp.setCode(code);
        otp.setStatus(OtpStatus.ACTIVE);
        otp.setCreatedAt(now);
        otp.setExpiresAt(expiresAt);
        otp.setUserId(userId);

        return otpCodeDao.create(otp);
    }

    private String generateCode(int length) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < length; i++) {
            sb.append(random.nextInt(10));
        }
        return sb.toString();
    }

    public boolean validate(String operationId, String code, long userId) {
        OtpCode otp = otpCodeDao.findActiveByOperationAndUser(operationId, userId)
                .orElseThrow(() -> new IllegalArgumentException("No active OTP"));

        if (!otp.getCode().equals(code)) {
            return false;
        }
        if (otp.getExpiresAt().isBefore(Instant.now())) {
            otp.setStatus(OtpStatus.EXPIRED);
            otpCodeDao.updateStatus(otp);
            return false;
        }
        otp.setStatus(OtpStatus.USED);
        otpCodeDao.updateStatus(otp);
        return true;
    }

    public void expireOld() {
        otpCodeDao.markExpiredOlderThan(Instant.now());
    }
}