package id.adiputera.demo.pbac.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Integration test suite for JWT authentication, token refresh rotation, and Redis revocation list on logout.
 *
 * @author Yusuf F. Adiputera
 */
@SpringBootTest
@AutoConfigureMockMvc
public class AuthControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    /**
     * Verifies user login with PBKDF2 (cms_user) and PLAIN (customer_john) passwords.
     *
     * @throws Exception If request fails.
     */
    @Test
    void testLoginSuccess() throws Exception {
        String loginPayload = """
                {
                  "username": "cms_user",
                  "password": "password123"
                }
                """;

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginPayload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.data.refreshToken").isNotEmpty())
                .andExpect(jsonPath("$.data.expiresIn").value(3600));
    }

    /**
     * Verifies protected endpoint access using JWT Bearer token and revocation upon logout.
     *
     * @throws Exception If request fails.
     */
    @Test
    void testJwtAccessAndLogoutRevocation() throws Exception {
        String loginPayload = """
                {
                  "username": "customer_john",
                  "password": "password123"
                }
                """;

        MvcResult loginResult = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginPayload))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode jsonNode = objectMapper.readTree(loginResult.getResponse().getContentAsString());
        String accessToken = jsonNode.get("data").get("accessToken").asText();
        String refreshToken = jsonNode.get("data").get("refreshToken").asText();

        mockMvc.perform(get("/api/items/ProductModel")
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        String logoutPayload = "{\"refreshToken\":\"" + refreshToken + "\"}";

        mockMvc.perform(post("/api/auth/logout")
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(logoutPayload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        mockMvc.perform(get("/api/items/ProductModel")
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isUnauthorized());
    }

    /**
     * Verifies token refresh rotation and checks that old refresh token cannot be reused.
     *
     * @throws Exception If request fails.
     */
    @Test
    void testTokenRefreshAndRotation() throws Exception {
        String loginPayload = """
                {
                  "username": "employee_alice",
                  "password": "password123"
                }
                """;

        MvcResult loginResult = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginPayload))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode jsonNode = objectMapper.readTree(loginResult.getResponse().getContentAsString());
        String refreshToken = jsonNode.get("data").get("refreshToken").asText();

        String refreshPayload = "{\"refreshToken\":\"" + refreshToken + "\"}";

        mockMvc.perform(post("/api/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(refreshPayload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.data.refreshToken").isNotEmpty());

        mockMvc.perform(post("/api/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(refreshPayload))
                .andExpect(status().is4xxClientError());
    }

    /**
     * Verifies that an expired JWT access token is rejected with 401 Unauthorized.
     *
     * @throws Exception If request fails.
     */
    @Test
    void testExpiredJwtAccessTokenRejected() throws Exception {
        java.time.Instant now = java.time.Instant.now();
        java.time.Instant past = now.minusSeconds(10);

        String expiredToken = com.auth0.jwt.JWT.create()
                .withSubject("cms_user")
                .withJWTId(java.util.UUID.randomUUID().toString())
                .withClaim("userId", 1L)
                .withClaim("type", "ACCESS")
                .withIssuedAt(past.minusSeconds(60))
                .withExpiresAt(past)
                .sign(com.auth0.jwt.algorithms.Algorithm.HMAC256("PbacDemoSuperSecretKeyForJwtSigningDemoPurposeOnly2026"));

        mockMvc.perform(get("/api/items/ProductModel")
                        .header("Authorization", "Bearer " + expiredToken))
                .andExpect(status().isUnauthorized());
    }

    /**
     * Verifies that an expired JWT refresh token is rejected with 401 Unauthorized.
     *
     * @throws Exception If request fails.
     */
    @Test
    void testExpiredRefreshTokenRejected() throws Exception {
        java.time.Instant now = java.time.Instant.now();
        java.time.Instant past = now.minusSeconds(10);

        String expiredRefreshToken = com.auth0.jwt.JWT.create()
                .withSubject("cms_user")
                .withJWTId(java.util.UUID.randomUUID().toString())
                .withClaim("type", "REFRESH")
                .withIssuedAt(past.minusSeconds(60))
                .withExpiresAt(past)
                .sign(com.auth0.jwt.algorithms.Algorithm.HMAC256("PbacDemoSuperSecretKeyForJwtSigningDemoPurposeOnly2026"));

        String refreshPayload = "{\"refreshToken\":\"" + expiredRefreshToken + "\"}";

        mockMvc.perform(post("/api/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(refreshPayload))
                .andExpect(status().isUnauthorized());
    }
}
