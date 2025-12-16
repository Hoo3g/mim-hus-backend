package com.mimhus.authentication.infrastructure.security;

import com.mimhus.authentication.domain.model.UserCredential;
import com.mimhus.authentication.domain.service.JwtService;
import com.mimhus.shared_kernel.domain.id.UserId;
import io.jsonwebtoken.*;
import org.springframework.core.io.DefaultResourceLoader;
import org.springframework.core.io.Resource;

import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;
import java.util.Map;

public class JwtServiceImpl implements JwtService {

    private final PrivateKey privateKey;
    private final PublicKey publicKey;
    private final long accessTokenExpirationMs;
    private final long refreshTokenExpirationMs;

    public JwtServiceImpl(String base64PrivateKey, String base64PublicKey,
                          long accessTokenExpirationMs, long refreshTokenExpirationMs) {
        this.privateKey = loadPrivateKey(base64PrivateKey);
        this.publicKey = loadPublicKey(base64PublicKey);
        this.accessTokenExpirationMs = accessTokenExpirationMs;
        this.refreshTokenExpirationMs = refreshTokenExpirationMs;
    }

    private PrivateKey loadPrivateKey(String path) {
        try {
            Resource resource = new DefaultResourceLoader().getResource(path);
            String key = new String(resource.getInputStream().readAllBytes())
                    .replace("-----BEGIN PRIVATE KEY-----", "")
                    .replace("-----END PRIVATE KEY-----", "")
                    .replaceAll("\\s+", "");

            byte[] keyBytes = Base64.getDecoder().decode(key);
            PKCS8EncodedKeySpec spec = new PKCS8EncodedKeySpec(keyBytes);
            return KeyFactory.getInstance("RSA").generatePrivate(spec);
        } catch (Exception e) {
            throw new IllegalStateException("❌ Failed to load private key from " + path, e);
        }
    }

    private PublicKey loadPublicKey(String path) {
        try {
            Resource resource = new DefaultResourceLoader().getResource(path);
            String key = new String(resource.getInputStream().readAllBytes())
                    .replace("-----BEGIN PUBLIC KEY-----", "")
                    .replace("-----END PUBLIC KEY-----", "")
                    .replaceAll("\\s+", "");

            byte[] keyBytes = Base64.getDecoder().decode(key);
            X509EncodedKeySpec spec = new X509EncodedKeySpec(keyBytes);
            return KeyFactory.getInstance("RSA").generatePublic(spec);
        } catch (Exception e) {
            throw new IllegalStateException("❌ Failed to load public key from " + path, e);
        }
    }

    @Override
    public String generateAccessToken(UserId userId, String username, Map<String, Object> claims) {
        Instant now = Instant.now();
        Instant expiration = now.plusMillis(accessTokenExpirationMs);

        JwtBuilder builder = Jwts.builder()
                .subject(userId.value())  // Thay setSubject → subject
                .claim("username", username)
                .issuedAt(Date.from(now))  // Thay setIssuedAt → issuedAt
                .expiration(Date.from(expiration))  // Thay setExpiration → expiration
                .signWith(privateKey, Jwts.SIG.RS256);  // Thay SignatureAlgorithm.RS256 → Jwts.SIG.RS256

        // Thêm custom claims nếu có
        if (claims != null && !claims.isEmpty()) {
            claims.forEach(builder::claim);
        }

        return builder.compact();
    }

    @Override
    public String generateRefreshToken(UserId userId) {
        Instant now = Instant.now();
        Instant expiration = now.plusMillis(refreshTokenExpirationMs);

        return Jwts.builder()
                .subject(userId.value())
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiration))
                .signWith(privateKey, Jwts.SIG.RS256)
                .compact();
    }

    @Override
    public UserId extractUserId(String token) {
        return UserId.of(getAllClaims(token).getSubject());
    }

    @Override
    public String extractUsername(String token) {
        return getAllClaims(token).get("username", String.class);
    }

    @Override
    public boolean validateToken(String token) {
        try {
            getAllClaims(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    @Override
    public boolean isTokenExpired(String token) {
        try {
            Date expiration = getAllClaims(token).getExpiration();
            return expiration.before(new Date());
        } catch (JwtException | IllegalArgumentException e) {
            return true; // Token invalid = expired
        }
    }

    @Override
    public boolean isTokenValid(String token, UserCredential user) {
        final String username = extractUsername(token);
        return (username.equals(user.getUsername()) && !isTokenExpired(token));
    }

    @Override
    public Date extractExpiration(String token) {
        return getAllClaims(token).getExpiration();
    }

    private Claims getAllClaims(String token) {
        return Jwts.parser()  // Thay parserBuilder() → parser()
                .verifyWith(publicKey)  // Thay setSigningKey → verifyWith
                .build()
                .parseSignedClaims(token)  // Thay parseClaimsJws → parseSignedClaims
                .getPayload();  // Thay getBody() → getPayload()
    }
}