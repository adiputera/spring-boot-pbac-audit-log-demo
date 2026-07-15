package id.adiputera.demo.pbac.service;

import com.auth0.jwt.interfaces.DecodedJWT;
import id.adiputera.demo.pbac.dto.LoginRequestDTO;
import id.adiputera.demo.pbac.dto.LogoutRequestDTO;
import id.adiputera.demo.pbac.dto.RefreshTokenRequestDTO;
import id.adiputera.demo.pbac.dto.TokenResponseDTO;
import id.adiputera.demo.pbac.model.PermissionModel;
import id.adiputera.demo.pbac.model.RoleModel;
import id.adiputera.demo.pbac.model.UserModel;
import id.adiputera.demo.pbac.repository.UserRepository;
import id.adiputera.demo.pbac.security.AuthException;
import id.adiputera.demo.pbac.security.JwtService;
import id.adiputera.demo.pbac.security.PasswordHelper;
import id.adiputera.demo.pbac.security.PbacException;
import id.adiputera.demo.pbac.security.TokenRevocationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Service managing user authentication, token issuance, refresh token rotation, and token revocation.
 *
 * @author Yusuf F. Adiputera
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordHelper passwordHelper;
    private final JwtService jwtService;
    private final TokenRevocationService tokenRevocationService;

    /**
     * Authenticates user credentials and issues a 15-minute access token and 1-day refresh token.
     *
     * @param request Login credentials containing username and password.
     * @return TokenResponseDTO containing access and refresh tokens.
     */
    public TokenResponseDTO login(LoginRequestDTO request) {
        UserModel user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new AuthException("Invalid username or password"));

        if (!passwordHelper.matches(request.getPassword(), user.getPassword(), user.getPasswordType())) {
            throw new AuthException("Invalid username or password");
        }

        List<String> roles = user.getRoles().stream()
                .map(RoleModel::getCode)
                .collect(Collectors.toList());

        Set<String> permSet = user.getRoles().stream()
                .flatMap(role -> role.getPermissions().stream())
                .map(PermissionModel::getCode)
                .collect(Collectors.toSet());
        List<String> permissions = List.copyOf(permSet);

        String accessToken = jwtService.generateAccessToken(user.getId(), user.getUsername(), roles, permissions);
        String refreshToken = jwtService.generateRefreshToken(user.getUsername());

        log.info("User '{}' successfully logged in", user.getUsername());
        return TokenResponseDTO.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .expiresIn(jwtService.getAccessTokenValiditySeconds())
                .build();
    }

    /**
     * Validates refresh token against Redis blacklist and issues a new token pair.
     *
     * @param request Refresh token payload.
     * @return TokenResponseDTO with newly issued tokens.
     */
    public TokenResponseDTO refresh(RefreshTokenRequestDTO request) {
        DecodedJWT decodedJWT;
        try {
            decodedJWT = jwtService.verifyToken(request.getRefreshToken());
        } catch (Exception e) {
            throw new AuthException("Invalid or expired refresh token");
        }

        if (!"REFRESH".equals(decodedJWT.getClaim("type").asString())) {
            throw new AuthException("Invalid token type: expected REFRESH token");
        }

        if (tokenRevocationService.isRefreshTokenRevoked(decodedJWT.getId())) {
            throw new AuthException("Refresh token has been revoked");
        }

        tokenRevocationService.revokeRefreshToken(decodedJWT);

        String username = decodedJWT.getSubject();
        UserModel user = userRepository.findByUsername(username)
                .orElseThrow(() -> new PbacException("User '" + username + "' no longer exists"));

        List<String> roles = user.getRoles().stream()
                .map(RoleModel::getCode)
                .collect(Collectors.toList());

        Set<String> permSet = user.getRoles().stream()
                .flatMap(role -> role.getPermissions().stream())
                .map(PermissionModel::getCode)
                .collect(Collectors.toSet());
        List<String> permissions = List.copyOf(permSet);

        String newAccessToken = jwtService.generateAccessToken(user.getId(), user.getUsername(), roles, permissions);
        String newRefreshToken = jwtService.generateRefreshToken(user.getUsername());

        log.info("Refreshed tokens for user '{}'", username);
        return TokenResponseDTO.builder()
                .accessToken(newAccessToken)
                .refreshToken(newRefreshToken)
                .tokenType("Bearer")
                .expiresIn(jwtService.getAccessTokenValiditySeconds())
                .build();
    }

    /**
     * Revokes active access token and refresh token by adding them to the Redis blacklist.
     *
     * @param authHeader Authorization header containing Bearer access token.
     * @param request Logout payload containing optional refresh token.
     */
    public void logout(String authHeader, LogoutRequestDTO request) {
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String accessToken = authHeader.substring(7);
            try {
                DecodedJWT decodedAccess = jwtService.verifyToken(accessToken);
                tokenRevocationService.revokeAccessToken(decodedAccess);
            } catch (Exception e) {
                log.warn("Error revoking access token during logout: {}", e.getMessage());
            }
        }

        if (request != null && request.getRefreshToken() != null && !request.getRefreshToken().trim().isEmpty()) {
            try {
                DecodedJWT decodedRefresh = jwtService.verifyToken(request.getRefreshToken());
                tokenRevocationService.revokeRefreshToken(decodedRefresh);
            } catch (Exception e) {
                log.warn("Error revoking refresh token during logout: {}", e.getMessage());
            }
        }
    }
}
