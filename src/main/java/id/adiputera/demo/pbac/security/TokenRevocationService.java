package id.adiputera.demo.pbac.security;

import com.auth0.jwt.interfaces.DecodedJWT;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;

/**
 * Service managing JWT token and refresh token revocation blacklist in Redis.
 *
 * @author Yusuf F. Adiputera
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class TokenRevocationService {

    private final StringRedisTemplate redisTemplate;

    private static final String REVOKED_TOKEN_PREFIX = "revoked:token:";
    private static final String REVOKED_REFRESH_PREFIX = "revoked:refresh:";

    /**
     * Revokes an access token by adding its JWT ID to Redis with TTL equal to remaining validity.
     *
     * @param decodedJWT The decoded access token JWT.
     */
    public void revokeAccessToken(DecodedJWT decodedJWT) {
        long remainingSeconds = calculateRemainingSeconds(decodedJWT);
        if (remainingSeconds > 0) {
            String key = REVOKED_TOKEN_PREFIX + decodedJWT.getId();
            redisTemplate.opsForValue().set(key, "revoked", Duration.ofSeconds(remainingSeconds));
            log.info("Revoked access token jti={} for username={} (TTL: {}s)", decodedJWT.getId(), decodedJWT.getSubject(), remainingSeconds);
        }
    }

    /**
     * Revokes a refresh token by adding its JWT ID to Redis with TTL equal to remaining validity.
     *
     * @param decodedJWT The decoded refresh token JWT.
     */
    public void revokeRefreshToken(DecodedJWT decodedJWT) {
        long remainingSeconds = calculateRemainingSeconds(decodedJWT);
        if (remainingSeconds > 0) {
            String key = REVOKED_REFRESH_PREFIX + decodedJWT.getId();
            redisTemplate.opsForValue().set(key, "revoked", Duration.ofSeconds(remainingSeconds));
            log.info("Revoked refresh token jti={} for username={} (TTL: {}s)", decodedJWT.getId(), decodedJWT.getSubject(), remainingSeconds);
        }
    }

    /**
     * Checks whether an access token JWT ID is revoked in Redis.
     *
     * @param jti The JWT ID.
     * @return True if revoked, false otherwise.
     */
    public boolean isAccessTokenRevoked(String jti) {
        if (jti == null) {
            return true;
        }
        return Boolean.TRUE.equals(redisTemplate.hasKey(REVOKED_TOKEN_PREFIX + jti));
    }

    /**
     * Checks whether a refresh token JWT ID is revoked in Redis.
     *
     * @param jti The JWT ID.
     * @return True if revoked, false otherwise.
     */
    public boolean isRefreshTokenRevoked(String jti) {
        if (jti == null) {
            return true;
        }
        return Boolean.TRUE.equals(redisTemplate.hasKey(REVOKED_REFRESH_PREFIX + jti));
    }

    /**
     * Calculates remaining validity seconds until token expiration.
     *
     * @param decodedJWT The decoded JWT.
     * @return Number of seconds remaining.
     */
    private long calculateRemainingSeconds(DecodedJWT decodedJWT) {
        Instant expiresAt = decodedJWT.getExpiresAtAsInstant();
        if (expiresAt == null) {
            return 0;
        }
        return Math.max(0, expiresAt.getEpochSecond() - Instant.now().getEpochSecond());
    }
}
