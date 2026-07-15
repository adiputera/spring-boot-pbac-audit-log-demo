package id.adiputera.demo.pbac.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import id.adiputera.demo.pbac.dto.ArticleDTO;
import id.adiputera.demo.pbac.dto.AuditLogDTO;
import id.adiputera.demo.pbac.dto.CustomerDTO;
import id.adiputera.demo.pbac.dto.EmployeeDTO;
import id.adiputera.demo.pbac.dto.EventDTO;
import id.adiputera.demo.pbac.dto.PermissionDTO;
import id.adiputera.demo.pbac.dto.ProductDTO;
import id.adiputera.demo.pbac.dto.RoleDTO;
import id.adiputera.demo.pbac.dto.UserDTO;
import id.adiputera.demo.pbac.event.AuditLogEvent;
import id.adiputera.demo.pbac.filter.AuditCorrelationFilter;
import id.adiputera.demo.pbac.model.AuditOperation;
import id.adiputera.demo.pbac.model.AuditStatus;
import id.adiputera.demo.pbac.repository.AuditLogRepository;
import id.adiputera.demo.pbac.security.UserContextHolder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Generic Entity Service dispatching single CRUD operations based on JPA entity name validation while publishing audit events.
 *
 * @author Yusuf F. Adiputera
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class GenericEntityService {

    private final EntityMetadataRegistry entityMetadataRegistry;
    private final ObjectMapper objectMapper;
    private final ApplicationEventPublisher eventPublisher;

    private final ProductService productService;
    private final ArticleService articleService;
    private final EventService eventService;
    private final UserService userService;
    private final CustomerService customerService;
    private final EmployeeService employeeService;
    private final RoleService roleService;
    private final PermissionService permissionService;
    private final AuditLogRepository auditLogRepository;

    /**
     * Retrieves all items for a validated entity type name and emits an audit event.
     *
     * @param type The entity type string.
     * @return List of DTO representations.
     */
    public List<?> getAll(String type) {
        String canonical = entityMetadataRegistry.resolveCanonicalEntityName(type);
        log.info("GenericEntityService.getAll for canonical type: {}", canonical);
        long startTime = System.currentTimeMillis();
        String operationId = UUID.randomUUID().toString();
        String correlationId = extractCorrelationId();
        String performedBy = extractCurrentUsername();
        String logicalModelName = entityMetadataRegistry.getLogicalEntityName(canonical);
        AuditStatus status = AuditStatus.SUCCESS;
        String failureReason = null;
        List<?> result = null;
        try {
            result = getAllInternal(canonical);
            return result;
        } catch (Exception e) {
            status = AuditStatus.FAILED;
            failureReason = e.getMessage();
            throw e;
        } finally {
            long durationMs = System.currentTimeMillis() - startTime;
            List<Map<String, Object>> listItemsMap = status == AuditStatus.SUCCESS ? extractAuditableList(result, canonical) : null;
            publishAuditLogEvent(new AuditLogEvent(
                    operationId, correlationId, AuditOperation.READ_LIST, status, logicalModelName,
                    null, performedBy, Instant.now(), durationMs, failureReason,
                    null, null, listItemsMap
            ));
        }
    }

    /**
     * Retrieves a single item by ID for a validated entity type name and emits an audit event.
     *
     * @param type The entity type string.
     * @param id The record ID.
     * @return DTO representation of the item.
     */
    public Object getById(String type, Long id) {
        String canonical = entityMetadataRegistry.resolveCanonicalEntityName(type);
        log.info("GenericEntityService.getById for canonical type: {} and ID: {}", canonical, id);
        long startTime = System.currentTimeMillis();
        String operationId = UUID.randomUUID().toString();
        String correlationId = extractCorrelationId();
        String performedBy = extractCurrentUsername();
        String logicalModelName = entityMetadataRegistry.getLogicalEntityName(canonical);
        AuditStatus status = AuditStatus.SUCCESS;
        String failureReason = null;
        Object result = null;
        try {
            result = getByIdInternal(canonical, id);
            return result;
        } catch (Exception e) {
            status = AuditStatus.FAILED;
            failureReason = e.getMessage();
            throw e;
        } finally {
            long durationMs = System.currentTimeMillis() - startTime;
            Map<String, Object> afterMap = status == AuditStatus.SUCCESS ? extractAuditableMap(result, canonical) : null;
            publishAuditLogEvent(new AuditLogEvent(
                    operationId, correlationId, AuditOperation.READ_DETAILED, status, logicalModelName,
                    String.valueOf(id), performedBy, Instant.now(), durationMs, failureReason,
                    null, afterMap, null
            ));
        }
    }

    /**
     * Creates a new entity instance for a validated entity type name from a payload map and emits an audit event.
     *
     * @param type The entity type string.
     * @param payload Map containing field values.
     * @return DTO representation of the created item.
     */
    public Object create(String type, Map<String, Object> payload) {
        String canonical = entityMetadataRegistry.resolveCanonicalEntityName(type);
        log.info("GenericEntityService.create for canonical type: {}", canonical);
        long startTime = System.currentTimeMillis();
        String operationId = UUID.randomUUID().toString();
        String correlationId = extractCorrelationId();
        String performedBy = extractCurrentUsername();
        String logicalModelName = entityMetadataRegistry.getLogicalEntityName(canonical);
        AuditStatus status = AuditStatus.SUCCESS;
        String failureReason = null;
        Object result = null;
        try {
            result = createInternal(canonical, payload);
            return result;
        } catch (Exception e) {
            status = AuditStatus.FAILED;
            failureReason = e.getMessage();
            throw e;
        } finally {
            long durationMs = System.currentTimeMillis() - startTime;
            Map<String, Object> afterMap = status == AuditStatus.SUCCESS ? extractAuditableMap(result, canonical) : null;
            Object rawId = result != null ? extractRawFieldValue(result, "id") : null;
            String pk = rawId != null ? String.valueOf(rawId) : null;
            publishAuditLogEvent(new AuditLogEvent(
                    operationId, correlationId, AuditOperation.CREATE, status, logicalModelName,
                    pk, performedBy, Instant.now(), durationMs, failureReason,
                    null, afterMap, null
            ));
        }
    }

    /**
     * Updates an existing entity instance by ID for a validated entity type name and emits an audit event.
     *
     * @param type The entity type string.
     * @param id The record ID.
     * @param payload Map containing updated field values.
     * @return DTO representation of the updated item.
     */
    public Object update(String type, Long id, Map<String, Object> payload) {
        String canonical = entityMetadataRegistry.resolveCanonicalEntityName(type);
        log.info("GenericEntityService.update for canonical type: {} and ID: {}", canonical, id);
        long startTime = System.currentTimeMillis();
        String operationId = UUID.randomUUID().toString();
        String correlationId = extractCorrelationId();
        String performedBy = extractCurrentUsername();
        String logicalModelName = entityMetadataRegistry.getLogicalEntityName(canonical);
        AuditStatus status = AuditStatus.SUCCESS;
        String failureReason = null;
        Object beforeObj = null;
        Object result = null;
        try {
            beforeObj = getByIdInternal(canonical, id);
            result = updateInternal(canonical, id, payload);
            return result;
        } catch (Exception e) {
            status = AuditStatus.FAILED;
            failureReason = e.getMessage();
            throw e;
        } finally {
            long durationMs = System.currentTimeMillis() - startTime;
            Map<String, Object> beforeMap = extractAuditableMap(beforeObj, canonical);
            Map<String, Object> afterMap = status == AuditStatus.SUCCESS ? extractAuditableMap(result, canonical) : null;
            publishAuditLogEvent(new AuditLogEvent(
                    operationId, correlationId, AuditOperation.UPDATE, status, logicalModelName,
                    String.valueOf(id), performedBy, Instant.now(), durationMs, failureReason,
                    beforeMap, afterMap, null
            ));
        }
    }

    /**
     * Deletes an entity instance by ID for a validated entity type name and emits an audit event.
     *
     * @param type The entity type string.
     * @param id The record ID.
     */
    public void delete(String type, Long id) {
        String canonical = entityMetadataRegistry.resolveCanonicalEntityName(type);
        log.info("GenericEntityService.delete for canonical type: {} and ID: {}", canonical, id);
        long startTime = System.currentTimeMillis();
        String operationId = UUID.randomUUID().toString();
        String correlationId = extractCorrelationId();
        String performedBy = extractCurrentUsername();
        String logicalModelName = entityMetadataRegistry.getLogicalEntityName(canonical);
        AuditStatus status = AuditStatus.SUCCESS;
        String failureReason = null;
        Object beforeObj = null;
        try {
            beforeObj = getByIdInternal(canonical, id);
            deleteInternal(canonical, id);
        } catch (Exception e) {
            status = AuditStatus.FAILED;
            failureReason = e.getMessage();
            throw e;
        } finally {
            long durationMs = System.currentTimeMillis() - startTime;
            Map<String, Object> beforeMap = extractAuditableMap(beforeObj, canonical);
            publishAuditLogEvent(new AuditLogEvent(
                    operationId, correlationId, AuditOperation.DELETE, status, logicalModelName,
                    String.valueOf(id), performedBy, Instant.now(), durationMs, failureReason,
                    beforeMap, null, null
            ));
        }
    }

    /**
     * Internal helper executing getAll without triggering an audit event.
     *
     * @param canonical Canonical entity class name.
     * @return List of DTO representations.
     */
    private List<?> getAllInternal(String canonical) {
        return switch (canonical) {
            case "ProductModel" -> productService.getAllProducts();
            case "ArticleModel" -> articleService.getAllArticles();
            case "EventModel" -> eventService.getAllEvents();
            case "UserModel" -> userService.getAllUsers();
            case "CustomerModel" -> customerService.getAllCustomers();
            case "EmployeeModel" -> employeeService.getAllEmployees();
            case "RoleModel" -> roleService.getAllRoles();
            case "PermissionModel" -> permissionService.getAllPermissions();
            case "AuditLogModel" -> auditLogRepository.findByParentIsNullOrderByTimestampDesc().stream().map(AuditLogDTO::fromModel).toList();
            default -> throw new IllegalArgumentException("Unsupported canonical entity name for list: " + canonical);
        };
    }

    /**
     * Internal helper executing getById without triggering an audit event.
     *
     * @param canonical Canonical entity class name.
     * @param id Entity ID.
     * @return DTO representation.
     */
    private Object getByIdInternal(String canonical, Long id) {
        return switch (canonical) {
            case "ProductModel" -> productService.getProductById(id);
            case "ArticleModel" -> articleService.getArticleById(id);
            case "EventModel" -> eventService.getEventById(id);
            case "UserModel" -> userService.getUserById(id);
            case "CustomerModel" -> customerService.getCustomerById(id);
            case "EmployeeModel" -> employeeService.getEmployeeById(id);
            case "RoleModel" -> roleService.getRoleById(id);
            case "PermissionModel" -> permissionService.getPermissionById(id);
            case "AuditLogModel" -> auditLogRepository.findById(id).map(AuditLogDTO::fromModel).orElseThrow(() -> new IllegalArgumentException("AuditLogModel not found with id: " + id));
            default -> throw new IllegalArgumentException("Unsupported canonical entity name for getById: " + canonical);
        };
    }

    /**
     * Internal helper executing create without triggering an audit event.
     *
     * @param canonical Canonical entity class name.
     * @param payload Payload map.
     * @return DTO representation of created entity.
     */
    private Object createInternal(String canonical, Map<String, Object> payload) {
        return switch (canonical) {
            case "ProductModel" -> productService.createProduct(objectMapper.convertValue(payload, ProductDTO.class));
            case "ArticleModel" -> articleService.createArticle(objectMapper.convertValue(payload, ArticleDTO.class));
            case "EventModel" -> eventService.createEvent(objectMapper.convertValue(payload, EventDTO.class));
            case "UserModel" -> userService.createUser(objectMapper.convertValue(payload, UserDTO.class));
            case "CustomerModel" -> customerService.createCustomer(objectMapper.convertValue(payload, CustomerDTO.class));
            case "EmployeeModel" -> employeeService.createEmployee(objectMapper.convertValue(payload, EmployeeDTO.class));
            case "RoleModel" -> roleService.createRole(objectMapper.convertValue(payload, RoleDTO.class));
            case "PermissionModel" -> permissionService.createPermission(objectMapper.convertValue(payload, PermissionDTO.class));
            default -> throw new IllegalArgumentException("Unsupported canonical entity name for create: " + canonical);
        };
    }

    /**
     * Internal helper executing update without triggering an audit event.
     *
     * @param canonical Canonical entity class name.
     * @param id Entity ID.
     * @param payload Payload map.
     * @return DTO representation of updated entity.
     */
    private Object updateInternal(String canonical, Long id, Map<String, Object> payload) {
        return switch (canonical) {
            case "ProductModel" -> productService.updateProduct(id, objectMapper.convertValue(payload, ProductDTO.class));
            case "ArticleModel" -> articleService.updateArticle(id, objectMapper.convertValue(payload, ArticleDTO.class));
            case "EventModel" -> eventService.updateEvent(id, objectMapper.convertValue(payload, EventDTO.class));
            case "UserModel" -> userService.updateUser(id, objectMapper.convertValue(payload, UserDTO.class));
            case "CustomerModel" -> customerService.updateCustomer(id, objectMapper.convertValue(payload, CustomerDTO.class));
            case "EmployeeModel" -> employeeService.updateEmployee(id, objectMapper.convertValue(payload, EmployeeDTO.class));
            case "RoleModel" -> roleService.updateRole(id, objectMapper.convertValue(payload, RoleDTO.class));
            default -> throw new IllegalArgumentException("Unsupported canonical entity name for update: " + canonical);
        };
    }

    /**
     * Internal helper executing delete without triggering an audit event.
     *
     * @param canonical Canonical entity class name.
     * @param id Entity ID.
     */
    private void deleteInternal(String canonical, Long id) {
        switch (canonical) {
            case "ProductModel" -> productService.deleteProduct(id);
            case "ArticleModel" -> articleService.deleteArticle(id);
            case "EventModel" -> eventService.deleteEvent(id);
            case "UserModel" -> userService.deleteUser(id);
            case "CustomerModel" -> customerService.deleteCustomer(id);
            case "EmployeeModel" -> employeeService.deleteEmployee(id);
            case "RoleModel" -> roleService.deleteRole(id);
            case "PermissionModel" -> permissionService.deletePermission(id);
            default -> throw new IllegalArgumentException("Unsupported canonical entity name for delete: " + canonical);
        }
    }

    /**
     * Publishes an audit log event using Spring ApplicationEventPublisher.
     *
     * @param event The audit log event to publish.
     */
    private void publishAuditLogEvent(AuditLogEvent event) {
        try {
            eventPublisher.publishEvent(event);
        } catch (Exception e) {
            log.error("Failed to publish AuditLogEvent: {}", e.getMessage(), e);
        }
    }

    /**
     * Extracts the current authenticated username from the security context in the caller thread.
     *
     * @return Authenticated username or system.
     */
    private String extractCurrentUsername() {
        String username = UserContextHolder.getCurrentUser();
        if (username != null && !username.isBlank()) {
            return username;
        }
        return "system";
    }

    /**
     * Extracts the correlation ID from MDC in the caller thread or generates a fallback UUID.
     *
     * @return Correlation ID string.
     */
    private String extractCorrelationId() {
        String correlationId = MDC.get(AuditCorrelationFilter.CORRELATION_ID_KEY);
        if (correlationId == null || correlationId.isBlank()) {
            return UUID.randomUUID().toString();
        }
        return correlationId;
    }

    /**
     * Extracts auditable fields from an object into a detached map safely snapshotting relational IDs.
     *
     * @param obj Target object (DTO or Entity).
     * @param canonical Canonical entity name.
     * @return Map of auditable field names and value strings.
     */
    private Map<String, Object> extractAuditableMap(Object obj, String canonical) {
        if (obj == null) {
            return Collections.emptyMap();
        }
        Set<String> auditableFields = entityMetadataRegistry.getAuditableFields(canonical);
        Map<String, Object> map = new HashMap<>();
        for (String fieldName : auditableFields) {
            try {
                Object rawVal = extractRawFieldValue(obj, fieldName);
                if (rawVal == null) {
                    map.put(fieldName, null);
                } else if (isRelationalObject(rawVal)) {
                    Object relId = extractIdProperty(rawVal);
                    map.put(fieldName, relId != null ? String.valueOf(relId) : null);
                } else {
                    map.put(fieldName, String.valueOf(rawVal));
                }
            } catch (Exception e) {
                log.trace("Could not extract field {} from {}: {}", fieldName, canonical, e.getMessage());
            }
        }
        return map;
    }

    /**
     * Extracts auditable maps from a list of objects and ensures ID identification is included.
     *
     * @param list List of target objects.
     * @param canonical Canonical entity name.
     * @return List of auditable maps.
     */
    private List<Map<String, Object>> extractAuditableList(List<?> list, String canonical) {
        if (list == null || list.isEmpty()) {
            return Collections.emptyList();
        }
        List<Map<String, Object>> result = new ArrayList<>(list.size());
        for (Object item : list) {
            Map<String, Object> map = extractAuditableMap(item, canonical);
            if (!map.containsKey("id")) {
                Object idVal = extractRawFieldValue(item, "id");
                if (idVal != null) {
                    map.put("id", String.valueOf(idVal));
                }
            }
            result.add(map);
        }
        return result;
    }

    /**
     * Extracts raw field value using map lookup, field reflection, or getter invocation.
     *
     * @param obj Target object.
     * @param fieldName Name of the property.
     * @return Raw property value or null.
     */
    private Object extractRawFieldValue(Object obj, String fieldName) {
        if (obj instanceof Map<?, ?> map) {
            return map.get(fieldName);
        }
        Class<?> clazz = obj.getClass();
        while (clazz != null && clazz != Object.class) {
            try {
                java.lang.reflect.Field field = clazz.getDeclaredField(fieldName);
                field.setAccessible(true);
                return field.get(obj);
            } catch (NoSuchFieldException e) {
                try {
                    String getterName = "get" + Character.toUpperCase(fieldName.charAt(0)) + fieldName.substring(1);
                    java.lang.reflect.Method getter = clazz.getMethod(getterName);
                    return getter.invoke(obj);
                } catch (Exception ex) {
                    try {
                        String isGetterName = "is" + Character.toUpperCase(fieldName.charAt(0)) + fieldName.substring(1);
                        java.lang.reflect.Method getter = clazz.getMethod(isGetterName);
                        return getter.invoke(obj);
                    } catch (Exception ex2) {
                        clazz = clazz.getSuperclass();
                    }
                }
            } catch (Exception e) {
                break;
            }
        }
        return null;
    }

    /**
     * Determines whether an object is a complex relational type requiring ID extraction.
     *
     * @param val Value to inspect.
     * @return true if relational or complex, false if primitive or scalar.
     */
    private boolean isRelationalObject(Object val) {
        if (val == null) {
            return false;
        }
        Class<?> clazz = val.getClass();
        if (clazz.isPrimitive() || clazz.getName().startsWith("java.lang.")
                || clazz.getName().startsWith("java.time.") || clazz.getName().startsWith("java.math.")
                || clazz.getName().startsWith("java.util.UUID")) {
            return false;
        }
        return true;
    }

    /**
     * Safely extracts the primary key or ID property from a complex object with null checking.
     *
     * @param val Relational object instance.
     * @return ID value object or fallback representation.
     */
    private Object extractIdProperty(Object val) {
        if (val == null) {
            return null;
        }
        try {
            java.lang.reflect.Method getId = val.getClass().getMethod("getId");
            return getId.invoke(val);
        } catch (Exception e) {
            try {
                java.lang.reflect.Field idField = val.getClass().getDeclaredField("id");
                idField.setAccessible(true);
                return idField.get(val);
            } catch (Exception ex) {
                return String.valueOf(val);
            }
        }
    }
}
