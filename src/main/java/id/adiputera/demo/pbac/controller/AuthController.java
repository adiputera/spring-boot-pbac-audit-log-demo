package id.adiputera.demo.pbac.controller;

import id.adiputera.demo.pbac.dto.ApiResponse;
import id.adiputera.demo.pbac.dto.LoginRequestDTO;
import id.adiputera.demo.pbac.dto.LogoutRequestDTO;
import id.adiputera.demo.pbac.dto.RefreshTokenRequestDTO;
import id.adiputera.demo.pbac.dto.TokenResponseDTO;
import id.adiputera.demo.pbac.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST Controller exposing authentication endpoints for login, token refresh, and logout.
 *
 * @author Yusuf F. Adiputera
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Slf4j
public class AuthController {

    private final AuthService authService;

    /**
     * Authenticates user credentials and returns an access and refresh token pair.
     *
     * @param request The login request containing username and password.
     * @return ApiResponse containing the TokenResponseDTO.
     */
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<TokenResponseDTO>> login(@Valid @RequestBody LoginRequestDTO request) {
        log.info("POST /api/auth/login for user '{}'", request.getUsername());
        TokenResponseDTO tokens = authService.login(request);
        return ResponseEntity.ok(ApiResponse.success("Login successful", tokens));
    }

    /**
     * Issues a new access token and rotating refresh token given a valid unrevoked refresh token.
     *
     * @param request The refresh token request payload.
     * @return ApiResponse containing the new TokenResponseDTO.
     */
    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<TokenResponseDTO>> refresh(@Valid @RequestBody RefreshTokenRequestDTO request) {
        log.info("POST /api/auth/refresh");
        TokenResponseDTO tokens = authService.refresh(request);
        return ResponseEntity.ok(ApiResponse.success("Token refreshed successfully", tokens));
    }

    /**
     * Logs out user by revoking the access token and optional refresh token in Redis.
     *
     * @param authHeader Authorization header containing Bearer token.
     * @param request Optional logout body containing refresh token.
     * @return ApiResponse confirming successful logout.
     */
    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestBody(required = false) LogoutRequestDTO request) {
        log.info("POST /api/auth/logout");
        authService.logout(authHeader, request);
        return ResponseEntity.ok(ApiResponse.success("Logged out successfully", null));
    }
}
