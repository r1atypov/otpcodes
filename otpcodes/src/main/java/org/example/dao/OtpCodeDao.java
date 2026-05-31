package org.example.dao;

import org.example.model.OtpCode;
import org.example.model.OtpStatus;
import org.example.util.Db;

import java.sql.*;
import java.time.Instant;
import java.util.Optional;

public class OtpCodeDao {

    public OtpCode create(OtpCode otp) {
        String sql = """
                INSERT INTO otp_codes(operation_id, user_id, code, status, created_at, expires_at)
                VALUES (?, ?, ?, ?, ?, ?)
                RETURNING id
                """;

        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, otp.getOperationId());
            ps.setLong(2, otp.getUserId());
            ps.setString(3, otp.getCode());
            ps.setString(4, otp.getStatus().name());
            ps.setTimestamp(5, Timestamp.from(otp.getCreatedAt()));
            ps.setTimestamp(6, Timestamp.from(otp.getExpiresAt()));

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                otp.setId(rs.getLong(1));
            }
            return otp;

        } catch (SQLException e) {
            throw new RuntimeException("Failed to create OTP", e);
        }
    }

    public Optional<OtpCode> findActiveByOperationAndUser(String operationId, long userId) {
        String sql = """
                SELECT id, operation_id, user_id, code, status, created_at, expires_at
                FROM otp_codes
                WHERE operation_id = ? AND user_id = ? AND status = 'ACTIVE'
                LIMIT 1
                """;

        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, operationId);
            ps.setLong(2, userId);

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return Optional.of(map(rs));
            }
            return Optional.empty();

        } catch (SQLException e) {
            throw new RuntimeException("Failed to find active OTP", e);
        }
    }

    public void updateStatus(OtpCode otp) {
        String sql = "UPDATE otp_codes SET status = ? WHERE id = ?";

        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, otp.getStatus().name());
            ps.setLong(2, otp.getId());
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Failed to update OTP status", e);
        }
    }

    public void markExpiredOlderThan(Instant now) {
        String sql = """
                UPDATE otp_codes
                SET status = 'EXPIRED'
                WHERE status = 'ACTIVE' AND expires_at < ?
                """;

        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setTimestamp(1, Timestamp.from(now));
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Failed to expire OTP codes", e);
        }
    }

    private OtpCode map(ResultSet rs) throws SQLException {
        OtpCode otp = new OtpCode();
        otp.setId(rs.getLong("id"));
        otp.setOperationId(rs.getString("operation_id"));
        otp.setUserId(rs.getLong("user_id"));
        otp.setCode(rs.getString("code"));
        otp.setStatus(OtpStatus.valueOf(rs.getString("status")));
        otp.setCreatedAt(rs.getTimestamp("created_at").toInstant());
        otp.setExpiresAt(rs.getTimestamp("expires_at").toInstant());
        return otp;
    }
}