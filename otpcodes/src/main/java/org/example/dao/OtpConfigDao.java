package org.example.dao;

import org.example.model.OtpConfig;
import org.example.util.Db;

import java.sql.*;

public class OtpConfigDao {

    public OtpConfig getSingletonConfig() {
        String sql = """
                SELECT id, code_length, ttl_seconds
                FROM otp_config
                WHERE id = 1
                """;

        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ResultSet rs = ps.executeQuery();
            if (!rs.next()) {
                throw new IllegalStateException("otp_config table must contain exactly one row");
            }

            OtpConfig cfg = new OtpConfig();
            cfg.setId(rs.getLong("id"));
            cfg.setCodeLength(rs.getInt("code_length"));
            cfg.setTtlSeconds(rs.getInt("ttl_seconds"));
            return cfg;

        } catch (SQLException e) {
            throw new RuntimeException("Failed to load OTP config", e);
        }
    }

    public void updateConfig(int codeLength, int ttlSeconds) {
        String sql = """
                UPDATE otp_config
                SET code_length = ?, ttl_seconds = ?
                WHERE id = 1
                """;

        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, codeLength);
            ps.setInt(2, ttlSeconds);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Failed to update OTP config", e);
        }
    }
}