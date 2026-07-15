package id.adiputera.demo.pbac.repository;

import id.adiputera.demo.pbac.model.AuditLogModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * JPA repository for AuditLogModel entities providing methods to query top-level and correlated audit records.
 *
 * @author Yusuf F. Adiputera
 */
@Repository
public interface AuditLogRepository extends JpaRepository<AuditLogModel, Long> {

    /**
     * Finds all top-level audit log records (where parent is null) ordered by timestamp descending.
     *
     * @return List of top-level audit logs.
     */
    List<AuditLogModel> findByParentIsNullOrderByTimestampDesc();

    /**
     * Finds all audit log records associated with a specific request correlation ID ordered by timestamp descending.
     *
     * @param correlationId The correlation ID to filter by.
     * @return List of matching audit logs.
     */
    List<AuditLogModel> findByCorrelationIdOrderByTimestampDesc(String correlationId);

    /**
     * Finds top-level audit log records associated with a specific request correlation ID ordered by timestamp descending.
     *
     * @param correlationId The correlation ID to filter by.
     * @return List of matching top-level audit logs.
     */
    List<AuditLogModel> findByCorrelationIdAndParentIsNullOrderByTimestampDesc(String correlationId);
}
