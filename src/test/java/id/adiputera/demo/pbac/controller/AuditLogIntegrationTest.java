package id.adiputera.demo.pbac.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import id.adiputera.demo.pbac.model.AuditLogEntryModel;
import id.adiputera.demo.pbac.model.AuditLogModel;
import id.adiputera.demo.pbac.model.AuditOperation;
import id.adiputera.demo.pbac.model.AuditStatus;
import id.adiputera.demo.pbac.repository.AuditLogRepository;
import org.awaitility.Awaitility;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.Duration;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Integration test verifying asynchronous audit logging across CRUD operations with correlation header checking.
 *
 * @author Yusuf F. Adiputera
 */
@SpringBootTest
@AutoConfigureMockMvc
public class AuditLogIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private AuditLogRepository auditLogRepository;

    private String accessToken;

    /**
     * Authenticates as cms_user before running tests to obtain an access token.
     *
     * @throws Exception If authentication request fails.
     */
    @BeforeEach
    void setUp() throws Exception {
        String loginPayload = """
                {
                  "username": "cms_user",
                  "password": "password123"
                }
                """;

        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginPayload))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode rootNode = objectMapper.readTree(result.getResponse().getContentAsString());
        accessToken = rootNode.path("data").path("accessToken").asText();
    }

    /**
     * Verifies that creating, updating, and deleting a ProductModel generates correct asynchronous audit log records.
     *
     * @throws Exception If mock MVC requests fail.
     */
    @Test
    void testCrudAuditLogging() throws Exception {
        // 1. CREATE
        String createPayload = """
                {
                  "code": "AUDIT-PROD-1",
                  "name": "Audit Product",
                  "description": "Initial Description",
                  "price": 150.00
                }
                """;
        String createCorrId = "test-corr-create-1";

        MvcResult createResult = mockMvc.perform(post("/api/items/ProductModel")
                        .header("Authorization", "Bearer " + accessToken)
                        .header("X-Correlation-Id", createCorrId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createPayload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andReturn();

        JsonNode createResponse = objectMapper.readTree(createResult.getResponse().getContentAsString());
        Long productId = createResponse.path("data").path("id").asLong();

        Awaitility.await().atMost(Duration.ofSeconds(6)).untilAsserted(() -> {
            List<AuditLogModel> logs = auditLogRepository.findByCorrelationIdOrderByTimestampDesc(createCorrId);
            assertThat(logs).isNotEmpty();
            AuditLogModel logModel = logs.get(0);
            assertThat(logModel.getOperation()).isEqualTo(AuditOperation.CREATE);
            assertThat(logModel.getModelName()).isEqualTo("Product");
            assertThat(logModel.getStatus()).isEqualTo(AuditStatus.SUCCESS);
            assertThat(logModel.getPrimaryKey()).isEqualTo(String.valueOf(productId));
            assertThat(logModel.getPerformedBy()).isEqualTo("cms_user");
            assertThat(logModel.getEntries()).anyMatch(e -> "name".equals(e.getFieldName()) && "Audit Product".equals(e.getNewValue()) && e.getOldValue() == null);
        });

        // 2. UPDATE
        String updatePayload = """
                {
                  "code": "AUDIT-PROD-1",
                  "name": "Audit Product Updated",
                  "description": "Updated Description",
                  "price": 150.00
                }
                """;
        String updateCorrId = "test-corr-update-1";

        mockMvc.perform(put("/api/items/ProductModel/" + productId)
                        .header("Authorization", "Bearer " + accessToken)
                        .header("X-Correlation-Id", updateCorrId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updatePayload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        Awaitility.await().atMost(Duration.ofSeconds(6)).untilAsserted(() -> {
            List<AuditLogModel> logs = auditLogRepository.findByCorrelationIdOrderByTimestampDesc(updateCorrId);
            assertThat(logs).isNotEmpty();
            AuditLogModel logModel = logs.get(0);
            assertThat(logModel.getOperation()).isEqualTo(AuditOperation.UPDATE);
            assertThat(logModel.getModelName()).isEqualTo("Product");
            assertThat(logModel.getEntries()).hasSize(2);
            assertThat(logModel.getEntries()).anyMatch(e -> "name".equals(e.getFieldName()) && "Audit Product".equals(e.getOldValue()) && "Audit Product Updated".equals(e.getNewValue()));
            assertThat(logModel.getEntries()).anyMatch(e -> "description".equals(e.getFieldName()) && "Initial Description".equals(e.getOldValue()) && "Updated Description".equals(e.getNewValue()));
        });

        // 3. DELETE
        String deleteCorrId = "test-corr-delete-1";

        mockMvc.perform(delete("/api/items/ProductModel/" + productId)
                        .header("Authorization", "Bearer " + accessToken)
                        .header("X-Correlation-Id", deleteCorrId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        Awaitility.await().atMost(Duration.ofSeconds(6)).untilAsserted(() -> {
            List<AuditLogModel> logs = auditLogRepository.findByCorrelationIdOrderByTimestampDesc(deleteCorrId);
            assertThat(logs).isNotEmpty();
            AuditLogModel logModel = logs.get(0);
            assertThat(logModel.getOperation()).isEqualTo(AuditOperation.DELETE);
            assertThat(logModel.getModelName()).isEqualTo("Product");
            assertThat(logModel.getEntries()).anyMatch(e -> "name".equals(e.getFieldName()) && "Audit Product Updated".equals(e.getOldValue()) && e.getNewValue() == null);
        });
    }

    /**
     * Verifies that reading a list of entities generates a top-level READ_LIST audit log with child entries.
     *
     * @throws Exception If mock MVC request fails.
     */
    @Test
    void testReadListAuditLogging() throws Exception {
        String listCorrId = "test-corr-list-1";

        mockMvc.perform(get("/api/items/ProductModel")
                        .header("Authorization", "Bearer " + accessToken)
                        .header("X-Correlation-Id", listCorrId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        Awaitility.await().atMost(Duration.ofSeconds(6)).untilAsserted(() -> {
            List<AuditLogModel> logs = auditLogRepository.findByCorrelationIdOrderByTimestampDesc(listCorrId);
            assertThat(logs).isNotEmpty();
            AuditLogModel logModel = logs.get(0);
            assertThat(logModel.getOperation()).isEqualTo(AuditOperation.READ_LIST);
            assertThat(logModel.getModelName()).isEqualTo("Product");
            assertThat(logModel.getChildren()).isNotNull();
        });
    }

    /**
     * Verifies querying audit logs via the dedicated AuditLogController endpoints.
     *
     * @throws Exception If mock MVC request fails.
     */
    @Test
    void testAuditLogControllerEndpoints() throws Exception {
        mockMvc.perform(get("/api/audit-logs")
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }
}
