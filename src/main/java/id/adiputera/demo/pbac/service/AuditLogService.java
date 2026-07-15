package id.adiputera.demo.pbac.service;

import id.adiputera.demo.pbac.event.AuditLogEvent;
import id.adiputera.demo.pbac.model.AuditLogEntryModel;
import id.adiputera.demo.pbac.model.AuditLogModel;
import id.adiputera.demo.pbac.model.AuditOperation;
import id.adiputera.demo.pbac.repository.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Objects;

/**
 * Service responsible for asynchronously processing AuditLogEvents after transaction commit and persisting audit records.
 *
 * @author Yusuf F. Adiputera
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;

    /**
     * Handles an audit log event asynchronously after the transaction commits, constructing and saving audit rows.
     *
     * @param event The audit log event containing detached state snapshots and caller context.
     */
    @Async("auditTaskExecutor")
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void handleAuditLogEvent(AuditLogEvent event) {
        log.debug("Processing AuditLogEvent for operation: {} on model: {}", event.operation(), event.modelName());
        try {
            AuditLogModel auditLog = AuditLogModel.builder()
                    .operationId(event.operationId())
                    .correlationId(event.correlationId())
                    .operation(event.operation())
                    .status(event.status())
                    .performedBy(event.performedBy())
                    .timestamp(event.timestamp())
                    .durationMs(event.durationMs())
                    .failureReason(event.failureReason())
                    .modelName(event.modelName())
                    .primaryKey(event.primaryKey())
                    .build();

            if (event.operation() == AuditOperation.READ_LIST && event.listItemsMap() != null) {
                for (Map<String, Object> itemMap : event.listItemsMap()) {
                    String childPk = itemMap.get("id") != null ? String.valueOf(itemMap.get("id")) : null;
                    AuditLogModel childLog = AuditLogModel.builder()
                            .operationId(event.operationId() + "_child_" + childPk)
                            .correlationId(event.correlationId())
                            .operation(event.operation())
                            .status(event.status())
                            .performedBy(event.performedBy())
                            .timestamp(event.timestamp())
                            .durationMs(event.durationMs())
                            .modelName(event.modelName())
                            .primaryKey(childPk)
                            .parent(auditLog)
                            .build();
                    auditLog.getChildren().add(childLog);
                }
            } else if (event.operation() == AuditOperation.CREATE && event.afterMap() != null) {
                for (Map.Entry<String, Object> entry : event.afterMap().entrySet()) {
                    if (entry.getValue() != null) {
                        AuditLogEntryModel entryModel = AuditLogEntryModel.builder()
                                .auditLog(auditLog)
                                .fieldName(entry.getKey())
                                .oldValue(null)
                                .newValue(String.valueOf(entry.getValue()))
                                .build();
                        auditLog.getEntries().add(entryModel);
                    }
                }
            } else if (event.operation() == AuditOperation.UPDATE && event.afterMap() != null) {
                for (Map.Entry<String, Object> entry : event.afterMap().entrySet()) {
                    String fieldName = entry.getKey();
                    Object oldVal = event.beforeMap() != null ? event.beforeMap().get(fieldName) : null;
                    Object newVal = entry.getValue();
                    if (areValuesDifferent(oldVal, newVal)) {
                        AuditLogEntryModel entryModel = AuditLogEntryModel.builder()
                                .auditLog(auditLog)
                                .fieldName(fieldName)
                                .oldValue(oldVal != null ? String.valueOf(oldVal) : null)
                                .newValue(newVal != null ? String.valueOf(newVal) : null)
                                .build();
                        auditLog.getEntries().add(entryModel);
                    }
                }
            } else if (event.operation() == AuditOperation.DELETE && event.beforeMap() != null) {
                for (Map.Entry<String, Object> entry : event.beforeMap().entrySet()) {
                    if (entry.getValue() != null) {
                        AuditLogEntryModel entryModel = AuditLogEntryModel.builder()
                                .auditLog(auditLog)
                                .fieldName(entry.getKey())
                                .oldValue(String.valueOf(entry.getValue()))
                                .newValue(null)
                                .build();
                        auditLog.getEntries().add(entryModel);
                    }
                }
            }

            auditLogRepository.save(auditLog);
            log.debug("Persisted AuditLogModel with ID: {} and {} entries/children", auditLog.getId(),
                    auditLog.getEntries().size() + auditLog.getChildren().size());
        } catch (Exception e) {
            log.error("Failed to process and save AuditLogEvent: {}", e.getMessage(), e);
        }
    }

    /**
     * Determines whether two field values are meaningfully different while ignoring numeric formatting or scale differences.
     *
     * @param oldVal The previous value of the field.
     * @param newVal The updated value of the field.
     * @return True if the values differ, false if they are equivalent.
     */
    private boolean areValuesDifferent(Object oldVal, Object newVal) {
        if (Objects.equals(oldVal, newVal)) {
            return false;
        }
        if (oldVal == null || newVal == null) {
            return true;
        }
        if ((oldVal instanceof Number || isNumeric(oldVal)) && (newVal instanceof Number || isNumeric(newVal))) {
            try {
                BigDecimal bd1 = new BigDecimal(String.valueOf(oldVal));
                BigDecimal bd2 = new BigDecimal(String.valueOf(newVal));
                return bd1.compareTo(bd2) != 0;
            } catch (NumberFormatException ignored) {
            }
        }
        return !String.valueOf(oldVal).equals(String.valueOf(newVal));
    }

    /**
     * Checks if an object represents a valid numeric value.
     *
     * @param obj The object to check.
     * @return True if the object represents a number, false otherwise.
     */
    private boolean isNumeric(Object obj) {
        if (obj == null) {
            return false;
        }
        String str = String.valueOf(obj).trim();
        return str.matches("-?\\d+(\\.\\d+)?");
    }
}
