package com.jx.common.utils;

import com.jx.common.exception.UnauthorizedException;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;

import javax.crypto.SecretKey;
import java.util.Date;

/**
 * JWT 令牌工具：签发 / 校验访问令牌与刷新令牌
 */
public class JwtTool {
    private final SecretKey secretKey;
    private final long tokenTtlMillis;
    private final long refreshTtlMillis;

    public JwtTool(SecretKey secretKey, java.time.Duration tokenTtl, java.time.Duration refreshTtl) {
        this.secretKey = secretKey;
        this.tokenTtlMillis = tokenTtl.toMillis();
        this.refreshTtlMillis = refreshTtl.toMillis();
    }

    public String createAccessToken(Long userId, String username, Integer role) {
        return buildToken(userId, username, role, "access", tokenTtlMillis);
    }

    public String createRefreshToken(Long userId, String username, Integer role) {
        return buildToken(userId, username, role, "refresh", refreshTtlMillis);
    }

    private String buildToken(Long userId, String username, Integer role, String type, long ttlMillis) {
        return Jwts.builder()
                .subject(String.valueOf(userId))
                .claim("username", username == null ? "" : username)
                .claim("role", role)
                .claim("type", type)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + ttlMillis))
                .signWith(secretKey)
                .compact();
    }

    public Payload parseToken(String token) {
        try {
            Claims claims = Jwts.parser().verifyWith(secretKey).build()
                    .parseSignedClaims(token).getPayload();
            Long userId = Long.valueOf(claims.getSubject());
            String username = claims.get("username", String.class);
            Integer role = claims.get("role", Integer.class);
            boolean refresh = "refresh".equals(claims.get("type", String.class));
            return new Payload(userId, username, role, refresh);
        } catch (JwtException | IllegalArgumentException e) {
            throw new UnauthorizedException("无效的令牌或令牌已过期");
        }
    }

    public record Payload(Long userId, String username, Integer role, boolean refresh) {
    }
}
