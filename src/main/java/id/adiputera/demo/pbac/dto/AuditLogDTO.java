package id.adiputera.demo.pbac.dto;

import id.adiputera.demo.pbac.model.AuditLogModel;
import id.adiputera.demo.pbac.model.AuditOperation;
import id.adiputera.demo.pbac.model.AuditStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.Collections;
import java.util.List;

/**
 * Data transfer object representing an audit log entry with parent-child grouping and field change entries.
 *
 * @author Yusuf F. Adiputera
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuditLogDTO {
    private Long id;
    private String operationId;
    private String formattedOperationId;
    private String correlationId;
    private AuditOperation operation;
    private AuditStatus status;
    private String performedBy;
    private Instant timestamp;
    private Long durationMs;
    private String failureReason;
    private String modelName;
    private String primaryKey;
    private List<AuditLogDTO> children;
    private List<AuditLogEntryDTO> entries;

    /**
     * Converts an AuditLogModel entity into an AuditLogDTO including children and entries.
     *
     * @param model The JPA entity to convert.
     * @return Converted DTO representation.
     */
    public static AuditLogDTO fromModel(AuditLogModel model) {
        if (model == null) {
            return null;
        }
        String formatted = model.getOperation().name() + "_" + model.getModelName() + "_"
                + model.getPerformedBy() + "_" + (model.getTimestamp() != null ? model.getTimestamp().getEpochSecond() : 0);

        List<AuditLogDTO> childrenList = model.getChildren() != null
                ? model.getChildren().stream().map(AuditLogDTO::fromModel).toList()
                : Collections.emptyList();

        List<AuditLogEntryDTO> entriesList = model.getEntries() != null
                ? model.getEntries().stream().map(e -> AuditLogEntryDTO.builder()
                .id(e.getId())
                .fieldName(e.getFieldName())
                .oldValue(e.getOldValue())
                .newValue(e.getNewValue())
                .build()).toList()
                : Collections.emptyList();

        return AuditLogDTO.builder()
                .id(model.getId())
                .operationId(model.getOperationId())
                .formattedOperationId(formatted)
                .correlationId(model.getCorrelationId())
                .operation(model.getOperation())
                .status(model.getStatus())
                .performedBy(model.getPerformedBy())
                .timestamp(model.getTimestamp())
                .durationMs(model.getDurationMs())
                .failureReason(model.getFailureReason())
                .modelName(model.getModelName())
                .primaryKey(model.getPrimaryKey())
                .children(childrenList)
                .entries(entriesList)
                .build();
    }
}
