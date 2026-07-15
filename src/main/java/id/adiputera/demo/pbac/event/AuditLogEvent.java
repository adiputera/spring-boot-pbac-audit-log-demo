package id.adiputera.demo.pbac.event;

import id.adiputera.demo.pbac.model.AuditOperation;
import id.adiputera.demo.pbac.model.AuditStatus;

import java.time.Instant;
import java.util.List;
import java.util.Map;

/**
 * Immutable event record carrying detached state snapshots and caller context for asynchronous audit processing.
 *
 * @param operationId Unique UUID identifying this audit operation group.
 * @param correlationId Request correlation ID captured from MDC in the caller thread.
 * @param operation The operation type (e.g. CREATE, UPDATE).
 * @param status Execution status (SUCCESS or FAILED).
 * @param modelName Logical name of the entity (e.g. Product).
 * @param primaryKey Primary key string of the entity, or null for READ_LIST.
 * @param performedBy Username of the actor captured from caller thread context.
 * @param timestamp Timestamp of the operation.
 * @param durationMs Duration in milliseconds taken by the operation.
 * @param failureReason Error message if status is FAILED, null otherwise.
 * @param beforeMap Detached field snapshot of the entity before mutation.
 * @param afterMap Detached field snapshot of the entity after mutation.
 * @param listItemsMap Detached list of item snapshots when operation is READ_LIST.
 * @author Yusuf F. Adiputera
 */
public record AuditLogEvent(
        String operationId,
        String correlationId,
        AuditOperation operation,
        AuditStatus status,
        String modelName,
        String primaryKey,
        String performedBy,
        Instant timestamp,
        Long durationMs,
        String failureReason,
        Map<String, Object> beforeMap,
        Map<String, Object> afterMap,
        List<Map<String, Object>> listItemsMap
) {
}
