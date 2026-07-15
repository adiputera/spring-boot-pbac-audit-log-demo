package id.adiputera.demo.pbac.security;

import com.auth0.jwt.interfaces.DecodedJWT;
import com.fasterxml.jackson.databind.ObjectMapper;
import id.adiputera.demo.pbac.dto.ApiResponse;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Filter intercepting HTTP requests to validate Bearer JWT token against signature and Redis revocation list.
 *
 * @author Yusuf F. Adiputera
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final TokenRevocationService tokenRevocationService;
    private final ObjectMapper objectMapper;

    /**
     * Filters requests, verifying JWT access tokens and setting current user context.
     *
     * @param request HTTP request.
     * @param response HTTP response.
     * @param filterChain Filter chain.
     * @throws ServletException If filter error occurs.
     * @throws IOException If IO error occurs.
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            try {
                DecodedJWT decodedJWT = jwtService.verifyToken(token);

                if (!"ACCESS".equals(decodedJWT.getClaim("type").asString())) {
                    sendErrorResponse(response, HttpStatus.UNAUTHORIZED, "Invalid token type: expected ACCESS token");
                    return;
                }

                if (tokenRevocationService.isAccessTokenRevoked(decodedJWT.getId())) {
                    sendErrorResponse(response, HttpStatus.UNAUTHORIZED, "Access token has been revoked");
                    return;
                }

                String username = decodedJWT.getSubject();
                UserContextHolder.setCurrentUser(username);
            } catch (Exception e) {
                log.warn("JWT validation failed: {}", e.getMessage());
                sendErrorResponse(response, HttpStatus.UNAUTHORIZED, "Invalid or expired JWT token");
                return;
            }
        } else {
            String headerUser = request.getHeader("X-User-Name");
            if (headerUser != null && !headerUser.trim().isEmpty()) {
                UserContextHolder.setCurrentUser(headerUser);
            }
        }

        try {
            filterChain.doFilter(request, response);
        } finally {
            UserContextHolder.clear();
        }
    }

    /**
     * Sends a JSON formatted error response.
     *
     * @param response HTTP response.
     * @param status HTTP status code.
     * @param message Error message.
     * @throws IOException If writing response fails.
     */
    private void sendErrorResponse(HttpServletResponse response, HttpStatus status, String message) throws IOException {
        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        ApiResponse<Void> apiResponse = ApiResponse.error(message);
        response.getWriter().write(objectMapper.writeValueAsString(apiResponse));
    }
}
