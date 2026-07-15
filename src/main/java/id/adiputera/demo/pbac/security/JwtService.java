package id.adiputera.demo.pbac.security;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Service managing JWT Access and Refresh tokens using Auth0 java-jwt library.
 *
 * @author Yusuf F. Adiputera
 */
@Service
public class JwtService {

    private static final String SECRET_KEY = "PbacDemoSuperSecretKeyForJwtSigningDemoPurposeOnly2026";

    @Value("${pbac.jwt.access-token-validity-seconds:3600}")
    private long accessTokenValiditySeconds = 3600L; // 1 hour default

    @Value("${pbac.jwt.refresh-token-validity-seconds:86400}")
    private long refreshTokenValiditySeconds = 86400L; // 1 day default

    private final Algorithm algorithm = Algorithm.HMAC256(SECRET_KEY);

    /**
     * Generates an access token containing user identity, roles, and permissions.
     *
     * @param userId The database ID of the user.
     * @param username The username.
     * @param roles List of assigned role codes.
     * @param permissions List of assigned permission codes.
     * @return Signed JWT access token string.
     */
    public String generateAccessToken(Long userId, String username, List<String> roles, List<String> permissions) {
        Instant now = Instant.now();
        Instant expiresAt = now.plusSeconds(accessTokenValiditySeconds);

        return JWT.create()
                .withSubject(username)
                .withJWTId(UUID.randomUUID().toString())
                .withClaim("userId", userId)
                .withClaim("type", "ACCESS")
                .withClaim("roles", roles)
                .withClaim("permissions", permissions)
                .withIssuedAt(now)
                .withExpiresAt(expiresAt)
                .sign(algorithm);
    }

    /**
     * Generates a refresh token for a username.
     *
     * @param username The username.
     * @return Signed JWT refresh token string.
     */
    public String generateRefreshToken(String username) {
        Instant now = Instant.now();
        Instant expiresAt = now.plusSeconds(refreshTokenValiditySeconds);

        return JWT.create()
                .withSubject(username)
                .withJWTId(UUID.randomUUID().toString())
                .withClaim("type", "REFRESH")
                .withIssuedAt(now)
                .withExpiresAt(expiresAt)
                .sign(algorithm);
    }

    /**
     * Verifies token signature and expiration, returning decoded JWT claims.
     *
     * @param token The JWT token string.
     * @return Decoded JWT instance.
     */
    public DecodedJWT verifyToken(String token) {
        return JWT.require(algorithm)
                .build()
                .verify(token);
    }

    /**
     * Gets the access token validity duration in seconds.
     *
     * @return The access token validity in seconds.
     */
    public long getAccessTokenValiditySeconds() {
        return accessTokenValiditySeconds;
    }

    /**
     * Gets the refresh token validity duration in seconds.
     *
     * @return The refresh token validity in seconds.
     */
    public long getRefreshTokenValiditySeconds() {
        return refreshTokenValiditySeconds;
    }
}
