package com.hsrg.scaffold.security;

import com.hsrg.scaffold.config.ScaffoldSecurityProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class JwtTokenProvider {

    private final ScaffoldSecurityProperties securityProperties;

    public String createAccessToken(LoginUser loginUser) {
        Map<String, Object> claims = buildClaims(loginUser, false);
        long expireMs = securityProperties.getJwt().getExpireSeconds() * 1000L;
        return buildToken(claims, expireMs);
    }

    public String createRefreshToken(LoginUser loginUser) {
        Map<String, Object> claims = buildClaims(loginUser, true);
        long expireMs = securityProperties.getJwt().getRefreshExpireSeconds() * 1000L;
        return buildToken(claims, expireMs);
    }

    public Claims parse(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public boolean validate(String token) {
        try {
            parse(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isRefreshToken(String token) {
        Claims claims = parse(token);
        Object refresh = claims.get("refresh");
        return Boolean.TRUE.equals(refresh) || "true".equals(String.valueOf(refresh));
    }

    public String getUserId(String token) {
        return parse(token).get("userId", String.class);
    }

    public String getUsername(String token) {
        return parse(token).get("username", String.class);
    }

    private Map<String, Object> buildClaims(LoginUser loginUser, boolean refresh) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", loginUser.getUserId());
        claims.put("username", loginUser.getUsername());
        claims.put("orgId", loginUser.getOrgId());
        claims.put("targetApp", loginUser.getTargetApp());
        claims.put("refresh", refresh);
        return claims;
    }

    private String buildToken(Map<String, Object> claims, long expireMs) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + expireMs);
        return Jwts.builder()
                .claims(claims)
                .subject((String) claims.get("username"))
                .issuedAt(now)
                .expiration(expiry)
                .signWith(getSigningKey())
                .compact();
    }

    private SecretKey getSigningKey() {
        byte[] keyBytes = securityProperties.getJwt().getSecret().getBytes(StandardCharsets.UTF_8);
        return Keys.hmacShaKeyFor(keyBytes);
    }
}
