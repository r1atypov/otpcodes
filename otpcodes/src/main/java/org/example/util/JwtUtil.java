package org.example.util;


import io.jsonwebtoken.*;
import org.example.model.UserRole;

import java.time.Instant;
import java.util.Date;
import java.util.Properties;

public class JwtUtil {
    private static String secret;
    private static long ttlSeconds;

    public static void init(Properties props) {
        secret = props.getProperty("jwt.secret");
        ttlSeconds = Long.parseLong(props.getProperty("jwt.ttl.seconds", "3600"));
    }

    public static String generateToken(String username, UserRole role) {
        Instant now = Instant.now();
        return Jwts.builder()
                .setSubject(username)
                .claim("role", role.name())
                .setIssuedAt(Date.from(now))
                .setExpiration(Date.from(now.plusSeconds(ttlSeconds)))
                .signWith(SignatureAlgorithm.HS256, secret.getBytes())
                .compact();
    }

    public static Jws<Claims> parse(String token) {
        return Jwts.parser()
                .setSigningKey(secret.getBytes())
                .parseClaimsJws(token);
    }
}
