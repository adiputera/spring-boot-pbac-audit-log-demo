package id.adiputera.demo.pbac.controller;

import id.adiputera.demo.pbac.dto.ApiResponse;
import id.adiputera.demo.pbac.dto.AuditLogDTO;
import id.adiputera.demo.pbac.model.AuditLogModel;
import id.adiputera.demo.pbac.repository.AuditLogRepository;
import id.adiputera.demo.pbac.security.RequirePermission;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Controller exposing endpoints to query audit log records with PBAC protection.
 *
 * @author Yusuf F. Adiputera
 */
@RestController
@RequestMapping("/api/audit-logs")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class AuditLogController {

    private final AuditLogRepository auditLogRepository;

    /**
     * Retrieves all top-level audit log records or filters by correlation ID.
     *
     * @param correlationId Optional correlation ID to filter by.
     * @return ApiResponse containing list of AuditLogDTO records.
     */
    @GetMapping
    @RequirePermission("read_list_AuditLogModel")
    public ResponseEntity<ApiResponse<List<AuditLogDTO>>> getAuditLogs(
            @RequestParam(name = "correlationId", required = false) String correlationId) {
        log.info("GET /api/audit-logs with correlationId: {}", correlationId);
        List<AuditLogModel> models;
        if (StringUtils.hasText(correlationId)) {
            models = auditLogRepository.findByCorrelationIdAndParentIsNullOrderByTimestampDesc(correlationId);
        } else {
            models = auditLogRepository.findByParentIsNullOrderByTimestampDesc();
        }
        List<AuditLogDTO> dtos = models.stream().map(AuditLogDTO::fromModel).toList();
        return ResponseEntity.ok(ApiResponse.success(dtos));
    }

    /**
     * Retrieves detailed information for a specific audit log entry by ID.
     *
     * @param id The primary identifier of the audit log record.
     * @return ApiResponse containing the detailed AuditLogDTO.
     */
    @GetMapping("/{id}")
    @RequirePermission("read_detailed_AuditLogModel")
    public ResponseEntity<ApiResponse<AuditLogDTO>> getAuditLogById(@PathVariable("id") Long id) {
        log.info("GET /api/audit-logs/{}", id);
        return auditLogRepository.findById(id)
                .map(AuditLogDTO::fromModel)
                .map(dto -> ResponseEntity.ok(ApiResponse.success(dto)))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ApiResponse.error("Audit log record not found with ID: " + id)));
    }
}
