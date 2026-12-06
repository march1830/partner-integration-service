package ru.alfa.partner.auth;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.UUID;

/**
 * Stateful BFF session manager: exchanges OAuth2 authorization code for a bank JWT,
 * stores the JWT exclusively in Redis, and exposes only an opaque session ID to the browser.
 */
@Service
public class OAuthSessionService {

    private static final String SESSION_KEY_PREFIX = "session:";
    private static final Duration SESSION_TTL = Duration.ofMinutes(30);

    private final StringRedisTemplate redisTemplate;

    public OAuthSessionService(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public String loginWithOAuthCode(String authCode) {
        // Simulated OAuth2 code-to-token exchange with bank Identity Provider (IdP)
        String bankJwt = "eyJhbGciOiJSUzI1NiJ9.eyJjdXMiOiI3Nzc3NzciLCJjb2RlIjoi" + authCode + "\"}.signature";

        String sessionId = UUID.randomUUID().toString();
        redisTemplate.opsForValue().set(SESSION_KEY_PREFIX + sessionId, bankJwt, SESSION_TTL);
        return sessionId;
    }

    public String resolveJwt(String sessionId) {
        if (sessionId == null || sessionId.isBlank()) {
            return null;
        }
        return redisTemplate.opsForValue().get(SESSION_KEY_PREFIX + sessionId);
    }

    public void logout(String sessionId) {
        if (sessionId != null && !sessionId.isBlank()) {
            redisTemplate.delete(SESSION_KEY_PREFIX + sessionId);
        }
    }
}
